package com.tucanoo.productmcpserver.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/** A customer order made up of one or more {@link OrderLine}s. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private Long id;
    private String customerName;
    private List<OrderLine> lines;
    private OrderStatus status;
    private BigDecimal total;
}
