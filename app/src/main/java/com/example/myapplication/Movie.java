package com.example.myapplication;

public class Movie {
    private String title;
    private String type; // Movie / Series
    private String genre;
    private float rating;

    // בנאי ריק הנדרש על ידי Firebase Firestore לטעינת האובייקט
    public Movie() {
    }

    public Movie(String title, String type, String genre, float rating) {
        this.title = title;
        this.type = type;
        this.genre = genre;
        this.rating = rating;
    }

    // נוספו Setters כדי ש-Firestore יוכל לטעון את הנתונים השמורים בחזרה לאובייקט
    public void setTitle(String title) {
        this.title = title;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setRating(float rating) {
        this.rating = rating;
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

