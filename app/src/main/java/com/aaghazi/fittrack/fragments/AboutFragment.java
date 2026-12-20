package com.aaghazi.fittrack.fragments;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aaghazi.fittrack.R;

/** Screen 3: about the app, disclaimer, WHO link and emergency call. */
public class AboutFragment extends Fragment {

    public AboutFragment() {
        super(R.layout.fragment_about);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnWho = view.findViewById(R.id.btnWhoLink);
        Button btnCall = view.findViewById(R.id.btnCall1122);

        // Implicit intent 1: open the browser
        btnWho.setOnClickListener(v -> launch(
                new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.who_url)))));

        // Implicit intent 2: open the dialer (no CALL permission needed)
        btnCall.setOnClickListener(v -> launch(
                new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.emergency_number)))));
    }

    /** Starts an implicit intent and never crashes if no app can handle it. */
    private void launch(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}