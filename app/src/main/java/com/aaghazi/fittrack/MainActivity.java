package com.aaghazi.fittrack;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.aaghazi.fittrack.fragments.AboutFragment;
import com.aaghazi.fittrack.fragments.CalculatorFragment;
import com.aaghazi.fittrack.fragments.TipsFragment;
import com.aaghazi.fittrack.utils.AppData;
import com.aaghazi.fittrack.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Host activity: bottom navigation, options menu and notification permission. */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TIPS = "extra_open_tips";

    private BottomNavigationView bottomNav;

    // Asks for POST_NOTIFICATIONS (Android 13+) and shows the reminder if allowed
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    NotificationHelper.showWaterReminder(this, AppData.lastName);
                } else {
                    Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_SHORT).show();
                }
            });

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

        NotificationHelper.createChannel(this);

        bottomNav = findViewById(R.id.bottomNav);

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

        // Show the calculator only on first launch (not after rotation)
        if (savedInstanceState == null) {
            loadFragment(new CalculatorFragment());
        }
    }

    /** Called when ResultActivity asks to open the Tips tab. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra(EXTRA_OPEN_TIPS, false)) {
            intent.removeExtra(EXTRA_OPEN_TIPS);
            bottomNav.setSelectedItemId(R.id.nav_tips);
        }
    }

    /** Replaces the current fragment in the container. */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // ---------- Options menu ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_reset) {
            showResetDialog();
            return true;
        } else if (id == R.id.menu_water_reminder) {
            sendWaterReminder();
            return true;
        } else if (id == R.id.menu_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** AlertDialog before resetting the form. */
    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> resetCalculator())
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    /** Clears the form if it is visible, otherwise opens a fresh calculator tab. */
    private void resetCalculator() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current instanceof CalculatorFragment) {
            ((CalculatorFragment) current).resetForm();
        } else {
            bottomNav.setSelectedItemId(R.id.nav_calculator);
        }
    }

    private void sendWaterReminder() {
        if (NotificationHelper.hasPermission(this)) {
            NotificationHelper.showWaterReminder(this, AppData.lastName);
        } else {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}