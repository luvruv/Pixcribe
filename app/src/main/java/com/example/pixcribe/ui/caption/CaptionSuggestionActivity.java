package com.example.pixcribe.ui.caption;

import com.example.pixcribe.ui.home.HomeActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.pixcribe.R;
import com.example.pixcribe.ui.common.CaptionAdapter;
import com.example.pixcribe.data.model.Caption;
import java.util.ArrayList;
import java.util.List;
import androidx.lifecycle.ViewModelProvider;
import com.example.pixcribe.viewmodel.CaptionViewModel;

public class CaptionSuggestionActivity extends AppCompatActivity {

    public static final String EXTRA_CAPTION_TEXT = "extra_caption_text";

    private CaptionViewModel viewModel;
    private CaptionAdapter adapter;
    private List<Caption> captions = new ArrayList<>();
    private String imageUriString;
    private ProgressBar progressBar;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caption_suggestion);

        imageUriString = getIntent().getStringExtra(HomeActivity.EXTRA_IMAGE_URI);
        if (imageUriString == null) { finish(); return; }

        viewModel = new ViewModelProvider(this).get(CaptionViewModel.class);
        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);

        Glide.with(this).load(Uri.parse(imageUriString))
                .centerCrop().into((ImageView) findViewById(R.id.ivThumbnail));

        adapter = new CaptionAdapter(captions, caption -> {
            Intent intent = new Intent(this, CaptionOverlayActivity.class);
            intent.putExtra(HomeActivity.EXTRA_IMAGE_URI, imageUriString);
            intent.putExtra(EXTRA_CAPTION_TEXT, caption.getText());
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        RecyclerView rv = findViewById(R.id.rvCaptions);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        ((ImageButton) findViewById(R.id.btnBack)).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        findViewById(R.id.btnGenerateMore).setOnClickListener(v -> viewModel.generateMore());
        findViewById(R.id.btnRegenerate).setOnClickListener(v -> viewModel.regenerate(Uri.parse(imageUriString)));

        setupObservers();

        if (savedInstanceState == null) {
            viewModel.uploadAndGenerate(Uri.parse(imageUriString));
        }
    }

    private void setupObservers() {
        viewModel.getLoading().observe(this, this::setLoading);
        
        viewModel.getError().observe(this, err -> {
            if (err != null) {
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg != null) tvStatus.setText(msg);
        });

        viewModel.getCaptions().observe(this, newCaptions -> {
            if (newCaptions != null) {
                captions.clear();
                captions.addAll(newCaptions);
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnGenerateMore).setEnabled(!loading);
        findViewById(R.id.btnRegenerate).setEnabled(!loading);
    }
}