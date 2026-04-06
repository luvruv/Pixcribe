package com.example.pixcribe.data.repository;

import com.example.pixcribe.data.remote.ApiClient;
import com.example.pixcribe.data.remote.ApiService;

import android.content.Context;
import android.net.Uri;
import com.example.pixcribe.data.model.ApiResponse;
import com.example.pixcribe.data.model.Caption;
import com.example.pixcribe.utils.FileUtils;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CaptionRepository {

    public interface UploadCallback {
        void onSuccess(String imageId, String imageUrl);
        void onError(String message);
    }

    public interface CaptionCallback {
        void onSuccess(String imageId, List<Caption> captions);
        void onError(String message);
    }

    public interface UploadAndGenerateCallback {
        void onSuccess(String imageId, String imageUrl, List<Caption> captions);
        void onError(String message);
    }

    private final ApiService apiService;

    public CaptionRepository() {
        this.apiService = ApiClient.getInstance().getApiService();
    }

    public void uploadAndGenerate(File file, UploadAndGenerateCallback callback) {
        if (file == null || !file.exists()) {
            callback.onError("Failed to read image file");
            return;
        }

        RequestBody requestBody = RequestBody.create(file, MediaType.parse("image/*"));
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData(
                "image", file.getName(), requestBody);

        apiService.uploadAndGenerate(imagePart)
                .enqueue(new Callback<ApiResponse.UploadAndGenerateResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse.UploadAndGenerateResponse> call,
                                           Response<ApiResponse.UploadAndGenerateResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            callback.onSuccess(
                                    response.body().imageId,
                                    response.body().imageUrl,
                                    response.body().captions);
                        } else {
                            String err = response.body() != null
                                    ? response.body().error : "Operation failed";
                            callback.onError(err);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse.UploadAndGenerateResponse> call,
                                          Throwable t) {
                        callback.onError("Network error: " + t.getMessage());
                    }
                });
    }

    public void generateMoreCaptions(String imageId, List<Caption> existingCaptions,
                                     CaptionCallback callback) {
        Map<String, Object> body = new HashMap<>();
        body.put("imageId", imageId);
        body.put("existingCaptions", existingCaptions);

        apiService.generateMoreCaptions(body)
                .enqueue(new Callback<ApiResponse.CaptionResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse.CaptionResponse> call,
                                           Response<ApiResponse.CaptionResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().success) {
                            callback.onSuccess(
                                    response.body().imageId,
                                    response.body().captions);
                        } else {
                            String err = response.body() != null
                                    ? response.body().error : "Failed";
                            callback.onError(err);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse.CaptionResponse> call, Throwable t) {
                        callback.onError("Network error: " + t.getMessage());
                    }
                });
    }
}