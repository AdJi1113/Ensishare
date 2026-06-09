package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onStart() {
        super.onStart();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            startActivity(new Intent(this, AnnoncesActivity.class));
            finish();
        }
    }

    protected void onCreate(Bundle savedInstanceState) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        findViewById(R.id.btnWelcomeActualites).setOnClickListener(v ->
                startActivity(new Intent(this, ActualitesActivity.class))
        );
        findViewById(R.id.btnWelcomeLogin).setOnClickListener(v ->
                startActivity(new Intent(this, ConnectionActivity.class))
        );
        findViewById(R.id.btnWelcomeRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }
}
