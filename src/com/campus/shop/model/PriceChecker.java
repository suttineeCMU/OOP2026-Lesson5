package com.campus.shop.model;

class PriceChecker {
    static final double MAX_PRICE = 100000;

    static boolean isValidPrice(double price) {
        return price > 0 && price <= MAX_PRICE;
    }
}