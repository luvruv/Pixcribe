package com.example.pixcribe.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse {

    public static class UploadResponse {
        @SerializedName("success") public boolean success;
        @SerializedName("imageId") public String imageId;
        @SerializedName("imageUrl") public String imageUrl;
        @SerializedName("filename") public String filename;
        @SerializedName("size") public long size;
        @SerializedName("error") public String error;
    }

    public static class CaptionResponse {
        @SerializedName("success") public boolean success;
        @SerializedName("imageId") public String imageId;
        @SerializedName("captions") public List<Caption> captions;
        @SerializedName("total") public int total;
        @SerializedName("error") public String error;
        @SerializedName("message") public String message;
    }

    public static class UploadAndGenerateResponse {
        @SerializedName("success") public boolean success;
        @SerializedName("imageId") public String imageId;
        @SerializedName("imageUrl") public String imageUrl;
        @SerializedName("captions") public List<Caption> captions;
        @SerializedName("total") public int total;
        @SerializedName("error") public String error;
        @SerializedName("message") public String message;
    }
}