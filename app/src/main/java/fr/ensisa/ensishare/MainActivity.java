package fr.ensisa.ensishare;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.material.card.MaterialCardView;

import android.view.View;
import android.widget.LinearLayout;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private MaterialCardView cardActualites;
    private MaterialCardView cardAide;
    private View cardRessources;
    private LinearLayout btnConnexion;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Log.d("FIREBASE", "Firestore connected");
        FirebaseAuth auth = FirebaseAuth.getInstance();
        cardActualites = findViewById(R.id.cardActualites);
        cardAide = findViewById(R.id.cardAide);
        cardRessources = findViewById(R.id.btnRessourcesContainer);
        btnConnexion = findViewById(R.id.btnConnexion);

        cardAide.setOnClickListener(v -> {
            startActivity(new Intent(this, AideActivity.class));
        });

        cardActualites.setOnClickListener(v -> {
            startActivity(new Intent(this, ActualitesActivity.class));
        });

        cardRessources.setOnClickListener(v -> {
            startActivity(new Intent(this, PublicationActivity.class));
        });

        btnConnexion.setOnClickListener(v -> {
            startActivity(new Intent(this, ConnectionActivity.class));
        });
        auth.signInWithEmailAndPassword("test.test@uha.fr" , "azertyuiop")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("AUTH", "Connecté");
                        startActivity(new Intent(this, AnnoncesActivity.class));

                    }
                });
    }
}
