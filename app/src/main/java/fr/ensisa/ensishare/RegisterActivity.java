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

        String speciality = spinnerSpeciality.getSelectedItem().toString().trim();

        User user = new User();
        btnRegister.setEnabled(false);
        user.create(
                year,
                speciality,
                email,
                firstName,
                lastName,
                password,
                new User.CreateCallback() {
                    @Override
                    public void onSuccess() {
                        auth.signOut();
                        startActivity(new Intent(RegisterActivity.this, ConnectionActivity.class));
                        finish();
                    }

                    @Override
                    public void onError(Exception error) {
                        btnRegister.setEnabled(true);
                        Toast.makeText(
                                RegisterActivity.this,
                                "Impossible de créer le compte : " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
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
