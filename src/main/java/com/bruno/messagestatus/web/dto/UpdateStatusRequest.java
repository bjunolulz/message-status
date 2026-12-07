package com.bruno.messagestatus.web.dto;

import com.bruno.messagestatus.domain.Status;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull Status status) {
}
