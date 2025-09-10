package com.shlok.ashirwadtradingco;

import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String name;
    private int price;
    private int priceLocal;
    private int priceNonLocal;
    private String description;
    private List<String> images;
    private int quantity = 1;
    private String unit = "Pieces";


    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getDescription() { return description; }
    public List<String> getImages() { return images; }
    public int getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public int getPriceLocal() { return priceLocal; }
    public int getPriceNonLocal() { return priceNonLocal; }


    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setPrice(int price) {
        this.price = price;
    }

}
