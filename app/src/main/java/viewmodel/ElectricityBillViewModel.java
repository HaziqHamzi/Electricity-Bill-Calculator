package com.example.electricitybillcalculator.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.electricitybillcalculator.data.ElectricityBill;
import com.example.electricitybillcalculator.repository.ElectricityBillRepository;
import java.util.List;

public class ElectricityBillViewModel extends AndroidViewModel {
    private ElectricityBillRepository repository;
    private LiveData<List<ElectricityBill>> allBills;
    private MutableLiveData<Double> totalCharges = new MutableLiveData<>();
    private MutableLiveData<Double> finalCost = new MutableLiveData<>();

    public ElectricityBillViewModel(@NonNull Application application) {
        super(application);
        repository = new ElectricityBillRepository(application);
        allBills = repository.getAllBills();
    }

    // FIXED: Only one getBillById method that returns LiveData
    public LiveData<ElectricityBill> getBillById(int id) {
        return repository.getBillById(id);
    }

    // REMOVED the duplicate method: public ElectricityBill getBillById(int billId)

    public LiveData<List<ElectricityBill>> getAllBills() {
        return allBills;
    }

    public LiveData<Double> getTotalCharges() {
        return totalCharges;
    }

    public LiveData<Double> getFinalCost() {
        return finalCost;
    }

    public void insertBill(ElectricityBill bill) {
        repository.insert(bill);
    }

    public void updateBill(ElectricityBill bill) {
        repository.update(bill);
    }

    public void deleteBill(ElectricityBill bill) {
        repository.delete(bill);
    }

    public ElectricityBill createBill(String month, int unitsUsed, double rebateDecimal) {
        double total = calculateTotalCharges(unitsUsed);
        double finalCostValue = total - (total * rebateDecimal);
        return new ElectricityBill(month, unitsUsed, rebateDecimal, total, finalCostValue);
    }

    public double calculateTotalCharges(int units) {
        double total = 0.0;
        int remainingUnits = units;

        if (remainingUnits > 0) {
            int firstBlock = Math.min(remainingUnits, 200);
            total += firstBlock * 0.218;
            remainingUnits -= firstBlock;
        }

        if (remainingUnits > 0) {
            int secondBlock = Math.min(remainingUnits, 100);
            total += secondBlock * 0.334;
            remainingUnits -= secondBlock;
        }

        if (remainingUnits > 0) {
            int thirdBlock = Math.min(remainingUnits, 300);
            total += thirdBlock * 0.516;
            remainingUnits -= thirdBlock;
        }

        if (remainingUnits > 0) {
            total += remainingUnits * 0.546;
        }
        return total;
    }

    public void calculateBill(int units, double rebatePercentage) {
        double total = calculateTotalCharges(units);
        double rebateDecimal = rebatePercentage;
        double finalCostValue = total - (total * rebateDecimal);

        totalCharges.postValue(total);
        finalCost.postValue(finalCostValue);
    }
}