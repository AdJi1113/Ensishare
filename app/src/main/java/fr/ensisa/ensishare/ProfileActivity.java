package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
<<<<<<< Updated upstream
import android.graphics.Color;
=======
>>>>>>> Stashed changes
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
<<<<<<< Updated upstream
import android.widget.Toast;
import android.widget.TextView;
=======
import android.widget.TextView;
import android.widget.Toast;
>>>>>>> Stashed changes

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
<<<<<<< Updated upstream
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import fr.ensisa.ensishare.models.Publication;

public class ProfileActivity extends BaseNavigationActivity {

    private static final String PROFILE_HEADER_PREFS = "profile_header_cache";
    private static final String STATE_PROFILE_NAME = "state_profile_name";
    private static final String STATE_PROFILE_META = "state_profile_meta";
    private static final String STATE_PROFILE_INITIALS = "state_profile_initials";
=======

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {
>>>>>>> Stashed changes

    private EditText etFullName;
    private EditText etEmail;
    private EditText etPhone;
    private Spinner spinnerFiliere;
<<<<<<< Updated upstream
    private Spinner spinnerYear;
    private View btnSave;
    private View editContainer;
    private View annoncesContainer;
    private View publicationsContainer;
    private TextView tvName;
    private TextView tvMeta;
    private TextView tvInitials;
    private TextView tabAnnonces;
    private TextView tabPublications;

    private TextView tvCountAnnonces;
    private MaterialSwitch switchDarkMode;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    private RecyclerView rvPublications;
    private PublicationProfileAdapter publicationAdapter;
    private ArrayList<Publication> publications;
=======
    private TextView tvInitials;
    private View btnSave;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;
>>>>>>> Stashed changes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

<<<<<<< Updated upstream
        etNom = findViewById(R.id.etProfileNom);
        etPrenom = findViewById(R.id.etProfilePrenom);
        etEmail = findViewById(R.id.etProfileEmail);
        etPhone = findViewById(R.id.etProfilePhone);
        spinnerFiliere = findViewById(R.id.spinnerProfileFiliere);
        spinnerYear = findViewById(R.id.spinnerProfileYear);
        btnSave = findViewById(R.id.btnSaveProfile);
        editContainer = findViewById(R.id.profileEditContainer);
        annoncesContainer = findViewById(R.id.profileAnnoncesContainer);
        publicationsContainer = findViewById(R.id.profilePublicationsContainer);
        tvName = findViewById(R.id.tvProfileName);
        tvMeta = findViewById(R.id.tvProfileMeta);
        tvInitials = findViewById(R.id.tvProfileInitials);
        tabAnnonces = findViewById(R.id.tabProfileAnnonces);
        tabPublications = findViewById(R.id.tabProfilePublications);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        rvPublications = findViewById(R.id.rvPublications);

        tvCountAnnonces = findViewById(R.id.tvProfilePublicationCount);

        restoreProfileHeader(savedInstanceState);

        makeReadOnly(etNom);
        makeReadOnly(etPrenom);
        makeReadOnly(etEmail);

        publications = new ArrayList<>();

        publicationAdapter =
                new PublicationProfileAdapter(publications);

        rvPublications.setLayoutManager(
                new LinearLayoutManager(this)
        );
        rvPublications.setNestedScrollingEnabled(false);
        rvPublications.setAdapter(publicationAdapter);

        updateStats();

        publicationAdapter.setOnDeleteClickListener(publication -> {

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Supprimer")
                    .setMessage(
                            "Voulez-vous vraiment supprimer cette publication ?"
                    )
                    .setPositiveButton("Oui", (dialog, which) -> {

                        db.collection("publications")
                                .document(publication.getDocumentId())
                                .delete()
                                .addOnSuccessListener(unused -> {

                                    publications.remove(publication);

                                    updateStats();

                                    publicationAdapter.notifyDataSetChanged();

                                    Toast.makeText(
                                            this,
                                            "Publication supprimée",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });


        setupSpinner(spinnerFiliere, R.array.specialities_list);
        setupSpinner(spinnerYear, R.array.years_list);

        btnSave.setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnEditProfile).setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class))
        );
        findViewById(R.id.btnProfileChangePassword).setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class))
        );
        findViewById(R.id.btnProfileLogout).setOnClickListener(v -> logout());
        tabAnnonces.setOnClickListener(v -> showProfileContent(true));
        tabPublications.setOnClickListener(v -> showProfileContent(false));
        switchDarkMode.setChecked(ThemeManager.isDarkModeEnabled(this));
        switchDarkMode.setOnCheckedChangeListener((button, checked) ->
                ThemeManager.setDarkMode(this, checked)
        );
        loadMyPublications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        loadProfile();
        loadMyPublications();
        updateStats();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PROFILE_NAME, tvName.getText().toString());
        outState.putString(STATE_PROFILE_META, tvMeta.getText().toString());
        outState.putString(STATE_PROFILE_INITIALS, tvInitials.getText().toString());
    }

    private void setupSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                arrayId,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

