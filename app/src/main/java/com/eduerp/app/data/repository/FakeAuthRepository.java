package com.eduerp.app.data.repository;

import com.eduerp.app.data.Session;

public class FakeAuthRepository implements AuthRepository {
    @Override
    public boolean checkInstitution(String code) {
        return code != null && code.equalsIgnoreCase(Session.instCode());
    }

    @Override
    public LoginResult login(String username, String password) {
        if ("disabled".equals(username)) return LoginResult.DISABLED;
        if ("admin".equals(username) && "admin123".equals(password)) {
            // For now, in Fake repo, we simulate partial success.
            // Full login sets Session.role and Session.loggedIn which we might do in View or VM.
            return LoginResult.SUCCESS;
        }
        return LoginResult.INVALID_CREDENTIALS;
    }

    @Override
    public boolean requestOtp(String mobile) {
        return true; // Simulate OTP sent
    }

    @Override
    public boolean verifyOtp(String otp) {
        return "123456".equals(otp);
    }

    @Override
    public boolean resetPassword(String newPassword) {
        return true; // Simulate password reset
    }
}
