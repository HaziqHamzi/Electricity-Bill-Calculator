package com.example.electricitybillcalculator.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.electricitybillcalculator.R;
import com.example.electricitybillcalculator.data.ElectricityBill;
import com.example.electricitybillcalculator.ui.adapter.BillAdapter;
import com.example.electricitybillcalculator.viewmodel.ElectricityBillViewModel;
import com.example.electricitybillcalculator.ui.details.BillDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment implements BillAdapter.OnItemClickListener {

    private ElectricityBillViewModel viewModel;
    private RecyclerView recyclerView;
    private TextView emptyText;
    private BillAdapter adapter;
    private List<ElectricityBill> bills = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(ElectricityBillViewModel.class);
        recyclerView = view.findViewById(R.id.bills_recycler_view);
        emptyText = view.findViewById(R.id.empty_text);

        adapter = new BillAdapter(bills, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        viewModel.getAllBills().observe(getViewLifecycleOwner(), billsList -> {
            if (billsList != null && !billsList.isEmpty()) {
                bills.clear();
                bills.addAll(billsList);
                adapter.setBills(bills);
                emptyText.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });

        return view;
    }

    @Override
    public void onItemClick(ElectricityBill bill) {
        try {
            Intent intent = new Intent(requireActivity(), BillDetailActivity.class);
            intent.putExtra("BILL_ID", bill.getId());
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error opening bill details", Toast.LENGTH_SHORT).show();
        }
    }
}