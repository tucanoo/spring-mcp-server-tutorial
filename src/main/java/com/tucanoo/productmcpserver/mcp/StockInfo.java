package com.tucanoo.productmcpserver.mcp;

/** Small response shape for the {@code check_stock} tool. */
public record StockInfo(String sku, String name, int unitsInStock, boolean available) {
}
