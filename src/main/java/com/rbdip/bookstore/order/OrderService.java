package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * God-класс: валидация, расчёт цены, персистентность и "уведомление
 * клиента" смешаны в одном методе. Цель для рефакторинга по SRP в ЛР1.
 */

@Service
public class OrderService {

    private static final String DEFAULT_CUSTOMER_TYPE = "regular";

    private final OrderRequestValidator validator;
    private final OrderProductResolver productResolver;
    private final PricingCalculator pricingCalculator;
    private final OrderPersistenceService persistenceService;
    private final OrderConfirmationEmailService emailService;

    public OrderService(
            OrderRequestValidator validator,
            OrderProductResolver productResolver,
            PricingCalculator pricingCalculator,
            OrderPersistenceService persistenceService,
            OrderConfirmationEmailService emailService) {
        this.validator = validator;
        this.productResolver = productResolver;
        this.pricingCalculator = pricingCalculator;
        this.persistenceService = persistenceService;
        this.emailService = emailService;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        validator.validate(request);

        OrderProductResolver.ResolvedOrder resolved =
                productResolver.resolve(request);

        String customerType = request.customerType() == null
                ? DEFAULT_CUSTOMER_TYPE
                : request.customerType();

        BigDecimal total = pricingCalculator.calculateOrderTotal(
                resolved.lineItems(),
                customerType,
                request.couponCode());

        Order order = persistenceService.saveOrder(
                request,
                resolved.products(),
                resolved.lineItems());

        emailService.sendConfirmation(
                request.customerFullName(),
                order.getId(),
                total);

        return order;
    }
}

