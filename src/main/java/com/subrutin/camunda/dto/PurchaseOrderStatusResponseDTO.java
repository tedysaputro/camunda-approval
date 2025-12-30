package com.subrutin.camunda.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseOrderStatusResponseDTO(
        String poNumber,
        String vendorName,
        BigDecimal amount,
        String department,
        String requesterId,
        String managerId,
        String status,
        String stage,
        String processInstanceId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
