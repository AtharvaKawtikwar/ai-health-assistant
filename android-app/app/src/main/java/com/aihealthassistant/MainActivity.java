package com.aihealthassistant;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.aihealthassistant.data.repository.ProfileRepository;
import com.aihealthassistant.databinding.ActivityMainBinding;
import com.aihealthassistant.ui.auth.LoginActivity;
import com.aihealthassistant.ui.dashboard.DashboardFragment;
import com.aihealthassistant.ui.profile.ProfileSetupActivity;
import com.aihealthassistant.ui.progress.ProgressFragment;
import com.aihealthassistant.util.SessionManager;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private final SessionManager sessionManager = SessionManager.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.topAppBar);

        binding.bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.menu_dashboard) {
                    switchFragment(new DashboardFragment());
                    return true;
                }
                if (item.getItemId() == R.id.menu_progress) {
                    switchFragment(new ProgressFragment());
                    return true;
                }
                return false;
            }
        });

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.menu_dashboard);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        ensureProfileExists();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_actions_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileSetupActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            sessionManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }

    private void ensureProfileExists() {
        ProfileRepository repository = new ProfileRepository();
        repository.fetchProfile(new ProfileRepository.ProfileCallback() {
            @Override
            public void onSuccess(boolean exists) {
                if (!exists) {
                    startActivity(new Intent(MainActivity.this, ProfileSetupActivity.class));
                }
            }

            @Override
            public void onError(String message) {
                if (sessionManager.getAccessToken() == null) {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                }
            }
        });
    }
}

