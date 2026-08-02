package com.example.vedcreationapp;

public class ExploreModel {
    private String placeName;
    private String price;
    private int imageRes;

    public ExploreModel(String placeName, String price, int imageRes) {
        this.placeName = placeName;
        this.price = price;
        this.imageRes = imageRes;
    }

    public String getPlaceName() {
        return placeName;
    }

    public String getPrice() {
        return price;
    }

    public int getImageRes() {
        return imageRes;
    }
}

