package com.aaghazi.fittrack.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.aaghazi.fittrack.R;
import com.aaghazi.fittrack.utils.AppData;

/** Screen 2: health tips for the last calculated BMI category. */
public class TipsFragment extends Fragment {

    public TipsFragment() {
        super(R.layout.fragment_tips);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvHeading = view.findViewById(R.id.tvTipsHeading);
        TextView tvBody = view.findViewById(R.id.tvTipsBody);

        int index = AppData.lastCategoryIndex;
        if (index < 0) {
            tvHeading.setText(R.string.tips_no_result);
            return;
        }

        String[] categoryNames = getResources().getStringArray(R.array.bmi_categories);
        int[] tipArrays = {R.array.tips_underweight, R.array.tips_normal,
                R.array.tips_overweight, R.array.tips_obese};
        int[] colors = {R.color.bmi_underweight, R.color.bmi_normal,
                R.color.bmi_overweight, R.color.bmi_obese};

        tvHeading.setText(getString(R.string.tips_heading, categoryNames[index]));
        tvHeading.setTextColor(ContextCompat.getColor(requireContext(), colors[index]));

        // Build a bullet list from the string-array
        StringBuilder builder = new StringBuilder();
        for (String tip : getResources().getStringArray(tipArrays[index])) {
            builder.append("• ").append(tip).append("\n\n");
        }
        tvBody.setText(builder.toString().trim());
    }
}