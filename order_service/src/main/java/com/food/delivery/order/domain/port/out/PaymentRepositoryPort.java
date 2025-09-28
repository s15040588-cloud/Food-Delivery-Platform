package com.food.delivery.order.domain.port.out;

import com.food.delivery.order.domain.model.Payment;

public interface PaymentRepositoryPort {
    Payment save(Payment payment);
}