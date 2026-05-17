package com.fruitsstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Return {

    private Long id;
    private Long orderItemId;
    private Long customerId;
    private String reason;
    private String description;
    private ReturnStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime resolvedAt;
    private BigDecimal refundAmount;


    public Return() {}


    public Return(Long id, Long orderItemId, Long customerId, String reason, String description,
                  ReturnStatus status, LocalDateTime requestedAt, LocalDateTime resolvedAt,
                  BigDecimal refundAmount) {
        this.id = id;
        this.orderItemId = orderItemId;
        this.customerId = customerId;
        this.reason = reason;
        this.description = description;
        this.status = status;
        this.requestedAt = requestedAt;
        this.resolvedAt = resolvedAt;
        this.refundAmount = refundAmount;
    }

    public Long getId() { return id; }
    public Long getOrderItemId() { return orderItemId; }
    public Long getCustomerId() { return customerId; }
    public String getReason() { return reason; }
    public String getDescription() { return description; }
    public ReturnStatus getStatus() { return status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public BigDecimal getRefundAmount() { return refundAmount; }


    public void setId(Long id) { this.id = id; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public void setReason(String reason) { this.reason = reason; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(ReturnStatus status) { this.status = status; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }


    public static ReturnBuilder builder() {
        return new ReturnBuilder();
    }

    public static class ReturnBuilder {
        private Long id, orderItemId, customerId;
        private String reason, description;
        private ReturnStatus status;
        private LocalDateTime requestedAt, resolvedAt;
        private BigDecimal refundAmount;

        public ReturnBuilder id(Long id) { this.id = id; return this; }
        public ReturnBuilder orderItemId(Long orderItemId) { this.orderItemId = orderItemId; return this; }
        public ReturnBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public ReturnBuilder reason(String reason) { this.reason = reason; return this; }
        public ReturnBuilder description(String description) { this.description = description; return this; }
        public ReturnBuilder status(ReturnStatus status) { this.status = status; return this; }
        public ReturnBuilder requestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; return this; }
        public ReturnBuilder resolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public ReturnBuilder refundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; return this; }

        public Return build() {
            return new Return(id, orderItemId, customerId, reason, description, status, requestedAt, resolvedAt, refundAmount);
        }
    }


    public enum ReturnStatus {
        PENDING, APPROVED, REJECTED, PROCESSED
    }


    @Override
    public String toString() {
        return "Return{" +
                "id=" + id +
                ", orderItemId=" + orderItemId +
                ", customerId=" + customerId +
                ", reason='" + reason + '\'' +
                ", status=" + status +
                ", refundAmount=" + refundAmount +
                '}';
    }
}