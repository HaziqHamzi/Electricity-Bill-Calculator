package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.electricitybillcalculator.databinding.ActivityMainBinding;
import calculator.CalculatorFragment;
import com.example.electricitybillcalculator.ui.history.HistoryFragment;
import com.example.electricitybillcalculator.ui.about.AboutFragment;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private static final int EDIT_BILL_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize view binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Check for edit intent BEFORE setting up navigation
        if (getIntent() != null && getIntent().hasExtra("EDIT_BILL_ID")) {
            int billId = getIntent().getIntExtra("EDIT_BILL_ID", -1);
            if (billId != -1) {
                navigateToCalculatorForEdit(billId);
                setupNavigationDrawer(); // Still need to setup navigation
                return; // Don't load default fragment
            }
        }

        // Setup toolbar
        setSupportActionBar(binding.toolbar);

        // Setup navigation drawer
        setupNavigationDrawer();

        // Load default fragment (Calculator)
        if (savedInstanceState == null) {
            loadFragment(new CalculatorFragment());
            binding.toolbar.setTitle("Electricity Bill Calculator");
        }
    }

    private void setupNavigationDrawer() {
        // Remove the default navigation icon (hamburger) if present
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        // Add custom navigation icon
        binding.toolbar.setNavigationIcon(android.R.drawable.ic_menu_sort_by_size);
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (binding.drawerLayout.isDrawerOpen(binding.navView)) {
                binding.drawerLayout.closeDrawer(binding.navView);
            } else {
                binding.drawerLayout.openDrawer(binding.navView);
            }
        });

        // Handle navigation item selection
        binding.navView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_calculator) {
                    loadFragment(new CalculatorFragment());
                    binding.toolbar.setTitle("Electricity Bill Calculator");
                } else if (id == R.id.nav_history) {
                    loadFragment(new HistoryFragment());
                    binding.toolbar.setTitle("Bill History");
                } else if (id == R.id.nav_about) {
                    loadFragment(new AboutFragment());
                    binding.toolbar.setTitle("About");
                }

                // Close drawer after selection
                binding.drawerLayout.closeDrawer(binding.navView);
                return true;
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            int billId = data.getIntExtra("EDIT_BILL_ID", -1);
            if (billId != -1) {
                navigateToCalculatorForEdit(billId);
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        // Handle when BillDetailActivity launches MainActivity
        if (intent != null && intent.hasExtra("EDIT_BILL_ID")) {
            int billId = intent.getIntExtra("EDIT_BILL_ID", -1);
            if (billId != -1) {
                navigateToCalculatorForEdit(billId);
            }
        }
    }

    private void navigateToCalculatorForEdit(int billId) {
        try {
            Log.d("MainActivity", "Navigating to edit bill ID: " + billId);

            // Switch to calculator in navigation drawer
            binding.navView.setCheckedItem(R.id.nav_calculator);

            // Create calculator fragment with bill data
            CalculatorFragment fragment = new CalculatorFragment();
            Bundle args = new Bundle();
            args.putInt("EDIT_BILL_ID", billId);
            fragment.setArguments(args);

            // Clear back stack and load the fragment
            getSupportFragmentManager().popBackStack(null, getSupportFragmentManager().POP_BACK_STACK_INCLUSIVE);
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();

            binding.toolbar.setTitle("Edit Bill");

            Toast.makeText(this, "Editing bill", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e("MainActivity", "Error navigating to edit: " + e.getMessage());
            Toast.makeText(this, "Error loading bill for editing", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(binding.navView)) {
            binding.drawerLayout.closeDrawer(binding.navView);
        } else {
            super.onBackPressed();
        }
    }
}