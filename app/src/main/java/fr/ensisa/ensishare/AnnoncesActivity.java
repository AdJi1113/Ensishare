package fr.ensisa.ensishare;

import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AnnoncesActivity extends AppCompatActivity {

    private TextView filterAll;
    private TextView filterTutorat;
    private TextView filterRessources;
    private TextView filterStages;
    private View cardTutorat;
    private View cardRessource;
    private View cardStage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);

        filterAll = findViewById(R.id.filterAll);
        filterTutorat = findViewById(R.id.filterTutorat);
        filterRessources = findViewById(R.id.filterRessources);
        filterStages = findViewById(R.id.filterStages);

        cardTutorat = findViewById(R.id.cardTutorat);
        cardRessource = findViewById(R.id.cardRessource);
        cardStage = findViewById(R.id.cardStage);

        filterAll.setOnClickListener(v -> showCategory("all"));
        filterTutorat.setOnClickListener(v -> showCategory("tutorat"));
        filterRessources.setOnClickListener(v -> showCategory("ressources"));
        filterStages.setOnClickListener(v -> showCategory("stages"));
    }

    private void showCategory(String category) {
        cardTutorat.setVisibility(category.equals("all") || category.equals("tutorat") ? View.VISIBLE : View.GONE);
        cardRessource.setVisibility(category.equals("all") || category.equals("ressources") ? View.VISIBLE : View.GONE);
        cardStage.setVisibility(category.equals("all") || category.equals("stages") ? View.VISIBLE : View.GONE);

        updateFilterStyle(filterAll, category.equals("all"));
        updateFilterStyle(filterTutorat, category.equals("tutorat"));
        updateFilterStyle(filterRessources, category.equals("ressources"));
        updateFilterStyle(filterStages, category.equals("stages"));
    }

    private void updateFilterStyle(TextView filter, boolean selected) {
        filter.setBackgroundResource(selected ? R.drawable.bg_filter_option_selected : R.drawable.bg_filter_option);
        filter.setTextColor(selected ? Color.WHITE : Color.parseColor("#5B4FCF"));
    }
}
