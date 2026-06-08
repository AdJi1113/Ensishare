package fr.ensisa.ensishare;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class User {

    public interface CreateCallback {
        void onSuccess();

        void onError(Exception error);
    }

    public void create(
            String annee,
            String filiere,
            String mail,
            String nom,
            String prenom,
            String pwd,
            CreateCallback callback
    ) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        auth.createUserWithEmailAndPassword(mail, pwd)
                .addOnSuccessListener(authResult -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("1.Nom", nom);
                    item.put("2.Prénom", prenom);
                    item.put("3.mail", mail);
                    item.put("4.Filière", filiere);
                    item.put("5.Année", annee);
                    item.put("6.Numéro de téléphone", null);

                    db.collection("users")
                            .document(mail)
                            .set(item)
                            .addOnSuccessListener(unused -> {
                                Log.d("FIREBASE", "Profil utilisateur ajouté");
                                callback.onSuccess();
                            })
                            .addOnFailureListener(error -> {
                                Log.e("FIREBASE", "Erreur profil utilisateur", error);
                                callback.onError(error);
                            });
                })
                .addOnFailureListener(error -> {
                    Log.e("AUTH", "Erreur création du compte", error);
                    callback.onError(error);
                });
    }

    public void login(String mail, String pwd) {
        FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(mail, pwd)
                .addOnSuccessListener(authResult ->
                        Log.d("AUTH", "Connecté")
                );
    }

    public void logout() {
        FirebaseAuth.getInstance().signOut();
    }

    public void update_info(String annee, String filiere, String phone) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("4.Filière", filiere);
        data.put("5.Année", annee);
        data.put("6.Numéro de téléphone", phone);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getEmail())
                .set(data, SetOptions.merge());
    }
}
