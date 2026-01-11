package com.sq.propsid.sakura.rumahsultan.sq_libs.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Url;

public interface SQEndpoint {
    @GET()
    Call<SQPropsDataResponse> getPropsIDDataJSON(@Url String url);
}


