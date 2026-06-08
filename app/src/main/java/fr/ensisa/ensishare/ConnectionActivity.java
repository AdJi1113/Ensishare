package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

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

        goRegister.setOnClickListener((v->{
            startActivity((new Intent(this, AnnoncesActivity.class)));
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


    }
    public boolean verif(String field){
        boolean valid= true;
        if(field.isEmpty()){
            valid=false;
        };
        return valid;
    }
}
