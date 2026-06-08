package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends BaseNavigationActivity {

    private EditText etNom;
    private EditText etPrenom;
    private EditText etEmail;
    private EditText etPhone;
    private Spinner spinnerFiliere;
    private Spinner spinnerYear;
    private TextView tvName;
    private TextView tvEmail;
    private TextView tvBadge;
    private TextView tvInitials;
    private View btnSave;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        etNom = findViewById(R.id.etEditProfileNom);
        etPrenom = findViewById(R.id.etEditProfilePrenom);
        etEmail = findViewById(R.id.etEditProfileEmail);
        etPhone = findViewById(R.id.etEditProfilePhone);
        spinnerFiliere = findViewById(R.id.spinnerEditProfileFiliere);
        spinnerYear = findViewById(R.id.spinnerEditProfileYear);
        tvName = findViewById(R.id.tvEditProfileName);
        tvEmail = findViewById(R.id.tvEditProfileEmail);
        tvBadge = findViewById(R.id.tvEditProfileBadge);
        tvInitials = findViewById(R.id.tvEditProfileInitials);
        btnSave = findViewById(R.id.btnSaveEditProfile);

        makeReadOnly(etNom);
        makeReadOnly(etPrenom);
        makeReadOnly(etEmail);

        setupSpinner(spinnerFiliere, R.array.specialities_list);
        setupSpinner(spinnerYear, R.array.years_list);

        findViewById(R.id.btnCloseEditProfile).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnLogoutProfile).setOnClickListener(v -> logout());

        loadProfile();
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

    private void makeReadOnly(EditText field) {
        field.setKeyListener(null);
        field.setFocusable(false);
        field.setClickable(false);
        field.setLongClickable(false);
        field.setCursorVisible(false);
    }

    private void loadProfile() {
        if (currentUser == null || currentUser.getEmail() == null) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false);
            return;
        }

        etEmail.setText(currentUser.getEmail());
        tvEmail.setText(currentUser.getEmail());

        db.collection("users")
                .document(currentUser.getEmail())
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        return;
                    }

                    String nom = document.getString("1.Nom");
                    String prenom = document.getString("2.Prénom");
                    String phone = firstValue(
                            document.getString("6.Numéro de téléphone"),
                            document.getString("4.Numéro de téléphone")
                    );
                    String year = document.getString("5.Année");
                    String filiere = firstValue(
                            document.getString("4.Filière"),
                            document.getString("6.Filière")
                    );

                    etNom.setText(nom);
                    etPrenom.setText(prenom);
                    etPhone.setText(phone);
                    selectSpinnerValue(spinnerFiliere, filiere);
                    selectSpinnerValue(spinnerYear, year);
                    updateHeader(nom, prenom, filiere, year);
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this, "Impossible de charger le profil", Toast.LENGTH_SHORT).show()
                );
    }

    private void saveProfile() {
        if (currentUser == null || currentUser.getEmail() == null) {
            return;
        }

        String phone = etPhone.getText().toString().trim();
        String filiere = spinnerFiliere.getSelectedItem().toString();
        String year = spinnerYear.getSelectedItem().toString();

        Map<String, Object> updates = new HashMap<>();
        updates.put("4.Filière", filiere);
        updates.put("5.Année", year);
        updates.put("6.Numéro de téléphone", phone);
        updates.put("4.Numéro de téléphone", FieldValue.delete());
        updates.put("6.Filière", FieldValue.delete());

        btnSave.setEnabled(false);
        db.collection("users")
                .document(currentUser.getEmail())
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    btnSave.setEnabled(true);
                    updateHeader(
                            etNom.getText().toString(),
                            etPrenom.getText().toString(),
                            filiere,
                            year
                    );
                    Toast.makeText(this, "Profil mis à jour", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                })
                .addOnFailureListener(error -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur pendant la mise à jour", Toast.LENGTH_SHORT).show();
                });
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void updateHeader(String nom, String prenom, String filiere, String year) {
        String safeNom = nom == null ? "" : nom.trim();
        String safePrenom = prenom == null ? "" : prenom.trim();
        String name = (safePrenom + " " + safeNom).trim();

        tvName.setText(name.isEmpty() ? "Étudiant EnsiShare" : name);
        tvBadge.setText(buildBadge(filiere, year));
        tvInitials.setText(buildInitials(safeNom, safePrenom));
    }

    private String buildBadge(String filiere, String year) {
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
            initials.append(Character.toUpperCase(nom.charAt(0)));
        }
        return initials.length() == 0 ? "ES" : initials.toString();
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < spinner.getCount(); i++) {
            if (value.equalsIgnoreCase(spinner.getItemAtPosition(i).toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private String firstValue(String first, String second) {
        return first != null ? first : second;
    }
}
