package com.aaghazi.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Shows the BMI result received from the calculator through intent extras. */
public class ResultActivity extends AppCompatActivity {

    // Keys used with putExtra / getXxxExtra
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_BMI = "extra_bmi";
    public static final String EXTRA_CATEGORY_INDEX = "extra_category_index";
    public static final String EXTRA_MIN_WEIGHT = "extra_min_weight";
    public static final String EXTRA_MAX_WEIGHT = "extra_max_weight";
    public static final String EXTRA_WATER_LITRES = "extra_water_litres";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        setTitle(R.string.title_result);

        // Receive the data sent by CalculatorFragment
        Intent intent = getIntent();
        String name = intent.getStringExtra(EXTRA_NAME);
        double bmi = intent.getDoubleExtra(EXTRA_BMI, 0);
        int categoryIndex = intent.getIntExtra(EXTRA_CATEGORY_INDEX, 1);
        double minWeight = intent.getDoubleExtra(EXTRA_MIN_WEIGHT, 0);
        double maxWeight = intent.getDoubleExtra(EXTRA_MAX_WEIGHT, 0);
        double waterLitres = intent.getDoubleExtra(EXTRA_WATER_LITRES, 0);

        // Category name and its colour (blue, green, orange, red)
        String[] categoryNames = getResources().getStringArray(R.array.bmi_categories);
        int[] categoryColors = {
                R.color.bmi_underweight, R.color.bmi_normal,
                R.color.bmi_overweight, R.color.bmi_obese
        };
        String categoryName = categoryNames[categoryIndex];

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        TextView tvBmi = findViewById(R.id.tvBmi);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvRange = findViewById(R.id.tvRange);
        TextView tvWater = findViewById(R.id.tvWater);

        tvGreeting.setText(getString(R.string.result_name_format, name));
        tvBmi.setText(getString(R.string.result_bmi_format, bmi));
        tvCategory.setText(categoryName);
        tvCategory.setTextColor(ContextCompat.getColor(this, categoryColors[categoryIndex]));
        tvBmi.setTextColor(ContextCompat.getColor(this, categoryColors[categoryIndex]));
        tvRange.setText(getString(R.string.result_range_format, minWeight, maxWeight));
        tvWater.setText(getString(R.string.result_water_format, waterLitres));

        Button btnShare = findViewById(R.id.btnShare);
        Button btnRecalculate = findViewById(R.id.btnRecalculate);

        // Implicit intent: share the result as text
        btnShare.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                    getString(R.string.share_text, bmi, categoryName));
            startActivity(Intent.createChooser(share, getString(R.string.share_chooser_title)));
        });

        // Go back to the calculator form
        btnRecalculate.setOnClickListener(v -> finish());
    }
}