package com.bruno.messagestatus.web.dto;

import com.bruno.messagestatus.domain.DocType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMessageRequest(
        @NotBlank String sender,
        @NotBlank String receiver,
        @NotNull DocType docType,
        @NotBlank String message
) {
}
