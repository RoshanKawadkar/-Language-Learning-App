package com.example.lingoflow.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.lingoflow.R;
import com.example.lingoflow.database.DatabaseHelper;
import com.example.lingoflow.database.FirebaseSyncHelper;
import com.example.lingoflow.databinding.FragmentProfileBinding;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private DatabaseHelper dbHelper;
    private FirebaseSyncHelper syncHelper;
    private String currentLanguage = "Spanish";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        syncHelper = new FirebaseSyncHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Language Select Click Listeners
        binding.btnLangSpanish.setOnClickListener(v -> changeLanguage("Spanish"));
        binding.btnLangFrench.setOnClickListener(v -> changeLanguage("French"));
        binding.btnLangGerman.setOnClickListener(v -> changeLanguage("German"));

        // Reset Button Click Listener
        binding.btnResetProgress.setOnClickListener(v -> showResetConfirmationDialog());

        // Load sync configurations
        String savedUrl = dbHelper.getProgress("firebase_url");
        String savedKey = dbHelper.getProgress("user_key");
        String lastSynced = dbHelper.getProgress("last_synced");

        if (!savedUrl.isEmpty()) {
            binding.etFirebaseUrl.setText(savedUrl);
        }
        if (!savedKey.isEmpty()) {
            binding.etUserKey.setText(savedKey);
        }
        if (!lastSynced.isEmpty()) {
            binding.tvSyncStatus.setText("Last Synced: " + lastSynced);
        }

        // Backup Click
        binding.btnCloudBackup.setOnClickListener(v -> {
            String url = binding.etFirebaseUrl.getText().toString().trim();
            String key = binding.etUserKey.getText().toString().trim();

            if (url.isEmpty() || key.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in both Database URL and Sync Key.", Toast.LENGTH_LONG).show();
                return;
            }

            // Save settings locally
            dbHelper.updateProgress("firebase_url", url);
            dbHelper.updateProgress("user_key", key);

            // Show loading
            setSyncLoadingState(true);
            binding.tvSyncStatus.setText("Backing up data to cloud...");

            syncHelper.backupProgress(url, key, new FirebaseSyncHelper.SyncCallback() {
                @Override
                public void onSuccess(String message) {
                    if (!isAdded()) return;
                    setSyncLoadingState(false);
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    String today = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    dbHelper.updateProgress("last_synced", today);
                    binding.tvSyncStatus.setText("Last Synced: " + today);
                }

                @Override
                public void onFailure(String error) {
                    if (!isAdded()) return;
                    setSyncLoadingState(false);
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                    binding.tvSyncStatus.setText("Sync failed. Check connection.");
                }
            });
        });

        // Restore Click
        binding.btnCloudRestore.setOnClickListener(v -> {
            String url = binding.etFirebaseUrl.getText().toString().trim();
            String key = binding.etUserKey.getText().toString().trim();

            if (url.isEmpty() || key.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in both Database URL and Sync Key.", Toast.LENGTH_LONG).show();
                return;
            }

            // Save settings locally
            dbHelper.updateProgress("firebase_url", url);
            dbHelper.updateProgress("user_key", key);

            // Show loading
            setSyncLoadingState(true);
            binding.tvSyncStatus.setText("Restoring data from cloud...");

            syncHelper.restoreProgress(url, key, new FirebaseSyncHelper.SyncCallback() {
                @Override
                public void onSuccess(String message) {
                    if (!isAdded()) return;
                    setSyncLoadingState(false);
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    refreshStats();
                    String today = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    dbHelper.updateProgress("last_synced", today);
                    binding.tvSyncStatus.setText("Last Synced: " + today);
                }

                @Override
                public void onFailure(String error) {
                    if (!isAdded()) return;
                    setSyncLoadingState(false);
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                    binding.tvSyncStatus.setText("Sync failed. Check key/URL.");
                }
            });
        });
    }

    private void setSyncLoadingState(boolean isLoading) {
        if (!isAdded()) return;
        binding.pbSync.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnCloudBackup.setEnabled(!isLoading);
        binding.btnCloudRestore.setEnabled(!isLoading);
        binding.etFirebaseUrl.setEnabled(!isLoading);
        binding.etUserKey.setEnabled(!isLoading);
        binding.btnResetProgress.setEnabled(!isLoading);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    private void changeLanguage(String language) {
        currentLanguage = language;
        dbHelper.updateProgress("current_language", language);
        refreshStats();
        Toast.makeText(requireContext(), "Target language set to " + language, Toast.LENGTH_SHORT).show();
    }

    private void refreshStats() {
        currentLanguage = dbHelper.getProgress("current_language");
        if (currentLanguage.isEmpty()) {
            currentLanguage = "Spanish";
            dbHelper.updateProgress("current_language", "Spanish");
        }

        // Highlight selected button
        highlightSelectedLanguage(currentLanguage);

        // Load stats from database
        int totalWords = dbHelper.getTotalWordsCount(currentLanguage);
        int masteredWords = dbHelper.getLearnedWordsCount(currentLanguage);
        int accuracy = dbHelper.getAccuracyRate(currentLanguage);
        String streak = dbHelper.getProgress("daily_streak");

        // Display
        binding.tvStatsMasteredWords.setText(masteredWords + " / " + totalWords);
        binding.tvStatsAccuracy.setText(accuracy + "%");
        binding.tvStatsStreak.setText((streak.isEmpty() ? "0" : streak) + " Days");
    }

    private void highlightSelectedLanguage(String lang) {
        if (!isAdded()) return;
        
        int activeColor = getResources().getColor(R.color.primary);
        int inactiveColor = getResources().getColor(R.color.surface);
        int activeTextColor = getResources().getColor(R.color.white);
        int inactiveTextColor = getResources().getColor(R.color.text_primary);

        binding.btnLangSpanish.setCardBackgroundColor(lang.equals("Spanish") ? activeColor : inactiveColor);
        ((TextView) binding.btnLangSpanish.getChildAt(0)).setTextColor(lang.equals("Spanish") ? activeTextColor : inactiveTextColor);

        binding.btnLangFrench.setCardBackgroundColor(lang.equals("French") ? activeColor : inactiveColor);
        ((TextView) binding.btnLangFrench.getChildAt(0)).setTextColor(lang.equals("French") ? activeTextColor : inactiveTextColor);

        binding.btnLangGerman.setCardBackgroundColor(lang.equals("German") ? activeColor : inactiveColor);
        ((TextView) binding.btnLangGerman.getChildAt(0)).setTextColor(lang.equals("German") ? activeTextColor : inactiveTextColor);
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset Progress")
                .setMessage("Are you sure you want to reset your learning stats, streaks, and achievements? This cannot be undone.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    // Reset DB
                    dbHelper.onUpgrade(dbHelper.getWritableDatabase(), 1, 1);
                    refreshStats();
                    Toast.makeText(requireContext(), "Learning progress has been reset", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
