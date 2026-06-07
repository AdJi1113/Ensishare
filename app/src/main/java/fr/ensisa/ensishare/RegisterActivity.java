package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private TextView tvGoLogin;
    private EditText etFullName;
    private EditText etPassword;
    private EditText etEmail;
    private Spinner spinnerYear;
    private Spinner spinnerSpeciality;
    private View btnRegister;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private boolean specialityRequired = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvGoLogin = findViewById(R.id.tvGoLogin);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmailRegister);
        etPassword = findViewById(R.id.etPasswordRegister);
        spinnerYear = findViewById(R.id.spinnerYear);
        spinnerSpeciality = findViewById(R.id.spinnerSpeciality);
        btnRegister = findViewById(R.id.btnRegister);

        setupSpinner(spinnerYear, R.array.years_list);
        setupSpinner(spinnerSpeciality, R.array.specialities_list);

        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String year = spinnerYear.getSelectedItem().toString();

                if (year.equals("1A") || year.equals("2A") || year.equals("3A")) {
                    spinnerSpeciality.setEnabled(true);
                    specialityRequired = true;
                } else {
                    spinnerSpeciality.setSelection(getSpecialityIndex("Aucun"));
                    spinnerSpeciality.setEnabled(false);
                    specialityRequired = false;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, ConnectionActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void setupSpinner(Spinner spinner, int arrayId) {
        if (spinner == null) {
            return;
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                arrayId,
                R.layout.spinner_item
        );

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private int getSpecialityIndex(String value) {
        for (int i = 0; i < spinnerSpeciality.getCount(); i++) {
            if (spinnerSpeciality.getItemAtPosition(i).toString().equals(value)) {
                return i;
            }
        }
        return 0;
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String fullName = etFullName.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String year = spinnerYear.getSelectedItem().toString().trim();

        if (!validateFields(email, fullName, password)) {
            return;
        }

        String[] names = fullName.split("\\s+", 2);
        String firstName = names[0];
        String lastName = names.length > 1 ? names[1] : "";

        String speciality = null;
        if (specialityRequired) {
            speciality = spinnerSpeciality.getSelectedItem().toString().trim();
        }

        User user = new User();
        user.create(year, speciality, email, firstName, lastName, password);

        startActivity(new Intent(this, ConnectionActivity.class));
        finish();
    }

    private boolean validateFields(String email, String fullName, String password) {
        boolean valid = true;

        if (email.isEmpty()) {
            etEmail.setError("Veuillez rentrer votre email");
            valid = false;
        } else if (!email.matches("^[a-zA-Z]+\\.[a-zA-Z]+@uha\\.fr$")) {
            etEmail.setError("Veuillez respecter le format requis: prenom.nom@uha.fr");
            valid = false;
        }

        if (fullName.isEmpty()) {
            etFullName.setError("Veuillez rentrer votre Nom et Prénom");
            valid = false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Veuillez rentrer votre Mot de passe");
            valid = false;
        } else if (password.length() < 8) {
            etPassword.setError("La longueur du mot de passe doit être d'au moins 8 caractères");
            valid = false;
        }

        return valid;
    }
}
