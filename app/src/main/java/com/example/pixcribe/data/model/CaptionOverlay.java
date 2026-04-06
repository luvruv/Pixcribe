package com.example.pixcribe.data.model;

import android.graphics.Typeface;

public class CaptionOverlay {

    private String text;
    private float x, y;
    private float textSize;
    private int textColor;
    private int shadowColor;
    private float shadowRadius, shadowDx, shadowDy;
    private int strokeColor;
    private float strokeWidth;
    private boolean isBold, isItalic, isUnderline;
    private int alignment;
    private float rotation, scale, opacity;
    private String fontFamily;
    private boolean hasGlow;
    private int glowColor;
    private float glowRadius;
    private boolean isGradient;
    private int gradientStartColor, gradientEndColor;
    private boolean isSelected;
    private String id;

    public CaptionOverlay(String text, float x, float y) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.textSize = 48f;
        this.textColor = 0xFFFFFFFF;
        this.shadowColor = 0x88000000;
        this.shadowRadius = 4f;
        this.shadowDx = 2f;
        this.shadowDy = 2f;
        this.strokeColor = 0xFF000000;
        this.strokeWidth = 0f;
        this.isBold = false;
        this.isItalic = false;
        this.isUnderline = false;
        this.alignment = 1;
        this.rotation = 0f;
        this.scale = 1f;
        this.opacity = 1f;
        this.fontFamily = "sans-serif";
        this.hasGlow = false;
        this.glowColor = 0xFFFFFFFF;
        this.glowRadius = 10f;
        this.isGradient = false;
        this.gradientStartColor = 0xFF10A37F;
        this.gradientEndColor = 0xFF6B5BDB;
        this.isSelected = false;
        this.id = java.util.UUID.randomUUID().toString();
    }

    public String getText() { return text; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getTextSize() { return textSize; }
    public int getTextColor() { return textColor; }
    public int getShadowColor() { return shadowColor; }
    public float getShadowRadius() { return shadowRadius; }
    public float getShadowDx() { return shadowDx; }
    public float getShadowDy() { return shadowDy; }
    public int getStrokeColor() { return strokeColor; }
    public float getStrokeWidth() { return strokeWidth; }
    public boolean isBold() { return isBold; }
    public boolean isItalic() { return isItalic; }
    public boolean isUnderline() { return isUnderline; }
    public int getAlignment() { return alignment; }
    public float getRotation() { return rotation; }
    public float getScale() { return scale; }
    public float getOpacity() { return opacity; }
    public String getFontFamily() { return fontFamily; }
    public boolean isHasGlow() { return hasGlow; }
    public int getGlowColor() { return glowColor; }
    public float getGlowRadius() { return glowRadius; }
    public boolean isGradient() { return isGradient; }
    public int getGradientStartColor() { return gradientStartColor; }
    public int getGradientEndColor() { return gradientEndColor; }
    public boolean isSelected() { return isSelected; }
    public String getId() { return id; }

    public void setText(String text) { this.text = text; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setTextSize(float textSize) { this.textSize = textSize; }
    public void setTextColor(int textColor) { this.textColor = textColor; }
    public void setShadowColor(int shadowColor) { this.shadowColor = shadowColor; }
    public void setShadowRadius(float shadowRadius) { this.shadowRadius = shadowRadius; }
    public void setShadowDx(float shadowDx) { this.shadowDx = shadowDx; }
    public void setShadowDy(float shadowDy) { this.shadowDy = shadowDy; }
    public void setStrokeColor(int strokeColor) { this.strokeColor = strokeColor; }
    public void setStrokeWidth(float strokeWidth) { this.strokeWidth = strokeWidth; }
    public void setBold(boolean bold) { isBold = bold; }
    public void setItalic(boolean italic) { isItalic = italic; }
    public void setUnderline(boolean underline) { isUnderline = underline; }
    public void setAlignment(int alignment) { this.alignment = alignment; }
    public void setRotation(float rotation) { this.rotation = rotation; }
    public void setScale(float scale) { this.scale = scale; }
    public void setOpacity(float opacity) { this.opacity = opacity; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }
    public void setHasGlow(boolean hasGlow) { this.hasGlow = hasGlow; }
    public void setGlowColor(int glowColor) { this.glowColor = glowColor; }
    public void setGlowRadius(float glowRadius) { this.glowRadius = glowRadius; }
    public void setGradient(boolean gradient) { isGradient = gradient; }
    public void setGradientStartColor(int c) { this.gradientStartColor = c; }
    public void setGradientEndColor(int c) { this.gradientEndColor = c; }
    public void setSelected(boolean selected) { isSelected = selected; }

    public Typeface getTypeface() {
        int style = Typeface.NORMAL;
        if (isBold && isItalic) style = Typeface.BOLD_ITALIC;
        else if (isBold) style = Typeface.BOLD;
        else if (isItalic) style = Typeface.ITALIC;
        return Typeface.create(fontFamily, style);
    }
}