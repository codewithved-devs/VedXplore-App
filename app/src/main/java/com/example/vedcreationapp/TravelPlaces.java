package com.example.vedcreationapp;

import java.io.Serializable;

public class TravelPlaces implements Serializable {
    private String name;
    private int imageRes;
    private String destination;
    private String description;
    private String price;
    private float rating;
    private int days;

    public TravelPlaces(String name, int imageRes, String destination, String description, String price, float rating, int days) {
        this.name = name;
        this.imageRes = imageRes;
        this.destination = destination;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.days = days;
    }

    public String getName() {
        return name;
    }
    public int getImageRes() {
        return imageRes;
    }
    public String getDestination() {
        return destination;
    }
    public String getDescription() {
        return description;
    }
    public String getPrice() {
        return price;
    }
    public float getRating() {
        return rating;
    }
    public int getDays() {
        return days;
    }
}
