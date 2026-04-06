package com.example.pixcribe;

import android.app.Application;
import com.example.pixcribe.data.remote.ApiClient;

public class AppApplication extends Application {

    private static AppApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        ApiClient.getInstance();
    }

    public static AppApplication getInstance() {
        return instance;
    }
}