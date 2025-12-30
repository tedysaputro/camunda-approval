package com.subrutin.camunda.dto;

public record PurchaseOrderResponseDTO(
                String poNumber,
                String status,
                String processInstanceId) {
}
