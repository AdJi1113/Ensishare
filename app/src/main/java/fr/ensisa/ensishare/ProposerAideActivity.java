package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProposerAideActivity extends BaseNavigationActivity {

    private AutoCompleteTextView spinnerAnnee;
    private AutoCompleteTextView spinnerFiliere;

    private TextInputEditText editMatieres;
    private TextInputEditText editTitre;
    private TextInputEditText editParcours;

    private RadioGroup radioGroupeTarif;
    private RadioGroup radioGroupeModalite;

    private Button btnPublier;
    private TextView tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.proposer_aide);

        spinnerAnnee = findViewById(R.id.spinnerAnnee);
        spinnerFiliere = findViewById(R.id.spinnerFiliere);

        editMatieres = findViewById(R.id.editMatieres);
        editTitre = findViewById(R.id.editTitre);
        editParcours = findViewById(R.id.editParcours);

        radioGroupeTarif = findViewById(R.id.radioGroupeTarif);
        radioGroupeModalite = findViewById(R.id.radioGroupeModalite);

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
        String matieres = editMatieres.getText().toString().trim();
        String titre = editTitre.getText().toString().trim();
        String parcours = editParcours.getText().toString().trim();

        if (titre.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez saisir un titre",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (matieres.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez saisir les matières",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (parcours.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez saisir votre parcours",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String tarif = "";
        int tarifId = radioGroupeTarif.getCheckedRadioButtonId();

        if (tarifId != -1) {
            RadioButton radioTarif = findViewById(tarifId);
            tarif = radioTarif.getText().toString();
        }

        String modalite = "";
        int modaliteId = radioGroupeModalite.getCheckedRadioButtonId();

        if (modaliteId != -1) {
            RadioButton radioModalite = findViewById(modaliteId);
            modalite = radioModalite.getText().toString();
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> annonce = new HashMap<>();

        annonce.put("1.Année", annee);
        annonce.put("2.Filière", filiere);
        annonce.put("3.Matières", matieres);
        annonce.put("4.Titre", titre);
        annonce.put("5.Parcours", parcours);
        annonce.put("6.Tarif", tarif);
        annonce.put("7.Modalité", modalite);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            annonce.put(
                    "8.Auteur",
                    FirebaseAuth.getInstance()
                            .getCurrentUser()
                            .getEmail()
            );
        }

        db.collection("aides")
                .add(annonce)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            ProposerAideActivity.this,
                            "Annonce publiée avec succès",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ProposerAideActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}