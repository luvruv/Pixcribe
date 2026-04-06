package com.example.pixcribe.data.remote;

import com.example.pixcribe.data.model.ApiResponse;
import java.util.Map;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @Multipart
    @POST("upload-image")
    Call<ApiResponse.UploadResponse> uploadImage(
            @Part MultipartBody.Part image
    );

    @POST("generate-captions")
    Call<ApiResponse.CaptionResponse> generateCaptions(
            @Body Map<String, String> body
    );

    @POST("generate-more-captions")
    Call<ApiResponse.CaptionResponse> generateMoreCaptions(
            @Body Map<String, Object> body
    );

    @GET("captions/{imageId}")
    Call<ApiResponse.CaptionResponse> getCaptions(
            @Path("imageId") String imageId
    );

    @Multipart
    @POST("upload-and-generate")
    Call<ApiResponse.UploadAndGenerateResponse> uploadAndGenerate(
            @Part MultipartBody.Part image
    );
}