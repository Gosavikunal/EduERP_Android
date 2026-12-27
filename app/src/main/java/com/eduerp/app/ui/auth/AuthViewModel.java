package com.eduerp.app.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eduerp.app.data.Session;
import com.eduerp.app.data.repository.AuthRepository;
import com.eduerp.app.data.repository.FakeAuthRepository;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repository = new FakeAuthRepository();

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> getError() { return _error; }

    private final MutableLiveData<Boolean> _institutionValid = new MutableLiveData<>();
    public LiveData<Boolean> getInstitutionValid() { return _institutionValid; }

    private final MutableLiveData<AuthRepository.LoginResult> _loginResult = new MutableLiveData<>();
    public LiveData<AuthRepository.LoginResult> getLoginResult() { return _loginResult; }

    private final MutableLiveData<Boolean> _otpSent = new MutableLiveData<>();
    public LiveData<Boolean> getOtpSent() { return _otpSent; }

    private final MutableLiveData<Boolean> _otpValid = new MutableLiveData<>();
    public LiveData<Boolean> getOtpValid() { return _otpValid; }

    private final MutableLiveData<Boolean> _passwordReset = new MutableLiveData<>();
    public LiveData<Boolean> getPasswordReset() { return _passwordReset; }
    
    private final MutableLiveData<Boolean> _roleSelected = new MutableLiveData<>();
    public LiveData<Boolean> getRoleSelected() { return _roleSelected; }

    public void clearError() { _error.setValue(null); }
    public void clearInstitutionValid() { _institutionValid.setValue(null); }
    public void clearLoginResult() { _loginResult.setValue(null); }
    public void clearOtpSent() { _otpSent.setValue(null); }
    public void clearOtpValid() { _otpValid.setValue(null); }
    public void clearPasswordReset() { _passwordReset.setValue(null); }
    public void clearRoleSelected() { _roleSelected.setValue(null); }

    public void selectInstitution(String inst) {
        Session.inst = inst;
    }

    public void checkInstitutionCode(String code) {
        if (repository.checkInstitution(code)) {
            _institutionValid.setValue(true);
        } else {
            _error.setValue("Institution not found. Demo code: " + Session.instCode());
        }
    }

    public void login(String username, String password) {
        AuthRepository.LoginResult result = repository.login(username, password);
        _loginResult.setValue(result);
        if (result == AuthRepository.LoginResult.INVALID_CREDENTIALS) {
            _error.setValue("Incorrect username or password");
        }
    }

    public void requestOtp(String mobile) {
        if (repository.requestOtp(mobile)) {
            _otpSent.setValue(true);
        }
    }

    public void verifyOtp(String otp) {
        if (repository.verifyOtp(otp)) {
            _otpValid.setValue(true);
        } else {
            _error.setValue("Wrong OTP. Demo OTP is 123456");
        }
    }

    public void resetPassword(String newPass, String confirmPass) {
        if (newPass == null || newPass.length() < 8) {
            _error.setValue("Use at least 8 characters");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            _error.setValue("Passwords do not match");
            return;
        }
        if (repository.resetPassword(newPass)) {
            _passwordReset.setValue(true);
        }
    }

    public void selectRole(String role) {
        Session.role = role;
        Session.loggedIn = true;
        _roleSelected.setValue(true);
    }
}
