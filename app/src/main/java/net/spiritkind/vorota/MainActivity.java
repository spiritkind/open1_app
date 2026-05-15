package net.spiritkind.shlagbaum;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private static final String TARGET_URL = "https://spiritkind.net/iot/open2";
    private static final String PREFS_NAME = "config";
    private static final String KEY_TOKEN = "bearer_token";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        String action = getIntent().getAction();
        if ("net.spiritkind.shlagbaum.RESET_TOKEN".equals(action)) {
            // Удалить токен и показать диалог
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().remove(KEY_TOKEN).apply();
        }
        String token = getToken();
        if (token == null) {
            showTokenDialog();
        } else {
            sendRequestAndFinish(token);
        }
    }

    private String getToken() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_TOKEN, null);
        return (token != null && !token.isEmpty()) ? token : null;
    }

    private static final String TOKEN_PATTERN = "^[0-9a-zA-Z]{12}$";

    private void showTokenDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("12 символов: a-z, A-Z, 0-9");
        input.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(12)
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Шлагбаум")
                .setMessage("Введите токен доступа (12 символов):")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton("Сохранить", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String token = input.getText().toString().trim();

                if (!token.matches(TOKEN_PATTERN)) {
                    input.setError("Ровно 12 символов: буквы и цифры");
                    return;
                }

                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setText("Проверка...");
                validateAndSave(token, dialog);
            });
        });

        dialog.show();
    }

    private void validateAndSave(String token, AlertDialog dialog) {
        new Thread(() -> {
            int responseCode = -1;
            try {
                URL url = new URL(TARGET_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("X-Open1-Token", token);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                responseCode = conn.getResponseCode();
                conn.disconnect();
            } catch (Exception e) {
                // ошибка сети
            }

            final int finalCode = responseCode;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (finalCode == 200) {
                    saveToken(token);
                    dialog.dismiss();
                    finish();
                } else {
                    String message = finalCode == -1
                            ? "Нет соединения с сервером"
                            : "Неверный токен (код " + finalCode + ")";
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setText("Сохранить");
                }
            });
        }).start();
    }
    private void saveToken(String token) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_TOKEN, token)
                .apply();
    }

    private void sendRequestAndFinish(String token) {
        new Thread(() -> {
            try {
                URL url = new URL(TARGET_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("X-Open1-Token", token);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception e) {
                // тихий режим
            } finally {
                new Handler(Looper.getMainLooper()).post(this::finish);
            }
        }).start();
    }
}