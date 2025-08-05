package com.example.bunkmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        WindowCompat.setDecorFitsSystemWindows(window, false);  // <--- KEY LINE

        // Optional: if you want dark status bar icons
        controller.setAppearanceLightStatusBars(true);
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        if(user!=null){
            user.reload().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    FirebaseUser reloadedUser=FirebaseAuth.getInstance().getCurrentUser();
                    if(!task.isSuccessful()||reloadedUser==null){
                        redirectToLogin();
                    }else{
                        initMainUi(savedInstanceState);
                    }
                }
            });
        }else{
            redirectToLogin();
        }

    }
    private void redirectToLogin(){
        Intent intent = new Intent(MainActivity.this, Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void initMainUi(Bundle savedInstanceState) {
        setContentView(R.layout.activity_main);
        // Initialize BottomNavigationView
        BottomNavigationView bottomNav = findViewById(R.id.navbar);

        // Load DashboardFragment by default
        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        // Handle Bottom Navigation Item Clicks
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.dashboard) {
                loadFragment(new DashboardFragment());
                return true;
            } else if (itemId == R.id.subjectsList) {
                loadFragment(new SubjectsFragment());
                return true;
            } else if (itemId == R.id.stats) {

                return false;
            } else if (itemId == R.id.profile) {
                loadFragment(new userProfileFragment());
                return true;
            }

            return false;
        });
    }
        private void loadFragment(Fragment fragment) {
            getSupportFragmentManager().beginTransaction().replace(R.id.frame, fragment).commit();
        }
}



