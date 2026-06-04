package fr.ensisa.ensishare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

public class RegisterActivity extends AppCompatActivity {
    private TextView GoLogin;
    private EditText etFullName;
    private EditText etPassword;
    private EditText etEmail;
    private Spinner etYear;
    private Spinner etSpeciality;
    private Button btnRegister;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        final int[] truth = new int[1];
        final int[] truth2 = new int [3];
        truth2[0]=1;truth2[2]=1;truth2[1]=1;
        // Initialisation Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        GoLogin=findViewById(R.id.tvGoLogin);

        GoLogin.setOnClickListener((v->{
            startActivity((new Intent(this, ConnectionActivity.class)));
        }));
        // Liaison avec les champs XML
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmailRegister);
        etYear = findViewById(R.id.spinnerYear);
        etSpeciality = findViewById(R.id.spinnerSpeciality);
        etPassword = findViewById(R.id.etPasswordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        String[] year_choice={"1A", "2A","3A","CPB1","CPB2"};
        String[] speciality_choice={"IR","ASE","Méca","Textile","GI"};

        etSpeciality.setEnabled(false);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                year_choice
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        etYear.setAdapter(adapter);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                speciality_choice
        );
        adapter2.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        etSpeciality.setAdapter(adapter2);
        etYear.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        String choix =
                                etYear.getSelectedItem().toString();

                        if (choix.equals("1A") || choix.equals("2A") || choix.equals("3A")) {
                            etSpeciality.setEnabled(true);
                            truth[0] =0;
                        } else {
                            etSpeciality.setEnabled(false);
                            truth[0] =1;
                        }

                    }
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });







        // Chargement des informations utilisateur
        btnRegister.setOnClickListener(v ->{
            String email=etEmail.getText().toString().trim();
            String names =etFullName.getText().toString().trim();


            String mdp =etPassword.getText().toString().trim();
            User u=new User();
            String[] noms=names.split(" ");
            String mail=email;
            String year=etYear.getSelectedItem().toString().trim();
            String password=etPassword.getText().toString().trim();
            if(truth2[0]==truth2[1]&&truth2[1]==truth2[2]&&0==truth2[2]) {
                if(truth[0] ==0){
                    String speciality=etSpeciality.getSelectedItem().toString().trim();
                    u.create(year,speciality,mail,noms[0],noms[1],password);
                }
                else{
                    u.create(year,null,mail,noms[0],noms[1],password);

                }
                startActivity((new Intent(this, ConnectionActivity.class)));

            }
            else{
                if (email.isEmpty()) {
                    etEmail.setError("Veuillez rentrer votre email");
                    truth2[0] = 1;
                } else if (email.split("@").length!=2){
                    etEmail.setError("Veuillez respecter le format requis: prenom.nom@uha.fr");
                    truth2[0] = 1;
                    }else if ("uha.fr".compareTo(email.split("@")[1]) != 0) {
                        etEmail.setError("Veuillez respecter le format requis: prenom.nom@uha.fr");
                        truth2[0] = 1;

                } else {
                    truth2[0] = 0;
                }
                if (names.isEmpty()) {
                    etFullName.setError("Veuillez rentrer votre Nom et Prénom");
                    truth2[1] = 1;
                }else{
                    truth2[1]=0;
                }
                if (mdp.isEmpty()) {
                    etPassword.setError("Veuillez rentrer votre Mot de passe");
                    truth2[2] = 1;
                }else if(mdp.length()<8){
                    etPassword.setError("La longueur du mot de passe doit être d'au moins 8 caractères");
                }
                else{
                    truth2[2]=0;
                }
            }

        } );
    }


}
