package com.example.lingoflow.ui;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.lingoflow.R;
import com.example.lingoflow.database.DatabaseHelper;
import com.example.lingoflow.databinding.ActivityFlashcardBinding;
import com.example.lingoflow.model.Word;
import java.util.List;
import java.util.Locale;

public class FlashcardActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private ActivityFlashcardBinding binding;
    private DatabaseHelper dbHelper;
    private List<Word> wordList;
    private int currentIndex = 0;
    private boolean isShowingFront = true;
    private TextToSpeech tts;
    private boolean isTtsReady = false;
    private String language = "Spanish";

    private Animator animOut;
    private Animator animIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFlashcardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Retrieve extras
        language = getIntent().getStringExtra("language");
        String category = getIntent().getStringExtra("category");
        if (language == null) language = "Spanish";
        if (category == null) category = "Vocabulary";

        binding.tvCategoryTitle.setText(category + " (" + language + ")");

        // Load words
        wordList = dbHelper.getWords(language, category);

        // Initialize TTS
        tts = new TextToSpeech(this, this);

        // Load animators
        animOut = AnimatorInflater.loadAnimator(this, R.animator.card_flip_left_out);
        animIn = AnimatorInflater.loadAnimator(this, R.animator.card_flip_left_in);

        // Apply premium camera distance for realistic 3D flipping effect
        float scale = getResources().getDisplayMetrics().density;
        binding.cardFront.setCameraDistance(8000 * scale);
        binding.cardBack.setCameraDistance(8000 * scale);

        if (wordList == null || wordList.isEmpty()) {
            Toast.makeText(this, "No words found in this category.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Setup views for first card
        displayWord();

        // Card Flip click listener
        binding.cardContainer.setOnClickListener(v -> flipCard());

        // Back button click listener
        binding.btnBack.setOnClickListener(v -> finish());

        // Pronounce button click listener
        binding.btnPronounce.setOnClickListener(v -> speakCurrentWord());

        // Mastered Checkbox listener
        binding.chkMastered.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Word currentWord = wordList.get(currentIndex);
            currentWord.setLearned(isChecked);
            dbHelper.updateWordLearnedStatus(currentWord.getId(), isChecked);

            // Give subtle points reward for mastering a word
            if (isChecked) {
                String scoreStr = dbHelper.getProgress("total_score");
                int score = scoreStr.isEmpty() ? 0 : Integer.parseInt(scoreStr);
                dbHelper.updateProgress("total_score", String.valueOf(score + 10));
            }
        });

        // Next and Previous navigation listeners
        binding.btnNext.setOnClickListener(v -> navigateNext());
        binding.btnPrev.setOnClickListener(v -> navigatePrev());
    }

    private void displayWord() {
        if (currentIndex < 0 || currentIndex >= wordList.size()) return;

        Word word = wordList.get(currentIndex);

        // Reset to front state without animations
        isShowingFront = true;
        binding.cardFront.setVisibility(View.VISIBLE);
        binding.cardFront.setRotationY(0);
        binding.cardBack.setVisibility(View.GONE);

        // Populate front card text
        binding.tvFrontWord.setText(word.getWord());

        // Populate back card details
        binding.tvBackTranslation.setText(word.getTranslation());
        binding.tvBackPhonics.setText("[" + word.getPronunciation() + "]");
        
        // Prevent trigger during programmatic set
        binding.chkMastered.setOnCheckedChangeListener(null);
        binding.chkMastered.setChecked(word.isLearned());
        binding.chkMastered.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Word currentWord = wordList.get(currentIndex);
            currentWord.setLearned(isChecked);
            dbHelper.updateWordLearnedStatus(currentWord.getId(), isChecked);
            if (isChecked) {
                String scoreStr = dbHelper.getProgress("total_score");
                int score = scoreStr.isEmpty() ? 0 : Integer.parseInt(scoreStr);
                dbHelper.updateProgress("total_score", String.valueOf(score + 10));
            }
        });

        // Update progress controls
        binding.tvCardIndex.setText((currentIndex + 1) + " of " + wordList.size());
        binding.progressFlashcard.setMax(wordList.size());
        binding.progressFlashcard.setProgress(currentIndex + 1);

        // Handle navigation button states
        binding.btnPrev.setEnabled(currentIndex > 0);
        binding.btnPrev.setAlpha(currentIndex > 0 ? 1.0f : 0.5f);
        
        if (currentIndex == wordList.size() - 1) {
            binding.btnNext.setText("Finish");
        } else {
            binding.btnNext.setText("Next");
        }
    }

    private void flipCard() {
        if (isShowingFront) {
            // Flip out front, flip in back
            animOut.setTarget(binding.cardFront);
            animIn.setTarget(binding.cardBack);

            animOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    binding.cardFront.setVisibility(View.GONE);
                    binding.cardBack.setVisibility(View.VISIBLE);
                    animIn.start();
                }
            });

            animOut.start();
            isShowingFront = false;
        } else {
            // Flip out back, flip in front
            animOut.setTarget(binding.cardBack);
            animIn.setTarget(binding.cardFront);

            animOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    binding.cardBack.setVisibility(View.GONE);
                    binding.cardFront.setVisibility(View.VISIBLE);
                    animIn.start();
                }
            });

            animOut.start();
            isShowingFront = true;
        }
    }

    private void navigateNext() {
        if (currentIndex < wordList.size() - 1) {
            currentIndex++;
            displayWord();
        } else {
            // Finished all flashcards
            Toast.makeText(this, "Lesson completed! +15 XP", Toast.LENGTH_SHORT).show();
            String scoreStr = dbHelper.getProgress("total_score");
            int score = scoreStr.isEmpty() ? 0 : Integer.parseInt(scoreStr);
            dbHelper.updateProgress("total_score", String.valueOf(score + 15));
            finish();
        }
    }

    private void navigatePrev() {
        if (currentIndex > 0) {
            currentIndex--;
            displayWord();
        }
    }

    private void speakCurrentWord() {
        if (isTtsReady && currentIndex >= 0 && currentIndex < wordList.size()) {
            Word word = wordList.get(currentIndex);
            tts.speak(word.getWord(), TextToSpeech.QUEUE_FLUSH, null, "FlashcardTTS");
        } else if (!isTtsReady) {
            Toast.makeText(this, "Speech engine not ready yet.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale locale = Locale.US; // Default fallback
            if (language.equalsIgnoreCase("Spanish")) {
                locale = new Locale("es", "ES");
            } else if (language.equalsIgnoreCase("French")) {
                locale = Locale.FRANCE;
            } else if (language.equalsIgnoreCase("German")) {
                locale = Locale.GERMANY;
            }

            int result = tts.setLanguage(locale);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // If specific dialect is missing, try general language code
                tts.setLanguage(new Locale(locale.getLanguage()));
            }
            isTtsReady = true;
        } else {
            isTtsReady = false;
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
