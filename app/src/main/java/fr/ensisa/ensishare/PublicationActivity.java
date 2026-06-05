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


public class PublicationActivity extends AppCompatActivity {

    private EditText etTitre;
    private EditText etDescription;
    //private EditText etType;
    private EditText etMatiere;
    private EditText etAnnee;
    private EditText etFiliere;
    //evaluation et filtre à voir

    private Button btnPublier;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.partage_ressources);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        //recupere l'id de chaque element dans le xml

        etTitre = findViewById(R.id.editTitre);
        etDescription = findViewById(R.id.editDescription);
        etMatiere = findViewById(R.id.spinnerCategorie);
        //etType = findViewById(R.id.eType); //ajouter bouton type


        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> publier());
    }

    private void publier() {

        //ce qu'on demande à l'utilisateur
        String titre = etTitre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String matiere = etMatiere.getText().toString().trim();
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
                    String annee =
                            document.getString("Année");

                    String filiere =
                            document.getString("Filière");

                    publication.setAnnee(annee);
                    publication.setFiliere(filiere);

                    db.collection("publications")
                            .add(publication);
                });

        String datePublication =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(new Date());



        publication.setAuteurId(email);
        publication.setTitre(titre);
        publication.setDescription(description);
        publication.setDatePublication(datePublication);
        //publication.setEvaluation("5/5");
        publication.setMatiere(matiere);
        publication.setStatus("en_attente");
        //publication.setType(type);


        btnPublier.setEnabled(false);   // evite de cliquer plusieurs fois pendant le temps de chargement

        db.collection("publications")
                .add(publication)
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
        etMatiere.setText("");
    }


}


