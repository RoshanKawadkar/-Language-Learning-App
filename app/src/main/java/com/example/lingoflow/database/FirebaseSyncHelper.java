package com.example.lingoflow.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FirebaseSyncHelper {

    public interface SyncCallback {
        void onSuccess(String message);
        void onFailure(String error);
    }

    private final DatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public FirebaseSyncHelper(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public void backupProgress(String dbUrl, String userKey, SyncCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                // Format URL
                String sanitizedUrl = formatUrl(dbUrl, userKey);

                // Collect local data
                String totalScore = dbHelper.getProgress("total_score");
                String dailyStreak = dbHelper.getProgress("daily_streak");
                String lastActiveDate = dbHelper.getProgress("last_active_date");
                String currentLanguage = dbHelper.getProgress("current_language");
                List<Integer> learnedWordIds = dbHelper.getLearnedWordIds();

                // Build JSON payload
                JSONObject payload = new JSONObject();
                payload.put("total_score", totalScore);
                payload.put("daily_streak", dailyStreak);
                payload.put("last_active_date", lastActiveDate);
                payload.put("current_language", currentLanguage);

                JSONArray wordsArray = new JSONArray();
                for (Integer id : learnedWordIds) {
                    wordsArray.put(id);
                }
                payload.put("mastered_words", wordsArray);

                // Send HTTP PUT request
                URL url = new URL(sanitizedUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                OutputStream os = conn.getOutputStream();
                os.write(payload.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                    mainHandler.post(() -> callback.onSuccess("Backup successful! Progress saved."));
                } else {
                    mainHandler.post(() -> callback.onFailure("Backup failed. Server code: " + responseCode));
                }

            } catch (Exception e) {
                mainHandler.post(() -> callback.onFailure("Sync error: " + e.getLocalizedMessage()));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    public void restoreProgress(String dbUrl, String userKey, SyncCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String sanitizedUrl = formatUrl(dbUrl, userKey);

                // Send HTTP GET request
                URL url = new URL(sanitizedUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    String jsonResponse = response.toString().trim();
                    if (jsonResponse.equals("null") || jsonResponse.isEmpty()) {
                        mainHandler.post(() -> callback.onFailure("No backup data found for key: " + userKey));
                    } else {
                        JSONObject data = new JSONObject(jsonResponse);

                        // Extract and apply to SQLite
                        String score = data.optString("total_score", "0");
                        String streak = data.optString("daily_streak", "0");
                        String lastActive = data.optString("last_active_date", "");
                        String currentLanguage = data.optString("current_language", "Spanish");

                        dbHelper.updateProgress("total_score", score);
                        dbHelper.updateProgress("daily_streak", streak);
                        dbHelper.updateProgress("last_active_date", lastActive);
                        dbHelper.updateProgress("current_language", currentLanguage);

                        JSONArray wordsArray = data.optJSONArray("mastered_words");
                        List<Integer> learnedWordIds = new ArrayList<>();
                        if (wordsArray != null) {
                            for (int i = 0; i < wordsArray.length(); i++) {
                                learnedWordIds.add(wordsArray.getInt(i));
                            }
                        }
                        dbHelper.restoreLearnedWords(learnedWordIds);

                        mainHandler.post(() -> callback.onSuccess("Restore successful! UI updated."));
                    }
                } else {
                    mainHandler.post(() -> callback.onFailure("Restore failed. Server code: " + responseCode));
                }

            } catch (Exception e) {
                mainHandler.post(() -> callback.onFailure("Restore error: " + e.getLocalizedMessage()));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private String formatUrl(String dbUrl, String userKey) {
        String url = dbUrl.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        if (!url.endsWith("/")) {
            url += "/";
        }
        return url + "users/" + userKey.trim() + ".json";
    }
}
