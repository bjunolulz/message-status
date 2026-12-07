package com.bruno.messagestatus.config;

import com.bruno.messagestatus.scheduler.MessageTimeoutProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(MessageTimeoutProperties.class)
public class SchedulingConfig {
}
