package com.example.electricitybillcalculator.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ElectricityBillDao {
    @Insert
    void insert(com.example.electricitybillcalculator.data.ElectricityBill bill);

    @Update
    void update(com.example.electricitybillcalculator.data.ElectricityBill bill);

    @Delete
    void delete(com.example.electricitybillcalculator.data.ElectricityBill bill);

    @Query("SELECT * FROM electricity_bills ORDER BY createdDate DESC")
    LiveData<List<com.example.electricitybillcalculator.data.ElectricityBill>> getAllBills();

    // FIXED: Returns LiveData<ElectricityBill>
    @Query("SELECT * FROM electricity_bills WHERE id = :billId")
    LiveData<com.example.electricitybillcalculator.data.ElectricityBill> getBillById(int billId);
}