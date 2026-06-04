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
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
/*
public class PublicationActivity0 extends AppCompatActivity {

    private EditText etTitre;
    private EditText etDescription;
    private EditText etCategorie;
    private EditText etAnnee;
    private EditText etFiliere;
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


        etTitre = findViewById(R.id.etTitre);
        etDescription = findViewById(R.id.etDescription);
        etCategorie = findViewById(R.id.etCategorie);
        etAnnee = findViewById(R.id.etAnnee);
        etFiliere = findViewById(R.id.etFiliere);
        etType = findViewById(R.id.etType);
        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> publier());
    }

    private void publier() {

        String titre = etTitre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String annee = etAnnee.getText().toString().trim();
        String filiere = etFiliere.getText().toString().trim();
        ArrayList categorie = etCategorie.getText().toString().trim();
        String type = etType.getText().toString().trim(); // .trim pour supprimer les espaces aux extremitées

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

        // categorie a faire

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

        Publication publication = new Publication();

        publication.setAuteurId(auteurId);
        publication.setTitre(titre);
        publication.setDescription(description);
        publication.setCategorie(categorie);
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
                            com.example.projetmobile.activities.PublicationActivity0.this,
                            "Publication ajoutée avec succès",
                            Toast.LENGTH_LONG
                    ).show();

                    viderChamps();

                    btnPublier.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    // en cas d'echec de l'ajout
                    Toast.makeText(
                            com.example.projetmobile.activities.PublicationActivity0.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    btnPublier.setEnabled(true);
                });
    }

    private void viderChamps() {
        etTitre.setText("");
        etDescription.setText("");
        etCategorie.setText("");
        etType.setText("");
    }

}
*/