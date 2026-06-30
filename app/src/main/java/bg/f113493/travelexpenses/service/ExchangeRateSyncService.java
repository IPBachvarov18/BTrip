package bg.f113493.travelexpenses.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import bg.f113493.travelexpenses.data.CurrencyRateRepository;

/**
 * Downloads an exchange rate on a worker thread and stores it in SQLite.
 */
public class ExchangeRateSyncService extends Service {
    public static final String ACTION_EXCHANGE_RATE_UPDATED = "bg.f113493.travelexpenses.ACTION_EXCHANGE_RATE_UPDATED";
    public static final String EXTRA_SYNC_SUCCESSFUL = "extra_sync_successful";
    public static final String EXTRA_EXCHANGE_RATE = "extra_exchange_rate";
    public static final String EXTRA_ERROR_MESSAGE = "extra_error_message";

    private static final String BASE_CURRENCY_CODE = "EUR";
    private static final String TARGET_CURRENCY_CODE = "USD";
    private static final String EXCHANGE_RATE_API_URL = "https://open.er-api.com/v6/latest/EUR";
    private static final int CONNECTION_TIMEOUT_MILLISECONDS = 10000;
    private static final int READ_TIMEOUT_MILLISECONDS = 10000;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Thread exchangeRateWorkerThread = new Thread(() -> {
            try {
                BigDecimal exchangeRate = downloadEuroToTargetCurrencyRate();
                CurrencyRateRepository currencyRateRepository = new CurrencyRateRepository(this);
                currencyRateRepository.saveCurrencyRate(BASE_CURRENCY_CODE, TARGET_CURRENCY_CODE, exchangeRate);
                sendExchangeRateBroadcast(true, exchangeRate.toPlainString(), null);
            } catch (Exception exception) {
                sendExchangeRateBroadcast(false, null, exception.getMessage());
            } finally {
                stopSelf(startId);
            }
        });
        exchangeRateWorkerThread.start();
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private BigDecimal downloadEuroToTargetCurrencyRate() throws Exception {
        URL apiUrl = new URL(EXCHANGE_RATE_API_URL);
        HttpURLConnection connection = (HttpURLConnection) apiUrl.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECTION_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);

        try {
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + responseCode);
            }

            String responseBody = readResponseBody(connection.getInputStream());
            JSONObject responseJson = new JSONObject(responseBody);
            JSONObject ratesJson = responseJson.getJSONObject("rates");
            return new BigDecimal(ratesJson.get(TARGET_CURRENCY_CODE).toString());
        } finally {
            connection.disconnect();
        }
    }

    private String readResponseBody(InputStream inputStream) throws Exception {
        StringBuilder responseBuilder = new StringBuilder();
        BufferedReader responseReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        try {
            String responseLine;
            while ((responseLine = responseReader.readLine()) != null) {
                responseBuilder.append(responseLine);
            }
        } finally {
            responseReader.close();
        }
        return responseBuilder.toString();
    }

    private void sendExchangeRateBroadcast(boolean successful, String exchangeRate, String errorMessage) {
        Intent resultIntent = new Intent(ACTION_EXCHANGE_RATE_UPDATED);
        resultIntent.setPackage(getPackageName());
        resultIntent.putExtra(EXTRA_SYNC_SUCCESSFUL, successful);
        if (exchangeRate != null) {
            resultIntent.putExtra(EXTRA_EXCHANGE_RATE, exchangeRate);
        }
        if (errorMessage != null) {
            resultIntent.putExtra(EXTRA_ERROR_MESSAGE, errorMessage);
        }
        sendBroadcast(resultIntent);
    }
}
