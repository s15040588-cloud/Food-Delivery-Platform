// src/main/java/com/food/delivery/order/domain/model/Payment.java
package com.food.delivery.order.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class Payment {
    private  UUID id;
    private  UUID orderId;
    private  String method;
    private  String status;
    private OffsetDateTime createdAt;

    public void setId(UUID id){this.id=id;}

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public Payment(UUID id, UUID orderId, String method, String status, OffsetDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.method = method;
        this.status = status;
        this.createdAt = createdAt;
    }
}