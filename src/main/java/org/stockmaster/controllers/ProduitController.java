package org.stockmaster.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.stockmaster.dao.ProduitDAO;
import org.stockmaster.models.Produit;
import org.stockmaster.models.ProduitPerissable;
import org.stockmaster.models.ProduitElectronique;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Optional;

public class ProduitController {

    @FXML
    private TableView<Produit> produitTable;
    @FXML
    private TableColumn<Produit, Integer> idColumn;
    @FXML
    private TableColumn<Produit, String> nomColumn;
    @FXML
    private TableColumn<Produit, String> typeColumn;
    @FXML
    private TableColumn<Produit, Double> prixColumn;
    @FXML
    private TableColumn<Produit, Integer> stockColumn;
    @FXML
    private TableColumn<Produit, String> detailsColumn; // For date peremption or warranty

    @FXML
    private TextField searchField;

    private ProduitDAO produitDAO = new ProduitDAO();
    private ObservableList<Produit> produitList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        // Custom cell value for details based on type
        detailsColumn.setCellValueFactory(cellData -> {
            Produit p = cellData.getValue();
            if (p instanceof ProduitPerissable) {
                return new javafx.beans.property.SimpleStringProperty(
                        "Exp: " + ((ProduitPerissable) p).getDatePeremption());
            } else if (p instanceof ProduitElectronique) {
                return new javafx.beans.property.SimpleStringProperty(
                        "Garantie: " + ((ProduitElectronique) p).getGarantieMois() + " mois");
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        loadProduits();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterList(newValue);
        });
    }

    private void loadProduits() {
        produitList.setAll(produitDAO.getAllProduits());
        produitTable.setItems(produitList);
    }

    private void filterList(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            produitTable.setItems(produitList);
            return;
        }

        ObservableList<Produit> filtered = FXCollections.observableArrayList();
        for (Produit p : produitList) {
            if (p.getNom().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(p);
            }
        }
        produitTable.setItems(filtered);
    }

    @FXML
    private void handleAjouter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/produit_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Ajouter un Produit");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            // Apply CSS
            stage.getScene().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            stage.showAndWait();
            loadProduits(); // Refresh after close

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleModifier() {
        Produit selected = produitTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit.");
            return;
        }

        // For simplicity reusing the add form or simple update logic
        // Since the prompt logic in Console was simple, let's implement a simple direct
        // editing dialog here or redirect to form
        // Re-using form is better but requires passing data.
        // Let's implement a simple update for common fields for now to keep it
        // consistent with the console features

        // Actually, let's pass the product to the form controller if possible
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/produit_form.fxml"));
            Parent root = loader.load();
            ProduitFormController controller = loader.getController();
            controller.setProduit(selected); // We need to implement this

            Stage stage = new Stage();
            stage.setTitle("Modifier un Produit");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.getScene().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            stage.showAndWait();
            loadProduits();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSupprimer() {
        Produit selected = produitTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer " + selected.getNom() + " ?");
        alert.setContentText("Cette action est irréversible.");
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (produitDAO.deleteProduit(selected.getNom())) {
                loadProduits();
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

