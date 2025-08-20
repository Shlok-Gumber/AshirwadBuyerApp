package com.shlok.ashirwadtradingco;

import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String name;
    private int price;
    private String description;
    private List<String> images;
    private int quantity;

    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getDescription() { return description; }
    public List<String> getImages() { return images; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
