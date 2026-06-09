package fr.ensisa.ensishare;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class Category2Activity extends BaseNavigationActivity {

    public static final String EXTRA_YEAR = "CATEGORY_YEAR";
    public static final String EXTRA_FILIERE = "CATEGORY_FILIERE";

    private TextView[] yearButtons;
    private TextView[] filiereButtons;
    private String selectedYear="none";
    private String selectedFiliere="none" ;
    private TextView etFiliereCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        etFiliereCategory=findViewById(R.id.etFiliereCategory);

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
                selectButton(buttons, selectedButton,1);

                if (yearGroup) {
                    selectedYear = selectedButton.getText().toString();
                } else {
                    selectedFiliere = selectedButton.getText().toString();
                }
            });
        }
    }

    @SuppressLint("ResourceAsColor")
    private void selectButton(TextView[] buttons, TextView selectedButton, int x) {
        if(x==1) {
            for (TextView button : buttons) {
                boolean selected = button == selectedButton;
                button.setBackgroundResource(
                        selected ? R.drawable.bg_filter_chip_selected : R.drawable.bg_filter_chip
                );
                button.setTextColor(selected
                        ? Color.WHITE
                        : ContextCompat.getColor(this, R.color.accentText));
                if (selected && (button.getText().toString().equals("1A")
                        || button.getText().toString().equals("2A")|| button.getText().toString().equals("3A"))) {
                    for (TextView filbutton : filiereButtons) {
                        filbutton.setEnabled(true);
                        //background en gris
                        filbutton.setTextColor( ContextCompat.getColor(this, R.color.accentText));//qu'importe mais visible
                        etFiliereCategory.setTextColor(ContextCompat.getColor(this,R.color.black));//en gris

                        resetFilters(3);
                    }
                }
                else if (selected && (button.getText().toString().equals("CPB1")
                        || button.getText().toString().equals("CPB2"))) {

                    resetFilters(3);
                    for (TextView filbutton : filiereButtons) {
                        filbutton.setEnabled(false);
                        filbutton.setTextColor(R.color.backgroundColor);//couleurs habituelle
                        etFiliereCategory.setTextColor(R.color.backgroundColor);//couleur habituelle

                    }
                }

            }

        }else if (x==0){
            etFiliereCategory.setTextColor(ContextCompat.getColor(this,R.color.black));
            for (TextView button : buttons) {
                boolean selected = button == selectedButton;
                button.setEnabled(true);
                button.setBackgroundResource( R.drawable.bg_filter_chip
                );
                button.setTextColor(
                        ContextCompat.getColor(this, R.color.accentText));
            }
        }else if(x==3){
            etFiliereCategory.setTextColor(ContextCompat.getColor(this,R.color.black));
            for (TextView button : buttons) {
                boolean selected = button == selectedButton;
                button.setBackgroundResource( R.drawable.bg_filter_chip
                );
                button.setTextColor(
                        ContextCompat.getColor(this, R.color.accentText));
            }
        }
    }

    private void resetFilters(int y) {
        if (y == 0 || y == 2) {
            selectedYear = "none";
            selectButton(yearButtons, yearButtons[0], 0);
        }

        if (y == 1 || y == 0) {
            selectedFiliere = "none";
            selectButton(filiereButtons, filiereButtons[0], 0);
        }
        if (y == 3) {
            selectedFiliere = "none";
            selectButton(filiereButtons, filiereButtons[0], 3);
        }

    }

    private void applyFilters() {
        Intent result = new Intent();
        result.putExtra(EXTRA_YEAR, selectedYear);
        result.putExtra(EXTRA_FILIERE, selectedFiliere);
        setResult(RESULT_OK, result);
        finish();
    }
}
