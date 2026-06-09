package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.text.Layout;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import fr.ensisa.ensishare.models.Publication;
public class ProposerAideActivity extends BaseNavigationActivity {
    private EditText etTitre;
    private EditText etDescription;
    //private EditText etType;
    private TextView etMatiere;
    private EditText etMat;
    private TextInputLayout categorie;
    //evaluation et filtre à voir

    private Button btnPublier;
    private Button btnCategory;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private TextView tvBack;
    private ActivityResultLauncher<Intent> filter;
    private String categorySent = "none";
    private String filierSent="none";
    private RadioButton free;
    private RadioButton notfree;
    private RadioButton present;
    private RadioButton online;
    private RadioButton both;
    private String tarif="Gratuit";
    private String modalite="En présentiel";
    boolean truth=false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.proposer_aide);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        //recupere l'id de chaque element dans le xml

        etTitre = findViewById(R.id.editTitre);
        etDescription = findViewById(R.id.editParcours);
        etMatiere = findViewById(R.id.spinnerDomaine);
        btnCategory = findViewById(R.id.btnChoisirCategorie);
        categorie = findViewById(R.id.Categorie);
        etMat=findViewById(R.id.editMatieres);


        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> {
            publier();
            if (truth) {
                startActivity(new Intent(this, AnnoncesActivity.class));
            }
        });

        tvBack = findViewById(R.id.tvBack);
        free=findViewById(R.id.radioGratuit);
        notfree=findViewById(R.id.radioPayant);
        online=findViewById(R.id.radioEnLigne);
        present=findViewById(R.id.radioPresentiel);
        both=findViewById(R.id.radioLesDeux);
        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        filter = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null) {

                        Intent data = result.getData();

                        String year=
                                data.getStringExtra("CATEGORY_YEAR");

                        String filiere =
                                data.getStringExtra("CATEGORY_FILIERE");
                        etMatiere.setHint(null);
                        if (year.equals("none") && filiere.equals("none")) {
                            categorie.setHint("   Categorie *");
                            year="none";
                            filiere="none";

                        } else if (year.equals("none")) {
                            categorie.setHint(null);
                            etMatiere.setHint(" " + filiere.toString());


                        } else if (filiere.equals("none")) {
                            categorie.setHint(null);
                            etMatiere.setHint(" " + year.toString());

                        } else {
                            categorie.setHint(null);
                            etMatiere.setHint(" " + year.toString() +"/"+ filiere.toString());

                        }
                        categorySent = year;
                        filierSent=filiere;

                    }
                });
        btnCategory.setOnClickListener(v -> {
            Intent intent = new Intent(this, Category2Activity.class);
            filter.launch(intent);
        });
        free.setOnClickListener(v -> tarif="Gratuit");
        notfree.setOnClickListener(v -> tarif="Payant");
        present.setOnClickListener(v -> modalite="En présentiel");
        online.setOnClickListener(v -> modalite="En distanciel");
        both.setOnClickListener(v -> modalite="En distanciel et présentiel");

    }

    private void publier() {
        truth=true;

        //ce qu'on demande à l'utilisateur
        String titre = etTitre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        //String type = etType.getText().toString().trim(); // .trim pour supprimer les espaces aux extremités


        if (TextUtils.isEmpty(titre)) {
            truth=false;
            etTitre.setError("Veuillez saisir un titre");
            etTitre.requestFocus();
            return;
        }


        if (TextUtils.isEmpty(description)) {
            truth=false;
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
                    //item.put("3.matiere", matiere);
                    //item.put("4.Numéro de téléphone", phone); pas nécessaire
                    item.put("5.Année", annee);
                    item.put("4.Filière", filiere);


                });

        String datePublication =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(new Date());


        publication.setAuteurId(email);
        publication.setTitre(titre);
        String descriptif="Tarif :"+tarif+"\nModalité :"+modalite+"\nMatière(s): "+etMat.getText().toString()+"\nDescription :"+description;
        publication.setDescription(descriptif);
        publication.setDatePublication(datePublication);
        //publication.setEvaluation("5/5");
        if(filierSent.contains("none") && categorySent.contains("none")){
            truth=false;
            etMatiere.setError("Veuillez rentrer au moins une catégorie");
        }else{
            publication.setFiliere(filierSent);
            publication.setAnnee(categorySent);
        }

        publication.setStatus("en_attente");
        publication.setType("Tutorat");


        btnPublier.setEnabled(false);   // evite de cliquer plusieurs fois pendant le temps de chargement
        if(truth) {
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
        btnPublier.setEnabled(true);
    }

    private void viderChamps() {

        etMatiere.setHint(null);
        categorie.setHint("   Category *");
        etTitre.setText("");
        etDescription.setText("");
        //etType.setText("");
        etMatiere.setText("");
    }


}


