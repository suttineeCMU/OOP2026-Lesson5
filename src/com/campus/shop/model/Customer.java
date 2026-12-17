package com.campus.shop.model;

public class Customer{

    private final int id;
    private final String name;
    private int points; 
    
    private static int totalCustomers =0; 
    public static final int MAX_POINTS = 1000; 
    

    public Customer(String name, int points){
        this.name = name;
        addPoints(points);
        totalCustomers++;
        this.id = totalCustomers;

    }


    public Customer(String name){
        this(name, 0);
    }

 
    public String toString(){

        return "C"+id + " "+name+" ("+points+" pts)";

    }
    public static int getTotalCustomers(){
        return totalCustomers;
    }
       public int getId(){
        return id;
    }
    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    // Behaviour methods instead of setPoints
    public void addPoints(int p) {
        if (p <= 0) return;
        points = points + p;
        if (points > MAX_POINTS) points = MAX_POINTS;
    }

    public boolean usePoints(int p) {
        if (p <= 0 || p > points) {
            return false;
        }
        points = points - p;
        return true;
    } 

}