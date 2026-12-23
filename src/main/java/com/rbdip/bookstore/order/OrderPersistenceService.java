
package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderPersistenceService {

    private static final String NEW_ORDER_STATUS = "new";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;

    public OrderPersistenceService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    public Order saveOrder(
            CreateOrderRequest request,
            List<Product> products,
            List<PricingCalculator.LineItem> lineItems) {

        Customer newCustomer = new Customer(
                request.customerFullName(),
                request.customerAddress(),
                request.customerPhone());

        Customer customer = customerRepository
                .findFirstByFirstNameAndLastNameAndAddressAndPhone(
                        newCustomer.getFirstName(),
                        newCustomer.getLastName(),
                        request.customerAddress(),
                        request.customerPhone())
                .orElseGet(() -> customerRepository.save(newCustomer));

        Order order = new Order(customer, NEW_ORDER_STATUS);
        order = orderRepository.save(order);

        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            int quantity = lineItems.get(i).quantity();

            orderItemRepository.save(new OrderItem(
                    order.getId(),
                    product,
                    quantity));
        }

        return order;
    }
}
