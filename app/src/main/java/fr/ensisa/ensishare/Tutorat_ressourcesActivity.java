package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class Tutorat_ressourcesActivity extends BaseNavigationActivity {

    private TextView tvBack;
    private Button btnTutorat;
    private Button btnRessources;
    private Button btnStage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tutorat_ressources);

        tvBack = findViewById(R.id.tvBack);
        btnTutorat = findViewById(R.id.btnTutorat);
        btnRessources = findViewById(R.id.btnPartageRessources);
        btnStage = findViewById(R.id.btnStage);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        if (btnTutorat != null) {
            btnTutorat.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    Tutorat_ressourcesActivity.this,
                                    TutoratActivity.class
                            )
                    )
            );
        }

        if (btnRessources != null) {
            btnRessources.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    Tutorat_ressourcesActivity.this,
                                    PublicationActivity.class
                            )
                    )
            );
        }

        if (btnStage != null) {
            btnStage.setOnClickListener(v ->
                    startActivity(
                            new Intent(
                                    Tutorat_ressourcesActivity.this,
                                    PublicationActivity.class
                            )
                    )
            );
        }
    }
}