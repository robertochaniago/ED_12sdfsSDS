package com.sq.propsid.sakura.rumahsultan.sq_libs.network;

import android.content.Context;

import com.sq.propsid.sakura.rumahsultan.sq_libs.MyValues;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SQRetrofit {

    private static Retrofit retrofit = null;
    public static Retrofit getRetrofit(Context context) {

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.NONE);

        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

        httpClient.addInterceptor(logging);

        httpClient.connectTimeout(MyValues.MY_CONFIG_NETWORK, TimeUnit.SECONDS);
        httpClient.readTimeout(MyValues.MY_CONFIG_NETWORK, TimeUnit.SECONDS);
        httpClient.writeTimeout(MyValues.MY_CONFIG_NETWORK,TimeUnit.SECONDS);

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(MyValues.SQ_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(httpClient.build())
                    .build();
        }

        return retrofit;
    }
}
