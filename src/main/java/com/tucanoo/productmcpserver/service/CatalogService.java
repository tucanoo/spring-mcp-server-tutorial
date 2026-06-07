package com.tucanoo.productmcpserver.service;

import com.tucanoo.productmcpserver.domain.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * An ordinary Spring service holding the product catalog in memory.
 *
 * <p>This is "your existing Spring Boot app" — plain business logic with no AI in sight.
 * The MCP layer simply exposes these methods to agents.
 */
@Service
public class CatalogService {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @PostConstruct
    void seed() {
        add("SKU-1001", "Aurora Wireless Headphones", "Over-ear Bluetooth headphones with active noise cancellation and 30-hour battery.", "Audio", "199.99", 42);
        add("SKU-1002", "Pulse Wireless Earbuds", "Compact in-ear buds with wireless charging case and IPX5 water resistance.", "Audio", "89.50", 0);
        add("SKU-1003", "Vertex 27\" 4K Monitor", "27-inch UHD IPS display with USB-C power delivery and a height-adjustable stand.", "Displays", "349.00", 13);
        add("SKU-1004", "Glide Mechanical Keyboard", "Hot-swappable 75% mechanical keyboard with tactile switches and RGB backlight.", "Accessories", "129.99", 27);
        add("SKU-1005", "Comet Wireless Mouse", "Lightweight ergonomic mouse with silent clicks and a USB-C rechargeable battery.", "Accessories", "44.95", 60);
        add("SKU-1006", "Beacon 1080p Webcam", "Full-HD webcam with autofocus, dual microphones and a privacy shutter.", "Video", "69.00", 8);
        add("SKU-1007", "Nimbus USB-C Hub", "7-in-1 USB-C hub with HDMI, gigabit Ethernet, SD reader and 100W passthrough.", "Accessories", "54.00", 35);
        add("SKU-1008", "Atlas Laptop Stand", "Adjustable aluminium laptop stand that folds flat for travel.", "Accessories", "39.99", 4);
    }

    private void add(String sku, String name, String description, String category, String price, int stock) {
        long id = sequence.incrementAndGet();
        products.put(id, Product.builder()
                .id(id)
                .sku(sku)
                .name(name)
                .description(description)
                .category(category)
                .price(new BigDecimal(price))
                .stock(stock)
                .build());
    }

    /** Free-text search across name, description, category and SKU. Blank query returns everything. */
    public List<Product> search(String query) {
        if (query == null || query.isBlank()) {
            return new ArrayList<>(products.values());
        }
        String q = query.toLowerCase(Locale.ROOT);
        return products.values().stream()
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(q)
                        || p.getDescription().toLowerCase(Locale.ROOT).contains(q)
                        || p.getCategory().toLowerCase(Locale.ROOT).contains(q)
                        || p.getSku().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public Optional<Product> findBySku(String sku) {
        if (sku == null) {
            return Optional.empty();
        }
        return products.values().stream()
                .filter(p -> p.getSku().equalsIgnoreCase(sku.trim()))
                .findFirst();
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }
}
