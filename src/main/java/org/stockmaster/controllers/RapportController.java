package org.stockmaster.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.stockmaster.dao.ProduitDAO;
import org.stockmaster.dao.CategorieDAO;
import org.stockmaster.models.Produit;
import org.stockmaster.models.Categorie;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RapportController {

    @FXML
    private TableView<Produit> lowStockTable;
    @FXML
    private TableColumn<Produit, Integer> lowStockIdCol;
    @FXML
    private TableColumn<Produit, String> lowStockNomCol;
    @FXML
    private TableColumn<Produit, Integer> lowStockQtyCol;

    @FXML
    private TableView<Produit> priceTable;
    @FXML
    private TableColumn<Produit, String> priceNomCol;
    @FXML
    private TableColumn<Produit, Double> priceValCol;
    @FXML
    private TableColumn<Produit, Integer> priceCatCol;

    @FXML
    private PieChart categoryChart;

    private ProduitDAO produitDAO = new ProduitDAO();
    private CategorieDAO categorieDAO = new CategorieDAO();

    @FXML
    public void initialize() {
        try {
            setupTables();
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error initializing RapportController: " + e.getMessage());
            // Optional: Show alert via a helper method if needed, but printing stack trace
            // is first step
        }
    }

    private void setupTables() {
        // Low Stock Columns
        lowStockIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        lowStockNomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        lowStockQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        // Price Columns
        priceNomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        priceValCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        priceCatCol.setCellValueFactory(new PropertyValueFactory<>("categorieId"));
    }

    private void loadData() {
        List<Produit> allProduits = produitDAO.getAllProduits();

        // 1. Stock Faible (< 10)
        List<Produit> lowStock = allProduits.stream()
                .filter(p -> p.getQuantite() < 10)
                .collect(Collectors.toList());
        lowStockTable.setItems(FXCollections.observableArrayList(lowStock));

        // 2. Par Prix (Sorted)
        List<Produit> sortedByPrice = allProduits.stream()
                .sorted(Comparator.comparingDouble(Produit::getPrix))
                .collect(Collectors.toList());
        priceTable.setItems(FXCollections.observableArrayList(sortedByPrice));

        // 3. Chart Data
        List<Categorie> categories = categorieDAO.getAllCategories();
        Map<Integer, Long> counts = allProduits.stream()
                .collect(Collectors.groupingBy(Produit::getCategorieId, Collectors.counting()));

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        counts.forEach((catId, count) -> {
            String catName = categories.stream()
                    .filter(c -> c.getId() == catId)
                    .map(Categorie::getNom)
                    .findFirst().orElse("Inconnu (" + catId + ")");
            pieData.add(new PieChart.Data(catName, count));
        });
        categoryChart.setData(pieData);
    }
}
