package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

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

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        if (btnExprimerBesoin != null) {
            btnExprimerBesoin.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    TutoratActivity.this,
                                    ExprimerBesoinActivity.class
                            )
                    )
            );
        }

        if (btnProposerAide != null) {
            btnProposerAide.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    TutoratActivity.this,
                                    ProposerAideActivity.class
                            )
                    )
            );
        }
    }
}