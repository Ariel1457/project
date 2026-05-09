package com.example.myapplication;

public class Movie {
    private String title;
    private String type; // Movie / Series
    private String genre;
    private float rating;

    public Movie(String title, String type, String genre, float rating) {
        this.title = title;
        this.type = type;
        this.genre = genre;
        this.rating = rating;
    }

    public static void setText(String s) {

    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public String getGenre() {
        return genre;
    }

    public float getRating() {
        return rating;
    }
}

