package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ExprimerBesoinActivity extends BaseNavigationActivity {

    private AutoCompleteTextView spinnerAnnee;
    private AutoCompleteTextView spinnerFiliere;

    private TextInputEditText editTitre;
    private TextInputEditText editDescription;

    private Button btnPublier;
    private TextView tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exprimer_besoin);

        spinnerAnnee = findViewById(R.id.spinnerAnnee);
        spinnerFiliere = findViewById(R.id.spinnerFiliere);

        editTitre = findViewById(R.id.editTitre);
        editDescription = findViewById(R.id.editDescription);

        btnPublier = findViewById(R.id.btnPublier);
        tvBack = findViewById(R.id.tvBack);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> finish());
        }

        btnPublier.setOnClickListener(v -> publierAnnonce());
    }

    private void publierAnnonce() {

        String annee = spinnerAnnee.getText().toString().trim();
        String filiere = spinnerFiliere.getText().toString().trim();
        String titre = editTitre.getText().toString().trim();
        String description = editDescription.getText().toString().trim();

        if (titre.isEmpty()) {
            Toast.makeText(
                    this,
                    "Veuillez saisir un titre",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (description.isEmpty()) {
            Toast.makeText(
                    this,
                    "Veuillez saisir une description",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> annonce = new HashMap<>();

        annonce.put("1.Année", annee);
        annonce.put("2.Filière", filiere);
        annonce.put("3.Titre", titre);
        annonce.put("4.Description", description);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            annonce.put(
                    "5.Auteur",
                    FirebaseAuth.getInstance()
                            .getCurrentUser()
                            .getEmail()
            );
        }

        db.collection("besoins")
                .add(annonce)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            ExprimerBesoinActivity.this,
                            "Annonce publiée avec succès",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ExprimerBesoinActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}