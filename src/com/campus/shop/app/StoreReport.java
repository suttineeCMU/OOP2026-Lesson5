package com.campus.shop.app;

import com.campus.shop.model.Date;

public class StoreReport {
    String storeName;
    Date saleDay;                        // OUR Date
    static int reportsPrinted = 0;

    StoreReport(String storeName, Date saleDay) {
        this.storeName = storeName;
        this.saleDay = saleDay;
    }

    void printHeader() {
        System.out.println("=== " + storeName + " (" + saleDay + ") ===");
        reportsPrinted++;
    }

    void printFooter() {
        System.out.println("Reports printed: " + reportsPrinted);
    }

    long printedAtMillis() {
        return new java.util.Date().getTime();   // Java's Date, full name
    }

    static int getReportsPrinted() {
        return reportsPrinted;
    }
}
