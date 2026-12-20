package com.aaghazi.fittrack.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aaghazi.fittrack.R;
import com.aaghazi.fittrack.ResultActivity;
import com.aaghazi.fittrack.utils.AppData;

/** Screen 1: BMI calculator form with validation and rotation handling. */
public class CalculatorFragment extends Fragment {

    // Keys used to save the form before rotation
    private static final String KEY_NAME = "key_name";
    private static final String KEY_AGE = "key_age";
    private static final String KEY_HEIGHT = "key_height";
    private static final String KEY_WEIGHT = "key_weight";
    private static final String KEY_GENDER = "key_gender";
    private static final String KEY_ACTIVITY = "key_activity";

    private EditText etName, etAge, etHeight, etWeight;
    private RadioGroup rgGender;
    private Spinner spActivity;

    public CalculatorFragment() {
        super(R.layout.fragment_calculator);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etName = view.findViewById(R.id.etName);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        rgGender = view.findViewById(R.id.rgGender);
        spActivity = view.findViewById(R.id.spActivity);

        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        Button btnReset = view.findViewById(R.id.btnReset);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());

        // Restore entered data after rotation
        if (savedInstanceState != null) {
            etName.setText(savedInstanceState.getString(KEY_NAME, ""));
            etAge.setText(savedInstanceState.getString(KEY_AGE, ""));
            etHeight.setText(savedInstanceState.getString(KEY_HEIGHT, ""));
            etWeight.setText(savedInstanceState.getString(KEY_WEIGHT, ""));
            rgGender.check(savedInstanceState.getInt(KEY_GENDER, -1));
            spActivity.setSelection(savedInstanceState.getInt(KEY_ACTIVITY, 0));
        }
    }

    /** Saves the entered data before the screen is rotated. */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (etName == null) {
            return; // view not created yet
        }
        outState.putString(KEY_NAME, etName.getText().toString());
        outState.putString(KEY_AGE, etAge.getText().toString());
        outState.putString(KEY_HEIGHT, etHeight.getText().toString());
        outState.putString(KEY_WEIGHT, etWeight.getText().toString());
        outState.putInt(KEY_GENDER, rgGender.getCheckedRadioButtonId());
        outState.putInt(KEY_ACTIVITY, spActivity.getSelectedItemPosition());
    }

    /** Validates the form, calculates everything and opens ResultActivity. */
    private void calculate() {
        if (!validateInputs()) {
            return; // errors are already shown
        }

        String name = etName.getText().toString().trim();
        double heightM = parseNumber(etHeight) / 100.0;
        double weightKg = parseNumber(etWeight);

        // BMI = weight (kg) / height (m) squared
        double bmi = weightKg / (heightM * heightM);

        // Category index: 0 Underweight, 1 Normal, 2 Overweight, 3 Obese
        int categoryIndex;
        if (bmi < 18.5) {
            categoryIndex = 0;
        } else if (bmi < 25) {
            categoryIndex = 1;
        } else if (bmi < 30) {
            categoryIndex = 2;
        } else {
            categoryIndex = 3;
        }

        // Healthy weight range = 18.5 x h^2 to 24.9 x h^2
        double minWeight = 18.5 * heightM * heightM;
        double maxWeight = 24.9 * heightM * heightM;

        // Water = weight x 35 ml (+500 ml for High activity), shown in litres
        double waterMl = weightKg * 35;
        if (spActivity.getSelectedItemPosition() == 2) {
            waterMl += 500;
        }

        // Remember the result for the Tips tab and the water reminder
        AppData.lastCategoryIndex = categoryIndex;
        AppData.lastName = name;

        // Explicit intent: send all results with putExtra
        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_NAME, name);
        intent.putExtra(ResultActivity.EXTRA_BMI, bmi);
        intent.putExtra(ResultActivity.EXTRA_CATEGORY_INDEX, categoryIndex);
        intent.putExtra(ResultActivity.EXTRA_MIN_WEIGHT, minWeight);
        intent.putExtra(ResultActivity.EXTRA_MAX_WEIGHT, maxWeight);
        intent.putExtra(ResultActivity.EXTRA_WATER_LITRES, waterMl / 1000.0);
        startActivity(intent);
    }

    /** Checks every field. Returns true only if all are valid. */
    private boolean validateInputs() {
        boolean valid = true;

        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError(getString(R.string.error_name));
            valid = false;
        }

        double age = parseNumber(etAge);
        if (Double.isNaN(age) || age < 5 || age > 100) {
            etAge.setError(getString(R.string.error_age));
            valid = false;
        }

        double height = parseNumber(etHeight);
        if (Double.isNaN(height) || height < 50 || height > 250) {
            etHeight.setError(getString(R.string.error_height));
            valid = false;
        }

        double weight = parseNumber(etWeight);
        if (Double.isNaN(weight) || weight < 10 || weight > 300) {
            etWeight.setError(getString(R.string.error_weight));
            valid = false;
        }

        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(requireContext(), R.string.error_gender, Toast.LENGTH_SHORT).show();
            valid = false;
        }

        return valid;
    }

    /** Reads a number from an EditText. Returns NaN if empty or invalid (never crashes). */
    private double parseNumber(EditText editText) {
        try {
            return Double.parseDouble(editText.getText().toString().trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** Clears every field and error. Public so the Reset menu item can call it. */
    public void resetForm() {
        etName.setText("");
        etAge.setText("");
        etHeight.setText("");
        etWeight.setText("");
        etName.setError(null);
        etAge.setError(null);
        etHeight.setError(null);
        etWeight.setError(null);
        rgGender.clearCheck();
        spActivity.setSelection(0);
        etName.requestFocus();
    }
}