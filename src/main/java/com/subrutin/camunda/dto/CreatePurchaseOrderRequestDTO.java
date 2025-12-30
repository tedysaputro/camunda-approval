package com.subrutin.camunda.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePurchaseOrderRequestDTO(
                @NotBlank(message = "PO Number is required") String poNumber,

                @NotBlank(message = "Vendor name is required") String vendorName,

                @NotNull(message = "Amount is required") @Positive(message = "Amount must be positive") BigDecimal amount,

                @NotBlank(message = "Department is required") String department,

                @NotBlank(message = "Requester ID is required") String requesterId,

                @NotBlank(message = "Manager ID is required") String managerId,

                @NotNull(message = "Priority is required") Integer priority) {
}
