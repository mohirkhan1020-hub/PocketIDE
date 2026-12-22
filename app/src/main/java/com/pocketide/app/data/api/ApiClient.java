package com.pocketide.app.data.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.pocketide.app.R;
import com.pocketide.app.util.TokenStore;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://api.github.com/";

    public static GitHubApi get(Context ctx) {
        TokenStore store = new TokenStore(ctx);
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request.Builder rb = chain.request().newBuilder()
                            .header("Accept", "application/vnd.github+json")
                            .header("X-GitHub-Api-Version", "2022-11-28");
                    String tok = store.getToken();
                    if (!tok.isEmpty()) {
                        rb.header("Authorization", "Bearer " + tok);
                    }
                    Response res = chain.proceed(rb.build());
                    if (res.code() == 403) {
                        new Handler(Looper.getMainLooper()).post(() ->
                                Toast.makeText(ctx.getApplicationContext(), R.string.rate_limit_error, Toast.LENGTH_LONG).show());
                    }
                    return res;
                }).build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GitHubApi.class);
    }
}
