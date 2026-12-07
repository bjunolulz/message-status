package com.bruno.messagestatus.scheduler;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "messages.timeout")
public record MessageTimeoutProperties(@DefaultValue("5m") Duration receivedTimeout) {
}
