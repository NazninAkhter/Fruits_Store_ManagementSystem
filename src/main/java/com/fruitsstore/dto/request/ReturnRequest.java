package com.fruitsstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ReturnRequest {

    @NotNull(message = "Order item ID is required")
    @Positive(message = "Order item ID must be positive")
    private Long orderItemId;

    @NotNull(message = "Reason is required. Allowed: DAMAGED, WRONG_ITEM, NOT_AS_DESCRIBED, EXPIRED, OTHER")
    @NotBlank(message = "Reason must not be blank. Allowed: DAMAGED, WRONG_ITEM, NOT_AS_DESCRIBED, EXPIRED, OTHER")
    private String reason;

    private String description;

    public ReturnRequest() {}

    public ReturnRequest(Long orderItemId, String reason, String description) {
        this.orderItemId = orderItemId;
        this.reason = reason;
        this.description = description;
    }

    public Long getOrderItemId() { return orderItemId; }
    public String getReason() { return reason; }
    public String getDescription() { return description; }

    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }
    public void setReason(String reason) { this.reason = reason; }
    public void setDescription(String description) { this.description = description; }
}
