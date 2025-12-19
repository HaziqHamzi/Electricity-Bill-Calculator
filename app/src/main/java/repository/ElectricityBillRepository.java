package com.example.electricitybillcalculator.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.electricitybillcalculator.data.ElectricityBill;
import com.example.electricitybillcalculator.data.ElectricityBillDao;
import com.example.electricitybillcalculator.AppDatabase; // CORRECT IMPORT
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ElectricityBillRepository {
    private ElectricityBillDao electricityBillDao;
    private LiveData<List<ElectricityBill>> allBills;

    // Executor for database operations (if your AppDatabase doesn't have one)
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public ElectricityBillRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        electricityBillDao = database.electricityBillDao();
        allBills = electricityBillDao.getAllBills();
    }

    public LiveData<ElectricityBill> getBillById(int id) {
        return electricityBillDao.getBillById(id);
    }

    public LiveData<List<ElectricityBill>> getAllBills() {
        return allBills;
    }

    public void insert(ElectricityBill bill) {
        // Use executor from AppDatabase if it has one, otherwise use ours
        AppDatabase.databaseWriteExecutor.execute(() -> {
            electricityBillDao.insert(bill);
        });
    }

    public void update(ElectricityBill bill) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            electricityBillDao.update(bill);
        });
    }

    public void delete(ElectricityBill bill) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            electricityBillDao.delete(bill);
        });
    }
}