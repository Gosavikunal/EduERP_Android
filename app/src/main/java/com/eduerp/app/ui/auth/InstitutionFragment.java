package com.eduerp.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.databinding.FragmentInstitutionBinding;
import com.eduerp.app.ui.Ui;
import com.eduerp.app.data.Session;

public class InstitutionFragment extends Fragment {

    private FragmentInstitutionBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInstitutionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        
        binding.banner.title.setText("Find your institution");
        binding.banner.sub.setText("Enter the code given by your institution");
        binding.banner.icon.setImageResource(Ui.drawable(requireContext(), Session.instIcon()));
        binding.banner.getRoot().setBackground(Ui.gradient(Ui.tone("purple")[1], Ui.tone("purple")[0], Ui.dp(requireContext(), 28)));

        binding.btnContinue.setOnClickListener(v -> {
            String code = binding.etCode.getText().toString().trim();
            viewModel.checkInstitutionCode(code);
        });

        viewModel.getInstitutionValid().observe(getViewLifecycleOwner(), valid -> {
            if (Boolean.TRUE.equals(valid)) {
                viewModel.clearInstitutionValid();
                ((AuthActivity) requireActivity()).navigate(new LoginFragment(), true);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.tvError.setText(error);
                binding.etCode.setBackgroundResource(com.eduerp.app.R.drawable.bg_field_error);
                viewModel.clearError();
            }
        });
        
        // Reset error state on text change
        binding.etCode.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                binding.tvError.setVisibility(View.GONE);
                binding.etCode.setBackgroundResource(com.eduerp.app.R.drawable.bg_field);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
