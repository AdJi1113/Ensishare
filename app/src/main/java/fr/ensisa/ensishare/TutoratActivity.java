package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TutoratActivity extends BaseNavigationActivity {

    private TextView tvBack;
    private Button btnExprimerBesoin;
    private Button btnProposerAide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tutorat);

        tvBack = findViewById(R.id.tvBack);
        btnExprimerBesoin = findViewById(R.id.btnExprimerBesoin);
        btnProposerAide = findViewById(R.id.btnProposerAide);

        tvBack.setOnClickListener(v -> finish());

        btnExprimerBesoin.setOnClickListener(v -> {
            Intent intent = new Intent(TutoratActivity.this, ExprimerBesoinActivity.class);
            startActivity(intent);
        });

        btnProposerAide.setOnClickListener(v -> {
            Intent intent = new Intent(TutoratActivity.this, ProposerAideActivity.class);
            startActivity(intent);
        });
    }
}
