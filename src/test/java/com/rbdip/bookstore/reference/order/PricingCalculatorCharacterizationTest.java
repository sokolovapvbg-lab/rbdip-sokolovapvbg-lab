package com.rbdip.bookstore.reference.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rbdip.bookstore.order.PricingCalculator;

class PricingCalculatorCharacterizationTest {

    private PricingCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PricingCalculator();
    }

    private PricingCalculator.LineItem item(String price, int quantity) {
        return new PricingCalculator.LineItem(
                new BigDecimal(price), quantity);
    }

    private void assertTotal(String expected, List<PricingCalculator.LineItem> items,
                             String customerType, String couponCode) {
        assertEquals(
                new BigDecimal(expected),
                calculator.calculateOrderTotal(items, customerType, couponCode));
    }

    @Test
    void emptyItemsShouldReturnZero() {
        assertTotal("0.00", List.of(), null, null);
    }

    @Test
    void ordinaryItemShouldReturnPriceTimesQuantity() {
        assertTotal("20.00", List.of(item("10.00", 2)), null, null);
    }

    @Test
    void quantityAtBulkThresholdShouldNotReceiveDiscount() {
        assertTotal("100.00", List.of(item("10.00", 10)), null, null);
    }

    @Test
    void quantityAboveBulkThresholdShouldReceiveFivePercentDiscount() {
        assertTotal("104.50", List.of(item("10.00", 11)), null, null);
    }

    @Test
    void vipCustomerShouldReceiveTenPercentDiscount() {
        assertTotal("90.00", List.of(item("100.00", 1)), "vip", null);
    }

    @Test
    void wholesaleCustomerShouldReceiveFifteenPercentDiscount() {
        assertTotal("85.00", List.of(item("100.00", 1)), "wholesale", null);
    }

    @Test
    void unknownCustomerTypeShouldNotReceiveDiscount() {
        assertTotal("100.00", List.of(item("100.00", 1)), "regular", null);
    }

    @Test
    void saveTenCouponShouldSubtractTen() {
        assertTotal("90.00", List.of(item("100.00", 1)), null, "SAVE10");
    }

    @Test
    void saveTenCouponShouldNotProduceNegativeTotal() {
        assertTotal("0.00", List.of(item("5.00", 1)), null, "SAVE10");
    }

    @Test
    void saveTwentyPercentCouponShouldReduceTotalByTwentyPercent() {
        assertTotal("80.00", List.of(item("100.00", 1)), null, "SAVE20PERCENT");
    }

    @Test
    void unknownCouponShouldNotChangeTotal() {
        assertTotal("100.00", List.of(item("100.00", 1)), null, "UNKNOWN");
    }

    @Test
    void discountsShouldBeAppliedInTheirCurrentOrder() {
        // 1200 -> VIP 1080 -> SAVE10 1070 -> large order 1048.60
        assertTotal("1048.60", List.of(item("1200.00", 1)), "vip", "SAVE10");
    }

    @Test
    void totalOfExactlyOneThousandShouldNotReceiveLargeOrderDiscount() {
        assertTotal("1000.00", List.of(item("1000.00", 1)), null, null);
    }

    @Test
    void totalAboveOneThousandShouldReceiveLargeOrderDiscount() {
        // 1000.01 * 0.98 = 980.0098 -> 980.01
        assertTotal("980.01", List.of(item("1000.01", 1)), null, null);
    }

    @Test
    void negativeQuantityShouldBeClampedToZero() {
        assertTotal("0.00", List.of(item("10.00", -2)), null, null);
    }

    @Test
    void zeroQuantityShouldReturnZero() {
        assertTotal("0.00", List.of(item("10.00", 0)), null, null);
    }

    @Test
    void negativePriceShouldBeClampedToZero() {
        assertTotal("0.00", List.of(item("-10.00", 1)), null, null);
    }

    @Test
    void negativeAndPositiveItemsShouldBeSummedBeforeMinimumLimit() {
        // -20 + 50 = 30
        assertTotal(
                "30.00",
                List.of(item("10.00", -2), item("50.00", 1)),
                null,
                null);
    }

    @Test
    void resultShouldBeRoundedHalfUpToTwoDecimalPlaces() {
        assertTotal("1.01", List.of(item("1.005", 1)), null, null);
    }

    @Test
    void nullItemsShouldThrowNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> calculator.calculateOrderTotal(null, null, null));
    }
}
