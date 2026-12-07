package com.bruno.messagestatus.domain;

import com.bruno.messagestatus.exceptions.InvalidStatusTransitionException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
public class Message {

    @Id
    @GeneratedValue
    private Long id;

    private String message;

    private String sender;

    private String receiver;

    @Enumerated(EnumType.STRING)
    private DocType docType;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Instant createdAt;

    @Version
    private long version;

    protected Message() {}

    public Message(String message, String sender, String receiver, DocType docType, Instant createdAt) {
        this.message = message;
        this.sender = sender;
        this.receiver = receiver;
        this.docType = docType;
        this.status = Status.RECEIVED;
        this.createdAt = createdAt;
    }

    public void changeStatus(Status newStatus) {
        if (status == Status.RECEIVED && (newStatus == Status.SENT || newStatus == Status.FAILED)) {
            this.status = newStatus;
        } else {
            throw new InvalidStatusTransitionException(status, newStatus);
        }
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getSender() {
        return sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public DocType getDocType() {
        return docType;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
