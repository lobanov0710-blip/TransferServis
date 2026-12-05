package ru.transferservis.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class MainActivity
        extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {
        // Используем системный экран запуска без искусственной задержки.
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_main
        );

        bottomNavigationView =
                findViewById(
                        R.id.bottomNavigation
                );

        splashScreen.setOnExitAnimationListener(splash ->
                splash.getView().animate()
                        .alpha(0f)
                        .setDuration(180)
                        .withEndAction(splash::remove)
                        .start());

        applySystemBarInsets();
        configureNavigation();
    }

    private void applySystemBarInsets() {
        // targetSdk 35+: content draws edge-to-edge. Keep the navigation host,
        // bottom bar, and form titles clear of status/navigation bar regions.
        View mainRoot = findViewById(R.id.mainRoot);
        ViewCompat.setOnApplyWindowInsetsListener(mainRoot, (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(mainRoot);
    }

    private void configureNavigation() {

        NavHostFragment navHostFragment =
                (NavHostFragment)
                        getSupportFragmentManager()
                                .findFragmentById(
                                        R.id.navHostFragment
                                );

        if (navHostFragment == null) {
            return;
        }

        NavController navController =
                navHostFragment
                        .getNavController();

        NavigationUI.setupWithNavController(
                bottomNavigationView,
                navController
        );

        View navigationActions = findViewById(R.id.navigationActions);
        findViewById(R.id.quickActionsButton).setOnClickListener(anchor ->
                showQuickActions(anchor, navController));

        navController.addOnDestinationChangedListener(
                (
                        controller,
                        destination,
                        arguments
                ) -> {

                    int destinationId =
                            destination.getId();

                    boolean showBottomNavigation =
                            destinationId
                                    == R.id.homeFragment
                                    || destinationId
                                    == R.id.historyFragment
                                    || destinationId
                                    == R.id.profileFragment;

                    navigationActions.setVisibility(
                            showBottomNavigation
                                    ? View.VISIBLE
                                    : View.GONE
                    );
                }
        );
    }

    private void showQuickActions(View anchor, NavController navController) {
        PopupMenu menu = new PopupMenu(this, anchor, Gravity.END);
        menu.getMenu().add(0, R.id.homeFragment, 0, R.string.quote_screen_title);
        menu.getMenu().add(0, R.id.favoritesFragment, 1, R.string.favorites_title);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.homeFragment) {
                bottomNavigationView.setSelectedItemId(R.id.homeFragment);
            } else {
                navController.navigate(R.id.favoritesFragment);
            }
            return true;
        });
        menu.show();
    }
}
