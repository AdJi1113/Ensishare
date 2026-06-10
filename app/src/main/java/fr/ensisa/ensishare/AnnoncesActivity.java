package fr.ensisa.ensishare;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;
import androidx.annotation.NonNull;

public class AnnoncesActivity extends BaseNavigationActivity {

    private TextView filterAll;
    private TextView filterTutorat;
    private TextView filterRessources;
    private TextView filterStages;
    private TextView filterOption;
    private TextView tvUserName;
    private TextView tvUserInitials;

    private EditText searchAnnonces;

    private RecyclerView rvPublications;

    private FirebaseFirestore db;

    private ArrayList<Publication> publications;
    private ArrayList<Publication> publicationsFiltrees;

    private PublicationAdapter adapter;

    private TextView tvCountAnnonces;
    private TextView tvCountTutorat;
    private TextView tvCountStages;

    private ActivityResultLauncher<Intent> filterLauncher;

    private String categorieActuelle = "all";

    private int nbAffichees = 10;
    private TextView btnChargerPlus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);

        filterAll = findViewById(R.id.filterAll);
        filterTutorat = findViewById(R.id.filterTutorat);
        filterRessources = findViewById(R.id.filterRessources);
        filterStages = findViewById(R.id.filterStages);
        filterOption = findViewById(R.id.filterOption);
        tvUserName = findViewById(R.id.tvAnnoncesTitle);
        tvUserInitials = findViewById(R.id.tvAnnoncesInitials);

        searchAnnonces = findViewById(R.id.searchAnnonces);

        rvPublications = findViewById(R.id.rvPublications);

        tvCountAnnonces = findViewById(R.id.tvCountAnnonces);
        tvCountTutorat = findViewById(R.id.tvCountTutorat);
        tvCountStages = findViewById(R.id.tvCountStages);

        db = FirebaseFirestore.getInstance();
        restaurerUtilisateurEnCache();
        chargerUtilisateur();

        publications = new ArrayList<>();
        publicationsFiltrees = new ArrayList<>();

        adapter = new PublicationAdapter(publicationsFiltrees);

        FirebaseUser currentUser =
                FirebaseAuth.getInstance()
                        .getCurrentUser();

        if(currentUser != null){

            db.collection("users")
                    .document(currentUser.getEmail())
                    .get()
                    .addOnSuccessListener(document -> {

                        Boolean isAdmin =
                                document.getBoolean("isAdmin");

                        if(Boolean.TRUE.equals(isAdmin)){

                            adapter.setAdminMode(true);

                            adapter.setOnDeleteClickListener(
                                    publication -> {

                                        db.collection("publications")
                                                .document(
                                                        publication.getDocumentId()
                                                )
                                                .delete()
                                                .addOnSuccessListener(
                                                        unused ->
                                                                chargerPublications()
                                                );
                                    }
                            );
                        }
                    });
        }

        rvPublications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvPublications.setAdapter(adapter);
        chargerPublications();


        rvPublications.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrolled(
                            @NonNull RecyclerView recyclerView,
                            int dx,
                            int dy) {

                        super.onScrolled(recyclerView, dx, dy);

                        LinearLayoutManager layoutManager =
                                (LinearLayoutManager) recyclerView.getLayoutManager();

                        if (layoutManager == null) return;

                        int lastVisible =
                                layoutManager.findLastVisibleItemPosition();

                        if (lastVisible >= publicationsFiltrees.size() - 1) {

                            if (nbAffichees < publications.size()) {

                                recyclerView.postDelayed(() -> {

                                    nbAffichees += 10;
                                    filtrerPublications();

                                }, 1000); // 1 seconde
                            }
                        }
                    }
                });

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

                        filterActivation(year, filiere);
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

    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerUtilisateur();
    }


    private void chargerUtilisateur() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        String email = user.getEmail();
        db.collection("users")
                .document(email)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        afficherUtilisateur(document);
                    } else {
                        chercherUtilisateurParEmail(email);
                    }
                });
    }

    private void chercherUtilisateurParEmail(String email) {
        db.collection("users")
                .whereEqualTo("3.mail", email)
                .limit(1)
                .get()
                .addOnSuccessListener(result -> {
                    if (!result.isEmpty()) {
                        afficherUtilisateur(result.getDocuments().get(0));
                    }
                });
    }

    private void afficherUtilisateur(DocumentSnapshot document) {
        String nom = FirestoreProfileValues.read(document, "1.Nom", "Nom", "nom");
        String prenom = FirestoreProfileValues.read(
                document,
                "2.Prénom",
                "2.Prenom",
                "Prénom",
                "Prenom",
                "prenom"
        );

        String safeNom = nom == null ? "" : nom.trim();
        String safePrenom = prenom == null ? "" : prenom.trim();
        String fullName = (safePrenom + " " + safeNom).trim();

        if (!fullName.isEmpty()) {
            tvUserName.setText(fullName);
            mettreUtilisateurEnCache(
                    fullName,
                    initialsFrom(safeNom, safePrenom)
            );
        }

        String initials = initialsFrom(safeNom, safePrenom);
        if (!initials.isEmpty()) {
            tvUserInitials.setText(initials);
        }
    }

    private String initialsFrom(String nom, String prenom) {
        StringBuilder initials = new StringBuilder();
        if (!prenom.isEmpty()) {
            initials.append(Character.toUpperCase(prenom.charAt(0)));
        }
        if (!nom.isEmpty()) {
            initials.append(Character.toUpperCase(nom.charAt(0)));
        }
        return initials.toString();
    }

    private void restaurerUtilisateurEnCache() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        android.content.SharedPreferences preferences =
                getSharedPreferences("profile_header_cache", MODE_PRIVATE);
        String prefix = user.getEmail() + "_";
        String name = preferences.getString(prefix + "name", "");
        String initials = preferences.getString(prefix + "initials", "");

        if (!name.isEmpty()) {
            tvUserName.setText(name);
        }
        if (!initials.isEmpty()) {
            tvUserInitials.setText(initials);
        }
    }

    private void mettreUtilisateurEnCache(String name, String initials) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        String prefix = user.getEmail() + "_";
        getSharedPreferences("profile_header_cache", MODE_PRIVATE)
                .edit()
                .putString(prefix + "name", name)
                .putString(prefix + "initials", initials)
                .apply();
    }

    private void chargerPublications() {

        nbAffichees = 10;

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

                        publication.setDocumentId(
                                document.getId()
                        );

                        publications.add(
                                publication
                        );
                    }
                    updateStats();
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

        int compteur = 0;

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

                if (compteur >= nbAffichees) {
                    break;
                }
                publicationsFiltrees.add(
                        publication
                );
                compteur++;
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

    private void updateStats() {

        int annonces = 0;
        int tutorats = 0;
        int stages = 0;

        for (Publication publication : publications) {

            String type = publication.getType();

            if (type == null) continue;

            if (type.equalsIgnoreCase("tutorat")) {
                tutorats++;
            }

            if (type.equalsIgnoreCase("stages")) {
                stages++;
            }
            if (type.equalsIgnoreCase("ressources")) {
                annonces++;
            }
        }

        tvCountAnnonces.setText(String.valueOf(annonces));
        tvCountTutorat.setText(String.valueOf(tutorats));
        tvCountStages.setText(String.valueOf(stages));
    }
}
