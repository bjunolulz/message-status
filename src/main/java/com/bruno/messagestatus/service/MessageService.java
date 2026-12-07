package com.bruno.messagestatus.service;

import com.bruno.messagestatus.delivery.MessageReceivedEvent;
import com.bruno.messagestatus.domain.Message;
import com.bruno.messagestatus.domain.Status;
import com.bruno.messagestatus.exceptions.MessageNotFoundException;
import com.bruno.messagestatus.repository.MessageRepository;
import com.bruno.messagestatus.web.dto.CreateMessageRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    private final Clock clock;

    private final ApplicationEventPublisher applicationEventPublisher;

    public MessageService(MessageRepository messageRepository, Clock clock, ApplicationEventPublisher applicationEventPublisher) {
        this.messageRepository = messageRepository;
        this.clock = clock;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public Message createMessage(CreateMessageRequest request) {
        Message message = new Message(
                request.message(),
                request.sender(),
                request.receiver(),
                request.docType(),
                Instant.now(clock)
        );
        var savedMessage = messageRepository.save(message);
        applicationEventPublisher.publishEvent(new MessageReceivedEvent(savedMessage.getId()));
        return savedMessage;
    }

    public Message getMessage(Long id) {
        return messageRepository.findById(id).orElseThrow(() -> new MessageNotFoundException(id));
    }

    public List<Message> getMessages(Status status) {
        if (status == null) {
            return messageRepository.findAll();
        }
        return messageRepository.findByStatus(status);
    }

    @Transactional
    public Message updateStatus(Long id, Status status) {
        return messageRepository.findById(id)
                .map(message -> {
                    message.changeStatus(status);
                    return message;
                })
                .orElseThrow(() -> new MessageNotFoundException(id));
    }

    @Transactional
    public void deleteMessage(Long id) {
        Message message = getMessage(id);
        messageRepository.delete(message);
    }

    @Transactional
    public int failReceivedMessagesOlderThanCutoff(Instant cutoff) {
        List<Message> messagesToFail = messageRepository.findByStatusAndCreatedAtLessThan(Status.RECEIVED, cutoff);
        messagesToFail.forEach(message -> message.changeStatus(Status.FAILED));
        return messagesToFail.size();
    }
}
