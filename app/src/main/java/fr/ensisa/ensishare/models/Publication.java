package fr.ensisa.ensishare.models;

public class Publication {

    private String id;
    private String auteurId;

    private String titre;
    private String description;

    private String type;      // tutorat, cours, stage, bon_plan
    private String matiere;
    private String annee;
    private String filiere;

    private String datePublication;

    private String status;    // en_attente, valide, refuse
    private String documentId;

    public Publication() {
        // Obligatoire Firestore
    }

    public Publication(String auteurId, String titre, String description, String type,
                       String matiere, String annee, String filiere,
                       String datePublication, String status) {

        this.auteurId = auteurId;
        this.titre = titre;
        this.description = description;
        this.type = type;
        this.matiere = matiere;
        this.annee = annee;
        this.filiere = filiere;
        this.datePublication = datePublication;
        this.status = status;
    }

    // GETTERS

    public String getId() {
        return id;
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

    public String getMatiere() {
        return matiere;
    }

    public String getAnnee() {
        return annee;
    }

    public String getFiliere() {
        return filiere;
    }

    public String getDatePublication() {
        return datePublication;
    }

    public String getStatus() {
        return status;
    }

    public String getDocumentId() { return documentId; }

    // SETTERS

    public void setId(String id) {
        this.id = id;
    }

    public void setAuteurId(String auteurId) {
        this.auteurId = auteurId;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
    }

    public void setAnnee(String annee) {
        this.annee = annee;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public void setDatePublication(String datePublication) {
        this.datePublication = datePublication;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}
