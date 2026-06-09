package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ConnectionActivity extends AppCompatActivity {
    private TextView goRegister;
    private View btnConnect;
    private EditText etEmail;
    private EditText etPassword;

    private TextView btnResetPassword;

    FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connection);


        FirebaseAuth auth = FirebaseAuth.getInstance();

        goRegister=findViewById(R.id.tvGoRegister);

        btnConnect=findViewById(R.id.btnLogin);

        etEmail=findViewById(R.id.etEmail);

        etPassword=findViewById(R.id.etPassword);

        btnResetPassword = findViewById(R.id.btnResetPassword);

        goRegister.setOnClickListener((v->{
            startActivity((new Intent(this, RegisterActivity.class)));
        }));

        btnConnect.setOnClickListener(v -> {

            String mail=etEmail.getText().toString().trim();
            String pwd=etPassword.getText().toString().trim();
            boolean valid=verif(mail);
            boolean valid2=verif(pwd);
            //vérifie que les champs du mot de passe et du mail ne sont pas vide
            if(valid && valid2) {
                auth.signInWithEmailAndPassword(mail, pwd)
                        .addOnCompleteListener(task -> {
                            //si connexion réussie ramène sur la page principale d'annonce
                            if (task.isSuccessful()) {
                                Log.d("AUTH", "Connecté");
                                Intent intent = new Intent(this, AnnoncesActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);

                            }
                            //sinon vérifie si le compte existe si oui indique une erreur à l'entrée de mot de passe
                            //sinon lui demande de créer un compte
                            else {
                                db.collection("users")
                                        .document(mail)
                                        .get()
                                        .addOnSuccessListener(queryDocumentSnapshots -> {
                                            if (!queryDocumentSnapshots.exists()) {
                                                etEmail.setError("Adresse inconnue veuillez créer un compte");
                                                etEmail.requestFocus();
                                                etPassword.setText("");
                                            } else {
                                                etPassword.setError("Mot de passe incorrect");
                                                etPassword.requestFocus();
                                                etPassword.setText("");
                                            }
                                        });

                                Log.d("AUTH", "Tentative de Connexion de :" + mail);
                            }
                        });
            }
            //demande à l'utilisateur de remplir le ou les champs vides
            else{
                if(!valid){
                    etEmail.setError("Veuillez remplir le champ");
                    etEmail.requestFocus();
                }
                if(!valid2){
                    etPassword.setError("Veuillez remplir le champ");
                    etPassword.requestFocus();
                }
            }
        });

        btnResetPassword.setOnClickListener(v -> {

            String email=etEmail.getText().toString().trim();

            if (email.isEmpty()) {
                etEmail.setError("Veuillez saisir votre adresse mail");
                return;
            }

            auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Un e-mail de réinitialisation a été envoyé.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });


    }
    public boolean verif(String field){
        boolean valid= true;
        if(field.isEmpty()){
            valid=false;
        };
        return valid;
    }
}
