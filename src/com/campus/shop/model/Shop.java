package com.campus.shop.model;

public class Shop {
    String name;
    Product[] items;
    int count;

    public Shop(String name) {
        this.name = name;
        this.items = new Product[5];
        this.count = 0;
    }

    public boolean addProduct(Product p) {
        if (count >= items.length) {
            return false;
        }
        items[count] = p;
        count++;
        return true;
    }

    double totalStockValue() {
        double sum = 0;
        for (int i = 0; i < count; i++) {
            sum += items[i].totalValue();
        }
        return sum;
    }

    Product findByCode(String code) {
        for (int i = 0; i < count; i++) {
            if (items[i].code.equals(code)) {
                return items[i];
            }
        }
        return null;
    }

    void printAll() {
        for (int i = 0; i < count; i++) {
            items[i].printInfo();
        }
    }

    public void printSummary() {
        System.out.println("Shop: " + name + " (" + count + " products)");
        System.out.println("Total stock value: " + totalStockValue() + " THB");
    }
}
