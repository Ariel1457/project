package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class ChatMessage {
    private String id;
    private String senderName;
    private String text;
    private long timestamp;
    private List<String> likedBy;
    private List<String> dislikedBy;

    // Required empty constructor for Firestore
    public ChatMessage() {
        this.likedBy = new ArrayList<>();
        this.dislikedBy = new ArrayList<>();
    }

    public ChatMessage(String senderName, String text, long timestamp) {
        this.senderName = senderName;
        this.text = text;
        this.timestamp = timestamp;
        this.likedBy = new ArrayList<>();
        this.dislikedBy = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public List<String> getLikedBy() {
        return likedBy;
    }

    public void setLikedBy(List<String> likedBy) {
        this.likedBy = likedBy;
    }

    public List<String> getDislikedBy() {
        return dislikedBy;
    }

    public void setDislikedBy(List<String> dislikedBy) {
        this.dislikedBy = dislikedBy;
    }
}
