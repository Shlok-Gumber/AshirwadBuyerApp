package com.shlok.ashirwadtradingco;

import java.util.List;

public class OrderHistoryItem {
    private long timestamp;
    private List<Product> products;

    public OrderHistoryItem(long timestamp, List<Product> products) {
        this.timestamp = timestamp;
        this.products = products;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public List<Product> getProducts() {
        return products;
    }
}

