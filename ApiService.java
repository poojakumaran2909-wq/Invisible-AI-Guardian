package com.leadingedge.womensafety;

import okhttp3.*;
import java.io.IOException;

public class ApiService {

    private static final String API_URL =
            "https://tucker-charry-unimportantly.ngrok-free.dev/api/alert";

    // ⚠️ change IP if using real phone (explained below)

    public static void sendEmergency(String json) {

        OkHttpClient client = new OkHttpClient();

        RequestBody body = RequestBody.create(
                json,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                System.out.println("API FAILED: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful()) return;

                // ✅ READ RESPONSE BODY
                String res = response.body().string();

                // ✅ DEBUG LOG (optional)
                System.out.println("API RESPONSE: " + res);

                // ✅ CHECK COMMAND
                if (res.contains("SEND_VIDEO")) {
                    // call video recorder later
                    System.out.println("VIDEO COMMAND RECEIVED");
                }
            }

        });
    }
}
