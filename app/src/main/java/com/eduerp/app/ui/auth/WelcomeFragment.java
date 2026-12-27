package com.eduerp.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.databinding.FragmentWelcomeBinding;
import com.eduerp.app.ui.Ui;

public class WelcomeFragment extends Fragment {

    private FragmentWelcomeBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWelcomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        binding.btnSchool.title.setText("School ERP");
        binding.btnSchool.sub.setText("Classes · Divisions · Parents");
        binding.btnSchool.icon.setImageResource(Ui.drawable(requireContext(), "school"));
        binding.btnSchool.getRoot().setOnClickListener(v -> {
            viewModel.selectInstitution("school");
            ((AuthActivity) requireActivity()).navigate(new InstitutionFragment(), true);
        });

        binding.btnCollege.title.setText("College ERP");
        binding.btnCollege.sub.setText("Courses · Departments · Semesters");
        binding.btnCollege.icon.setImageResource(Ui.drawable(requireContext(), "college"));
        binding.btnCollege.getRoot().setOnClickListener(v -> {
            viewModel.selectInstitution("college");
            ((AuthActivity) requireActivity()).navigate(new InstitutionFragment(), true);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
