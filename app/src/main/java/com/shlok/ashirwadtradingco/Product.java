package com.shlok.ashirwadtradingco;

import java.io.Serializable;
import java.util.List;

public class Product implements Serializable {
    private String name;
    private int priceforPcs;
    private int priceforDz;
    private int priceforBags;
    private int priceforCr;

    private int priceLocalforPcs;
    private int priceLocalforDz;
    private int priceLocalforBags;
    private int priceLocalforCr;

    private int priceNonLocalforPcs;
    private int priceNonLocalforDz;
    private int priceNonLocalforBags;
    private int priceNonLocalforCr;

    private String description;
    private List<String> images;
    private int quantity = 1;
    private String unit = "Pieces";


    public String getName() { return name; }

    public int getPriceforPcs() { return priceforPcs; }
    public int getPriceforDz() { return priceforDz; }
    public int getPriceforBags() { return priceforBags; }
    public int getPriceforCr() { return priceforCr; }

    public String getDescription() { return description; }
    public List<String> getImages() { return images; }
    public int getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public int getPriceLocalforPcs() { return priceLocalforPcs; }
    public int getPriceNonLocalforPcs() { return priceNonLocalforPcs; }

    public int getPriceLocalforDz() { return priceLocalforDz; }
    public int getPriceNonLocalforDz() { return priceNonLocalforDz; }

    public int getPriceLocalforBags() { return priceLocalforBags; }
    public int getPriceNonLocalforBags() { return priceNonLocalforBags; }

    public int getPriceLocalforCr() { return priceLocalforCr; }
    public int getPriceNonLocalforCr() { return priceNonLocalforCr; }


    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setPriceforPcs(int price) {
        priceforPcs = price;
    }

    public void setPriceforDz(int price) {
        priceforDz = price;
    }

    public void setPriceforBags(int price) {
        priceforBags = price;
    }

    public void setPriceforCr(int price) {
        priceforCr = price;
    }
}
