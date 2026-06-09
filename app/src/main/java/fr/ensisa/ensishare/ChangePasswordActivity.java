package fr.ensisa.ensishare;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.appcompat.app.AppCompatActivity;

public class ChangePasswordActivity extends BaseNavigationActivity {

    private EditText etOldPassword;
    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private LinearLayout btnSubmitPassword;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        findViewById(R.id.btnCloseChangePassword).setOnClickListener(v -> finish());

        mAuth = FirebaseAuth.getInstance();

        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSubmitPassword = findViewById(R.id.btnSubmitPassword);

        btnSubmitPassword.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {

        String oldPassword = etOldPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (oldPassword.isEmpty()) {
            etOldPassword.setError("Ancien mot de passe requis");
            return;
        }

        if (newPassword.length() < 8) {
            etNewPassword.setError("Minimum 8 caractères");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = user.getEmail();

        AuthCredential credential =
                EmailAuthProvider.getCredential(email, oldPassword);

        user.reauthenticate(credential).addOnSuccessListener(unused -> {

                    user.updatePassword(newPassword).addOnSuccessListener(unused2 -> {

                                Toast.makeText(this, "Mot de passe modifié avec succès",
                                        Toast.LENGTH_LONG).show();

                                etOldPassword.setText("");
                                etNewPassword.setText("");
                                etConfirmPassword.setText("");
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {etOldPassword.setError("Ancien mot de passe incorrect");

                });
    }
}