=======
        etFullName = findViewById(R.id.etProfileFullName);
        etEmail = findViewById(R.id.etProfileEmail);
        etPhone = findViewById(R.id.etProfilePhone);
        spinnerFiliere = findViewById(R.id.spinnerProfileFiliere);
        tvInitials = findViewById(R.id.tvProfileInitials);
        btnSave = findViewById(R.id.btnSaveProfile);

        setupFiliereSpinner();
        btnSave.setOnClickListener(v -> saveEditableFields());
        loadProfile();
    }

    private void setupFiliereSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.specialities_list,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerFiliere.setAdapter(adapter);
    }

>>>>>>> Stashed changes
    private void loadProfile() {
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false);
            return;
        }

        etEmail.setText(currentUser.getEmail());

        db.collection("users")
                .document(currentUser.getEmail())
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
<<<<<<< Updated upstream
                        loadProfileByEmailField(currentUser.getEmail());
                        return;
                    }

                    displayProfile(document);
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Impossible de charger le profil", Toast.LENGTH_SHORT).show()
                );
    }

    private void makeReadOnly(EditText field) {
        field.setKeyListener(null);
        field.setFocusable(false);
        field.setClickable(false);
        field.setLongClickable(false);
        field.setCursorVisible(false);
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void loadProfileByEmailField(String email) {
        db.collection("users")
                .whereEqualTo("3.mail", email)
                .limit(1)
                .get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Profil introuvable dans la base de données",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    displayProfile(result.getDocuments().get(0));
=======
                        return;
                    }

                    String nom = document.getString("1.Nom");
                    String prenom = document.getString("2.Prénom");
                    String phone = document.getString("4.Numéro de téléphone");
                    String filiere = document.getString("6.Filière");

                    if (filiere == null) {
                        filiere = document.getString("4.Filière");
                    }

                    String fullName = joinName(nom, prenom);
                    etFullName.setText(fullName);
                    etPhone.setText(phone);
                    selectFiliere(filiere);
                    tvInitials.setText(createInitials(nom, prenom));
>>>>>>> Stashed changes
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Impossible de charger le profil", Toast.LENGTH_SHORT).show()
                );
    }

