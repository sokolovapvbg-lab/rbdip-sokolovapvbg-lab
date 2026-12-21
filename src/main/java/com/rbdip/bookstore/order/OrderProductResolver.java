
package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderProductResolver {

    private static final int DEFAULT_QUANTITY = 1;

    private final ProductRepository productRepository;

    public OrderProductResolver(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ResolvedOrder resolve(CreateOrderRequest request) {
        List<Product> products = new ArrayList<>();
        List<PricingCalculator.LineItem> lineItems =
                new ArrayList<>();

        for (CreateOrderRequest.Item raw : request.items()) {
            Product product = productRepository.findById(raw.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "product " + raw.productId() + " not found"));

            int quantity = raw.quantity() == null
                    ? DEFAULT_QUANTITY
                    : raw.quantity();

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "quantity must be positive");
            }

            products.add(product);
            lineItems.add(new PricingCalculator.LineItem(
                    product.getPrice(), quantity));
        }

        return new ResolvedOrder(products, lineItems);
    }

    public record ResolvedOrder(
            List<Product> products,
            List<PricingCalculator.LineItem> lineItems) {
    }
}
