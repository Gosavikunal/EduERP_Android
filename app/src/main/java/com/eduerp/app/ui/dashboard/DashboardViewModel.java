package com.eduerp.app.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eduerp.app.data.Session;
import com.eduerp.app.data.repository.DashboardRepository;
import com.eduerp.app.data.repository.FakeDashboardRepository;

import java.util.List;

public class DashboardViewModel extends ViewModel {
    private final DashboardRepository repository = new FakeDashboardRepository();

    private final MutableLiveData<String> _toastMessage = new MutableLiveData<>();
    public LiveData<String> getToastMessage() { return _toastMessage; }

    public void switchRole(String role) {
        Session.role = role;
    }

    public void setAcademicYear(String year) {
        Session.year = year;
    }
    
    public void showToast(String message) {
        _toastMessage.setValue(message);
    }
    
    public void clearToast() {
        _toastMessage.setValue(null);
    }

    public DashboardRepository getRepository() {
        return repository;
    }
}
