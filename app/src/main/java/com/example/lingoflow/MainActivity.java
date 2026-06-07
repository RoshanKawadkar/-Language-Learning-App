package com.example.lingoflow;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.lingoflow.databinding.ActivityMainBinding;
import com.example.lingoflow.ui.LearnFragment;
import com.example.lingoflow.ui.QuizFragment;
import com.example.lingoflow.ui.ProfileFragment;
import com.google.android.material.navigation.NavigationBarView;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Default Fragment: Learn
        if (savedInstanceState == null) {
            loadFragment(new LearnFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment = null;
                int id = item.getItemId();
                if (id == R.id.nav_learn) {
                    fragment = new LearnFragment();
                } else if (id == R.id.nav_quiz) {
                    fragment = new QuizFragment();
                } else if (id == R.id.nav_profile) {
                    fragment = new ProfileFragment();
                }
                return loadFragment(fragment);
            }
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
