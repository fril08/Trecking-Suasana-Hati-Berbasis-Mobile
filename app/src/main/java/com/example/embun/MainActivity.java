package com.example.embun;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.embun.ui.entry.EntryEditorActivity;
import com.example.embun.ui.onboarding.OnboardingActivity;
import com.example.embun.util.PrefsHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_EDITOR_ON_LAUNCH = "open_editor_on_launch";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // First-launch routing: redirect to onboarding before we wire UI.
        if (!PrefsHelper.isOnboardingCompleted(this)) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_main);
        NavController navController = navHost.getNavController();
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        // Custom listener so we can cross-fade between tabs instead of using
        // Android's default abrupt fragment swap.
        NavOptions navOptions = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(navController.getGraph().getStartDestinationId(), false, true)
                .setEnterAnim(R.anim.embun_fragment_enter)
                .setExitAnim(R.anim.embun_fragment_exit)
                .setPopEnterAnim(R.anim.embun_fragment_enter)
                .setPopExitAnim(R.anim.embun_fragment_exit)
                .build();
        bottomNav.setOnItemSelectedListener(item -> {
            try {
                navController.navigate(item.getItemId(), null, navOptions);
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        });
        // Keep the selected tab in sync if back-stack causes destination change.
        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            android.view.MenuItem item = bottomNav.getMenu().findItem(destination.getId());
            if (item != null && !item.isChecked()) item.setChecked(true);
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fab_catat);
        fab.setOnClickListener(v ->
                startActivity(EntryEditorActivity.createIntent(this, null)));

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.dest_timeline) {
                fab.show();
            } else {
                fab.hide();
            }
        });

        if (savedInstanceState == null
                && getIntent().getBooleanExtra(EXTRA_OPEN_EDITOR_ON_LAUNCH, false)) {
            getIntent().removeExtra(EXTRA_OPEN_EDITOR_ON_LAUNCH);
            startActivity(EntryEditorActivity.createIntent(this, null));
        }
    }
}
