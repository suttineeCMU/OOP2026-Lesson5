package com.campus.shop.util;

import com.campus.shop.model.Product;

// A utility class: only static methods, and nobody can create an object.
public class PriceUtil {
    private PriceUtil() { }

    public static double withVat(double price) {
        return price * (1 + Product.VAT);
    }

    public static double applyDiscount(double price, int percent) {
        if (percent < 0 || percent > 100) return price;
        return price * (100 - percent) / 100;
    }

    public static String toBaht(double amount) {
        return String.format("%.2f THB", amount);
    }
}
