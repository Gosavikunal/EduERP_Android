package com.eduerp.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.ui.dashboard.MainHostActivity;
import com.eduerp.app.data.Session;
import com.eduerp.app.databinding.FragmentRolesBinding;
import com.eduerp.app.ui.Ui;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.eduerp.app.R;

public class RolesFragment extends Fragment {

    private FragmentRolesBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRolesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Ui.applyFont(binding.getRoot());
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        binding.llRolesContainer.removeAllViews();
        String[] tones = {"blue", "purple", "orange", "green"};
        int toneIdx = 0;
        
        String[] roles = Session.roles();
        for (int i = 0; i < roles.length; i += 2) {
            LinearLayout row = Ui.box(requireContext(), true);
            row.setBaselineAligned(false);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
            rowLp.topMargin = Ui.dp(requireContext(), 12);
            binding.llRolesContainer.addView(row, rowLp);
            
            for (int j = 0; j < 2; j++) {
                if (i + j >= roles.length) { 
                    row.addView(new View(requireContext()), Ui.weight()); 
                    continue; 
                }
                String role = roles[i + j];
                String tone = tones[toneIdx++ % tones.length];
                
                View v = getLayoutInflater().inflate(R.layout.view_tile, row, false);
                Ui.applyFont(v);
                
                Ui.icon((ImageView) v.findViewById(R.id.icon), Session.roleIcon(role));
                v.findViewById(R.id.pad).setBackground(Ui.gradient(Ui.WHITE, Ui.tone(tone)[1], Ui.dp(requireContext(), 40)));
                ((TextView) v.findViewById(R.id.title)).setText(role);
                
                v.setOnClickListener(x -> viewModel.selectRole(role));
                
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
                if (lp == null) lp = new LinearLayout.LayoutParams(0, -2, 1f);
                else { lp.width = 0; lp.weight = 1f; }
                
                if (j == 1) lp.leftMargin = Ui.dp(requireContext(), 12);
                row.addView(v, lp);
            }
        }

        viewModel.getRoleSelected().observe(getViewLifecycleOwner(), selected -> {
            if (Boolean.TRUE.equals(selected)) {
                viewModel.clearRoleSelected();
                // When role is selected, launch MainActivity (Dashboard)
                Intent intent = new Intent(getActivity(), MainHostActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
