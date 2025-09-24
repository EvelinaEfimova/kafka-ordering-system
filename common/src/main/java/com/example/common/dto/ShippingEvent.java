package com.example.common.dto;

public class ShippingEvent {

    private String orderId;
    private boolean success;
    private String tracking;

    public ShippingEvent() {
    }

    public ShippingEvent(String orderId, boolean success, String tracking) {
        this.orderId = orderId;
        this.success = success;
        this.tracking = tracking;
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

    public String getTracking() {
        return tracking;
    }

    public void setTracking(String tracking) {
        this.tracking = tracking;
    }

    @Override
    public String toString() {
        return "ShippingEvent{" +
                "orderId='" + orderId + '\'' +
                ", success=" + success +
                ", tracking='" + tracking + '\'' +
                '}';
    }
}
