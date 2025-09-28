package com.food.delivery.order.domain.service;

import java.math.BigDecimal;

public final class DomainValidators {
    private DomainValidators() {}

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
    }
}