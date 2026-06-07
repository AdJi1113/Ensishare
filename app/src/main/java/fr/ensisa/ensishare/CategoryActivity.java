package fr.ensisa.ensishare;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class CategoryActivity extends BaseNavigationActivity {

    public static final String EXTRA_YEAR = "CATEGORY_YEAR";
    public static final String EXTRA_FILIERE = "CATEGORY_FILIERE";

    private TextView[] yearButtons;
    private TextView[] filiereButtons;
    private ArrayList<String> selectedYear = new ArrayList<String>();
    private ArrayList<String> selectedFiliere = new ArrayList<String>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        yearButtons = new TextView[]{
                findViewById(R.id.year1Cpb),
                findViewById(R.id.year2Cpb),
                findViewById(R.id.year1A),
                findViewById(R.id.year2A),
                findViewById(R.id.year3A)
        };

        filiereButtons = new TextView[]{
                findViewById(R.id.filiereAse),
                findViewById(R.id.filiereIr),
                findViewById(R.id.filiereMeca),
                findViewById(R.id.filiereTf),
                findViewById(R.id.filiereGi)
        };

        setupChoices(yearButtons, true);
        setupChoices(filiereButtons, false);

        findViewById(R.id.btnCloseFilter).setOnClickListener(v -> finish());
        findViewById(R.id.btnResetFilter).setOnClickListener(v -> resetFilters(0));
        findViewById(R.id.btnApplyFilter).setOnClickListener(v -> applyFilters());
    }

    private void setupChoices(TextView[] buttons, boolean yearGroup) {
        for (TextView button : buttons) {
            button.setOnClickListener(v -> {
                TextView selectedButton = (TextView) v;

                if (yearGroup) {
                    selectButton(buttons, selectedButton,0);
                } else {
                    selectButton(buttons, selectedButton,1);
                }
            });
        }
    }

    private void selectButton(TextView[] buttons, TextView selectedButton,int x) {
        if(x==0){
            for (TextView button : buttons) {
                boolean selected = button == selectedButton;
                boolean exists =selectedYear.contains(selectedButton.getText().toString());

                    if (selected) {
                        button.setBackgroundResource(
                                !exists ? R.drawable.bg_filter_chip_selected : R.drawable.bg_filter_chip
                        );
                        button.setTextColor(!exists
                                ? Color.WHITE
                                : ContextCompat.getColor(this, R.color.accentText));
                        if (!exists) {
                            selectedYear.add(button.getText().toString());
                        } else {
                            selectedYear.remove(button.getText().toString());
                        }


                    }


            }
        }
        if(x==2){
            for (TextView button : buttons) {
                button.setBackgroundResource(
                        R.drawable.bg_filter_chip
                );
                button.setTextColor(ContextCompat.getColor(this, R.color.accentText));
            }
        }
        if(x==1){
            for (TextView button : buttons) {
                boolean selected = button == selectedButton;
                boolean exists =selectedFiliere.contains(selectedButton.getText().toString());
                    if (selected) {
                        button.setBackgroundResource(
                                !exists ? R.drawable.bg_filter_chip_selected : R.drawable.bg_filter_chip
                        );
                        button.setTextColor(!exists
                                ? Color.WHITE
                                : ContextCompat.getColor(this, R.color.accentText));
                        if(!exists){
                            selectedFiliere.add(button.getText().toString());
                        }
                        else{
                            selectedFiliere.remove(button.getText().toString());
                        }
                    }


            }
        }

    }

    private void resetFilters(int x) {

            selectedYear.clear();
            selectButton(yearButtons, yearButtons[2],2);


            selectedFiliere.clear();

            selectButton(filiereButtons, filiereButtons[2],2);



    }

    private void applyFilters() {
        Intent result = new Intent();
        result.putExtra(EXTRA_YEAR, selectedYear);
        result.putExtra(EXTRA_FILIERE, selectedFiliere);
        setResult(RESULT_OK, result);
        finish();
    }
}
