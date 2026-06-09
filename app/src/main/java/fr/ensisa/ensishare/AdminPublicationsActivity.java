package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;

public class AdminPublicationsActivity
        extends BaseNavigationActivity {

    private RecyclerView rvAdminPublications;

    private PublicationProfileAdapter adapter;

    private ArrayList<Publication> publications;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_publications);

        rvAdminPublications =
                findViewById(R.id.rvAdminPublications);

        db = FirebaseFirestore.getInstance();

        publications = new ArrayList<>();

        adapter =
                new PublicationProfileAdapter(publications);

        rvAdminPublications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvAdminPublications.setAdapter(adapter);

        chargerPublications();

        adapter.setOnDeleteClickListener(publication -> {

            db.collection("publications")
                    .document(publication.getDocumentId())
                    .delete()
                    .addOnSuccessListener(unused -> {

                        publications.remove(publication);

                        adapter.notifyDataSetChanged();

                        Toast.makeText(
                                this,
                                "Publication supprimée",
                                Toast.LENGTH_SHORT
                        ).show();

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    this,
                                    "Erreur : " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        });
    }

    private void chargerPublications() {

        db.collection("publications")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    publications.clear();

                    queryDocumentSnapshots.forEach(doc -> {

                        Publication publication =
                                doc.toObject(Publication.class);

                        publication.setDocumentId(
                                doc.getId()
                        );

                        publications.add(publication);
                    });

                    adapter.notifyDataSetChanged();
                });
    }
}