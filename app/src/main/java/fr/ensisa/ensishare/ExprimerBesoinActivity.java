package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import fr.ensisa.ensishare.models.Publication;

public class ExprimerBesoinActivity extends BaseNavigationActivity {

    private Spinner spinnerYear;
    private Spinner spinnerSpeciality;
    private boolean specialityRequired;

    private EditText etTitre;
    private EditText etDescription;
    //private EditText etType;

    //evaluation et filtre à voir

    private Button btnPublier;
    private Button btnCategory;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private TextView tvBack;
    private ActivityResultLauncher<Intent> filter;
    private String categorySent = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.exprimer_besoin);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        //recupere l'id de chaque element dans le xml
        spinnerYear = findViewById(R.id.spinnerYear);
        spinnerSpeciality = findViewById(R.id.spinnerSpeciality);


        etTitre = findViewById(R.id.editTitre);
        etDescription = findViewById(R.id.editDescription);


        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> {
            publier();
            startActivity(new Intent(this, AnnoncesActivity.class));
        });

        tvBack = findViewById(R.id.tvBack);

        setupSpinner(spinnerYear, R.array.years_list);
        setupSpinner(spinnerSpeciality, R.array.specialities_list);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }
        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String year = spinnerYear.getSelectedItem().toString();

                if (year.equals("1A") || year.equals("2A") || year.equals("3A")) {
                    spinnerSpeciality.setEnabled(true);
                    specialityRequired = true;
                } else {
                    spinnerSpeciality.setSelection(getSpecialityIndex("Aucun"));
                    spinnerSpeciality.setEnabled(false);
                    specialityRequired = false;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }

    private void setupSpinner(Spinner spinner, int arrayId) {
        if (spinner == null) {
            return;
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                arrayId,
                R.layout.spinner_item
        );

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private int getSpecialityIndex(String value) {
        for (int i = 0; i < spinnerSpeciality.getCount(); i++) {
            if (spinnerSpeciality.getItemAtPosition(i).toString().equals(value)) {
                return i;
            }
        }
        return 0;
    }


    private void publier() {

        //ce qu'on demande à l'utilisateur
        String titre = etTitre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        //String type = etType.getText().toString().trim(); // .trim pour supprimer les espaces aux extremités


        if (TextUtils.isEmpty(titre)) {
            etTitre.setError("Veuillez saisir un titre");
            etTitre.requestFocus();
            return;
        }


        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Veuillez saisir une description");
            etDescription.requestFocus();
            return;
        }



        /*if (TextUtils.isEmpty(type)) {
            etType.setError("Veuillez saisir un type");
            etType.requestFocus();
            return;
        }*/

        Publication publication = new Publication();

        String auteurId = "";
        String email = "prenom.nom@uha.fr";

        if (auth.getCurrentUser() != null) {
            email = auth.getCurrentUser().getEmail();
        }


        assert email != null;
        db.collection("users")
                .document(email)
                .get()
                .addOnSuccessListener(document -> {

                    //prend donnees de firebase sur l'utilisateur


                    Map<String, Object> item = new HashMap<>();
                    item.put("1.Titre", titre);
                    item.put("2.Description", description);
                    //item.put("3.matiere", matiere);
                    //item.put("4.Numéro de téléphone", phone); pas nécessaire




                });

        String datePublication =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(new Date());

        String annee = spinnerYear.getSelectedItem().toString();
        String filiere = spinnerSpeciality.getSelectedItem().toString();
        publication.setAuteurId(email);
        publication.setTitre(titre);
        publication.setDescription(description);
        publication.setDatePublication(datePublication);
        //publication.setEvaluation("5/5");
        publication.setFiliere(filiere);
        publication.setAnnee(annee);
        publication.setStatus("en_attente");
        publication.setType("Tutorat");


        btnPublier.setEnabled(false);   // evite de cliquer plusieurs fois pendant le temps de chargement

        //affichage sur firebase avec titre - email. le replace gère les espaces et caractères spéciaux
        String publicationId = titre.replace(" ", "_") + "-" + email;

        db.collection("publications")
                .document(publicationId)
                .set(publication)
                .addOnSuccessListener(documentReference -> {
                    // en cas de succes de l'ajout
                    Toast.makeText(
                            this,
                            "Publication ajoutée avec succès",
                            Toast.LENGTH_LONG
                    ).show();

                    viderChamps();

                    btnPublier.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    // en cas d'echec de l'ajout
                    Toast.makeText(
                            this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    btnPublier.setEnabled(true);
                });
    }

    private void viderChamps() {

        etTitre.setText("");
        etDescription.setText("");
        //etType.setText("");
    }



}