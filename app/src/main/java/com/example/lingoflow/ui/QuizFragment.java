package com.example.lingoflow.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.lingoflow.R;
import com.example.lingoflow.database.DatabaseHelper;
import com.example.lingoflow.databinding.FragmentQuizBinding;

public class QuizFragment extends Fragment {

    private FragmentQuizBinding binding;
    private DatabaseHelper dbHelper;
    private String currentLanguage = "Spanish";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnStartQuiz.setOnClickListener(v -> {
            String category = "Vocabulary";
            int selectedId = binding.rgQuizCategories.getCheckedRadioButtonId();

            if (selectedId == R.id.rb_vocab) {
                category = "Vocabulary";
            } else if (selectedId == R.id.rb_phrases) {
                category = "Phrases";
            } else if (selectedId == R.id.rb_grammar) {
                category = "Grammar";
            } else if (selectedId == R.id.rb_travel) {
                category = "Travel";
            }

            Intent intent = new Intent(requireActivity(), QuizActivity.class);
            intent.putExtra("language", currentLanguage);
            intent.putExtra("category", category);
            startActivity(intent);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        currentLanguage = dbHelper.getProgress("current_language");
        if (currentLanguage.isEmpty()) {
            currentLanguage = "Spanish";
        }
        binding.tvQuizCurrentLang.setText(currentLanguage);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
