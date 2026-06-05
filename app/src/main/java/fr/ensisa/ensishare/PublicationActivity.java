package fr.ensisa.ensishare;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import fr.ensisa.ensishare.R;
import fr.ensisa.ensishare.models.Publication;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

/*
public class PublicationActivity extends AppCompatActivity {

    private EditText etTitre;
    private EditText etDescription;
    private ArrayList filtre;
    private EditText etAnnee; //1A, 2A, 3A, CPB1, CPB2
    private EditText etFiliere;
    private EditText etMatiere;
    private EditText etType;
    private Button btnPublier;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publication);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        //recupere l'id de chaque element dans le xml
        etTitre = findViewById(R.id.editTitre);
        /*
        etDescription = findViewById(R.id.editDescription);
        etAnnee= findViewById(R.id.etAnnee);
        etFiliere = findViewById(R.id.etFiliere);
        etMatiere = findViewById(R.id.etMatiere);
        etType = findViewById(R.id.etType);
        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> publier());
    }

    private void publier() {

        String titre = etTitre.getText().toString().trim();
        /*
        String description = etDescription.getText().toString().trim();
        String annee = etAnnee.getText().toString().trim();
        String filiere = etFiliere.getText().toString().trim();
        String matiere = etMatiere.getText().toString().trim();

        String type = etType.getText().toString().trim(); // .trim pour supprimer les espaces aux extremités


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



        if (TextUtils.isEmpty(type)) {
            etType.setError("Veuillez saisir un type");
            etType.requestFocus();
            return;
        }

        String auteurId = "";

        if (auth.getCurrentUser() != null) {
            auteurId = auth.getCurrentUser().getUid();
        }

        String datePublication =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(new Date());

        filtre.add(annee);
        filtre.add(filiere);
        filtre.add(matiere);

        Publication publication = new Publication();

        publication.setAuteurId(auteurId);

        publication.setTitre(titre);

        publication.setDescription(description);
        publication.setFiltre(filtre);
        publication.setDatePublication(datePublication);
        publication.setEvaluation("5/5");
        publication.setStatus("en attente de publication");
        publication.setType(type);


        btnPublier.setEnabled(false);   // evite de cliquer plusieurs fois pendant le temps de chargement

        db.collection("publications")
                .add(publication)
                .addOnSuccessListener(documentReference -> {
                    // en cas de succes de l'ajout
                    Toast.makeText(
                            fr.ensisa.ensishare.PublicationActivity.this,
                            "Publication ajoutée avec succès",
                            Toast.LENGTH_LONG
                    ).show();

                    viderChamps();

                    btnPublier.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    // en cas d'echec de l'ajout
                    Toast.makeText(
                            fr.ensisa.ensishare.PublicationActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    btnPublier.setEnabled(true);
                });
    }

    private void viderChamps() {
        etTitre.setText("");

        etDescription.setText("");
        etType.setText("");

    }

}

*/
