
package com.shruti.boardlink.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.shruti.boardlink.utils.ApiRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BoardViewModel extends ViewModel {

    private final ApiRepository repository;

    private final MutableLiveData<List<Object>> posts =
            new MutableLiveData<>();

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>();

    public BoardViewModel() {
        repository = new ApiRepository();
    }

    public LiveData<List<Object>> getPosts() {
        return posts;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadPosts() {

        repository.getApiService()
                .getPosts()
                .enqueue(new Callback<List<Object>>() {

                    @Override
                    public void onResponse(
                            Call<List<Object>> call,
                            Response<List<Object>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            posts.setValue(response.body());

                        } else {
                            errorMessage.setValue(
                                    "API Error: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Object>> call,
                            Throwable t) {

                        errorMessage.setValue(t.getMessage());
                    }
                });
    }
}