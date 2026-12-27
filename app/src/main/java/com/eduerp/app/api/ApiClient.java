package com.eduerp.app.api;

import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Small REST client with no external library. Runs on a background thread, answers on the UI thread.
 *
 * Example (inside the login screen):
 *   api.post("auth/login", new JSONObject().put("username", u).put("password", p).toString(), new ApiClient.Callback() {
 *       public void onSuccess(String json) { ... save token, open roles screen ... }
 *       public void onError(int status, String message) { ... 401: wrong password, 403: access denied ... }
 *   });
 */
public class ApiClient {
    public interface Callback {
        void onSuccess(String body);
        void onError(int status, String message);
    }

    private final String baseUrl;
    private String token;
    private final ExecutorService pool = Executors.newFixedThreadPool(3);
    private final Handler main = new Handler(Looper.getMainLooper());

    public ApiClient(String baseUrl) { this.baseUrl = baseUrl; }
    public void setToken(String token) { this.token = token; }

    public void get(String path, Callback cb) { send("GET", path, null, cb); }
    public void post(String path, String json, Callback cb) { send("POST", path, json, cb); }
    public void put(String path, String json, Callback cb) { send("PUT", path, json, cb); }
    public void delete(String path, Callback cb) { send("DELETE", path, null, cb); }

    private void send(final String method, final String path, final String json, final Callback cb) {
        pool.execute(new Runnable() {
            @Override public void run() {
                HttpURLConnection c = null;
                try {
                    c = (HttpURLConnection) new URL(baseUrl + path).openConnection();
                    c.setRequestMethod(method);
                    c.setConnectTimeout(15000);
                    c.setReadTimeout(20000);
                    c.setRequestProperty("Accept", "application/json");
                    if (token != null) c.setRequestProperty("Authorization", "Bearer " + token);
                    if (json != null) {
                        c.setDoOutput(true);
                        c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                        try (OutputStream os = c.getOutputStream()) { os.write(json.getBytes("UTF-8")); }
                    }
                    final int status = c.getResponseCode();
                    final String body = read(status < 400 ? c.getInputStream() : c.getErrorStream());
                    main.post(new Runnable() {
                        @Override public void run() {
                            if (status < 400) cb.onSuccess(body); else cb.onError(status, body);
                        }
                    });
                } catch (final IOException e) {
                    main.post(new Runnable() { @Override public void run() { cb.onError(0, e.getMessage()); } });
                } finally {
                    if (c != null) c.disconnect();
                }
            }
        });
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream s = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            for (int n; (n = s.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toString("UTF-8");
        }
    }
}
