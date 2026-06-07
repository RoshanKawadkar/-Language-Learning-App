package com.example.lingoflow.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.lingoflow.database.DatabaseHelper;
import com.example.lingoflow.databinding.FragmentLearnBinding;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LearnFragment extends Fragment {

    private FragmentLearnBinding binding;
    private DatabaseHelper dbHelper;
    private String currentLanguage = "Spanish";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup category clicks
        binding.cardCategoryVocab.setOnClickListener(v -> startFlashcard("Vocabulary"));
        binding.cardCategoryPhrases.setOnClickListener(v -> startFlashcard("Phrases"));
        binding.cardCategoryGrammar.setOnClickListener(v -> startFlashcard("Grammar"));
        binding.cardCategoryTravel.setOnClickListener(v -> startFlashcard("Travel"));
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshProgressAndStreak();
    }

    private void refreshProgressAndStreak() {
        // Load target language & update label
        currentLanguage = dbHelper.getProgress("current_language");
        if (currentLanguage.isEmpty()) {
            currentLanguage = "Spanish";
            dbHelper.updateProgress("current_language", "Spanish");
        }
        binding.tvCurrentLanguageBadge.setText("Learning " + currentLanguage);

        // Check and verify streak
        updateDailyStreak();

        // Update streak & score displays
        String streakStr = dbHelper.getProgress("daily_streak");
        binding.tvStreakValue.setText(streakStr + " Days");

        String scoreStr = dbHelper.getProgress("total_score");
        binding.tvScoreValue.setText(scoreStr + " XP");

        // Calculate progress percentage
        int totalWords = dbHelper.getTotalWordsCount(currentLanguage);
        int masteredWords = dbHelper.getLearnedWordsCount(currentLanguage);

        binding.tvProgressPercent.setText(masteredWords + "/" + totalWords + " words");
        binding.progressBarWords.setMax(totalWords);
        binding.progressBarWords.setProgress(masteredWords);
    }

    private void updateDailyStreak() {
        String lastActive = dbHelper.getProgress("last_active_date");
        String streakStr = dbHelper.getProgress("daily_streak");
        int streak = streakStr.isEmpty() ? 0 : Integer.parseInt(streakStr);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (lastActive.isEmpty()) {
            // First time active
            dbHelper.updateProgress("daily_streak", "1");
            dbHelper.updateProgress("last_active_date", today);
        } else if (!lastActive.equals(today)) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date lastDate = sdf.parse(lastActive);
                Date todayDate = sdf.parse(today);

                long diff = todayDate.getTime() - lastDate.getTime();
                long daysDiff = diff / (24 * 60 * 60 * 1000);

                if (daysDiff == 1) {
                    // Consecutive day activity: increment streak!
                    streak++;
                    dbHelper.updateProgress("daily_streak", String.valueOf(streak));
                    dbHelper.updateProgress("last_active_date", today);
                } else if (daysDiff > 1) {
                    // Streak broken: reset to 1
                    dbHelper.updateProgress("daily_streak", "1");
                    dbHelper.updateProgress("last_active_date", today);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void startFlashcard(String category) {
        Intent intent = new Intent(requireActivity(), FlashcardActivity.class);
        intent.putExtra("language", currentLanguage);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
