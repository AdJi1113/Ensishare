package fr.ensisa.ensishare;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.material.card.MaterialCardView;
import android.widget.LinearLayout;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private MaterialCardView cardActualites;
    private MaterialCardView cardAide;
    private MaterialCardView cardRessources;
    private LinearLayout btnConnexion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Log.d("FIREBASE", "Firestore connected");

        cardActualites = findViewById(R.id.cardActualites);
        cardAide = findViewById(R.id.cardAide);
        cardRessources = findViewById(R.id.cardRessources);
        btnConnexion = findViewById(R.id.btnConnexion);

        cardAide.setOnClickListener(v -> {
            startActivity(new Intent(this, AideActivity.class));
        });

        cardActualites.setOnClickListener(v -> {
            startActivity(new Intent(this, ActualitesActivity.class));
        });

        cardRessources.setOnClickListener(v -> {
            startActivity(new Intent(this, AnnoncesActivity.class));
        });

        btnConnexion.setOnClickListener(v -> {
            startActivity(new Intent(this, ConnectionActivity.class));
        });
    }
}
