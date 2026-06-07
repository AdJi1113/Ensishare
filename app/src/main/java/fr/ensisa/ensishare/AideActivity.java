package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class AideActivity extends BaseNavigationActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aide);

        TextView tvBack = findViewById(R.id.tvBack);

        tvBack.setOnClickListener(v -> {
            finish();
        });

        MaterialCardView cardCpb = findViewById(R.id.cardCPB);

        cardCpb.setOnClickListener(v -> {
            startActivity(new Intent(this, CpbActivity.class));
        });

    }
}
