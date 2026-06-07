package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class AnnoncesActivity extends BaseNavigationActivity {

    private TextView filterAll;
    private TextView filterTutorat;
    private TextView filterRessources;
    private TextView filterStages;
    private View cardTutorat;
    private View cardRessource;
    private View cardStage;
    private TextView filterOption;
    private EditText searchAnnonces;
    private ActivityResultLauncher<Intent> filter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);

        filterAll = findViewById(R.id.filterAll);
        filterTutorat = findViewById(R.id.filterTutorat);
        filterRessources = findViewById(R.id.filterRessources);
        filterStages = findViewById(R.id.filterStages);
        filterOption=findViewById(R.id.filterOption);
        cardTutorat = findViewById(R.id.cardTutorat);
        cardRessource = findViewById(R.id.cardRessource);
        cardStage = findViewById(R.id.cardStage);
        searchAnnonces=findViewById(R.id.searchAnnonces);

        filterAll.setOnClickListener(v -> showCategory("all"));
        filterTutorat.setOnClickListener(v -> showCategory("tutorat"));
        filterRessources.setOnClickListener(v -> showCategory("ressources"));
        filterStages.setOnClickListener(v -> showCategory("stages"));

        searchAnnonces.setText("bob");
        filter= registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null) {

                        Intent data = result.getData();

                        String year =
                                data.getStringExtra("FILTER_YEAR");

                        String filiere =
                                data.getStringExtra("FILTER_FILIERE");
                        //test pour afficher les filtres dans la barre de recherche
                        searchAnnonces.setText(year+"/"+filiere);
                        /* year et filiere revoient les résultats du filtre
                        reste à implémenter le filtrage avec la récupération des publications*/
                    }
                });
        filterOption.setOnClickListener(v -> {
            Intent intent = new Intent(this, FilterActivity.class);
            filter.launch(intent);
        });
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
        filter.setTextColor(selected
                ? Color.WHITE
                : ContextCompat.getColor(this, R.color.accentText));
    }
}
