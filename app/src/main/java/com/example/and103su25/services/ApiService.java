package com.example.and103su25.services;

import com.example.and103su25.models.Response;
import com.example.and103su25.models.User;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    // hiển thị
    @GET("users/list")
    Call<Response<ArrayList<User>>> getListUser();

    @DELETE("users/delete/{id}")
    Call<Response<Void>> deleteUser(@Path("id") String id);

    @POST("users/add")
    Call<Response<User>> addUser(@Body User user); // body dùng để gửi dữ liệu dưới dạng body của http request

    @PUT("users/edit/{id}")
    Call<Response<User>> updateUser(@Path("id") String id, @Body User user);

}
