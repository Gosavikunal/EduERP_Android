package com.eduerp.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.data.Session;
import com.eduerp.app.ui.Ui;
import com.eduerp.app.data.repository.AuthRepository;
import com.eduerp.app.databinding.FragmentLoginBinding;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        
        binding.banner.title.setText("Welcome back!");
        binding.banner.sub.setText(Session.instName());
        binding.banner.icon.setImageResource(Ui.drawable(requireContext(), "lock"));
        binding.banner.getRoot().setBackground(Ui.gradient(Ui.tone("purple")[1], Ui.tone("purple")[0], Ui.dp(requireContext(), 28)));

        binding.btnLogin.setOnClickListener(v -> {
            String user = binding.etUsername.getText().toString().trim();
            String pass = binding.etPassword.getText().toString().trim();
            viewModel.login(user, pass);
        });

        binding.tvForgot.setOnClickListener(v -> {
            ((AuthActivity) requireActivity()).navigate(new ForgotFragment(), true);
        });

        viewModel.getLoginResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                viewModel.clearLoginResult();
                if (result == AuthRepository.LoginResult.SUCCESS) {
                    // Navigate to roles (since this is demo and admin has all roles)
                    ((AuthActivity) requireActivity()).navigate(new RolesFragment(), true);
                } else if (result == AuthRepository.LoginResult.DISABLED) {
                    binding.tvError.setVisibility(View.VISIBLE);
                    binding.tvError.setText("Account disabled. Contact institution.");
                }
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.tvError.setText(error);
                binding.etPassword.setBackgroundResource(com.eduerp.app.R.drawable.bg_field_error);
                viewModel.clearError();
            }
        });
        
        binding.etPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                binding.tvError.setVisibility(View.GONE);
                binding.etPassword.setBackgroundResource(com.eduerp.app.R.drawable.bg_field);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
