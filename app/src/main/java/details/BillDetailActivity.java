package com.example.electricitybillcalculator.ui.details;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.electricitybillcalculator.MainActivity;
import com.example.electricitybillcalculator.R;
import com.example.electricitybillcalculator.data.ElectricityBill;
import com.example.electricitybillcalculator.viewmodel.ElectricityBillViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {
    private static final String TAG = "BillDetailActivity";
    private ElectricityBillViewModel viewModel;

    private TextView monthText, unitsText, rebateText, totalChargesText, finalCostText, dateText;
    private Button editButton, deleteButton;
    private ElectricityBill currentBill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        Log.d(TAG, "Activity created");

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ElectricityBillViewModel.class);

        // Initialize all views
        initializeViews();

        // Get bill ID from intent
        int billId = getIntent().getIntExtra("BILL_ID", -1);
        Log.d(TAG, "Received bill ID: " + billId);

        if (billId != -1) {
            // Observe the bill
            viewModel.getBillById(billId).observe(this, bill -> {
                if (bill != null) {
                    currentBill = bill;
                    Log.d(TAG, "Bill found: " + bill.getMonth());
                    displayBillDetails(bill);
                    setupButtonListeners();
                } else {
                    Log.e(TAG, "Bill is null for ID: " + billId);
                    Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            Log.e(TAG, "No bill ID provided");
            Toast.makeText(this, "No bill selected", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        try {
            monthText = findViewById(R.id.detail_month_text);
            unitsText = findViewById(R.id.detail_units_text);
            rebateText = findViewById(R.id.detail_rebate_text);
            totalChargesText = findViewById(R.id.detail_total_charges_text);
            finalCostText = findViewById(R.id.detail_final_cost_text);
            dateText = findViewById(R.id.detail_date_text);
            editButton = findViewById(R.id.edit_button);
            deleteButton = findViewById(R.id.delete_button);

            Log.d(TAG, "Views initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupButtonListeners() {
        // Edit Button
        editButton.setOnClickListener(v -> {
            if (currentBill != null) {
                editBill(currentBill);
            } else {
                Toast.makeText(this, "No bill selected", Toast.LENGTH_SHORT).show();
            }
        });

        // Delete Button
        deleteButton.setOnClickListener(v -> {
            if (currentBill != null) {
                confirmDelete(currentBill);
            } else {
                Toast.makeText(this, "No bill selected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void editBill(ElectricityBill bill) {
        Log.d(TAG, "Editing bill ID: " + bill.getId());

        // Return to MainActivity with the bill ID for editing
        Intent resultIntent = new Intent();
        resultIntent.putExtra("EDIT_BILL_ID", bill.getId());
        setResult(RESULT_OK, resultIntent);

        // Navigate back to MainActivity
        Intent mainIntent = new Intent(this, MainActivity.class);
        mainIntent.putExtra("EDIT_BILL_ID", bill.getId());
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(mainIntent);
        finish();
    }

    private void confirmDelete(ElectricityBill bill) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Bill");
        builder.setMessage("Are you sure you want to delete the bill for " + bill.getMonth() + "?");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            viewModel.deleteBill(bill);
            Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
            finish();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.create().show();
    }

    private void displayBillDetails(ElectricityBill bill) {
        try {
            Log.d(TAG, "Displaying bill details for: " + bill.getMonth());

            // Format date
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            String formattedDate = dateFormat.format(new Date(bill.getCreatedDate()));

            // Display data
            monthText.setText(bill.getMonth());
            unitsText.setText(String.format("%d kWh", bill.getUnitsUsed()));

            double rebateValue = bill.getRebatePercentage();
            if (rebateValue < 1.0) {
                rebateValue = rebateValue * 100;
            }
            rebateText.setText(String.format(Locale.getDefault(), "%.1f%%", rebateValue));

            totalChargesText.setText(String.format(Locale.getDefault(), "RM %.2f", bill.getTotalCharges()));
            finalCostText.setText(String.format(Locale.getDefault(), "RM %.2f", bill.getFinalCost()));
            dateText.setText(formattedDate);

            Log.d(TAG, "Bill details displayed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error displaying bill details: " + e.getMessage());
            Toast.makeText(this, "Error displaying bill details", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}