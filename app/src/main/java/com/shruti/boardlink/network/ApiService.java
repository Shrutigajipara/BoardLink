
package com.shruti.boardlink.network;

import retrofit2.Call;
import retrofit2.http.GET;

import java.util.List;

public interface ApiService {

    @GET("posts")
    Call<List<Object>> getPosts();

}
