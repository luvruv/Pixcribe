package com.example.pixcribe.viewmodel;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.pixcribe.utils.FileUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditorViewModel extends AndroidViewModel {

    private final MutableLiveData<Bitmap> currentBitmap = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private Bitmap originalBitmap;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Edit states
    private float brightness = 0f;
    private float contrast = 1f;
    private float saturation = 1f;
    private int activeFilter = 0;

    public EditorViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Bitmap> getCurrentBitmap() { return currentBitmap; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }

    public void loadImage(Uri uri) {
        loading.setValue(true);
        executorService.execute(() -> {
            Bitmap bitmap = FileUtils.loadBitmapFromUri(getApplication(), uri);
            if (bitmap != null) {
                originalBitmap = bitmap;
                currentBitmap.postValue(originalBitmap);
            } else {
                error.postValue("Failed to load image");
            }
            loading.postValue(false);
        });
    }

    public void resetEdits() {
        brightness = 0; contrast = 1; saturation = 1; activeFilter = 0;
        if (originalBitmap != null) {
            currentBitmap.setValue(originalBitmap); // reset immediately
        }
    }

    public void setBrightness(float p) {
        this.brightness = (p - 100) * 1.5f;
        applyEdits();
    }

    public void setContrast(float p) {
        this.contrast = p / 100f;
        applyEdits();
    }

    public void setSaturation(float p) {
        this.saturation = p / 100f;
        applyEdits();
    }

    public void setActiveFilter(int filterId) {
        this.activeFilter = filterId;
        applyEdits();
    }
    
    public void rotateBitmap() {
        if (originalBitmap == null) return;
        loading.setValue(true);
        executorService.execute(() -> {
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.postRotate(90);
            Bitmap rotated = Bitmap.createBitmap(originalBitmap, 0, 0,
                    originalBitmap.getWidth(), originalBitmap.getHeight(), matrix, true);
            originalBitmap = rotated;
            // Reapply edits after rotation
            applyEditsInternal();
            loading.postValue(false);
        });
    }

    private void applyEdits() {
        loading.setValue(true);
        executorService.execute(() -> {
            applyEditsInternal();
            loading.postValue(false);
        });
    }

    private void applyEditsInternal() {
        if (originalBitmap == null) return;

        Bitmap base = originalBitmap.copy(originalBitmap.getConfig(), true);

        ColorMatrix cm = new ColorMatrix();

        ColorMatrix bm = new ColorMatrix();
        bm.set(new float[]{1,0,0,0,brightness, 0,1,0,0,brightness,
                0,0,1,0,brightness, 0,0,0,1,0});
        cm.postConcat(bm);

        float t = (1f - contrast) / 2f * 255f;
        ColorMatrix cm2 = new ColorMatrix();
        cm2.set(new float[]{contrast,0,0,0,t, 0,contrast,0,0,t,
                0,0,contrast,0,t, 0,0,0,1,0});
        cm.postConcat(cm2);

        float inv = 1f - saturation;
        ColorMatrix sm = new ColorMatrix();
        sm.set(new float[]{
                0.213f*inv+saturation, 0.715f*inv, 0.072f*inv, 0, 0,
                0.213f*inv, 0.715f*inv+saturation, 0.072f*inv, 0, 0,
                0.213f*inv, 0.715f*inv, 0.072f*inv+saturation, 0, 0,
                0, 0, 0, 1, 0});
        cm.postConcat(sm);

        if (activeFilter == 1) {
            ColorMatrix vm = new ColorMatrix();
            vm.set(new float[]{0.9f,0.05f,0.05f,0,20, 0.05f,0.9f,0.05f,0,10,
                    0,0,0.8f,0,-20, 0,0,0,1,0});
            cm.postConcat(vm);
        } else if (activeFilter == 2) {
            ColorMatrix bwm = new ColorMatrix(); bwm.setSaturation(0);
            cm.postConcat(bwm);
        } else if (activeFilter == 3) {
            ColorMatrix wm = new ColorMatrix();
            wm.set(new float[]{1.1f,0,0,0,20, 0,1f,0,0,0, 0,0,0.9f,0,-20, 0,0,0,1,0});
            cm.postConcat(wm);
        } else if (activeFilter == 4) {
            ColorMatrix clm = new ColorMatrix();
            clm.set(new float[]{0.9f,0,0,0,-10, 0,1f,0,0,5, 0,0,1.2f,0,20, 0,0,0,1,0});
            cm.postConcat(clm);
        }

        Canvas canvas = new Canvas(base);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(base, 0, 0, paint);

        currentBitmap.postValue(base);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
