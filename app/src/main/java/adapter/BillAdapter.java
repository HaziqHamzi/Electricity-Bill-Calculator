package com.example.electricitybillcalculator.ui.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.electricitybillcalculator.R;
import com.example.electricitybillcalculator.data.ElectricityBill;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {

    private List<ElectricityBill> bills;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ElectricityBill bill);
        // REMOVE: void onDeleteClick(ElectricityBill bill);
    }

    public BillAdapter(List<ElectricityBill> bills, OnItemClickListener listener) {
        this.bills = bills;
        this.listener = listener;
        Log.d("BillAdapter", "Adapter created with " + (bills != null ? bills.size() : 0) + " bills");
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        Log.d("BillAdapter", "onCreateViewHolder: View inflated");
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        ElectricityBill bill = bills.get(position);
        Log.d("BillAdapter", "onBindViewHolder: Binding bill at position " + position +
                " - " + bill.getMonth() + " - ID: " + bill.getId());

        holder.bind(bill);

        // Set click listener on the ENTIRE item view
        holder.itemView.setOnClickListener(v -> {
            Log.d("BillAdapter", "Item clicked at position " + position +
                    " - " + bill.getMonth() + " - ID: " + bill.getId());

            if (listener != null) {
                listener.onItemClick(bill);
            } else {
                Log.e("BillAdapter", "Listener is null!");
            }
        });

        // REMOVE: Delete button click listener
    }

    @Override
    public int getItemCount() {
        int count = bills != null ? bills.size() : 0;
        Log.d("BillAdapter", "getItemCount: " + count);
        return count;
    }

    public void setBills(List<ElectricityBill> bills) {
        this.bills = bills;
        Log.d("BillAdapter", "setBills: Updated with " + (bills != null ? bills.size() : 0) + " bills");
        notifyDataSetChanged();
    }

    class BillViewHolder extends RecyclerView.ViewHolder {
        TextView monthText;
        TextView finalCostText;
        TextView unitsText;
        TextView rebateText;
        TextView totalChargesText;
        TextView dateText;
        SimpleDateFormat dateFormat;

        public BillViewHolder(@NonNull View itemView) {
            super(itemView);

            Log.d("BillAdapter", "BillViewHolder constructor");

            monthText = itemView.findViewById(R.id.month_text);
            finalCostText = itemView.findViewById(R.id.final_cost_text);
            unitsText = itemView.findViewById(R.id.units_text);
            rebateText = itemView.findViewById(R.id.rebate_text);
            totalChargesText = itemView.findViewById(R.id.total_charges_text);
            dateText = itemView.findViewById(R.id.date_text);

            // REMOVE: deleteButton = itemView.findViewById(R.id.delete_button);

            dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

            // Debug: Check if views are found
            if (monthText == null) Log.e("BillAdapter", "monthText is null!");
        }

        public void bind(ElectricityBill bill) {
            try {
                monthText.setText(bill.getMonth());
                finalCostText.setText(String.format("RM %.2f", bill.getFinalCost()));
                unitsText.setText(String.format("Units: %d kWh", bill.getUnitsUsed()));
                rebateText.setText(String.format("Rebate: %.1f%%", bill.getRebatePercentage()));
                totalChargesText.setText(String.format("Total: RM %.2f", bill.getTotalCharges()));

                Date date = new Date(bill.getCreatedDate());
                dateText.setText(dateFormat.format(date));

                Log.d("BillAdapter", "bind: Bound bill " + bill.getMonth() +
                        " - Final cost: " + bill.getFinalCost());
            } catch (Exception e) {
                Log.e("BillAdapter", "Error binding bill: " + e.getMessage(), e);
            }
        }
    }
}