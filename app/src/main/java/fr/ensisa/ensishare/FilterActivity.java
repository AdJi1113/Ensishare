package fr.ensisa.ensishare;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class FilterActivity extends BaseNavigationActivity {

    public static final String EXTRA_YEAR = "FILTER_YEAR";
    public static final String EXTRA_FILIERE = "FILTER_FILIERE";

    private TextView[] yearButtons;
    private TextView[] filiereButtons;
    private String selectedYear = "Toutes";
    private String selectedFiliere = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        yearButtons = new TextView[]{
                findViewById(R.id.yearAll),
                findViewById(R.id.year1Cpb),
                findViewById(R.id.year2Cpb),
                findViewById(R.id.year1A),
                findViewById(R.id.year2A),
                findViewById(R.id.year3A)
        };

        filiereButtons = new TextView[]{
                findViewById(R.id.filiereAll),
                findViewById(R.id.filiereAse),
                findViewById(R.id.filiereIr),
                findViewById(R.id.filiereMeca),
                findViewById(R.id.filiereTf),
                findViewById(R.id.filiereGi)
        };

        setupChoices(yearButtons, true);
        setupChoices(filiereButtons, false);

        findViewById(R.id.btnCloseFilter).setOnClickListener(v -> finish());
        findViewById(R.id.btnResetFilter).setOnClickListener(v -> resetFilters());
        findViewById(R.id.btnApplyFilter).setOnClickListener(v -> applyFilters());
    }

    private void setupChoices(TextView[] buttons, boolean yearGroup) {
        for (TextView button : buttons) {
            button.setOnClickListener(v -> {
                TextView selectedButton = (TextView) v;
                selectButton(buttons, selectedButton);

                if (yearGroup) {
                    selectedYear = selectedButton.getText().toString();
                } else {
                    selectedFiliere = selectedButton.getText().toString();
                }
            });
        }
    }

    private void selectButton(TextView[] buttons, TextView selectedButton) {
        for (TextView button : buttons) {
            boolean selected = button == selectedButton;
            button.setBackgroundResource(
                    selected ? R.drawable.bg_filter_chip_selected : R.drawable.bg_filter_chip
            );
            button.setTextColor(selected
                    ? Color.WHITE
                    : ContextCompat.getColor(this, R.color.accentText));
        }
    }

    private void resetFilters() {
        selectedYear = "Toutes";
        selectedFiliere = "Toutes";
        selectButton(yearButtons, yearButtons[0]);
        selectButton(filiereButtons, filiereButtons[0]);
    }

    private void applyFilters() {
        Intent result = new Intent();
        result.putExtra(EXTRA_YEAR, selectedYear);
        result.putExtra(EXTRA_FILIERE, selectedFiliere);
        setResult(RESULT_OK, result);
        finish();
    }
}
