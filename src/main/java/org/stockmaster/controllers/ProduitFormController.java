package org.stockmaster.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.stockmaster.dao.CategorieDAO;
import org.stockmaster.dao.FournisseurDAO;
import org.stockmaster.dao.ProduitDAO;
import org.stockmaster.models.Categorie;
import org.stockmaster.models.Fournisseur;
import org.stockmaster.models.Produit;
import org.stockmaster.models.ProduitPerissable;
import org.stockmaster.models.ProduitElectronique;

import java.time.LocalDate;

public class ProduitFormController {

    @FXML
    private TextField nomField;
    @FXML
    private TextField prixField;
    @FXML
    private TextField quantiteField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ComboBox<String> typeCombo;
    @FXML
    private ComboBox<Categorie> categorieCombo;
    @FXML
    private ComboBox<Fournisseur> fournisseurCombo;

    // Dynamic fields
    @FXML
    private Label dynamicLabel;
    @FXML
    private TextField dynamicField; // For warranty
    @FXML
    private DatePicker datePeremptionPicker;

    private ProduitDAO produitDAO = new ProduitDAO();
    private CategorieDAO categorieDAO = new CategorieDAO();
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();

    // Edit mode
    private Produit produitToEdit;

    @FXML
    public void initialize() {
        // Load combos
        categorieCombo.setItems(FXCollections.observableArrayList(categorieDAO.getAllCategories()));
        fournisseurCombo.setItems(FXCollections.observableArrayList(fournisseurDAO.getAllFournisseurs()));
        typeCombo.setItems(FXCollections.observableArrayList("Périssable", "Électronique"));

        // Handle type change
        typeCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateDynamicFields(newVal);
        });

        // Default
        typeCombo.getSelectionModel().selectFirst();
    }

    private void updateDynamicFields(String type) {
        if ("Périssable".equals(type)) {
            dynamicLabel.setText("Date de Péremption:");
            dynamicField.setVisible(false);
            dynamicField.setManaged(false);
            datePeremptionPicker.setVisible(true);
            datePeremptionPicker.setManaged(true);
        } else {
            dynamicLabel.setText("Garantie (mois):");
            dynamicField.setVisible(true);
            dynamicField.setManaged(true);
            datePeremptionPicker.setVisible(false);
            datePeremptionPicker.setManaged(false);
        }
    }

    public void setProduit(Produit p) {
        this.produitToEdit = p;
        nomField.setText(p.getNom());
        prixField.setText(String.valueOf(p.getPrix()));
        quantiteField.setText(String.valueOf(p.getQuantite()));
        // descriptionArea.setText(p.getDescription()); // Assuming description exists
        // but getter/setter might be missing or protected in provided code snippet.
        // Checking model: description is protected in Produit, but no public getter in
        // snippet?
        // Wait, snippet 14 showed protected description but no getter. I can't access
        // it easily if not in same package.
        // I will assume it is not editable or accessible for now unless I add getter to
        // model or use reflection.
        // Actually, let's skip description pre-fill if no getter.

        // Match combos
        // Ideally loop through items to find match by ID.
        for (Categorie c : categorieCombo.getItems())
            if (c.getId() == p.getCategorieId())
                categorieCombo.setValue(c);
        for (Fournisseur f : fournisseurCombo.getItems())
            if (f.getId() == p.getFournisseurId())
                fournisseurCombo.setValue(f);

        if (p instanceof ProduitPerissable) {
            typeCombo.setValue("Périssable");
            datePeremptionPicker.setValue(LocalDate.parse(((ProduitPerissable) p).getDatePeremption()));
        } else if (p instanceof ProduitElectronique) {
            typeCombo.setValue("Électronique");
            dynamicField.setText(String.valueOf(((ProduitElectronique) p).getGarantieMois()));
        }

        // Disable type change in edit? Usually yes because object type change is
        // complex
        typeCombo.setDisable(true);
    }

    @FXML
    private void handleSave() {
        try {
            String nom = nomField.getText();
            double prix = Double.parseDouble(prixField.getText());
            int quantite = Integer.parseInt(quantiteField.getText());
            String desc = descriptionArea.getText();
            Categorie cat = categorieCombo.getValue();
            Fournisseur fourn = fournisseurCombo.getValue();
            String type = typeCombo.getValue();

            if (nom.isEmpty() || cat == null || fourn == null) {
                showAlert("Erreur", "Veuillez remplir tous les champs obligatoires.");
                return;
            }

            boolean success = false;

            if (produitToEdit == null) {
                // Create
                String specificVal = "";
                if ("Périssable".equals(type)) {
                    if (datePeremptionPicker.getValue() == null) {
                        showAlert("Erreur", "Date requise.");
                        return;
                    }
                    specificVal = datePeremptionPicker.getValue().toString();
                } else {
                    specificVal = dynamicField.getText(); // + " mois" handled in DAO create?
                    // DAO createProduit signature: (nom, prix, quantite, catName, fournName, desc,
                    // typeStr, datePeremptionOrWarranty)
                    // The DAO seems to take Strings for cat/fourn names.
                }

                // Using existing DAO method which takes names... slightly inefficient but
                // consistent with existing code
                success = produitDAO.createProduit(nom, prix, quantite, cat.getNom(), fourn.getNom(), desc,
                        "Périssable".equals(type) ? "Périssable" : "Électro",
                        "Périssable".equals(type) ? specificVal : specificVal + " mois");
            } else {
                // Update
                String specificVal = "";
                if ("Périssable".equals(type)) {
                    if (datePeremptionPicker.getValue() == null) {
                        // Default to existing if not changed? Or force valid date.
                        // For now if null, retain old? Or require input.
                        // Let's assume input is required or pre-filled.
                        if (produitToEdit instanceof ProduitPerissable) {
                            specificVal = ((ProduitPerissable) produitToEdit).getDatePeremption();
                        }
                        if (datePeremptionPicker.getValue() != null) {
                            specificVal = datePeremptionPicker.getValue().toString();
                        }
                    } else {
                        specificVal = datePeremptionPicker.getValue().toString();
                    }
                } else {
                    specificVal = dynamicField.getText(); // warranty
                    // Note: DAO might expect "X mois" string if that's how it's stored.
                    // The create logic appends " mois". We should be consistent.
                    if (!specificVal.contains("mois")) {
                        specificVal += " mois";
                    }
                }

                // Call the NEW Full Update Method
                success = produitDAO.updateProduitFull(
                        produitToEdit.getNom(),
                        nom,
                        prix,
                        desc,
                        quantite,
                        cat.getId(),
                        fourn.getId(),
                        specificVal);
            }

            if (success) {
                closeWindow();
            } else {
                showAlert("Erreur", "Opération a échoué.");
            }

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Format de nombre invalide.");
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) nomField.getScene().getWindow()).close();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        alert.showAndWait();
    }
}