<<<<<<< Updated upstream
    private void displayProfile(DocumentSnapshot document) {
        String nom = FirestoreProfileValues.read(
                document,
                "1.Nom",
                "Nom",
                "nom"
        );
        String prenom = FirestoreProfileValues.read(
                document,
                "2.Prénom",
                "2.Prenom",
                "Prénom",
                "Prenom",
                "prenom"
        );

        etNom.setText(nom);
        etPrenom.setText(prenom);

        String storedEmail = FirestoreProfileValues.read(document, "3.mail", "email", "mail");
        if (storedEmail != null) {
            etEmail.setText(storedEmail);
        }

        etPhone.setText(FirestoreProfileValues.read(
                document,
                "6.Numéro de téléphone",
                "6.Numero de telephone",
                "4.Numéro de téléphone",
                "telephone"
        ));

        String year = FirestoreProfileValues.read(
                document,
                "5.Année",
                "5.Annee",
                "4.Année",
                "annee"
        );
        String filiere = FirestoreProfileValues.read(
                document,
                "4.Filière",
                "4.Filiere",
                "6.Filière",
                "5.Filière",
                "filiere"
        );

        selectSpinnerValue(spinnerYear, year);
        selectSpinnerValue(spinnerFiliere, filiere);
        updateProfileHeader(nom, prenom, filiere, year);
    }

    private void saveProfile() {
=======
    private void saveEditableFields() {
>>>>>>> Stashed changes
        if (currentUser == null || currentUser.getEmail() == null) {
            return;
        }

<<<<<<< Updated upstream
        Map<String, Object> updates = new HashMap<>();
        updates.put("4.Filière", spinnerFiliere.getSelectedItem().toString());
        updates.put("5.Année", spinnerYear.getSelectedItem().toString());
        updates.put("6.Numéro de téléphone", etPhone.getText().toString().trim());
        updates.put("4.Numéro de téléphone", FieldValue.delete());
        updates.put("6.Filière", FieldValue.delete());

        btnSave.setEnabled(false);
        db.collection("users")
                .document(currentUser.getEmail())
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    btnSave.setEnabled(true);
                    editContainer.setVisibility(View.GONE);
                    updateProfileHeader(
                            etNom.getText().toString(),
                            etPrenom.getText().toString(),
                            spinnerFiliere.getSelectedItem().toString(),
                            spinnerYear.getSelectedItem().toString()
                    );
=======
        String phone = etPhone.getText().toString().trim();
        String filiere = spinnerFiliere.getSelectedItem().toString();

        Map<String, Object> updates = new HashMap<>();
        updates.put("4.Numéro de téléphone", phone);
        updates.put("4.Filière", filiere);
        updates.put("6.Filière", filiere);

        btnSave.setEnabled(false);

        db.collection("users")
                .document(currentUser.getEmail())
                .update(updates)
                .addOnSuccessListener(unused -> {
                    btnSave.setEnabled(true);
>>>>>>> Stashed changes
                    Toast.makeText(this, "Profil mis à jour", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(error -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur pendant la mise à jour", Toast.LENGTH_SHORT).show();
                });
    }

<<<<<<< Updated upstream
    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < spinner.getCount(); i++) {
            if (value.equalsIgnoreCase(spinner.getItemAtPosition(i).toString())) {
                spinner.setSelection(i);
=======
    private void selectFiliere(String filiere) {
        if (filiere == null) {
            return;
        }

        for (int i = 0; i < spinnerFiliere.getCount(); i++) {
            if (filiere.equalsIgnoreCase(spinnerFiliere.getItemAtPosition(i).toString())) {
                spinnerFiliere.setSelection(i);
>>>>>>> Stashed changes
                return;
            }
        }
    }

<<<<<<< Updated upstream
    private String firstValue(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private void toggleEditForm() {
        editContainer.setVisibility(
                editContainer.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE
        );
    }

    private void showProfileContent(boolean showAnnonces) {
        annoncesContainer.setVisibility(showAnnonces ? View.VISIBLE : View.GONE);
        publicationsContainer.setVisibility(showAnnonces ? View.GONE : View.VISIBLE);

        styleTab(tabAnnonces, showAnnonces);
        styleTab(tabPublications, !showAnnonces);
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setBackgroundResource(
                selected ? R.drawable.bg_filter_option_selected : R.drawable.bg_filter_option
        );
        tab.setTextColor(selected
                ? Color.WHITE
                : ContextCompat.getColor(this, R.color.accentText));
    }

    private void updateProfileHeader(String nom, String prenom, String filiere, String year) {
        String safeNom = nom == null ? "" : nom.trim();
        String safePrenom = prenom == null ? "" : prenom.trim();
        String fullName = (safePrenom + " " + safeNom).trim();

        tvName.setText(fullName.isEmpty() ? "Étudiant EnsiShare" : fullName);
        tvMeta.setText(buildMeta(filiere, year));
        tvInitials.setText(buildInitials(safeNom, safePrenom));

        if (!fullName.isEmpty()) {
            cacheProfileHeader(
                    fullName,
                    tvMeta.getText().toString(),
                    tvInitials.getText().toString()
            );
        }
    }

    private void restoreProfileHeader(Bundle savedInstanceState) {
        String name = null;
        String meta = null;
        String initials = null;

        if (savedInstanceState != null) {
            name = savedInstanceState.getString(STATE_PROFILE_NAME);
            meta = savedInstanceState.getString(STATE_PROFILE_META);
            initials = savedInstanceState.getString(STATE_PROFILE_INITIALS);
        }

        if (isEmpty(name)) {
            android.content.SharedPreferences preferences =
                    getSharedPreferences(PROFILE_HEADER_PREFS, MODE_PRIVATE);
            name = preferences.getString(profileCacheKey("name"), "");
            meta = preferences.getString(profileCacheKey("meta"), "");
            initials = preferences.getString(profileCacheKey("initials"), "");
        }

        if (!isEmpty(name)) {
            tvName.setText(name);
            tvMeta.setText(meta);
            tvInitials.setText(initials);
        }
    }

    private void cacheProfileHeader(String name, String meta, String initials) {
        getSharedPreferences(PROFILE_HEADER_PREFS, MODE_PRIVATE)
                .edit()
                .putString(profileCacheKey("name"), name)
                .putString(profileCacheKey("meta"), meta)
                .putString(profileCacheKey("initials"), initials)
                .apply();
    }

    private String profileCacheKey(String field) {
        String email = currentUser == null || currentUser.getEmail() == null
                ? "anonymous"
                : currentUser.getEmail();
        return email + "_" + field;
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String buildMeta(String filiere, String year) {
        String safeFiliere = filiere == null ? "" : filiere.trim();
        String safeYear = year == null ? "" : year.trim();
        if (safeFiliere.isEmpty()) {
            return safeYear.isEmpty() ? "Profil étudiant" : safeYear;
        }
        return safeYear.isEmpty() ? safeFiliere : safeFiliere + " • " + safeYear;
    }

    private String buildInitials(String nom, String prenom) {
        StringBuilder initials = new StringBuilder();
        if (!prenom.isEmpty()) {
            initials.append(Character.toUpperCase(prenom.charAt(0)));
        }
        if (!nom.isEmpty()) {
=======
    private String joinName(String nom, String prenom) {
        String safeNom = nom == null ? "" : nom.trim();
        String safePrenom = prenom == null ? "" : prenom.trim();
        return (safePrenom + " " + safeNom).trim();
    }

    private String createInitials(String nom, String prenom) {
        StringBuilder initials = new StringBuilder();
        if (prenom != null && !prenom.isEmpty()) {
            initials.append(Character.toUpperCase(prenom.charAt(0)));
        }
        if (nom != null && !nom.isEmpty()) {
>>>>>>> Stashed changes
            initials.append(Character.toUpperCase(nom.charAt(0)));
        }
        return initials.length() == 0 ? "ES" : initials.toString();
    }
<<<<<<< Updated upstream

    private void loadMyPublications() {

        if (currentUser == null) {
            return;
        }

        String email = currentUser.getEmail();


        db.collection("publications")
                .whereEqualTo("auteurId", email)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    publications.clear();

                    for (var doc : queryDocumentSnapshots) {

                        Publication publication =
                                doc.toObject(Publication.class);

                        publication.setDocumentId(doc.getId());

                        publications.add(publication);
                    }
                    updateStats();
                    publicationAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Erreur chargement publications",
                                Toast.LENGTH_SHORT
                        ).show()
                );
    }

    private void updateStats() {

        int annonces = 0;

        for (Publication publication : publications) {

            String type = publication.getType();

            if (type == null) continue;

            if (type.equalsIgnoreCase("tutorat")) {
                annonces++;
            }

            if (type.equalsIgnoreCase("stages")) {
                annonces++;
            }
            if (type.equalsIgnoreCase("ressources")) {
                annonces++;
            }
        }

        tvCountAnnonces.setText(String.valueOf(annonces));
    }
=======
>>>>>>> Stashed changes
}
