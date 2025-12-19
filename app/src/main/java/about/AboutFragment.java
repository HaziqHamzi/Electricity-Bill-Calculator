package com.example.electricitybillcalculator.ui.about;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.electricitybillcalculator.R;

public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        // Initialize UI elements
        initializeViews(view);

        return view;
    }

    private void initializeViews(View view) {
        // Update with your personal information
        TextView fullNameText = view.findViewById(R.id.full_name_text);
        TextView studentIdText = view.findViewById(R.id.student_id_text);
        TextView courseText = view.findViewById(R.id.course_text);
        TextView copyrightText = view.findViewById(R.id.copyright_text);
        TextView githubLink = view.findViewById(R.id.github_link);

        // REPLACE THESE WITH YOUR ACTUAL INFORMATION
        fullNameText.setText("MUHAMMAD HAZIQ HAMZI BIN ABD RIHAM");
        studentIdText.setText("Student ID: 2024211012");
        courseText.setText("ICT602: MOBILE TECHNOLOGY AND DEVELOPMENT");

        // Update copyright year
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        copyrightText.setText(String.format("© %s Electricity Bill Calculator", currentYear));

        // Set click listener for GitHub link
        githubLink.setOnClickListener(v -> openGitHubRepository());
    }

    private void openGitHubRepository() {
        // REPLACE WITH YOUR ACTUAL GITHUB REPOSITORY URL
        String githubUrl = "https://github.com/yourusername/electricity-bill-calculator";

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(githubUrl));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(),
                    "Cannot open browser. Please check your internet connection.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}