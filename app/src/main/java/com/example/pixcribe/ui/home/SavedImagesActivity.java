package com.example.pixcribe.ui.home;

import com.example.pixcribe.ui.caption.CaptionOverlayActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.pixcribe.R;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SavedImagesActivity extends AppCompatActivity {

    private List<File> savedFiles = new ArrayList<>();
    private RecyclerView rvSavedImages;
    private TextView tvEmpty;
    private SavedAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_images);

        ((ImageButton)findViewById(R.id.btnBack)).setOnClickListener(v -> finish());
        tvEmpty = findViewById(R.id.tvEmpty);
        rvSavedImages = findViewById(R.id.rvSavedImages);

        adapter = new SavedAdapter(savedFiles, file -> {
            Intent intent = new Intent(this, CaptionOverlayActivity.class);
            intent.putExtra(HomeActivity.EXTRA_IMAGE_URI, Uri.fromFile(file).toString());
            startActivity(intent);
        });
        rvSavedImages.setLayoutManager(new GridLayoutManager(this, 2));
        rvSavedImages.setAdapter(adapter);
        loadImages();
    }

    @Override protected void onResume() { super.onResume(); loadImages(); }

    private void loadImages() {
        File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Pixcribe");
        savedFiles.clear();
        if (dir.exists()) {
            File[] files = dir.listFiles(f ->
                    f.getName().endsWith(".jpg") || f.getName().endsWith(".png"));
            if (files != null) {
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                savedFiles.addAll(Arrays.asList(files));
            }
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(savedFiles.isEmpty() ? View.VISIBLE : View.GONE);
        rvSavedImages.setVisibility(savedFiles.isEmpty() ? View.GONE : View.VISIBLE);
    }

    static class SavedAdapter extends RecyclerView.Adapter<SavedAdapter.VH> {
        interface OnClick { void onClick(File f); }
        private final List<File> files;
        private final OnClick listener;
        SavedAdapter(List<File> files, OnClick listener) {
            this.files = files; this.listener = listener;
        }
        @Override public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_saved_image, parent, false));
        }
        @Override public void onBindViewHolder(VH h, int pos) {
            File f = files.get(pos);
            Glide.with(h.iv.getContext()).load(f).centerCrop().into(h.iv);
            h.tv.setText(new SimpleDateFormat("MMM d, HH:mm", Locale.US)
                    .format(new Date(f.lastModified())));
            h.itemView.setOnClickListener(v -> listener.onClick(f));
        }
        @Override public int getItemCount() { return files.size(); }
        static class VH extends RecyclerView.ViewHolder {
            ImageView iv; TextView tv;
            VH(View v) { super(v);
                iv = v.findViewById(R.id.ivThumb);
                tv = v.findViewById(R.id.tvDate); }
        }
    }
}