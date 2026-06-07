package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CpbActivity extends BaseNavigationActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cpb);

        TextView tvBack = findViewById(R.id.tvBack);

        tvBack.setOnClickListener(v -> {
            finish();
        });
    }
}
