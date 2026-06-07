package fr.ensisa.ensishare;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class PublicationActivity extends BaseNavigationActivity {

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
    private TextView tvBack;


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

        tvBack = findViewById(R.id.tvBack);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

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
                            document.getString("5.Année");

                    String filiere =
                            document.getString("4.Filière");

                    Map<String, Object> item = new HashMap<>();
                    item.put("1.Titre", titre);
                    item.put("2.Description", description);
                    item.put("3.matiere", matiere);
                    //item.put("4.Numéro de téléphone", phone); pas nécessaire
                    item.put("5.Année", annee);
                    item.put("4.Filière", filiere);

                    publication.setAnnee(annee);
                    publication.setFiliere(filiere);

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
        etMatiere.setText("");
    }


}


