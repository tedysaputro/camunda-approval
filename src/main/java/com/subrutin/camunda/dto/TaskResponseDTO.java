package com.subrutin.camunda.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TaskResponseDTO(
        String taskId,
        String taskName,
        String processInstanceId,
        LocalDateTime created,
        LocalDateTime dueDate,
        Integer priority,
        String assignee,

        // Purchase Order details
        String poNumber,
        String vendorName,
        BigDecimal amount,
        String department,
        String requesterId) {
}
