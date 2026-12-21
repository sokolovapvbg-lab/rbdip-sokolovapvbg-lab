package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Модуль расчёта цены заказа. Намеренно почти не покрыт тестами и
 * содержит magic numbers / нечитаемые ветвления скидок - цель для
 * характеризационных тестов (ЛР2) и mutation-testing гейта PIT (ЛР5).
 */
@Component
public class PricingCalculator {

    private static final int BULK_QUANTITY_THRESHOLD = 10;
    private static final int MAX_ORDER_TOTAL = 1000;
    private static final int DECIMAL_SCALE = 2;

    private static final BigDecimal BULK_DISCOUNT =
            BigDecimal.valueOf(0.95);

    private static final BigDecimal VIP_DISCOUNT =
            BigDecimal.valueOf(0.90);

    private static final BigDecimal WHOLESALE_DISCOUNT =
            BigDecimal.valueOf(0.85);

    private static final BigDecimal SAVE10_AMOUNT =
            BigDecimal.TEN;

    private static final BigDecimal SAVE20_PERCENT_DISCOUNT =
            BigDecimal.valueOf(0.80);

    private static final BigDecimal LARGE_ORDER_DISCOUNT =
            BigDecimal.valueOf(0.98);

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private static final String VIP_CUSTOMER = "vip";
    private static final String WHOLESALE_CUSTOMER = "wholesale";
    private static final String SAVE10_COUPON = "SAVE10";
    private static final String SAVE20_COUPON = "SAVE20PERCENT";

    public record LineItem(BigDecimal price, int quantity) {
    }

    public BigDecimal calculateOrderTotal(
            List<LineItem> items,
            String customerType,
            String couponCode) {

        BigDecimal total = calculateItemsTotal(items);
        total = applyCustomerDiscount(total, customerType);
        total = applyCoupon(total, couponCode);
        total = applyMinimumLimit(total);
        total = applyLargeOrderDiscount(total);

        return total.setScale(DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateItemsTotal(List<LineItem> items) {
        BigDecimal total = ZERO;

        for (LineItem item : items) {
            BigDecimal linePrice = item.price()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            if (item.quantity() > BULK_QUANTITY_THRESHOLD) {
                linePrice = linePrice.multiply(BULK_DISCOUNT);
            }

            total = total.add(linePrice);
        }

        return total;
    }

    private BigDecimal applyCustomerDiscount(
            BigDecimal total, String customerType) {

        if (VIP_CUSTOMER.equals(customerType)) {
            return total.multiply(VIP_DISCOUNT);
        }

        if (WHOLESALE_CUSTOMER.equals(customerType)) {
            return total.multiply(WHOLESALE_DISCOUNT);
        }

        return total;
    }

    private BigDecimal applyCoupon(
            BigDecimal total, String couponCode) {

        if (SAVE10_COUPON.equals(couponCode)) {
            return total.subtract(SAVE10_AMOUNT);
        }

        if (SAVE20_COUPON.equals(couponCode)) {
            return total.multiply(SAVE20_PERCENT_DISCOUNT);
        }

        return total;
    }

    private BigDecimal applyMinimumLimit(BigDecimal total) {
        return total.compareTo(ZERO) < 0 ? ZERO : total;
    }

    private BigDecimal applyLargeOrderDiscount(BigDecimal total) {
        if (total.compareTo(BigDecimal.valueOf(MAX_ORDER_TOTAL)) > 0) {
            return total.multiply(LARGE_ORDER_DISCOUNT);
        }

        return total;
    }
}
