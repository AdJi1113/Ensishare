package fr.ensisa.ensishare;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class User {
    public User(){}
    public void create(String annee,String filiere, String mail, String nom, String prenom, String pwd){

        List<String> verif= Arrays.asList(mail.split("@"));
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (verif.size()==2 && verif.get(1).compareTo("uha.fr")==0) {
            Map<String, Object> item = new HashMap<>();
            auth.createUserWithEmailAndPassword(mail, pwd)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d("AUTH", "Compte créé");
                        }
                    });
            item.put("1.Nom", nom);
            item.put("2.Prénom", prenom);
            item.put("3.mail", mail);
            //item.put("4.Numéro de téléphone", phone); pas nécessaire
            item.put("5.Année", annee);
            item.put("4.Filière", filiere);

            db.collection("users")
                    .document(mail)
                    .set(item)
                    .addOnSuccessListener(documentReference -> {
                        Log.d("FIREBASE", "Ajout réussi");
                    })
                    .addOnFailureListener(e -> {
                        Log.e("FIREBASE", "Erreur", e);
                    });

        }
        else{//voir pour message d'erreur format mail
            Map<String, Object> item = new HashMap<>();
            item.put("Statut", "échec");
            db.collection("users")
                    .document(mail)
                    .set(item)
                    .addOnSuccessListener(documentReference -> {
                        Log.d("FIREBASE", "Ajout réussi");
                    })
                    .addOnFailureListener(e -> {
                        Log.e("FIREBASE", "Erreur", e);
                    });
        }

    }
    public void login(String mail,String pwd){
        FirebaseAuth auth = FirebaseAuth.getInstance();

        auth.signInWithEmailAndPassword(mail,pwd)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("AUTH", "Connecté");
                    }
                });
    }
    public void logout(){
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signOut();
    }
    public void update_info( String annee, String filiere, String phone){
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user= auth.getCurrentUser();

        Map<String, Object> data = new HashMap<>();
        data.put("5.Année", annee);
        data.put("6.Filière", filiere);
        data.put("4.Numéro de téléphone", phone);

        db.collection("users")
                .document(user.getEmail())
                .set(data, SetOptions.merge());
    }
    public static void main(){

    }
    /*public void delete(Publication p){
        if(self.mail.compareTo(p.author.mail)==0){
            p.kill();
        }
        else{
            //message d'erreur "Vous n'êtes pas l'auteur de ce post"
        }
    }*/
    /*
    boolean connecte =FirebaseAuth.getInstance().getCurrentUser() != null;
    true si connecté,false sinon
    tests

        User a = new User();
        a.create("1A","IR","moi@uha.fr","pas moi","moi","azerty123");
        a.login("moi@uha.fr","azerty123");
        a.update_info("2A","ASE","2");
     */
}