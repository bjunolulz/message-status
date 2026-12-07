package com.bruno.messagestatus.scheduler;

import com.bruno.messagestatus.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class StaleMessageJob {

    private static final Logger log = LoggerFactory.getLogger(StaleMessageJob.class);

    private final MessageService messageService;

    private final Clock clock;

    private final MessageTimeoutProperties messageTimeoutProperties;

    public StaleMessageJob(MessageService messageService, MessageTimeoutProperties messageTimeoutProperties, Clock clock) {
        this.messageService = messageService;
        this.messageTimeoutProperties = messageTimeoutProperties;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${messages.timeout.check-interval}", initialDelayString = "10s")
    public void failStaleMessages() {
        int count = messageService.failReceivedMessagesOlderThanCutoff(Instant.now(clock).minus(messageTimeoutProperties.receivedTimeout()));
        if (count > 0) {
            log.info("Marked {} stale messages as FAILED", count);
        }
    }
}
