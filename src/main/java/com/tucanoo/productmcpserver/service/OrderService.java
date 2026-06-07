package com.tucanoo.productmcpserver.service;

import com.tucanoo.productmcpserver.domain.Order;
import com.tucanoo.productmcpserver.domain.OrderLine;
import com.tucanoo.productmcpserver.domain.OrderStatus;
import com.tucanoo.productmcpserver.domain.Product;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory order management. Reads (find/list) and writes (create/update status).
 *
 * <p>Creating an order checks and decrements stock via {@link CatalogService}, so the
 * "create an order" tool has a real, observable side effect — perfect for showing an
 * AI agent actually changing your application's state.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final CatalogService catalog;

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1000);

    @PostConstruct
    void seed() {
        createInternal("Ada Lovelace", "SKU-1003", 1, OrderStatus.PAID);
        createInternal("Grace Hopper", "SKU-1001", 2, OrderStatus.SHIPPED);
        createInternal("Alan Turing", "SKU-1004", 1, OrderStatus.NEW);
        createInternal("Katherine Johnson", "SKU-1005", 3, OrderStatus.PAID);
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    /** List all orders, or only those with the given status when {@code status} is non-null. */
    public List<Order> list(OrderStatus status) {
        return orders.values().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .toList();
    }

    /**
     * Create a new order for a quantity of a single product (by SKU).
     * Validates the SKU and available stock, then decrements stock.
     */
    public Order create(String customerName, String sku, int quantity) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("customerName is required");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
        return createInternal(customerName, sku, quantity, OrderStatus.NEW);
    }

    public Order updateStatus(Long id, OrderStatus status) {
        Order order = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No order with id " + id));
        order.setStatus(status);
        return order;
    }

    private Order createInternal(String customerName, String sku, int quantity, OrderStatus status) {
        Product product = catalog.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("No product with SKU " + sku));
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock for " + sku + ": " + product.getStock() + " available, " + quantity + " requested");
        }
        product.setStock(product.getStock() - quantity);

        BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        OrderLine line = OrderLine.builder()
                .sku(product.getSku())
                .productName(product.getName())
                .quantity(quantity)
                .unitPrice(product.getPrice())
                .lineTotal(lineTotal)
                .build();

        long id = sequence.incrementAndGet();
        Order order = Order.builder()
                .id(id)
                .customerName(customerName)
                .lines(new ArrayList<>(List.of(line)))
                .status(status)
                .total(lineTotal)
                .build();
        orders.put(id, order);
        return order;
    }
}
