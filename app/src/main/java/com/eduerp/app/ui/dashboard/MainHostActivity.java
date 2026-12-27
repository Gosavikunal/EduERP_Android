package com.eduerp.app.ui.dashboard;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.eduerp.app.R;
import com.eduerp.app.data.Session;
import com.eduerp.app.databinding.ActivityMainHostBinding;
import com.eduerp.app.screens.Registry;
import com.eduerp.app.ui.Ui;
import com.eduerp.app.ui.auth.AuthActivity;

public class MainHostActivity extends AppCompatActivity {
    
    private ActivityMainHostBinding binding;
    private DashboardViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainHostBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Ui.applyFont(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        binding.btnLeft.setOnClickListener(v -> binding.drawerLayout.openDrawer(androidx.core.view.GravityCompat.START));
        binding.btnRight.setOnClickListener(v -> binding.drawerLayout.openDrawer(androidx.core.view.GravityCompat.START));

        setupHeader();
        setupBottomNav();
        setupDrawer();
        
        if (savedInstanceState == null) {
            navigate(new DashboardFragment());
        }

        viewModel.getToastMessage().observe(this, message -> {
            if (message != null) {
                binding.toast.setText(message);
                binding.toast.setVisibility(View.VISIBLE);
                binding.toast.postDelayed(() -> {
                    binding.toast.setVisibility(View.GONE);
                    viewModel.clearToast();
                }, 2400);
            }
        });
    }
    
    public void setupHeader() {
        binding.title.setText(Session.instName());
        binding.subtitle.setText(Session.year + " · " + Session.role);
        Ui.icon(binding.imgRight, Session.roleIcon(Session.role));
        
        boolean unread = false;
        for (com.eduerp.app.data.Models.Notice n : Session.notices()) if (!n.read) unread = true;
        binding.dot.setVisibility(unread ? View.VISIBLE : View.GONE);
        
        binding.btnBell.setOnClickListener(v -> viewModel.showToast("Coming soon"));
    }

    public void setupBottomNav() {
        binding.tabs.removeAllViews();
        int i = 0;
        for (final String[] t : Registry.bottomTabs()) {          // {label, icon, screen}
            View v = getLayoutInflater().inflate(R.layout.view_navitem, binding.tabs, false);
            Ui.applyFont(v);
            ImageView icon = v.findViewById(R.id.icon);
            TextView label = v.findViewById(R.id.title);
            Ui.icon(icon, t[1]); 
            label.setText(t[0]);
            
            boolean active = t[2].equals("dashboard");
            if (active) label.setTextColor(Ui.BRAND);
            
            if (i == 2) { // raised centre button
                View pad = v.findViewById(R.id.pad);
                pad.getLayoutParams().width = Ui.dp(this, 62);
                pad.getLayoutParams().height = Ui.dp(this, 62);
                pad.setBackgroundResource(R.drawable.bg_fab);
                pad.setElevation(Ui.dp(this, 6));
                ((LinearLayout.LayoutParams) pad.getLayoutParams()).topMargin = -Ui.dp(this, 30);
                icon.getLayoutParams().width = Ui.dp(this, 36);
                icon.getLayoutParams().height = Ui.dp(this, 36);
            } else {
                icon.setAlpha(active ? 1f : 0.75f);
                if (active) { icon.setScaleX(1.15f); icon.setScaleY(1.15f); }
            }
            
            v.setOnClickListener(x -> {
                if (t[2].equals("dashboard")) return;
                viewModel.showToast("Coming soon");
            });
            binding.tabs.addView(v);
            i++;
        }
    }

    public void setupDrawer() {
        binding.drawerList.removeAllViews();
        
        LinearLayout profile = Ui.box(this, true);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setPadding(Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16));
        profile.setBackgroundResource(R.drawable.bg_grad);
        
        ImageView face = new ImageView(this); 
        Ui.icon(face, Session.roleIcon(Session.role));
        profile.addView(face, Ui.lp(Ui.dp(this, 56), Ui.dp(this, 56)));
        
        LinearLayout who = Ui.box(this, false); 
        who.setPadding(Ui.dp(this, 12), 0, 0, 0);
        who.addView(Ui.text(this, Session.personName(), 15, Ui.WHITE, "extrabold"));
        TextView s = Ui.text(this, Session.role + " · " + Session.instName() + "\n" + Session.year, 10, Ui.WHITE, "regular");
        s.setPadding(0, Ui.dp(this, 6), 0, 0);
        who.addView(s);
        profile.addView(who, Ui.weight());
        binding.drawerList.addView(profile);
        
        for (final String[] m : Registry.drawerItems()) {          // {id, title, icon}
            LinearLayout row = Ui.box(this, true);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
            if (m[0].equals("dashboard")) row.setBackground(Ui.round(0xFFEEECFF, Ui.dp(this, 16)));
            
            ImageView i2 = new ImageView(this); 
            Ui.icon(i2, m[2]);
            row.addView(i2, Ui.lp(Ui.dp(this, 32), Ui.dp(this, 32)));
            
            TextView t = Ui.text(this, m[1], 13, Ui.INK, "bold"); 
            t.setPadding(Ui.dp(this, 12), 0, 0, 0);
            row.addView(t);
            
            row.setOnClickListener(v -> {
                binding.drawerLayout.closeDrawers();
                if (!m[0].equals("dashboard")) viewModel.showToast("Coming soon");
            });
            binding.drawerList.addView(row, Ui.lp(-1, -2));
        }
        
        TextView out = Ui.text(this, "Logout / Switch portal", 12, Ui.BRAND, "extrabold");
        out.setGravity(Gravity.CENTER);
        out.setBackground(Ui.round(0xFFEEECFF, Ui.dp(this, 16)));
        out.setOnClickListener(v -> {
            Session.loggedIn = false;
            Intent intent = new Intent(this, AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        LinearLayout.LayoutParams lp = Ui.lp(-1, Ui.dp(this, 48)); 
        lp.topMargin = Ui.dp(this, 14);
        binding.drawerList.addView(out, lp);
    }

    public void navigate(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
