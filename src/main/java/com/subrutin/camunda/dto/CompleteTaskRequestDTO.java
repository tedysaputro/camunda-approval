package com.subrutin.camunda.dto;

import jakarta.validation.constraints.NotNull;

public record CompleteTaskRequestDTO(
        @NotNull(message = "Approved flag is required") Boolean approved,

        String comment) {
}
