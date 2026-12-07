package com.bruno.messagestatus.delivery;

import com.bruno.messagestatus.domain.Status;
import com.bruno.messagestatus.exceptions.InvalidStatusTransitionException;
import com.bruno.messagestatus.exceptions.PartnerUnavailableException;
import com.bruno.messagestatus.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DeliveryListener {

    private static final Logger log = LoggerFactory.getLogger(DeliveryListener.class);

    private final PartnerGateway partnerGateway;

    private final MessageService messageService;

    public DeliveryListener(PartnerGateway partnerGateway, MessageService messageService) {
        this.partnerGateway = partnerGateway;
        this.messageService = messageService;
    }

    @TransactionalEventListener
    @Async("deliveryExecutor")
    public void onMessageReceived(MessageReceivedEvent event) {
        log.info("Delivering message {} on thread {}", event.messageId(), Thread.currentThread().getName());
        Status result;
        try {
            partnerGateway.send(event.messageId());
            result = Status.SENT;
        } catch (PartnerUnavailableException ex) {
            log.warn("Delivery of message {} failed: {}", event.messageId(), ex.getMessage());
            result = Status.FAILED;
        } catch (Exception ex) {
            log.error("Unexpected error delivering message {}, leaving it for the timeout job", event.messageId(), ex);
            return;
        }

        try {
            messageService.updateStatus(event.messageId(), result);
        } catch (InvalidStatusTransitionException ex) {
            log.info("Message {} already is {}, invalid transition.", event.messageId(), ex.getFrom());
        } catch (Exception ex) {
            log.error("Message {} was delivered with result {}, but saving the status failed", event.messageId(), result, ex);
        }
    }
}
