package com.example.common.dto;

public class PaymentEvent {

    private String orderId;
    private boolean success;
    private String reason;

    public PaymentEvent() {
    }

    public PaymentEvent(String orderId, boolean success, String reason) {
        this.orderId = orderId;
        this.success = success;
        this.reason = reason;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "PaymentEvent{" +
                "orderId='" + orderId + '\'' +
                ", success=" + success +
                ", reason='" + reason + '\'' +
                '}';
    }
}
