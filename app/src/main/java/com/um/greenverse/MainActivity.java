package com.um.greenverse;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.um.greenverse.core.SessionManager;
import com.um.greenverse.module0_auth.LoginFragment;
import com.um.greenverse.module0_auth.ProfileFragment;
import com.um.greenverse.module1_explore.ExploreFragment;
import com.um.greenverse.module2_ecowatch.EcoWatchFragment;
import com.um.greenverse.module3_ecoconnect.EcoConnectFragment;
import com.um.greenverse.module4_ecorank.EcoRankFragment;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        updateDrawerGreeting();

        // Add the hamburger icon to the left of the shared toolbar
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                android.R.string.ok,
                android.R.string.cancel
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white, getTheme()));
        toggle.syncState();

        if (savedInstanceState == null) {
            if (new SessionManager(this).isLoggedIn()) {
                loadFragment(new ExploreFragment());
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("EcoExplore");
                bottomNavigationView.setSelectedItemId(R.id.nav_explore);
                navigationView.setCheckedItem(R.id.nav_explore);
            } else {
                loadFragment(new LoginFragment());
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("Login");
                bottomNavigationView.setSelectedItemId(R.id.nav_profile);
                navigationView.setCheckedItem(R.id.nav_profile);
            }
        }

        // Bottom nav clicks
        bottomNavigationView.setOnItemSelectedListener(item -> navigateToTab(item.getItemId()));

        // Hamburger drawer clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            bottomNavigationView.setSelectedItemId(id);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private boolean navigateToTab(int id) {
        Fragment selectedFragment = null;

        if (id == R.id.nav_explore) {
            selectedFragment = new ExploreFragment();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("EcoExplore");
        } else if (id == R.id.nav_ecowatch) {
            selectedFragment = new EcoWatchFragment();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("EcoWatch");
        } else if (id == R.id.nav_ecoconnect) {
            selectedFragment = new EcoConnectFragment();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("EcoConnect");
        } else if (id == R.id.nav_ecorank) {
            selectedFragment = new EcoRankFragment();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("EcoRank");
        } else if (id == R.id.nav_profile) {
            if (new SessionManager(this).isLoggedIn()) {
                selectedFragment = new ProfileFragment();
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("Profile");
            } else {
                selectedFragment = new LoginFragment();
                if (getSupportActionBar() != null) getSupportActionBar().setTitle("Login");
            }
        }

        if (selectedFragment != null) {
            navigationView.setCheckedItem(id);
            loadFragment(selectedFragment);
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void updateDrawerGreeting() {
        View headerView = navigationView.getHeaderView(0);
        TextView tvGreeting = headerView.findViewById(R.id.tv_nav_header_greeting);

        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            String userName = session.getUserName();
            if (userName != null && !userName.trim().isEmpty()) {
                tvGreeting.setText("Hi, " + userName.trim() + "!");
                return;
            }
        }
        tvGreeting.setText("Hi, User!");
    }
}