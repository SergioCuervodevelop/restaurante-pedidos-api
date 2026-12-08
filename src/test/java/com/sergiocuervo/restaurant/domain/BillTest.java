package com.sergiocuervo.restaurant.domain;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;
import com.sergiocuervo.restaurant.domain.model.Bill;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BillTest {

    @Test
    void calculatesTipAndTotal() {
        Bill bill = Bill.of(new BigDecimal("45000"), 10);

        assertEquals(new BigDecimal("45000.00"), bill.subtotal());
        assertEquals(new BigDecimal("4500.00"), bill.tip());
        assertEquals(new BigDecimal("49500.00"), bill.total());
    }

    @Test
    void zeroTipIsAllowed() {
        Bill bill = Bill.of(new BigDecimal("10000"), 0);

        assertEquals(new BigDecimal("10000.00"), bill.total());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 31, 100})
    void rejectsTipOutOfRange(int tip) {
        assertThrows(BusinessRuleException.class, () -> Bill.of(new BigDecimal("10000"), tip));
    }

    @Test
    void splitAssignsRemainingCentsSoTheSumIsExact() {
        Bill bill = Bill.of(new BigDecimal("100.00"), 0);

        List<BigDecimal> parts = bill.splitBetween(3);

        assertEquals(List.of(new BigDecimal("33.34"), new BigDecimal("33.33"), new BigDecimal("33.33")), parts);
        assertEquals(bill.total(), parts.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void splitBetweenOnePersonReturnsTheTotal() {
        Bill bill = Bill.of(new BigDecimal("52300"), 10);

        assertEquals(List.of(bill.total()), bill.splitBetween(1));
    }

    @Test
    void rejectsSplitBetweenZeroPeople() {
        Bill bill = Bill.of(new BigDecimal("1000"), 0);

        assertThrows(BusinessRuleException.class, () -> bill.splitBetween(0));
    }
}
