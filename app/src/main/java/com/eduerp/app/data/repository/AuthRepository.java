package com.eduerp.app.data.repository;

public interface AuthRepository {
    boolean checkInstitution(String code);
    
    enum LoginResult { SUCCESS, DISABLED, INVALID_CREDENTIALS, NETWORK_ERROR }
    LoginResult login(String username, String password);
    
    boolean requestOtp(String mobile);
    boolean verifyOtp(String otp);
    boolean resetPassword(String newPassword);
}
