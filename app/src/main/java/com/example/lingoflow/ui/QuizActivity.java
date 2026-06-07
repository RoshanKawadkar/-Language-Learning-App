package com.example.lingoflow.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.lingoflow.R;
import com.example.lingoflow.database.DatabaseHelper;
import com.example.lingoflow.databinding.ActivityQuizBinding;
import com.example.lingoflow.model.Word;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private ActivityQuizBinding binding;
    private DatabaseHelper dbHelper;
    private List<Word> quizWords;
    private int currentQuestionIndex = 0;
    private int correctCount = 0;
    private String language = "Spanish";
    private String category = "Vocabulary";

    private Word currentWord;
    private List<String> currentOptions;
    private Button[] optionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Retrieve intent extras
        language = getIntent().getStringExtra("language");
        category = getIntent().getStringExtra("category");
        if (language == null) language = "Spanish";
        if (category == null) category = "Vocabulary";

        binding.tvQuizTitle.setText(category + " Quiz");

        // Load 5 random words for the quiz
        quizWords = dbHelper.getRandomWordsForQuiz(language, category, 5);

        optionButtons = new Button[]{
                binding.btnOption1,
                binding.btnOption2,
                binding.btnOption3,
                binding.btnOption4
        };

        if (quizWords == null || quizWords.isEmpty()) {
            Toast.makeText(this, "Not enough words to generate a quiz. Learn more words first!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Display the first question
        displayQuestion();

        // Option Clicks
        for (int i = 0; i < optionButtons.length; i++) {
            final int buttonIndex = i;
            optionButtons[i].setOnClickListener(v -> handleOptionSelected(buttonIndex));
        }

        // Next Question click
        binding.btnQuizNext.setOnClickListener(v -> {
            if (currentQuestionIndex < quizWords.size() - 1) {
                currentQuestionIndex++;
                displayQuestion();
            } else {
                showQuizResults();
            }
        });

        // Close button click
        binding.btnQuizClose.setOnClickListener(v -> finish());
        binding.btnResultDone.setOnClickListener(v -> finish());
    }

    private void displayQuestion() {
        currentWord = quizWords.get(currentQuestionIndex);
        currentOptions = generateOptions(currentWord);

        // UI Updates
        binding.tvQuizProgress.setText("Q. " + (currentQuestionIndex + 1) + "/" + quizWords.size());
        binding.progressQuiz.setMax(quizWords.size());
        binding.progressQuiz.setProgress(currentQuestionIndex + 1);

        binding.tvQuizQuestionWord.setText(currentWord.getWord());

        // Enable and reset buttons to base styling
        binding.btnQuizNext.setVisibility(View.INVISIBLE);
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(currentOptions.get(i));
            optionButtons[i].setEnabled(true);
            
            // Set base Slate background tint and text colors
            optionButtons[i].setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.surface)));
            optionButtons[i].setTextColor(getResources().getColor(R.color.text_primary));
        }
    }

    private List<String> generateOptions(Word correctWord) {
        List<String> options = new ArrayList<>();
        options.add(correctWord.getTranslation());

        // Retrieve other vocabulary from database as distractors
        List<Word> allWords = dbHelper.getWords(language, correctWord.getCategory());
        List<String> distractors = new ArrayList<>();
        for (Word w : allWords) {
            if (w.getId() != correctWord.getId()) {
                distractors.add(w.getTranslation());
            }
        }

        // Shuffle and take up to 3 distractors
        Collections.shuffle(distractors);
        for (int i = 0; i < Math.min(3, distractors.size()); i++) {
            options.add(distractors.get(i));
        }

        // Fallback distractors if list is short
        String[] fallbackList = {"Hello", "Book", "Goodbye", "Please", "Thank you", "Cat", "Dog", "Water", "House", "Yes"};
        int fallbackIdx = 0;
        while (options.size() < 4) {
            String fallback = fallbackList[fallbackIdx % fallbackList.length];
            if (!options.contains(fallback)) {
                options.add(fallback);
            }
            fallbackIdx++;
        }

        // Shuffle so the correct answer is random
        Collections.shuffle(options);
        return options;
    }

    private void handleOptionSelected(int selectedIndex) {
        // Disable options immediately to avoid multiple selections
        for (Button btn : optionButtons) {
            btn.setEnabled(false);
        }

        String selectedText = currentOptions.get(selectedIndex);
        String correctText = currentWord.getTranslation();
        boolean isCorrect = selectedText.equals(correctText);

        // Update database with quiz outcome
        dbHelper.updateQuizResults(currentWord.getId(), isCorrect);

        if (isCorrect) {
            correctCount++;
            optionButtons[selectedIndex].setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.correct_green)));
            optionButtons[selectedIndex].setTextColor(getResources().getColor(R.color.white));
        } else {
            // Highlighting red for wrong selection, green for correct choice
            optionButtons[selectedIndex].setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.incorrect_red)));
            optionButtons[selectedIndex].setTextColor(getResources().getColor(R.color.white));

            for (int i = 0; i < optionButtons.length; i++) {
                if (currentOptions.get(i).equals(correctText)) {
                    optionButtons[i].setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.correct_green)));
                    optionButtons[i].setTextColor(getResources().getColor(R.color.white));
                    break;
                }
            }
        }

        // Show Next button
        binding.btnQuizNext.setVisibility(View.VISIBLE);
        if (currentQuestionIndex == quizWords.size() - 1) {
            binding.btnQuizNext.setText("Show Results");
        } else {
            binding.btnQuizNext.setText("Next Question");
        }
    }

    private void showQuizResults() {
        binding.layoutQuizPlay.setVisibility(View.GONE);
        binding.layoutQuizResult.setVisibility(View.VISIBLE);

        // Calculations
        int accuracy = (int) (((double) correctCount / quizWords.size()) * 100);
        int xpEarned = correctCount * 10;
        if (accuracy == 100) xpEarned += 20; // Perfect score bonus XP!

        // Update total points in database
        String scoreStr = dbHelper.getProgress("total_score");
        int score = scoreStr.isEmpty() ? 0 : Integer.parseInt(scoreStr);
        dbHelper.updateProgress("total_score", String.valueOf(score + xpEarned));

        // UI Updates
        binding.tvResultCorrectCount.setText(correctCount + " / " + quizWords.size() + " Correct");
        binding.tvResultAccuracy.setText(accuracy + "%");
        binding.tvResultXp.setText("+" + xpEarned + " XP");

        // Custom messages based on score
        if (accuracy == 100) {
            binding.tvResultHeader.setText("Perfect Score!");
            binding.tvResultMessage.setText("Incredible! You have fully mastered this lesson.");
        } else if (accuracy >= 80) {
            binding.tvResultHeader.setText("Well Done!");
            binding.tvResultMessage.setText("Awesome job, you are learning fast.");
        } else if (accuracy >= 50) {
            binding.tvResultHeader.setText("Good Effort!");
            binding.tvResultMessage.setText("Nice try. Review the flashcards and try again.");
        } else {
            binding.tvResultHeader.setText("Keep Practicing!");
            binding.tvResultMessage.setText("No worries, practice makes perfect. Keep going!");
        }
    }
}
