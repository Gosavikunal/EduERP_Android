package com.eduerp.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.databinding.FragmentResetBinding;
import com.eduerp.app.ui.Ui;

public class ResetFragment extends Fragment {

    private FragmentResetBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentResetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        
        binding.banner.title.setText("Set new password");
        binding.banner.sub.setText("Choose a strong password");
        binding.banner.icon.setImageResource(Ui.drawable(requireContext(), "lock"));
        binding.banner.getRoot().setBackground(Ui.gradient(Ui.tone("green")[1], Ui.tone("green")[0], Ui.dp(requireContext(), 28)));

        binding.btnReset.setOnClickListener(v -> {
            String np = binding.etNewPassword.getText().toString().trim();
            String cp = binding.etConfirmPassword.getText().toString().trim();
            viewModel.resetPassword(np, cp);
        });

        viewModel.getPasswordReset().observe(getViewLifecycleOwner(), reset -> {
            if (Boolean.TRUE.equals(reset)) {
                viewModel.clearPasswordReset();
                Toast.makeText(getContext(), "Password reset. Please login.", Toast.LENGTH_SHORT).show();
                ((AuthActivity) requireActivity()).navigate(new LoginFragment(), false);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.tvError.setText(error);
                binding.etConfirmPassword.setBackgroundResource(com.eduerp.app.R.drawable.bg_field_error);
                viewModel.clearError();
            }
        });
        
        binding.etConfirmPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                binding.tvError.setVisibility(View.GONE);
                binding.etConfirmPassword.setBackgroundResource(com.eduerp.app.R.drawable.bg_field);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
