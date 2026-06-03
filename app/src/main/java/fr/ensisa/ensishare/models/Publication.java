package fr.ensisa.ensishare.models;

public class Publication {

    private String id;
    private String auteurId;
    private String titre;
    private String description;
    private String type;
    private String datePublication;
    private String status;
    private String evaluation;
    private String categorie;

    public Publication() {
        // Obligatoire pour Firestore
    }

    public Publication(String auteurId, String titre, String description, String type,
                       String datePublication, String status, String evaluation, String categorie) {
        this.auteurId = auteurId;
        this.titre = titre;
        this.description = description;
        this.type = type;
        this.datePublication = datePublication;
        this.status = status;
        this.evaluation = evaluation;
        this.categorie = categorie;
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

    public String getStatus() {
        return status;
    }

    public String getEvaluation() {
        return evaluation;
    }

    public String getCategorie() {
        return categorie;
    }
}