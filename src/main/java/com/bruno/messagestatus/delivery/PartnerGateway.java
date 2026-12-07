package com.bruno.messagestatus.delivery;

import com.bruno.messagestatus.exceptions.PartnerUnavailableException;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class PartnerGateway {

    public void send(Long messageId) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(500, 2000));
            if (ThreadLocalRandom.current().nextInt(100) < 20) { //simulate failure
                throw new PartnerUnavailableException("Partner unavailable. Message with id " + messageId + " sending failed.");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }
}
