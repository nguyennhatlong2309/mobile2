package com.example.myproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myproject.ui.calendar.CalendarFragment;
import com.example.myproject.ui.focus.FocusFragment;
import com.example.myproject.ui.index.IndexFragment;
import com.example.myproject.ui.input.InputDialog;
import com.example.myproject.ui.profile.ProfileFragment;
import com.google.android.material.bottomappbar.BottomAppBar;

public class MainActivity extends AppCompatActivity {
    private Fragment fragmentIndex = new IndexFragment();
    private Fragment fragmentCalendar = new CalendarFragment();
    private Fragment fragmentFocus = new FocusFragment();
    private Fragment fragmentProfile = new ProfileFragment();
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = SessionManager.getInstance(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        activeFragment = fragmentIndex;

        getSupportFragmentManager().beginTransaction()
                .add(R.id.displayMain, fragmentProfile, "pageProfile").hide(fragmentProfile)
                .add(R.id.displayMain, fragmentFocus, "pageFocus").hide(fragmentFocus)
                .add(R.id.displayMain, fragmentCalendar, "pageCalendar").hide(fragmentCalendar)
                .add(R.id.displayMain, fragmentIndex, "pageIndex")
                .commit();

        findViewById(R.id.btnMenuIndex).setOnClickListener(v -> switchFragment(fragmentIndex));
        findViewById(R.id.btnMenuCalendar).setOnClickListener(v -> switchFragment(fragmentCalendar));
        findViewById(R.id.btnMenufocus).setOnClickListener(v -> switchFragment(fragmentFocus));
        findViewById(R.id.btnMenuProfile).setOnClickListener(v -> switchFragment(fragmentProfile));

        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            InputDialog inputDialog = new InputDialog();
            inputDialog.show(getSupportFragmentManager(), "InputDialogTag");
        });
    }

    private void switchFragment(Fragment target) {
        if (activeFragment == target) return;
        getSupportFragmentManager().beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit();
        activeFragment = target;
    }
}
