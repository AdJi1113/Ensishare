package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import fr.ensisa.ensishare.R;

public class ProposerAideActivity extends BaseNavigationActivity {

    private TextView tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.proposer_aide);

        tvBack = findViewById(R.id.tvBack);

        tvBack.setOnClickListener(v -> finish());
    }
}
