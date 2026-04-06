package com.example.pixcribe.viewmodel;

import android.app.Application;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.pixcribe.data.model.Caption;
import com.example.pixcribe.data.repository.CaptionRepository;
import com.example.pixcribe.utils.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CaptionViewModel extends AndroidViewModel {

    private final CaptionRepository repository;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Caption>> captions = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> statusMessage = new MutableLiveData<>();
    
    private String currentImageId;

    public CaptionViewModel(@NonNull Application application) {
        super(application);
        repository = new CaptionRepository();
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Caption>> getCaptions() { return captions; }
    public LiveData<String> getStatusMessage() { return statusMessage; }

    public void uploadAndGenerate(Uri imageUri) {
        loading.setValue(true);
        statusMessage.setValue("Analyzing image with AI…");
        error.setValue(null); // Clear previous errors

        // Resolve file in a background thread or let repository handle it
        new Thread(() -> {
            File file = FileUtils.getFileFromUri(getApplication(), imageUri);
            
            // Back to main thread for repository call (Retrofit handles background threading)
            loading.postValue(true);
            
            repository.uploadAndGenerate(file, new CaptionRepository.UploadAndGenerateCallback() {
                @Override
                public void onSuccess(String imageId, String imageUrl, List<Caption> fetchedCaptions) {
                    currentImageId = imageId;
                    loading.postValue(false);
                    captions.postValue(fetchedCaptions);
                    statusMessage.postValue(fetchedCaptions.size() + " captions generated");
                }

                @Override
                public void onError(String message) {
                    loading.postValue(false);
                    error.postValue("Generation failed: " + message);
                    statusMessage.postValue("Generation failed");
                }
            });
        }).start();
    }

    public void generateMore() {
        if (currentImageId == null) {
            error.setValue("Please wait…");
            return;
        }

        loading.setValue(true);
        error.setValue(null);
        statusMessage.setValue("Analyzing image with AI…");

        List<Caption> currentList = captions.getValue();
        if (currentList == null) currentList = new ArrayList<>();

        repository.generateMoreCaptions(currentImageId, new ArrayList<>(currentList),
                new CaptionRepository.CaptionCallback() {
                    @Override
                    public void onSuccess(String id, List<Caption> fetchedCaptions) {
                        loading.postValue(false);
                        List<Caption> updated = new ArrayList<>(captions.getValue());
                        updated.addAll(fetchedCaptions);
                        captions.postValue(updated);
                        statusMessage.postValue(updated.size() + " captions total");
                    }

                    @Override
                    public void onError(String message) {
                        loading.postValue(false);
                        error.postValue("Generation failed: " + message);
                    }
                });
    }

    public void regenerate(Uri imageUri) {
        captions.setValue(new ArrayList<>());
        uploadAndGenerate(imageUri);
    }
}
