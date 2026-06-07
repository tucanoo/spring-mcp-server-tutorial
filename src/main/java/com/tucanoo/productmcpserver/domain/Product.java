package com.tucanoo.productmcpserver.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * A product in the store catalog.
 *
 * <p>Lombok's {@code @Data} generates the getters/setters/equals/hashCode/toString and
 * {@code @Builder} gives us a fluent builder — so this whole class is just its fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private Long id;
    private String sku;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private int stock;
}
