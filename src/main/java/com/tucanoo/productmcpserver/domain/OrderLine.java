package com.tucanoo.productmcpserver.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** A single line on an order: a product, a quantity, and the line total. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderLine {

    private String sku;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
}
