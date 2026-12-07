package com.bruno.messagestatus.web;

import com.bruno.messagestatus.config.SecurityConfig;
import com.bruno.messagestatus.domain.DocType;
import com.bruno.messagestatus.domain.Message;
import com.bruno.messagestatus.domain.Status;
import com.bruno.messagestatus.exceptions.MessageNotFoundException;
import com.bruno.messagestatus.service.MessageService;
import com.bruno.messagestatus.web.dto.CreateMessageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessageController.class)
@Import(SecurityConfig.class)
@WithMockUser
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageService messageService;

    @Test
    void createReturns201WithLocation() throws Exception {
        Message saved = new Message("UNH+1", "ACME_GMBH", "RETAIL_AG", DocType.ORDER,
                Instant.parse("2026-12-07T10:00:00Z"));
        ReflectionTestUtils.setField(saved, "id", 42L);
        when(messageService.createMessage(any(CreateMessageRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sender":"ACME_GMBH","receiver":"RETAIL_AG","docType":"ORDER","message":"UNH+1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/messages/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-07T10:00:00Z"));
    }

    @Test
    void createWithEmptyBodyReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.sender").value("must not be blank"))
                .andExpect(jsonPath("$.errors.docType").value("must not be null"));

        verifyNoInteractions(messageService);
    }

    @Test
    void getUnknownIdReturns404ProblemDetail() throws Exception {
        when(messageService.getMessage(999L)).thenThrow(new MessageNotFoundException(999L));

        mockMvc.perform(get("/messages/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidStatusFilterReturns400() throws Exception {
        mockMvc.perform(get("/messages").param("status", "failed"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithAnonymousUser
    void requestWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/messages"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(messageService);
    }

    @Test
    void patchAsUserReturns403() throws Exception {
        mockMvc.perform(patch("/messages/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"SENT"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(messageService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void patchAsAdminReachesService() throws Exception {
        Message updated = new Message("UNH+1", "ACME_GMBH", "RETAIL_AG", DocType.ORDER,
                Instant.parse("2026-12-07T10:00:00Z"));
        updated.changeStatus(Status.SENT);
        when(messageService.updateStatus(1L, Status.SENT)).thenReturn(updated);

        mockMvc.perform(patch("/messages/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"SENT"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));
    }
}
