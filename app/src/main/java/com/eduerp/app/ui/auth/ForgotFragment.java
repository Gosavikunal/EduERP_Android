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
import com.eduerp.app.databinding.FragmentForgotBinding;
import com.eduerp.app.ui.Ui;

public class ForgotFragment extends Fragment {

    private FragmentForgotBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentForgotBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        
        binding.banner.title.setText("Forgot password");
        binding.banner.sub.setText("We will send an OTP to your registered mobile");
        binding.banner.icon.setImageResource(Ui.drawable(requireContext(), "key"));
        binding.banner.getRoot().setBackground(Ui.gradient(Ui.tone("blue")[1], Ui.tone("blue")[0], Ui.dp(requireContext(), 28)));

        binding.btnSendOtp.setOnClickListener(v -> {
            String mobile = binding.etMobile.getText().toString().trim();
            viewModel.requestOtp(mobile);
        });

        viewModel.getOtpSent().observe(getViewLifecycleOwner(), sent -> {
            if (Boolean.TRUE.equals(sent)) {
                viewModel.clearOtpSent();
                Toast.makeText(getContext(), "Demo OTP is 123456", Toast.LENGTH_SHORT).show();
                ((AuthActivity) requireActivity()).navigate(new OtpFragment(), true);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
