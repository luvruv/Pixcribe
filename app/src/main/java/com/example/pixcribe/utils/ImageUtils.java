package com.example.pixcribe.utils;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageUtils {

    public static Uri saveBitmapToGallery(Context context, Bitmap bitmap) throws IOException {
        String filename = "Pixcribe_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/Pixcribe");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);

            Uri uri = context.getContentResolver()
                    .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("Failed to create MediaStore entry");

            try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IOException("Failed to open output stream");
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            context.getContentResolver().update(uri, values, null, null);
            return uri;
        } else {
            File picturesDir = new File(
                    Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_PICTURES), "Pixcribe");
            if (!picturesDir.exists()) picturesDir.mkdirs();
            File imageFile = new File(picturesDir, filename);
            try (FileOutputStream fos = new FileOutputStream(imageFile)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, fos);
            }
            return Uri.fromFile(imageFile);
        }
    }

    public static Bitmap scaleBitmap(Bitmap source, int maxDimension) {
        int w = source.getWidth();
        int h = source.getHeight();
        if (w <= maxDimension && h <= maxDimension) return source;
        float scale = Math.min((float) maxDimension / w, (float) maxDimension / h);
        return Bitmap.createScaledBitmap(source,
                Math.round(w * scale), Math.round(h * scale), true);
    }
}