package com.aaghazi.fittrack;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.aaghazi.fittrack.fragments.AboutFragment;
import com.aaghazi.fittrack.fragments.CalculatorFragment;
import com.aaghazi.fittrack.fragments.TipsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Host activity: holds the fragments and the bottom navigation bar. */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Keep content clear of the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        bottomNav = findViewById(R.id.bottomNav);

        // Show the calculator only on first launch (not after rotation)
        if (savedInstanceState == null) {
            loadFragment(new CalculatorFragment());
        }

        // Switch fragment when a tab is tapped
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calculator) {
                loadFragment(new CalculatorFragment());
            } else if (id == R.id.nav_tips) {
                loadFragment(new TipsFragment());
            } else if (id == R.id.nav_about) {
                loadFragment(new AboutFragment());
            }
            return true;
        });
    }

    /** Replaces the current fragment in the container. */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}