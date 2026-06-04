package fr.ensisa.ensishare.models;

import java.util.ArrayList;
public class Publication {

    private String id;
    private String auteurId;
    private String titre;
    private String description;
    private String type;
    private String matiere;
    private String datePublication;
    private String status; //a_verifier, verifie, refuse
    private String evaluation;
    private ArrayList filtre;

    public Publication() {
        // Obligatoire pour Firestore
    }

    public Publication(String auteurId, String titre, String description, String type,
                       String datePublication,String matiere, String status, String evaluation, ArrayList filtre) {
        this.auteurId = auteurId;
        this.titre = titre;
        this.description = description;
        this.type = type;
        this.datePublication = datePublication;
        this.matiere = matiere;
        this.status = status;
        this.evaluation = evaluation;
        this.filtre = filtre;
    }

    public void setAuteurId(String auteurId) {
         this.auteurId = auteurId;
    }

    public void setTitre(String titre) {
         this.titre = titre;
    }

    public void setDescription(String description) {
        this.description=description;
    }

    public void setType(String type) {
        this.type=type;
    }

    public void setDatePublication(String datePublication) {
        this.datePublication=datePublication;
    }

    public void setMatiere(String matiere) {
        this.matiere= matiere;
    }

    public void setStatus(String status) {
        this.status=status;
    }

    public void setEvaluation(String evaluation) {
        this.evaluation = evaluation;
    }

    public void setFiltre(ArrayList filtre) {
        this.filtre=filtre;
    }

    public String getAuteurId() {
        return auteurId;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public String getDatePublication() {
        return datePublication;
    }
    public String getMatiere() {
        return matiere;
    }

    public String getStatus() {
        return status;
    }

    public String getEvaluation() {
        return evaluation;
    }

    public ArrayList getFiltre() {
        return filtre;
    }
}