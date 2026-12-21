
package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderPersistenceService {

    private static final String NEW_ORDER_STATUS = "new";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderPersistenceService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public Order saveOrder(
            CreateOrderRequest request,
            List<Product> products,
            List<PricingCalculator.LineItem> lineItems) {

        Order order = new Order(
                request.customerFullName(),
                request.customerAddress(),
                request.customerPhone(),
                NEW_ORDER_STATUS);

        order = orderRepository.save(order);

        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            int quantity = lineItems.get(i).quantity();

            orderItemRepository.save(new OrderItem(
                    order.getId(),
                    product.getName(),
                    product.getPrice(),
                    quantity));
        }

        return order;
    }
}
