package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ConnectionActivity extends AppCompatActivity {
    private TextView GoRegister;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connection);

        GoRegister=findViewById(R.id.tvGoRegister);

        GoRegister.setOnClickListener((v->{
            startActivity((new Intent(this, RegisterActivity.class)));
        }));
    }
}