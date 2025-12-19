package com.example.electricitybillcalculator.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class ElectricityBillViewModelFactory implements ViewModelProvider.Factory {
    private Application application;

    public ElectricityBillViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(com.example.electricitybillcalculator.viewmodel.ElectricityBillViewModel.class)) {
            return (T) new com.example.electricitybillcalculator.viewmodel.ElectricityBillViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}