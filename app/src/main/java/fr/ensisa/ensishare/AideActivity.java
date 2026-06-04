package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aide);

        TextView tvBack = findViewById(R.id.tvBack);

        tvBack.setOnClickListener(v -> {
            finish();
        });

            /*
        TextView tvCpb = findViewById(R.id.titleCPB);

        tvCpb.setOnClickListener(v -> {
            startActivity(new Intent(this, PublicationActivity.class));
        });
        */
    }
}