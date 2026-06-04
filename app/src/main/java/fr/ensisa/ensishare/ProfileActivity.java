package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
/*
public class ProfileActivity extends AppCompatActivity {

    private EditText etNom;
    private EditText etPrenom;
    private EditText etEmail;
    private EditText etAnnee;
    private EditText etFiliere;
    private EditText etTelephone;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile1);

        // Initialisation Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Liaison avec les champs XML
        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmail = findViewById(R.id.etEmail);
        etAnnee = findViewById(R.id.etAnnee);
        etFiliere = findViewById(R.id.etFiliere);
        etTelephone = findViewById(R.id.etTelephone);

        // Chargement des informations utilisateur
        chargerProfil();
    }

    private void chargerProfil() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            return;
        }

        db.collection("users")
                .document(user.getEmail())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        etNom.setText(documentSnapshot.getString("1.Nom"));
                        etPrenom.setText(documentSnapshot.getString("2.Prénom"));
                        etEmail.setText(documentSnapshot.getString("3.mail"));
                        etTelephone.setText(documentSnapshot.getString("4.Numéro de téléphone"));
                        etAnnee.setText(documentSnapshot.getString("5.Année"));
                        etFiliere.setText(documentSnapshot.getString("6.Filière"));

                    }
                });
    }
}

*/