package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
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
