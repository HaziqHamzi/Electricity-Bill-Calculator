package calculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.electricitybillcalculator.R;
import com.example.electricitybillcalculator.data.ElectricityBill;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.example.electricitybillcalculator.viewmodel.ElectricityBillViewModel;

public class CalculatorFragment extends Fragment {

    private ElectricityBillViewModel viewModel;

    private boolean isEditMode = false;
    private int editBillId = -1;
    private ElectricityBill billToEdit = null;

    // UI Elements
    private AutoCompleteTextView monthAutoComplete;
    private TextInputEditText unitsEditText;
    private TextInputEditText rebateEditText;
    private Button calculateButton;
    private Button saveButton;
    private CardView resultCard;

    private TextView totalChargesValue;
    private TextView rebateAmountValue;
    private TextView finalCostValue;

    private TextInputLayout unitsInputLayout;
    private TextInputLayout rebateInputLayout;

    // Calculation variables
    private double currentTotalCharges = 0;
    private double currentFinalCost = 0;
    private double currentRebatePercentage = 0;
    private String currentMonth = "";

    // Months array
    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(ElectricityBillViewModel.class);

        // Initialize UI elements FIRST
        initializeViews(view);
        setupMonthDropdown();
        setupTextWatchers();
        setupButtons();


        if (getArguments() != null) {
            editBillId = getArguments().getInt("EDIT_BILL_ID", -1);
            if (editBillId != -1) {
                isEditMode = true;


                viewModel.getAllBills().observe(getViewLifecycleOwner(), bills -> {
                    if (bills != null && !bills.isEmpty()) {
                        for (ElectricityBill bill : bills) {
                            if (bill.getId() == editBillId) {
                                billToEdit = bill;
                                Log.d("CalculatorFragment", "Found bill to edit: " + bill.getMonth());

                                // Initialize views first if needed
                                if (monthAutoComplete != null) {
                                    populateForEdit(billToEdit);
                                }
                                break;
                            }
                        }
                    }
                });
            }
        }

        // Initialize UI elements
        initializeViews(view);
        setupMonthDropdown();
        setupTextWatchers();
        setupButtons();


        if (isEditMode && billToEdit != null) {
            populateForEdit(billToEdit);
        }

