package com.bruno.messagestatus.web.dto;

import com.bruno.messagestatus.domain.DocType;
import com.bruno.messagestatus.domain.Message;
import com.bruno.messagestatus.domain.Status;

import java.time.Instant;

public record MessageResponse(
        Long id,
        String sender,
        String receiver,
        DocType docType,
        Status status,
        String message,
        Instant createdAt
) {

    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSender(),
                message.getReceiver(),
                message.getDocType(),
                message.getStatus(),
                message.getMessage(),
                message.getCreatedAt()
        );
    }
}
