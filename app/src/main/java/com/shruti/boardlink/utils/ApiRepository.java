
package com.shruti.boardlink.utils;

import com.shruti.boardlink.network.ApiClient;
import com.shruti.boardlink.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class ApiRepository {

    private final ApiService apiService;

    public ApiRepository() {
        apiService = ApiClient.getApiService();

    }

    public ApiService getApiService() {
        return apiService;
    }

    public void fetchPosts() {

        Call<List<Object>> call = apiService.getPosts();

        call.enqueue(new Callback<List<Object>>() {

            @Override
            public void onResponse(
                    Call<List<Object>> call,
                    Response<List<Object>> response) {

                if (response.isSuccessful()) {
                    System.out.println("API Connected Successfully!");
                } else {
                    System.out.println("API Error: " + response.code());
                }
            }

            @Override
            public void onFailure(
                    Call<List<Object>> call,
                    Throwable t) {

                System.out.println("API Failed: " + t.getMessage());
            }
        });
    }
}
