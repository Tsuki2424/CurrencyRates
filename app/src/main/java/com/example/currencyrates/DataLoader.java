package com.example.currencyrates;

import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Downloads the rates on a background thread and reports back on the main thread. */
public class DataLoader {
    public interface Callback {
        void onLoaded(List<CurrencyRate> rates);

        void onError();
    }

    private static final String SOURCE_URL = "https://www.floatrates.com/daily/usd.xml";
    private static final int TIMEOUT_MILLIS = 10000;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void load(Callback callback) {
        executor.execute(() -> {
            try {
                List<CurrencyRate> rates = download();
                mainHandler.post(() -> callback.onLoaded(rates));
            } catch (Exception exception) {
                mainHandler.post(callback::onError);
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
    }

    private List<CurrencyRate> download() throws Exception {
        HttpURLConnection connection =
                (HttpURLConnection) new URL(SOURCE_URL).openConnection();
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        try (InputStream input = connection.getInputStream()) {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Unexpected response");
            }
            return new Parser().parse(input);
        } finally {
            connection.disconnect();
        }
    }
}
