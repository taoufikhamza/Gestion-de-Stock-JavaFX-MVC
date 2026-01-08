package org.stockmaster.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.stockmaster.dao.ProduitDAO;
import org.stockmaster.models.Produit;
import javafx.util.StringConverter;
import java.util.Optional;

public class StockController {

    @FXML
    private ComboBox<Produit> produitCombo;
    @FXML
    private TextField quantiteField;
    @FXML
    private Label currentStockLabel;

    private ProduitDAO produitDAO = new ProduitDAO();

    @FXML
    public void initialize() {
        produitCombo.setItems(FXCollections.observableArrayList(produitDAO.getAllProduits()));

        // Converter to show names in combo
        produitCombo.setConverter(new StringConverter<Produit>() {
            @Override
            public String toString(Produit p) {
                return p == null ? "" : p.getNom() + " (Stock: " + p.getQuantite() + ")";
            }

            @Override
            public Produit fromString(String string) {
                return null; // Not needed
            }
        });

        produitCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                currentStockLabel.setText("Stock actuel: " + newVal.getQuantite());
            } else {
                currentStockLabel.setText("-");
            }
        });
    }

    @FXML
    private void handleEntree() {
        updateStock(true);
    }

    @FXML
    private void handleSortie() {
        updateStock(false);
    }

    private void updateStock(boolean isEntry) {
        Produit selected = produitCombo.getValue();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélectionnez un produit.");
            return;
        }

        try {
            int qte = Integer.parseInt(quantiteField.getText());
            if (qte <= 0) {
                showAlert(Alert.AlertType.WARNING, "La quantité doit être positive.");
                return;
            }

            int newQte = isEntry ? selected.getQuantite() + qte : selected.getQuantite() - qte;

            if (newQte < 0) {
                showAlert(Alert.AlertType.ERROR, "Stock insuffisant.");
                return;
            }

            if (produitDAO.updateQuantite(selected.getNom(), newQte)) {
                showAlert(Alert.AlertType.INFORMATION, "Stock mis à jour ! Nouveau stock: " + newQte);
                selected.setQuantite(newQte); // Update local object
                // Refresh list item display?
                produitCombo.getItems().set(produitCombo.getItems().indexOf(selected), selected);
                currentStockLabel.setText("Stock actuel: " + newQte);
                quantiteField.clear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur base de données.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Quantité invalide.");
        }
    }

    private void showAlert(Alert.AlertType type, String content) {
        Alert alert = new Alert(type);
        alert.setContentText(content);
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        alert.showAndWait();
    }
}

