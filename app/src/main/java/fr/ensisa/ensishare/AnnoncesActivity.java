package fr.ensisa.ensishare;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;

public class AnnoncesActivity extends BaseNavigationActivity {

    private TextView filterAll;
    private TextView filterTutorat;
    private TextView filterRessources;
    private TextView filterStages;
    private TextView filterOption;

    private EditText searchAnnonces;

    private RecyclerView rvPublications;

    private FirebaseFirestore db;

    private ArrayList<Publication> publications;
    private ArrayList<Publication> publicationsFiltrees;

    private PublicationAdapter adapter;

    private ActivityResultLauncher<Intent> filterLauncher;

    private String categorieActuelle = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);

        filterAll = findViewById(R.id.filterAll);
        filterTutorat = findViewById(R.id.filterTutorat);
        filterRessources = findViewById(R.id.filterRessources);
        filterStages = findViewById(R.id.filterStages);
        filterOption = findViewById(R.id.filterOption);

        searchAnnonces = findViewById(R.id.searchAnnonces);

        rvPublications = findViewById(R.id.rvPublications);

        db = FirebaseFirestore.getInstance();

        publications = new ArrayList<>();
        publicationsFiltrees = new ArrayList<>();

        adapter = new PublicationAdapter(publicationsFiltrees);

        rvPublications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvPublications.setAdapter(adapter);

        filterAll.setOnClickListener(v -> showCategory("all"));
        filterTutorat.setOnClickListener(v -> showCategory("tutorat"));
        filterRessources.setOnClickListener(v -> showCategory("ressources"));
        filterStages.setOnClickListener(v -> showCategory("stages"));

        searchAnnonces.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filtrerPublications();
            }
        });

        filterLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Intent data = result.getData();

                        String year =
                                data.getStringExtra("FILTER_YEAR");

                        String filiere =
                                data.getStringExtra("FILTER_FILIERE");
                        filterActivation(year,filiere);
                    }
                });

        filterOption.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            AnnoncesActivity.this,
                            FilterActivity.class
                    );

            filterLauncher.launch(intent);
        });

        chargerPublications();
    }

    private void chargerPublications() {

        db.collection("publications")
                .get()
                .addOnSuccessListener(documents -> {

                    publications.clear();

                    for (DocumentSnapshot document : documents) {

                        Publication publication =
                                document.toObject(
                                        Publication.class
                                );

                        if (publication == null)
                            continue;

                        publication.setId(
                                document.getId()
                        );

                        publications.add(
                                publication
                        );
                    }

                    filtrerPublications();
                });
    }

    private void filtrerPublications() {

        String recherche =
                searchAnnonces.getText()
                        .toString()
                        .trim()
                        .toLowerCase();

        publicationsFiltrees.clear();

        for (Publication publication : publications) {

            boolean correspondRecherche = true;

            String titre =
                    publication.getTitre();

            String description =
                    publication.getDescription();

            if (!recherche.isEmpty()) {

                correspondRecherche =
                        (titre != null
                                && titre.toLowerCase()
                                .contains(recherche))
                                ||
                                (description != null
                                        && description.toLowerCase()
                                        .contains(recherche));
            }

            boolean correspondCategorie = true;

            if (!categorieActuelle.equals("all")) {

                String categorie =
                        publication.getType();

                correspondCategorie =
                        categorie != null
                                && categorie.equalsIgnoreCase(
                                categorieActuelle
                        );
            }

            if (correspondRecherche
                    && correspondCategorie) {

                publicationsFiltrees.add(
                        publication
                );
            }
        }

        adapter.notifyDataSetChanged();
    }
    private void filterActivation(String year, String filiere) {


        String year1=year.toLowerCase();
        String filiere1=filiere.toLowerCase();

        for (Publication publication : publications) {

            boolean correspondRecherche = true;

            String year_goal =
                    publication.getAnnee();
            if (year_goal==null){
                year_goal="none";
            }

            String filiere_goal =
                    publication.getFiliere();
            if (filiere_goal==null){
                filiere_goal="none";
            }

            if(!year1.equals(filiere1)){
                if (year1.equals("toutes")) {
                    correspondRecherche =
                            (filiere_goal.toLowerCase()
                                    .contains(filiere1))
                    ;

                }
                else if(filiere1.equals("toutes")) {

                    correspondRecherche =
                            (year_goal.toLowerCase()
                                    .contains(year1))
                    ;
                }
                else{
                    correspondRecherche =
                            (year_goal.toLowerCase()
                                    .contains(year1))
                                    &&
                                    (filiere_goal.toLowerCase()
                                            .contains(filiere1));

                }

            }
            else  {
                correspondRecherche =true;
            }

            if (!correspondRecherche && publicationsFiltrees.contains(publication)) {

                publicationsFiltrees.remove(
                        publication
                );
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void showCategory(String category) {

        categorieActuelle = category;

        updateFilterStyle(
                filterAll,
                category.equals("all")
        );

        updateFilterStyle(
                filterTutorat,
                category.equals("tutorat")
        );

        updateFilterStyle(
                filterRessources,
                category.equals("ressources")
        );

        updateFilterStyle(
                filterStages,
                category.equals("stages")
        );

        filtrerPublications();
    }

    private void updateFilterStyle(
            TextView filter,
            boolean selected
    ) {

        filter.setBackgroundResource(
                selected
                        ? R.drawable.bg_filter_option_selected
                        : R.drawable.bg_filter_option
        );

        filter.setTextColor(
                selected
                        ? Color.WHITE
                        : ContextCompat.getColor(
                        this,
                        R.color.accentText
                )
        );
    }
}