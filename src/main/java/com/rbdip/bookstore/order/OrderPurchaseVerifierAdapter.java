package com.rbdip.bookstore.order;

import com.rbdip.bookstore.review.OrderPurchaseVerifier;
import org.springframework.stereotype.Component;

@Component
public class OrderPurchaseVerifierAdapter implements OrderPurchaseVerifier {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderPurchaseVerifierAdapter(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public boolean hasAnyPurchase() {
        return orderRepository.count() > 0
                && orderItemRepository.count() > 0;
    }
}