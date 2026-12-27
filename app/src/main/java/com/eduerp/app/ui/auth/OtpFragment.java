package com.eduerp.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.databinding.FragmentOtpBinding;
import com.eduerp.app.ui.Ui;

public class OtpFragment extends Fragment {

    private FragmentOtpBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOtpBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        
        binding.banner.title.setText("Verify OTP");
        binding.banner.sub.setText("Enter the 6 digit code");
        binding.banner.icon.setImageResource(Ui.drawable(requireContext(), "envelope"));
        binding.banner.getRoot().setBackground(Ui.gradient(Ui.tone("blue")[1], Ui.tone("blue")[0], Ui.dp(requireContext(), 28)));

        binding.btnVerify.setOnClickListener(v -> {
            String otp = binding.etOtp.getText().toString().trim();
            viewModel.verifyOtp(otp);
        });

        viewModel.getOtpValid().observe(getViewLifecycleOwner(), valid -> {
            if (Boolean.TRUE.equals(valid)) {
                viewModel.clearOtpValid();
                ((AuthActivity) requireActivity()).navigate(new ResetFragment(), true);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.tvError.setText(error);
                binding.etOtp.setBackgroundResource(com.eduerp.app.R.drawable.bg_field_error);
                viewModel.clearError();
            }
        });
        
        binding.etOtp.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                binding.tvError.setVisibility(View.GONE);
                binding.etOtp.setBackgroundResource(com.eduerp.app.R.drawable.bg_field);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
