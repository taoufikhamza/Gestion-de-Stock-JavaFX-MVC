package org.stockmaster.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import org.stockmaster.dao.FournisseurDAO;
import org.stockmaster.models.Fournisseur;
import java.util.Optional;

public class FournisseurController {

    @FXML
    private TableView<Fournisseur> fournisseurTable;
    @FXML
    private TableColumn<Fournisseur, Integer> idColumn;
    @FXML
    private TableColumn<Fournisseur, String> nomColumn;

    @FXML
    private TextField searchField;

    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private ObservableList<Fournisseur> fournisseurList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));

        loadFournisseurs();

        // Search functionality
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterList(newValue);
        });
    }

    private void loadFournisseurs() {
        fournisseurList.setAll(fournisseurDAO.getAllFournisseurs());
        fournisseurTable.setItems(fournisseurList);
    }

    private void filterList(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            fournisseurTable.setItems(fournisseurList);
            return;
        }

        ObservableList<Fournisseur> filteredList = FXCollections.observableArrayList();
        for (Fournisseur f : fournisseurList) {
            if (f.getNom().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(f);
            }
        }
        fournisseurTable.setItems(filteredList);
    }

    @FXML
    private void handleAjouter() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ajouter un fournisseur");
        dialog.setHeaderText("Nouveau Fournisseur");
        dialog.setContentText("Nom:");

        // Style the dialog
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nom -> {
            if (!nom.trim().isEmpty()) {
                if (fournisseurDAO.createFournisseur(nom)) {
                    loadFournisseurs();
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Fournisseur ajouté !");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ajouter le fournisseur.");
                }
            }
        });
    }

    @FXML
    private void handleModifier() {
        Fournisseur selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un fournisseur.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getNom());
        dialog.setTitle("Modifier Fournisseur");
        dialog.setHeaderText("Modifier le nom du fournisseur");
        dialog.setContentText("Nom:");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nouveauNom -> {
            if (!nouveauNom.trim().isEmpty()) {
                if (fournisseurDAO.updateFournisseur(selected.getNom(), nouveauNom)) { // Note: DAO uses name to
                                                                                       // identify, which is risky if
                                                                                       // names change, ideally should
                                                                                       // use ID. But strictly following
                                                                                       // existing DAO logic.
                    loadFournisseurs();
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Fournisseur modifié !");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de modifier.");
                }
            }
        });
    }

    @FXML
    private void handleSupprimer() {
        Fournisseur selected = fournisseurTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un fournisseur.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer " + selected.getNom() + " ?");
        alert.setContentText("Cette action est irréversible.");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (fournisseurDAO.deleteFournisseur(selected.getNom())) {
                loadFournisseurs();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer.");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        alert.showAndWait();
    }
}

