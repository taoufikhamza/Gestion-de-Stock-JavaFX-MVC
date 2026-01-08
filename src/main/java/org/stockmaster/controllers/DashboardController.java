
package org.stockmaster.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.fxml.FXMLLoader;
import java.io.IOException;
import org.stockmaster.App;
import org.stockmaster.dao.ProduitDAO;
import org.stockmaster.dao.FournisseurDAO;

public class DashboardController {

    @FXML
    private BorderPane mainLayout;

    @FXML
    private Label totalProduitsLabel;

    @FXML
    private Label totalFournisseursLabel;

    @FXML
    private Label stockFaibleLabel;

    private ProduitDAO produitDAO = new ProduitDAO();
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();

    @FXML
    public void initialize() {
        if (mainLayout != null) {
            // We are in the Shell (dashboard.fxml)
            // Load the default view (Dashboard Home)
            showDashboard();
        } else {
            // We are in a Content View (dashboard_home.fxml)
            // Update the stats
            updateStats();
        }
    }

    private void updateStats() {
        // Guard against null labels (e.g. if running in Shell controller)
        if (totalProduitsLabel == null)
            return;

        // In a real scenario, we might want to run this asynchronously or cache it
        try {
            int prodCount = produitDAO.getAllProduits().size();
            int fournCount = fournisseurDAO.getAllFournisseurs().size();
            long lowStockCount = produitDAO.getAllProduits().stream()
                    .filter(p -> p.getQuantite() < 10)
                    .count();

            totalProduitsLabel.setText(String.valueOf(prodCount));
            totalFournisseursLabel.setText(String.valueOf(fournCount));
            stockFaibleLabel.setText(String.valueOf(lowStockCount));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showDashboard() {
        // Load default view
        loadView("dashboard_home");
    }

    @FXML
    private void showFournisseurs() {
        loadView("fournisseurs");
    }

    @FXML
    private void showProduits() {
        loadView("produits");
    }

    @FXML
    private void showStocks() {
        loadView("stocks");
    }

    @FXML
    private void showRapports() {
        loadView("rapports");
    }

    private void loadView(String viewName) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/views/" + viewName + ".fxml"));
            Pane view = loader.load();
            mainLayout.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            // Show Alert to User
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur de Chargement");
            alert.setHeaderText("Impossible de charger la vue : " + viewName);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            alert.showAndWait();
        }
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
    }
}
