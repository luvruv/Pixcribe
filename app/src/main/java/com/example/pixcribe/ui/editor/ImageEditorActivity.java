package com.example.pixcribe.ui.editor;

import com.example.pixcribe.ui.caption.CaptionSuggestionActivity;
import com.example.pixcribe.ui.home.HomeActivity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pixcribe.R;
import com.example.pixcribe.utils.FileUtils;
import com.example.pixcribe.viewmodel.EditorViewModel;
import androidx.lifecycle.ViewModelProvider;
import android.view.View;
import android.widget.ProgressBar;
import com.yalantis.ucrop.UCrop;
import java.io.File;

public class ImageEditorActivity extends AppCompatActivity {

    private Uri originalUri;
    private ImageView ivPreview;
    private EditorViewModel viewModel;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_editor);

        String uriString = getIntent().getStringExtra(HomeActivity.EXTRA_IMAGE_URI);
        if (uriString == null) { finish(); return; }

        originalUri = Uri.parse(uriString);
        ivPreview = findViewById(R.id.ivPreview);
        progressBar = findViewById(R.id.progressBar); // ensure this exists in XML or will be null safe? Wait, I will dynamically add or just ignore loading if not in XML
        
        viewModel = new ViewModelProvider(this).get(EditorViewModel.class);
        
        setupToolbar();
        setupSeekBars();
        setupFilterButtons();
        setupActionButtons();
        setupObservers();

        if (savedInstanceState == null) {
            viewModel.loadImage(originalUri);
        }
    }

    private void setupObservers() {
        viewModel.getCurrentBitmap().observe(this, bitmap -> {
            if (bitmap != null) {
                ivPreview.setImageBitmap(bitmap);
            }
        });
        
        viewModel.getError().observe(this, err -> {
            if (err != null) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupToolbar() {
        ((ImageButton) findViewById(R.id.btnBack)).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
        findViewById(R.id.btnReset).setOnClickListener(v -> resetEdits());
    }

    private void setupSeekBars() {
        SeekBar seekBrightness = findViewById(R.id.seekBrightness);
        SeekBar seekContrast = findViewById(R.id.seekContrast);
        SeekBar seekSaturation = findViewById(R.id.seekSaturation);

        seekBrightness.setMax(200); seekBrightness.setProgress(100);
        seekContrast.setMax(200);   seekContrast.setProgress(100);
        seekSaturation.setMax(200); seekSaturation.setProgress(100);

        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (fromUser) {
                    if (sb == seekBrightness) viewModel.setBrightness(p);
                    else if (sb == seekContrast) viewModel.setContrast(p);
                    else if (sb == seekSaturation) viewModel.setSaturation(p);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        };
        seekBrightness.setOnSeekBarChangeListener(listener);
        seekContrast.setOnSeekBarChangeListener(listener);
        seekSaturation.setOnSeekBarChangeListener(listener);
    }

    private void setupFilterButtons() {
        findViewById(R.id.btnFilterNone).setOnClickListener(v -> viewModel.setActiveFilter(0));
        findViewById(R.id.btnFilterVintage).setOnClickListener(v -> viewModel.setActiveFilter(1));
        findViewById(R.id.btnFilterBW).setOnClickListener(v -> viewModel.setActiveFilter(2));
        findViewById(R.id.btnFilterWarm).setOnClickListener(v -> viewModel.setActiveFilter(3));
        findViewById(R.id.btnFilterCool).setOnClickListener(v -> viewModel.setActiveFilter(4));
    }

    private void setupActionButtons() {
        findViewById(R.id.btnCrop).setOnClickListener(v -> startCrop());
        findViewById(R.id.btnRotate).setOnClickListener(v -> viewModel.rotateBitmap());
        findViewById(R.id.btnGenerateCaptions).setOnClickListener(v -> proceedToCaptions());
    }

    private void startCrop() {
        try {
            File dest = File.createTempFile("cropped_", ".jpg", getCacheDir());
            UCrop.of(originalUri, Uri.fromFile(dest))
                    .withMaxResultSize(2048, 2048)
                    .start(this);
        } catch (Exception e) {
            Toast.makeText(this, "Crop error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == UCrop.REQUEST_CROP) {
            Uri result = UCrop.getOutput(data);
            if (result != null) {
                originalUri = result;
                viewModel.loadImage(result);
            }
        }
    }

    private void resetEdits() {
        ((SeekBar)findViewById(R.id.seekBrightness)).setProgress(100);
        ((SeekBar)findViewById(R.id.seekContrast)).setProgress(100);
        ((SeekBar)findViewById(R.id.seekSaturation)).setProgress(100);
        viewModel.resetEdits();
    }

    private void proceedToCaptions() {
        Intent intent = new Intent(this, CaptionSuggestionActivity.class);
        intent.putExtra(HomeActivity.EXTRA_IMAGE_URI, originalUri.toString());
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
}