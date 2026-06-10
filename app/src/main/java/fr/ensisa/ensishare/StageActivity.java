package fr.ensisa.ensishare;
//Même code que PublicationActivity  sauf type de publication
// création de classe pour usage de fonction économié d'espace minime
//Et plus de propreté
import android.content.Intent;
import android.os.Bundle;
import android.text.Layout;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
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
public class StageActivity extends BaseNavigationActivity {
    private EditText etTitre;
    private EditText etDescription;
    //private EditText etType;
    private TextView etMatiere;
    private EditText etAnnee;
    private TextInputLayout categorie;
    //evaluation et filtre à voir

    private Button btnPublier;
    private Button btnCategory;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private TextView tvBack;
    private ActivityResultLauncher<Intent> filter;
    private String categorySent="none/none";
    private boolean truth=false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        setContentView(R.layout.proposer_stage);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        //recupere l'id de chaque element dans le xml

        etTitre = findViewById(R.id.editTitre);
        etDescription = findViewById(R.id.editDescription);
        etMatiere = findViewById(R.id.spinnerDomaine);
        btnCategory=findViewById(R.id.btnChoisirCategorie);
        categorie=findViewById(R.id.Categorie);


        btnPublier = findViewById(R.id.btnPublier);

        btnPublier.setOnClickListener(v -> {
            publier();
            if(truth){
            startActivity(new Intent(this, AnnoncesActivity.class));
            }
        });

        tvBack = findViewById(R.id.tvBack);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        filter= registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null) {

                        Intent data = result.getData();

                        ArrayList<String> year =
                                data.getStringArrayListExtra("CATEGORY_YEAR");

                        ArrayList<String> filiere =
                                data.getStringArrayListExtra("CATEGORY_FILIERE");
                        etMatiere.setHint("");
                        if(year.isEmpty() && filiere.isEmpty()){
                            categorie.setHint("   Categorie *");
                            year.add("none");
                            filiere.add("none");

                        }else if(year.isEmpty()){
                            categorie.setHint(null);
                            etMatiere.setHint(" " + filiere.toString());
                            year.add("none");

                        }else if(filiere.isEmpty()){
                            categorie.setHint(null);
                            etMatiere.setHint(" " + year.toString());
                            filiere.add("none");

                        }else {
                            categorie.setHint(null);
                            etMatiere.setHint(" " + year.toString()  + filiere.toString());

                        }
                        categorySent=toString2(year)+"/"+toString2(filiere);

                    }
                });
        btnCategory.setOnClickListener(v -> {
            Intent intent = new Intent(this, CategoryActivity.class);
            filter.launch(intent);
        });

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
        if(!categorySent.split("/")[0].contains("none")
                || !categorySent.split("/")[1].contains("none")){
            publication.setFiliere(categorySent.split("/")[1]);
            publication.setAnnee(categorySent.split("/")[0]);
        }
        else{
            truth=false;
            etMatiere.setError("Veuillez rentrer au moins une catégorie");
        }

        publication.setStatus("en_attente");
        publication.setType("Stages");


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
    private String toString2(ArrayList<String> self){
        String res="";
        for(String i : self){
            res+=i+";";
        }
        return res;
    }



}
