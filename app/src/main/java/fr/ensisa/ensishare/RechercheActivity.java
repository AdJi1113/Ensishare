package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import fr.ensisa.ensishare.models.Publication;


public class RechercheActivity extends BaseNavigationActivity {

    private EditText etRecherche;
    private Button btnRecherche;
    private RecyclerView rvPublications;

    private FirebaseFirestore db;

    private ArrayList<Publication> publicationsTrouvees;

    private PublicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barre_recherche);

        etRecherche = findViewById(R.id.etRecherche);
        btnRecherche = findViewById(R.id.btnRecherche);
        rvPublications = findViewById(R.id.rvPublications);

        db = FirebaseFirestore.getInstance();

        publicationsTrouvees = new ArrayList<>();

        adapter = new PublicationAdapter(publicationsTrouvees);

        rvPublications.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvPublications.setAdapter(adapter);

        btnRecherche.setOnClickListener(v -> rechercher());
    }

    private void rechercher() {

        String texteRecherche =
                etRecherche.getText()
                        .toString()
                        .trim()
                        .toLowerCase();

        db.collection("publications")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    publicationsTrouvees.clear();

                    for (DocumentSnapshot document : queryDocumentSnapshots) {

                        Publication publication =
                                document.toObject(Publication.class);

                        if (publication == null) {
                            continue;
                        }

                        publication.setId(document.getId());

                        String titre = publication.getTitre();
                        String description = publication.getDescription();

                        boolean correspond =
                                (titre != null &&
                                        titre.toLowerCase().contains(texteRecherche))
                                        ||
                                        (description != null &&
                                                description.toLowerCase().contains(texteRecherche));

                        if (correspond) {
                            publicationsTrouvees.add(publication);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}
