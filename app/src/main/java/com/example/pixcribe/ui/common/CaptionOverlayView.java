package com.example.pixcribe.ui.common;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import com.example.pixcribe.data.model.CaptionOverlay;
import java.util.ArrayList;
import java.util.List;

public class CaptionOverlayView extends View {

    public interface OverlaySelectionListener {
        void onOverlaySelected(CaptionOverlay overlay, int index);
        void onOverlayDeselected();
    }

    private List<CaptionOverlay> overlays = new ArrayList<>();
    private int selectedIndex = -1;
    private OverlaySelectionListener listener;
    private float lastTouchX, lastTouchY;
    private boolean isDragging = false;
    private static final float TOUCH_SLOP = 10f;
    private ScaleGestureDetector scaleDetector;
    private float lastAngle = 0f;

    public CaptionOverlayView(Context context) {
        super(context);
        init(context);
    }

    public CaptionOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        setBackgroundColor(Color.TRANSPARENT);
        scaleDetector = new ScaleGestureDetector(context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        if (selectedIndex >= 0) {
                            CaptionOverlay overlay = overlays.get(selectedIndex);
                            float newScale = overlay.getScale() * detector.getScaleFactor();
                            newScale = Math.max(0.3f, Math.min(newScale, 5f));
                            overlay.setScale(newScale);
                            invalidate();
                        }
                        return true;
                    }
                });
    }

    public void addOverlay(CaptionOverlay overlay) {
        deselectAll();
        overlay.setSelected(true);
        overlays.add(overlay);
        selectedIndex = overlays.size() - 1;
        invalidate();
    }

    public void removeSelected() {
        if (selectedIndex >= 0 && selectedIndex < overlays.size()) {
            overlays.remove(selectedIndex);
            selectedIndex = -1;
            invalidate();
        }
    }

    public void updateSelected(CaptionOverlay updatedOverlay) {
        if (selectedIndex >= 0 && selectedIndex < overlays.size()) {
            overlays.set(selectedIndex, updatedOverlay);
            invalidate();
        }
    }

    public CaptionOverlay getSelectedOverlay() {
        if (selectedIndex >= 0 && selectedIndex < overlays.size())
            return overlays.get(selectedIndex);
        return null;
    }

    public List<CaptionOverlay> getAllOverlays() { return overlays; }
    public int getSelectedIndex() { return selectedIndex; }

    public void setOverlaySelectionListener(OverlaySelectionListener listener) {
        this.listener = listener;
    }

    private void deselectAll() {
        for (CaptionOverlay o : overlays) o.setSelected(false);
        selectedIndex = -1;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < overlays.size(); i++) {
            drawOverlay(canvas, overlays.get(i), i == selectedIndex);
        }
    }

    private void drawOverlay(Canvas canvas, CaptionOverlay overlay, boolean isSelected) {
        canvas.save();
        canvas.translate(overlay.getX(), overlay.getY());
        canvas.rotate(overlay.getRotation());
        canvas.scale(overlay.getScale(), overlay.getScale());

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(overlay.getTextSize());
        paint.setTypeface(overlay.getTypeface());
        paint.setAlpha((int)(overlay.getOpacity() * 255));

        switch (overlay.getAlignment()) {
            case 0: paint.setTextAlign(Paint.Align.LEFT); break;
            case 1: paint.setTextAlign(Paint.Align.CENTER); break;
            case 2: paint.setTextAlign(Paint.Align.RIGHT); break;
        }

        if (overlay.getStrokeWidth() > 0) {
            Paint strokePaint = new Paint(paint);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setColor(overlay.getStrokeColor());
            strokePaint.setStrokeWidth(overlay.getStrokeWidth() * 2);
            drawTextLines(canvas, overlay.getText(), strokePaint);
        }

        if (overlay.isHasGlow()) {
            Paint glowPaint = new Paint(paint);
            glowPaint.setColor(overlay.getGlowColor());
            glowPaint.setMaskFilter(new BlurMaskFilter(
                    overlay.getGlowRadius(), BlurMaskFilter.Blur.NORMAL));
            drawTextLines(canvas, overlay.getText(), glowPaint);
        }

        if (overlay.getShadowRadius() > 0) {
            paint.setShadowLayer(overlay.getShadowRadius(),
                    overlay.getShadowDx(), overlay.getShadowDy(),
                    overlay.getShadowColor());
        }

        paint.setStyle(Paint.Style.FILL);
        if (overlay.isGradient()) {
            String[] lines = overlay.getText().split("\n");
            float maxWidth = 0;
            for (String line : lines) maxWidth = Math.max(maxWidth, paint.measureText(line));
            paint.setShader(new LinearGradient(
                    -maxWidth / 2, 0, maxWidth / 2, overlay.getTextSize(),
                    overlay.getGradientStartColor(), overlay.getGradientEndColor(),
                    Shader.TileMode.CLAMP));
        } else {
            paint.setColor(overlay.getTextColor());
            paint.setShader(null);
        }

        drawTextLines(canvas, overlay.getText(), paint);

        if (isSelected) {
            paint.setShader(null);
            paint.clearShadowLayer();
            Paint borderPaint = new Paint();
            borderPaint.setColor(0xFF10A37F);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(3f);
            borderPaint.setPathEffect(new DashPathEffect(new float[]{10, 5}, 0));
            float hw = overlay.getTextSize() * overlay.getText().length() / 4f;
            float hh = overlay.getTextSize() * 0.8f;
            canvas.drawRoundRect(new RectF(-hw - 12, -hh - 8, hw + 12, hh + 8),
                    8, 8, borderPaint);
        }

        canvas.restore();
    }

    private void drawTextLines(Canvas canvas, String text, Paint paint) {
        String[] lines = text.split("\n");
        float lineHeight = paint.getTextSize() * 1.3f;
        float startY = -(lineHeight * lines.length) / 2 + paint.getTextSize();
        for (String line : lines) {
            canvas.drawText(line, 0, startY, paint);
            startY += lineHeight;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        if (event.getPointerCount() == 2) {
            handleRotation(event);
            return true;
        }
        float x = event.getX(), y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = x; lastTouchY = y; isDragging = false;
                handleTap(x, y);
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = x - lastTouchX, dy = y - lastTouchY;
                if (Math.abs(dx) > TOUCH_SLOP || Math.abs(dy) > TOUCH_SLOP)
                    isDragging = true;
                if (isDragging && selectedIndex >= 0) {
                    CaptionOverlay o = overlays.get(selectedIndex);
                    o.setX(o.getX() + dx); o.setY(o.getY() + dy);
                    lastTouchX = x; lastTouchY = y;
                    invalidate();
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void handleTap(float x, float y) {
        for (int i = overlays.size() - 1; i >= 0; i--) {
            CaptionOverlay o = overlays.get(i);
            float lx = x - o.getX(), ly = y - o.getY();
            float hw = o.getTextSize() * o.getText().length() / 3f * o.getScale();
            float hh = o.getTextSize() * o.getScale();
            if (Math.abs(lx) <= hw + 20 && Math.abs(ly) <= hh + 20) {
                deselectAll();
                o.setSelected(true);
                selectedIndex = i;
                invalidate();
                if (listener != null) listener.onOverlaySelected(o, i);
                return;
            }
        }
        deselectAll();
        invalidate();
        if (listener != null) listener.onOverlayDeselected();
    }

    private void handleRotation(MotionEvent event) {
        if (selectedIndex < 0) return;
        float x1 = event.getX(0), y1 = event.getY(0);
        float x2 = event.getX(1), y2 = event.getY(1);
        float angle = (float) Math.toDegrees(Math.atan2(y2 - y1, x2 - x1));
        if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) {
            lastAngle = angle;
        } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            CaptionOverlay o = overlays.get(selectedIndex);
            o.setRotation(o.getRotation() + (angle - lastAngle));
            lastAngle = angle;
            invalidate();
        }
    }

    public Bitmap renderOnBitmap(Bitmap background) {
        Bitmap result = background.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(result);
        float scaleX = (float) background.getWidth() / getWidth();
        float scaleY = (float) background.getHeight() / getHeight();
        canvas.save();
        canvas.scale(scaleX, scaleY);
        for (CaptionOverlay overlay : overlays) {
            overlay.setSelected(false);
            drawOverlay(canvas, overlay, false);
        }
        canvas.restore();
        return result;
    }
}