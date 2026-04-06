package com.example.pixcribe.ui.caption;

import com.example.pixcribe.ui.home.HomeActivity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.example.pixcribe.R;
import com.example.pixcribe.data.model.CaptionOverlay;
import com.example.pixcribe.utils.FileUtils;
import com.example.pixcribe.ui.common.CaptionOverlayView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CaptionOverlayActivity extends AppCompatActivity
        implements CaptionOverlayView.OverlaySelectionListener {

    private CaptionOverlayView overlayView;
    private View editingPanel;
    private ImageView ivBackground;
    private EditText etCaptionText;
    private SeekBar seekFontSize, seekOpacity;
    private TextView tvFontSizeVal;
    private Bitmap backgroundBitmap;
    private CaptionOverlay activeOverlay;
    private String imageUriString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caption_overlay);

        imageUriString = getIntent().getStringExtra(HomeActivity.EXTRA_IMAGE_URI);
        String initialCaption = getIntent().getStringExtra(
                CaptionSuggestionActivity.EXTRA_CAPTION_TEXT);

        if (imageUriString == null) { finish(); return; }

        ivBackground = findViewById(R.id.ivBackground);
        overlayView = findViewById(R.id.overlayView);
        editingPanel = findViewById(R.id.editingPanel);
        etCaptionText = findViewById(R.id.etCaptionText);
        seekFontSize = findViewById(R.id.seekFontSize);
        seekOpacity = findViewById(R.id.seekOpacity);
        tvFontSizeVal = findViewById(R.id.tvFontSizeVal);

        backgroundBitmap = FileUtils.loadBitmapFromUri(this, Uri.parse(imageUriString));
        if (backgroundBitmap != null) ivBackground.setImageBitmap(backgroundBitmap);

        overlayView.setOverlaySelectionListener(this);

        if (initialCaption != null && !initialCaption.isEmpty()) {
            overlayView.post(() -> addCaption(initialCaption));
        }

        setupToolbar();
        setupEditingPanel();
    }

    private void setupToolbar() {
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
        findViewById(R.id.btnAddCaption).setOnClickListener(v -> showAddDialog());
        findViewById(R.id.btnExport).setOnClickListener(v -> exportImage());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareImage());
    }

    private void setupEditingPanel() {
        etCaptionText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (activeOverlay != null) {
                    activeOverlay.setText(s.toString());
                    overlayView.updateSelected(activeOverlay);
                }
            }
        });

        seekFontSize.setMax(120);
        seekFontSize.setProgress(28);
        seekFontSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (activeOverlay != null && fromUser) {
                    float size = 20f + p;
                    activeOverlay.setTextSize(size);
                    tvFontSizeVal.setText(String.valueOf((int) size));
                    overlayView.updateSelected(activeOverlay);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        seekOpacity.setMax(100);
        seekOpacity.setProgress(100);
        seekOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (activeOverlay != null && fromUser) {
                    activeOverlay.setOpacity(p / 100f);
                    overlayView.updateSelected(activeOverlay);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        setupStyleButtons();
        setupColorSwatches();

        findViewById(R.id.btnCopyCaption).setOnClickListener(v -> {
            CaptionOverlay sel = overlayView.getSelectedOverlay();
            if (sel == null && !overlayView.getAllOverlays().isEmpty())
                sel = overlayView.getAllOverlays().get(0);
            if (sel != null) {
                ClipboardManager cb = (ClipboardManager)
                        getSystemService(Context.CLIPBOARD_SERVICE);
                cb.setPrimaryClip(ClipData.newPlainText("caption", sel.getText()));
                Toast.makeText(this, "Caption copied!", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnDeleteCaption).setOnClickListener(v -> {
            overlayView.removeSelected();
            hideEditingPanel();
        });
    }

    private void setupStyleButtons() {
        findViewById(R.id.btnBold).setOnClickListener(v -> {
            if (activeOverlay != null) {
                activeOverlay.setBold(!activeOverlay.isBold());
                ((Button)v).setSelected(activeOverlay.isBold());
                overlayView.updateSelected(activeOverlay);
            }
        });
        findViewById(R.id.btnItalic).setOnClickListener(v -> {
            if (activeOverlay != null) {
                activeOverlay.setItalic(!activeOverlay.isItalic());
                ((Button)v).setSelected(activeOverlay.isItalic());
                overlayView.updateSelected(activeOverlay);
            }
        });
        findViewById(R.id.btnAlignLeft).setOnClickListener(v -> setAlignment(0));
        findViewById(R.id.btnAlignCenter).setOnClickListener(v -> setAlignment(1));
        findViewById(R.id.btnAlignRight).setOnClickListener(v -> setAlignment(2));

        findViewById(R.id.btnShadow).setOnClickListener(v -> {
            if (activeOverlay != null) {
                boolean has = activeOverlay.getShadowRadius() > 0;
                activeOverlay.setShadowRadius(has ? 0 : 6f);
                ((Button)v).setSelected(!has);
                overlayView.updateSelected(activeOverlay);
            }
        });
        findViewById(R.id.btnGlow).setOnClickListener(v -> {
            if (activeOverlay != null) {
                activeOverlay.setHasGlow(!activeOverlay.isHasGlow());
                ((Button)v).setSelected(activeOverlay.isHasGlow());
                overlayView.updateSelected(activeOverlay);
            }
        });
        findViewById(R.id.btnStroke).setOnClickListener(v -> {
            if (activeOverlay != null) {
                float sw = activeOverlay.getStrokeWidth() > 0 ? 0 : 4f;
                activeOverlay.setStrokeWidth(sw);
                ((Button)v).setSelected(sw > 0);
                overlayView.updateSelected(activeOverlay);
            }
        });
        findViewById(R.id.btnGradient).setOnClickListener(v -> {
            if (activeOverlay != null) {
                activeOverlay.setGradient(!activeOverlay.isGradient());
                ((Button)v).setSelected(activeOverlay.isGradient());
                overlayView.updateSelected(activeOverlay);
            }
        });
    }

    private void setupColorSwatches() {
        int[] colors = { Color.WHITE, Color.BLACK, 0xFFFF4444, 0xFFFFAA00,
                0xFF44FF44, 0xFF4488FF, 0xFFAA44FF, 0xFFFF44AA,
                0xFFFFFF44, 0xFF44FFFF, 0xFF10A37F, 0xFFFF8C00 };

        LinearLayout container = findViewById(R.id.colorSwatchContainer);
        int dp24 = (int)(24 * getResources().getDisplayMetrics().density);
        int dp4  = (int)(4  * getResources().getDisplayMetrics().density);

        for (int color : colors) {
            View swatch = new View(this);
            swatch.setBackgroundColor(color);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp24, dp24);
            params.setMargins(dp4, dp4, dp4, dp4);
            swatch.setLayoutParams(params);
            final int c = color;
            swatch.setOnClickListener(sv -> {
                if (activeOverlay != null) {
                    activeOverlay.setTextColor(c);
                    overlayView.updateSelected(activeOverlay);
                }
            });
            container.addView(swatch);
        }
    }

    private void setAlignment(int alignment) {
        if (activeOverlay != null) {
            activeOverlay.setAlignment(alignment);
            overlayView.updateSelected(activeOverlay);
        }
        ((Button)findViewById(R.id.btnAlignLeft)).setSelected(alignment == 0);
        ((Button)findViewById(R.id.btnAlignCenter)).setSelected(alignment == 1);
        ((Button)findViewById(R.id.btnAlignRight)).setSelected(alignment == 2);
    }

    private void addCaption(String text) {
        float cx = overlayView.getWidth() / 2f;
        float cy = overlayView.getHeight() * 0.75f;
        if (cx == 0) cx = 400;
        if (cy == 0) cy = 900;
        CaptionOverlay overlay = new CaptionOverlay(text, cx, cy);
        overlayView.addOverlay(overlay);
        showEditingPanel(overlay);
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_caption, null);
        EditText etText = dialogView.findViewById(R.id.etNewCaption);
        new AlertDialog.Builder(this)
                .setTitle("Add Caption")
                .setView(dialogView)
                .setPositiveButton("Add", (d, w) -> {
                    String text = etText.getText().toString().trim();
                    if (!text.isEmpty()) addCaption(text);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditingPanel(CaptionOverlay overlay) {
        activeOverlay = overlay;
        editingPanel.setVisibility(View.VISIBLE);
        etCaptionText.setText(overlay.getText());
        seekFontSize.setProgress((int) overlay.getTextSize() - 20);
        tvFontSizeVal.setText(String.valueOf((int) overlay.getTextSize()));
        seekOpacity.setProgress((int)(overlay.getOpacity() * 100));
        ((Button)findViewById(R.id.btnBold)).setSelected(overlay.isBold());
        ((Button)findViewById(R.id.btnItalic)).setSelected(overlay.isItalic());
        ((Button)findViewById(R.id.btnShadow)).setSelected(overlay.getShadowRadius() > 0);
        ((Button)findViewById(R.id.btnGlow)).setSelected(overlay.isHasGlow());
        ((Button)findViewById(R.id.btnStroke)).setSelected(overlay.getStrokeWidth() > 0);
        ((Button)findViewById(R.id.btnGradient)).setSelected(overlay.isGradient());
    }

    private void hideEditingPanel() {
        activeOverlay = null;
        editingPanel.setVisibility(View.GONE);
    }

    @Override public void onOverlaySelected(CaptionOverlay overlay, int index) {
        showEditingPanel(overlay);
    }
    @Override public void onOverlayDeselected() { hideEditingPanel(); }

    private void exportImage() {
        try {
            if (backgroundBitmap == null) return;
            Bitmap exported = overlayView.renderOnBitmap(backgroundBitmap);
            String filename = "pixcribe_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            FileUtils.saveBitmapToFile(this, exported, filename);
            Toast.makeText(this, "Saved to Pictures/Pixcribe!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void shareImage() {
        try {
            if (backgroundBitmap == null) return;
            Bitmap exported = overlayView.renderOnBitmap(backgroundBitmap);
            File file = FileUtils.saveBitmapToFile(this, exported,
                    "share_" + System.currentTimeMillis());
            Uri uri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", file);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/jpeg");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share via"));
        } catch (Exception e) {
            Toast.makeText(this, "Share failed", Toast.LENGTH_SHORT).show();
        }
    }
}