package com.example.pixcribe.data.model;

import com.google.gson.annotations.SerializedName;

public class Caption {

    @SerializedName("id")
    private int id;

    @SerializedName("text")
    private String text;

    @SerializedName("category")
    private String category;

    private boolean isSelected = false;

    public Caption() {}

    public int getId() { return id; }
    public String getText() { return text; }
    public String getCategory() { return category; }
    public boolean isSelected() { return isSelected; }

    public void setId(int id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setCategory(String category) { this.category = category; }
    public void setSelected(boolean selected) { isSelected = selected; }

    public String getCategoryDisplayName() {
        if (category == null) return "General";
        switch (category) {
            case "descriptive": return "Descriptive";
            case "event": return "Event";
            case "social_media": return "Social Media";
            case "creative": return "Creative";
            case "short": return "Short";
            case "funny": return "Funny";
            default: return category;
        }
    }

    public int getCategoryColor() {
        if (category == null) return 0xFF10A37F;
        switch (category) {
            case "descriptive": return 0xFF10A37F;
            case "event": return 0xFF6B5BDB;
            case "social_media": return 0xFFE1306C;
            case "creative": return 0xFF1DA1F2;
            case "short": return 0xFFFF6B35;
            case "funny": return 0xFFFFD700;
            default: return 0xFF10A37F;
        }
    }
}