package com.example.pixcribe.ui.home;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pixcribe.R;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "PixcribePrefs";
    private EditText etServerUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        etServerUrl = findViewById(R.id.etServerUrl);
        etServerUrl.setText(prefs.getString("server_url", "http://10.0.2.2:3000/api/"));

        ((ImageButton)findViewById(R.id.btnBack)).setOnClickListener(v -> finish());

        ((Button)findViewById(R.id.btnSaveSettings)).setOnClickListener(v -> {
            String url = etServerUrl.getText().toString().trim();
            if (url.isEmpty()) {
                Toast.makeText(this, "URL cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("server_url", url).apply();
            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
        });

        ((Button)findViewById(R.id.btnClearCache)).setOnClickListener(v -> {
            deleteRecursive(getCacheDir());
            Toast.makeText(this, "Cache cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void deleteRecursive(java.io.File f) {
        if (f.isDirectory()) for (java.io.File c : f.listFiles()) deleteRecursive(c);
        f.delete();
    }
}