        return view;
    }

    private void initializeViews(View view) {
        monthAutoComplete = view.findViewById(R.id.month_auto_complete);
        unitsEditText = view.findViewById(R.id.units_edit_text);
        rebateEditText = view.findViewById(R.id.rebate_edit_text);
        calculateButton = view.findViewById(R.id.calculate_button);
        saveButton = view.findViewById(R.id.save_button);
        resultCard = view.findViewById(R.id.result_card);

        totalChargesValue = view.findViewById(R.id.total_charges_value);
        rebateAmountValue = view.findViewById(R.id.rebate_amount_value);
        finalCostValue = view.findViewById(R.id.final_cost_value);

        unitsInputLayout = view.findViewById(R.id.units_input_layout);
        rebateInputLayout = view.findViewById(R.id.rebate_input_layout);
    }

    private void setupMonthDropdown() {
        // Create adapter for the dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                months
        );

        // Set the adapter
        monthAutoComplete.setAdapter(adapter);

        // Set threshold (minimum characters to show suggestions)
        monthAutoComplete.setThreshold(1);

        // Handle item selection
        monthAutoComplete.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                currentMonth = months[position];
                monthAutoComplete.setError(null);
            }
        });

        // Add text change listener for validation
        monthAutoComplete.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String selectedMonth = s.toString().trim();
                if (!selectedMonth.isEmpty()) {
                    boolean isValidMonth = false;
                    for (String month : months) {
                        if (month.equalsIgnoreCase(selectedMonth)) {
                            isValidMonth = true;
                            currentMonth = month;
                            break;
                        }
                    }

                    if (!isValidMonth) {
                        monthAutoComplete.setError("Please select a valid month from the list");
                    } else {
                        monthAutoComplete.setError(null);
                    }
                }
            }
        });
    }

    private void setupTextWatchers() {
        // Units input validation
        unitsEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validateUnitsInput(s.toString());
            }
        });

        // Rebate input validation
        rebateEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validateRebateInput(s.toString());
            }
        });
    }

    private void validateUnitsInput(String input) {
        if (input.isEmpty()) {
            unitsInputLayout.setError(null);
            return;
        }

        try {
            int units = Integer.parseInt(input);
            if (units < 1 || units > 1000) {
                unitsInputLayout.setError("Units must be between 1-1000");
            } else {
                unitsInputLayout.setError(null);
            }
        } catch (NumberFormatException e) {
            unitsInputLayout.setError("Please enter a valid number");
        }
    }

    private void validateRebateInput(String input) {
        if (input.isEmpty()) {
            rebateInputLayout.setError(null);
            return;
        }

        try {
            double rebate = Double.parseDouble(input);
            if (rebate < 0 || rebate > 5) {
                rebateInputLayout.setError("Rebate must be between 0-5");
            } else {
                rebateInputLayout.setError(null);
            }
        } catch (NumberFormatException e) {
            rebateInputLayout.setError("Please enter a valid number (0-5)");
        }
    }

    private void setupButtons() {
        calculateButton.setOnClickListener(v -> calculateBill());
        saveButton.setOnClickListener(v -> saveBillToDatabase());
    }

    private void calculateBill() {
        // Validate inputs
        if (!validateAllInputs()) {
            return;
        }

        try {
            // Get input values
            currentMonth = monthAutoComplete.getText().toString().trim();
            int units = Integer.parseInt(unitsEditText.getText().toString().trim());

            // Get rebate value (0-5) and convert to decimal (divide by 100)
            double rebateInput = Double.parseDouble(rebateEditText.getText().toString().trim());
            currentRebatePercentage = rebateInput / 100;

            // Calculate using ViewModel
            viewModel.calculateBill(units, currentRebatePercentage);

            // Observe the results
            viewModel.getTotalCharges().observe(getViewLifecycleOwner(), totalCharges -> {
                if (totalCharges != null) {
                    currentTotalCharges = totalCharges;
                    updateResultDisplay();
                }
            });

            viewModel.getFinalCost().observe(getViewLifecycleOwner(), finalCost -> {
                if (finalCost != null) {
                    currentFinalCost = finalCost;
                    updateResultDisplay();
                }
            });

            // Show result card
            resultCard.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateResultDisplay() {
        // Format currency
        String totalChargesFormatted = String.format("RM %.2f", currentTotalCharges);
        String finalCostFormatted = String.format("RM %.2f", currentFinalCost);

        // Calculate rebate amount
        double rebateAmount = currentTotalCharges * currentRebatePercentage;

        // Convert decimal back to percentage for display
        double rebatePercent = currentRebatePercentage * 100;

        // Format rebate display
        String rebateAmountFormatted;
        if (rebatePercent == 0) {
            rebateAmountFormatted = "No rebate (0%)";
        } else {
            rebateAmountFormatted = String.format("-RM %.2f (%.1f%%)",
                    rebateAmount, rebatePercent);
        }

        // Update TextViews
        totalChargesValue.setText(totalChargesFormatted);
        rebateAmountValue.setText(rebateAmountFormatted);
        finalCostValue.setText(finalCostFormatted);
    }

    private boolean validateAllInputs() {
        boolean isValid = true;

        // Check month
        String selectedMonth = monthAutoComplete.getText().toString().trim();
        if (selectedMonth.isEmpty()) {
            monthAutoComplete.setError("Please select a month");
            isValid = false;
        } else {
            boolean validMonth = false;
            for (String month : months) {
                if (month.equalsIgnoreCase(selectedMonth)) {
                    validMonth = true;
                    currentMonth = month;
                    break;
                }
            }

            if (!validMonth) {
                monthAutoComplete.setError("Please select a valid month from the list");
                isValid = false;
            } else {
                monthAutoComplete.setError(null);
            }
        }

        // Check units
        String unitsStr = unitsEditText.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            unitsInputLayout.setError("Please enter units used");
            isValid = false;
        } else {
            try {
                int units = Integer.parseInt(unitsStr);
                if (units < 1 || units > 1000) {
                    unitsInputLayout.setError("Units must be between 1-1000");
                    isValid = false;
                } else {
                    unitsInputLayout.setError(null);
                }
            } catch (NumberFormatException e) {
                unitsInputLayout.setError("Invalid number");
                isValid = false;
            }
        }

        // Check rebate
        String rebateStr = rebateEditText.getText().toString().trim();
        if (rebateStr.isEmpty()) {
            rebateInputLayout.setError("Please enter rebate percentage");
            isValid = false;
        } else {
            try {
                double rebate = Double.parseDouble(rebateStr);
                if (rebate < 0 || rebate > 5) {
                    rebateInputLayout.setError("Rebate must be between 0-5");
                    isValid = false;
                } else {
                    rebateInputLayout.setError(null);
                }
            } catch (NumberFormatException e) {
                rebateInputLayout.setError("Invalid number (enter 0-5)");
                isValid = false;
            }
        }

        return isValid;
    }

    // SINGLE saveBillToDatabase method - handles both insert and update
    private void saveBillToDatabase() {
        if (!validateAllInputs()) {
            Toast.makeText(requireContext(), "Please fix all errors before saving",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Get current values
            String month = monthAutoComplete.getText().toString().trim();
            int units = Integer.parseInt(unitsEditText.getText().toString().trim());
            double rebate = Double.parseDouble(rebateEditText.getText().toString().trim());

            // Calculate totals (using ViewModel or local method)
            double totalCharges = viewModel.calculateTotalCharges(units);
            double finalCost = totalCharges - (totalCharges * rebate / 100);

            if (isEditMode && billToEdit != null) {
                // UPDATE existing bill
                billToEdit.setMonth(month);
                billToEdit.setUnitsUsed(units);
                billToEdit.setRebatePercentage(rebate);
                billToEdit.setTotalCharges(totalCharges);
                billToEdit.setFinalCost(finalCost);
                billToEdit.setCreatedDate(System.currentTimeMillis()); // Update timestamp

                viewModel.updateBill(billToEdit);
                Toast.makeText(requireContext(), "Bill updated successfully!",
                        Toast.LENGTH_SHORT).show();
            } else {
                // INSERT new bill
                ElectricityBill bill = new ElectricityBill(month, units, rebate, totalCharges, finalCost);
                viewModel.insertBill(bill);
                Toast.makeText(requireContext(), "Bill saved successfully!",
                        Toast.LENGTH_SHORT).show();
            }

            // Clear inputs for next calculation
            clearInputs();

            // Reset edit mode
            isEditMode = false;
            editBillId = -1;
            billToEdit = null;

            // Reset button texts
            calculateButton.setText("CALCULATE BILL");
            saveButton.setText("SAVE TO HISTORY");

        } catch (Exception e) {
            Toast.makeText(requireContext(), "Error saving bill: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }


    private void clearInputs() {
        monthAutoComplete.setText("");
        unitsEditText.setText("");
        rebateEditText.setText("");
        resultCard.setVisibility(View.GONE);

        // Clear errors
        monthAutoComplete.setError(null);
        unitsInputLayout.setError(null);
        rebateInputLayout.setError(null);
    }

    // Method to populate fields when editing a bill
    private void populateForEdit(ElectricityBill bill) {
        if (bill != null) {
            // Set the fields
            monthAutoComplete.setText(bill.getMonth());
            unitsEditText.setText(String.valueOf(bill.getUnitsUsed()));
            rebateEditText.setText(String.valueOf(bill.getRebatePercentage()));

            // Store current values
            currentMonth = bill.getMonth();
            currentRebatePercentage = bill.getRebatePercentage() / 100; // Convert to decimal

            // Calculate and show results
            calculateBill(); // This will trigger calculation and display

            // Update button text
            calculateButton.setText("UPDATE CALCULATION");
            saveButton.setText("UPDATE BILL");

            Toast.makeText(requireContext(), "Editing bill for " + bill.getMonth(), Toast.LENGTH_SHORT).show();
        }
    }
}