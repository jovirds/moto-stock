package dev.gui.moto_stock.modules.user.entity.enums;

import java.math.BigDecimal;

public enum AppRole {
    ADMIN(new BigDecimal("100")),
    EMPLOYEE(new BigDecimal("10")),
    MANAGER(new BigDecimal("30"));

    private final BigDecimal maxDiscountPercentage;

    AppRole(BigDecimal maxDiscountPercentage) {
        this.maxDiscountPercentage = maxDiscountPercentage;
    }

    public BigDecimal getMaxDiscountPercentage() {
        return maxDiscountPercentage;
    }
}
