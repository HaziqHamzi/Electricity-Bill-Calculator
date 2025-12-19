package com.example.electricitybillcalculator.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "electricity_bills")
public class ElectricityBill {
    @PrimaryKey(autoGenerate = true)
    private int id = 0;

    private String month;
    private int unitsUsed;
    private double rebatePercentage;
    private double totalCharges;
    private double finalCost;
    private long createdDate;  // CHANGED FROM Date TO long

    // Constructor
    public ElectricityBill(String month, int unitsUsed, double rebatePercentage,
                           double totalCharges, double finalCost) {
        this.month = month;
        this.unitsUsed = unitsUsed;
        this.rebatePercentage = rebatePercentage;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
        this.createdDate = System.currentTimeMillis();  // Current timestamp as long
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getUnitsUsed() {
        return unitsUsed;
    }

    public void setUnitsUsed(int unitsUsed) {
        this.unitsUsed = unitsUsed;
    }

    public double getRebatePercentage() {
        return rebatePercentage;
    }

    public void setRebatePercentage(double rebatePercentage) {
        this.rebatePercentage = rebatePercentage;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public void setTotalCharges(double totalCharges) {
        this.totalCharges = totalCharges;
    }

    public double getFinalCost() {
        return finalCost;
    }

    public void setFinalCost(double finalCost) {
        this.finalCost = finalCost;
    }

    // CHANGED FROM Date TO long
    public long getCreatedDate() {
        return createdDate;
    }

    // CHANGED FROM Date TO long
    public void setCreatedDate(long createdDate) {
        this.createdDate = createdDate;
    }

    public void observe(com.example.electricitybillcalculator.ui.details.BillDetailActivity billDetailActivity, Object billNotFound) {
        
    }
}