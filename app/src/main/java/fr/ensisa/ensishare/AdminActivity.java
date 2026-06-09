package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class AdminActivity extends BaseNavigationActivity {

    private Button btnVoirAnnonces;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        btnVoirAnnonces =
                findViewById(R.id.btnVoirAnnonces);

        btnVoirAnnonces.setOnClickListener(v ->
                startActivity(
                        new Intent(
                                AdminActivity.this,
                                AdminPublicationsActivity.class
                        )
                )
        );
    }
}