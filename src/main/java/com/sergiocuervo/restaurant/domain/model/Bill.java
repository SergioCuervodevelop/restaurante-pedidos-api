package com.sergiocuervo.restaurant.domain.model;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuenta de un pedido: subtotal, propina y total.
 */
public record Bill(BigDecimal subtotal, int tipPercentage, BigDecimal tip, BigDecimal total) {

    public static final int MAX_TIP_PERCENTAGE = 30;

    public static Bill of(BigDecimal subtotal, int tipPercentage) {
        if (tipPercentage < 0 || tipPercentage > MAX_TIP_PERCENTAGE) {
            throw new BusinessRuleException(
                    "La propina debe estar entre 0% y " + MAX_TIP_PERCENTAGE + "%");
        }
        BigDecimal roundedSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal tip = roundedSubtotal
                .multiply(BigDecimal.valueOf(tipPercentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return new Bill(roundedSubtotal, tipPercentage, tip, roundedSubtotal.add(tip));
    }

    /**
     * Divide el total entre varias personas. Los centavos que sobran al dividir
     * se asignan a las primeras personas, de modo que la suma siempre da el total exacto.
     */
    public List<BigDecimal> splitBetween(int people) {
        if (people < 1) {
            throw new BusinessRuleException("La cuenta se debe dividir al menos entre 1 persona");
        }
        long totalCents = total.movePointRight(2).longValueExact();
        long baseCents = totalCents / people;
        long remainder = totalCents % people;

        List<BigDecimal> parts = new ArrayList<>(people);
        for (int i = 0; i < people; i++) {
            long cents = baseCents + (i < remainder ? 1 : 0);
            parts.add(BigDecimal.valueOf(cents, 2));
        }
        return parts;
    }
}
