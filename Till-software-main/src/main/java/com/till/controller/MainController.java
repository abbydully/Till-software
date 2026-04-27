package com.till.controller;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.layout.Priority;
import javafx.scene.text.TextAlignment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainController {

    // ── FXML ─────────────────────────────────────────────────────────────────
    @FXML private FlowPane categoryPane;
    @FXML private FlowPane productPane;
    @FXML private Label productSectionLabel;
    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String>   nameCol;
    @FXML private TableColumn<CartItem, Integer>  qtyCol;
    @FXML private TableColumn<CartItem, Double>   priceCol;
    @FXML private TableColumn<CartItem, Double>   subtotalCol;
    @FXML private TableColumn<CartItem, CartItem> actionCol;
    @FXML private Label     totalLabel;
    @FXML private Label     discountLabel;
    @FXML private Button    clearBtn;
    @FXML private Button    addBagBtn;
    @FXML private Button    discountBtn;
    @FXML private Button    splitBillBtn;
    @FXML private TextField cashField;
    @FXML private Button    payCashBtn;
    @FXML private Button    payCardBtn;
    @FXML private Button    receiptBtn;
    @FXML private Button    endOfDayBtn;
    @FXML private Button    adminBtn;
    @FXML private Button    logoutBtn;
    @FXML private Button    refundBtn;
    @FXML private Label     statusLabel;

    // ── Data ─────────────────────────────────────────────────────────────────
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final List<RefundRecord>       refundLog = new ArrayList<>();
    private String selectedCategory = "All";
    private double discountAmount   = 0.0;
    private String discountDesc     = "";
    private String lastReceipt      = "";

    private final List<Product> allProducts = Arrays.asList(
            new Product("Cappuccino",       3.80, "Beverages",     "Dairy, Caffeine"),
            new Product("Espresso",         3.20, "Beverages",     "Caffeine"),
            new Product("Cola",             1.80, "Beverages",     "None"),
            new Product("Water",            1.00, "Beverages",     "None"),
            new Product("Juice",            2.00, "Beverages",     "None"),
            new Product("Croissant",        2.50, "Bakery",        "Gluten, Dairy, Eggs"),
            new Product("Doughnut",         1.80, "Bakery",        "Gluten, Dairy, Eggs"),
            new Product("Baguette",         2.20, "Bakery",        "Gluten"),
            new Product("Cheese",           2.00, "Miscellaneous", "Dairy"),
            new Product("Knife",           30.00, "Miscellaneous", "None"),
            new Product("Cheesecake Slice", 4.50, "Desserts",      "Gluten, Dairy, Eggs"),
            new Product("Ice Cream",        3.00, "Desserts",      "Dairy, Eggs"),
            new Product("Brownie",          2.80, "Desserts",      "Gluten, Dairy, Eggs, Nuts"),
            new Product("Chewing Tobacco", 10.00, "Tobacco",       "None"),
            new Product("Cigarettes",       9.50, "Tobacco",       "None"),
            new Product("Vodka",           30.00, "Alcohol",       "None"),
            new Product("Whisky",          20.00, "Alcohol",       "Gluten"),
            new Product("Beer",             4.50, "Alcohol",       "Gluten"),
            new Product("Wine",             6.00, "Alcohol",       "Sulphites"),
            new Product("Crisps",           1.20, "Snacks",        "Gluten, Dairy"),
            new Product("Chocolate Bar",    1.50, "Snacks",        "Dairy, Nuts, Gluten"),
            new Product("Nuts",             2.50, "Snacks",        "Nuts")
    );

    private final List<String> categories = Arrays.asList(
            "All","Alcohol","Bakery","Beverages","Desserts","Miscellaneous","Snacks","Tobacco"
    );

    private static final String PRODUCT_BTN =
            "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 13; " +
                    "-fx-font-weight: bold; -fx-background-radius: 6 0 0 6; -fx-cursor: hand;";
    private static final String INFO_BTN =
            "-fx-background-color: #1e8449; -fx-text-fill: white; -fx-font-size: 11; " +
                    "-fx-font-weight: bold; -fx-background-radius: 0 6 6 0; -fx-cursor: hand; -fx-padding: 0 6;";
    private static final String CAT_SELECTED =
            "-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-size: 12; " +
                    "-fx-font-weight: bold; -fx-background-radius: 4; -fx-cursor: hand; -fx-padding: 6 14;";
    private static final String CAT_NORMAL =
            "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12; " +
                    "-fx-background-radius: 4; -fx-cursor: hand; -fx-padding: 6 14;";

    @FXML
    public void initialize() {
        buildCategoryButtons();
        buildProductGrid("All");
        setupCartTable();
        setupButtons();
    }

    private void buildCategoryButtons() {
        categoryPane.getChildren().clear();
        for (String cat : categories) {
            Button btn = new Button(cat);
            btn.setStyle(cat.equals(selectedCategory) ? CAT_SELECTED : CAT_NORMAL);
            btn.setOnAction(e -> {
                selectedCategory = cat;
                buildCategoryButtons();
                buildProductGrid(cat);
                productSectionLabel.setText(cat.equals("All") ? "All Products" : cat);
            });
            categoryPane.getChildren().add(btn);
        }
    }

    private void buildProductGrid(String category) {
        productPane.getChildren().clear();
        for (Product p : allProducts) {
            if (!category.equals("All") && !p.getCategory().equals(category)) continue;

            Button productBtn = new Button(p.getName() + "\n£" + String.format("%.2f", p.getPrice()));
            productBtn.setPrefSize(105, 80);
            productBtn.setStyle(PRODUCT_BTN);
            productBtn.setWrapText(true);
            productBtn.setTextAlignment(TextAlignment.CENTER);
            productBtn.setOnAction(e -> addToCart(p));

            Button infoBtn = new Button("ⓘ");
            infoBtn.setPrefSize(25, 80);
            infoBtn.setStyle(INFO_BTN);
            infoBtn.setOnAction(e -> showAllergenInfo(p));

            HBox tile = new HBox(0, productBtn, infoBtn);
            tile.setAlignment(Pos.CENTER);
            productPane.getChildren().add(tile);
        }
    }

    private void showAllergenInfo(Product p) {
        boolean hasAllergens = !p.getAllergens().equalsIgnoreCase("none");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Allergen Information");
        alert.setHeaderText(p.getName() + (hasAllergens ? " ⚠ Contains Allergens" : " ✓ No Allergens"));
        String content = hasAllergens
                ? "⚠ ALLERGENS PRESENT:\n\n• " + p.getAllergens().replace(", ", "\n• ") +
                "\n\nPlease inform the customer before serving."
                : "✓ No listed allergens.\n\nAlways check with kitchen staff if in doubt.";
        alert.setContentText(content);
        alert.getDialogPane().setStyle(hasAllergens
                ? "-fx-border-color: #e74c3c; -fx-border-width: 3;"
                : "-fx-border-color: #27ae60; -fx-border-width: 3;");
        alert.showAndWait();
    }

    private void setupCartTable() {
        nameCol.setCellValueFactory(d -> d.getValue().nameProperty());
        nameCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setTooltip(null); return; }
                CartItem item = getTableView().getItems().get(getIndex());
                String note = item.getNotes();
                setText(note != null && !note.isEmpty() ? v + " 📝" : v);
                setTooltip(note != null && !note.isEmpty() ? new Tooltip("Note: " + note) : null);
            }
        });

        qtyCol.setCellValueFactory(d -> d.getValue().qtyProperty().asObject());
        priceCol.setCellValueFactory(d -> d.getValue().priceProperty().asObject());
        subtotalCol.setCellValueFactory(d -> d.getValue().subtotalProperty().asObject());

        priceCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("£%.2f", v));
            }
        });
        subtotalCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("£%.2f", v));
            }
        });

        actionCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue()));
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button plus = new Button("+");
            private final Button del  = new Button("✕");
            private final Button edit = new Button("✎");
            private final HBox   box  = new HBox(3, plus, del, edit);
            {
                box.setAlignment(Pos.CENTER);
                plus.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 3; -fx-cursor: hand;");
                del.setStyle("-fx-background-color:  #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 3; -fx-cursor: hand;");
                edit.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 3; -fx-cursor: hand;");

                plus.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    item.setQty(item.getQty() + 1);
                    cartTable.refresh();
                    updateTotal();
                });
                del.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    if (item.getQty() > 1) { item.setQty(item.getQty() - 1); cartTable.refresh(); }
                    else cartItems.remove(item);
                    updateTotal();
                });
                edit.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    showEditLineDialog(item);
                });
            }
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        cartTable.setItems(cartItems);
    }

    private void showEditLineDialog(CartItem item) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Line");
        dialog.setHeaderText("Editing: " + item.getName());

        Spinner<Integer> qtySpinner = new Spinner<>(1, 999, item.getQty());
        qtySpinner.setEditable(true);
        qtySpinner.setPrefWidth(80);

        TextField noteField = new TextField(item.getNotes() != null ? item.getNotes() : "");
        noteField.setPromptText("e.g. No ice, extra hot, allergy note...");
        noteField.setPrefWidth(280);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Quantity:"),             0, 0); grid.add(qtySpinner, 1, 0);
        grid.add(new Label("Special Instructions:"), 0, 1); grid.add(noteField,  1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                item.setQty(qtySpinner.getValue());
                item.setNotes(noteField.getText().trim());
                cartTable.refresh();
                updateTotal();
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void setupButtons() {

        addBagBtn.setOnAction(e -> {
            for (CartItem item : cartItems) {
                if (item.getName().equals("Carrier Bag")) {
                    item.setQty(item.getQty() + 1);
                    cartTable.refresh();
                    updateTotal();
                    setStatus("Added bag.");
                    return;
                }
            }
            cartItems.add(new CartItem("Carrier Bag", 1, 0.30));
            updateTotal();
            setStatus("Added bag (30p).");
        });

        discountBtn.setOnAction(e -> showDiscountDialog());

        clearBtn.setOnAction(e -> {
            cartItems.clear();
            discountAmount = 0.0;
            discountDesc   = "";
            discountLabel.setText("");
            updateTotal();
            setStatus("Basket cleared.");
        });

        splitBillBtn.setOnAction(e -> showSplitBillDialog());

        payCashBtn.setOnAction(e -> {
            if (cartItems.isEmpty()) { setStatus("Cart is empty."); return; }
            String txt = cashField.getText().trim();
            if (txt.isEmpty()) { setStatus("Please enter cash amount."); return; }
            try {
                double given = Double.parseDouble(txt);
                double total = currentTotal();
                if (given < total) {
                    setStatus("Not enough cash! Short by £" + String.format("%.2f", total - given));
                    return;
                }
                lastReceipt = buildReceipt("Cash", given, given - total);
                showReceiptDialog(lastReceipt, true);
                cartItems.clear();
                cashField.clear();
                discountAmount = 0.0; discountDesc = "";
                discountLabel.setText("");
                updateTotal();
                setStatus("Ready");
            } catch (NumberFormatException ex) {
                setStatus("Please enter a valid amount.");
            }
        });

        payCardBtn.setOnAction(e -> {
            if (cartItems.isEmpty()) { setStatus("Cart is empty."); return; }
            lastReceipt = buildReceipt("Card", 0, 0);
            showReceiptDialog(lastReceipt, true);
            cartItems.clear();
            discountAmount = 0.0; discountDesc = "";
            discountLabel.setText("");
            updateTotal();
            setStatus("Ready");
        });

        receiptBtn.setOnAction(e -> {
            if (lastReceipt.isEmpty()) { setStatus("No receipt to show yet."); return; }
            showReceiptDialog(lastReceipt, false);
        });

        endOfDayBtn.setOnAction(e -> showEndOfDayReport());
        adminBtn.setOnAction(e -> showAdminDialog());
        logoutBtn.setOnAction(e -> showAlert("Logout", "You have been logged out."));
        refundBtn.setOnAction(e -> showRefundDialog());
    }

    private void showDiscountDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Apply Discount");
        dialog.setHeaderText("Apply a discount to this order");

        ToggleGroup tg = new ToggleGroup();
        RadioButton pctBtn = new RadioButton("Percentage (%)");
        RadioButton fixBtn = new RadioButton("Fixed Amount (£)");
        pctBtn.setToggleGroup(tg); pctBtn.setSelected(true);
        fixBtn.setToggleGroup(tg);

        TextField amountField = new TextField();
        amountField.setPromptText("e.g. 10");

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

        Button applyBtn = new Button("Apply Discount");
        applyBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        applyBtn.setMaxWidth(Double.MAX_VALUE);

        Button removeBtn = new Button("Remove Discount");
        removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        removeBtn.setMaxWidth(Double.MAX_VALUE);

        applyBtn.setOnAction(e -> {
            try {
                double val = Double.parseDouble(amountField.getText().trim());
                if (val <= 0) throw new NumberFormatException();
                double subtotal = cartItems.stream().mapToDouble(CartItem::getSubtotal).sum();
                if (pctBtn.isSelected()) {
                    if (val > 100) { resultLabel.setText("Max 100%."); return; }
                    discountAmount = subtotal * (val / 100.0);
                    discountDesc   = String.format("%.0f%% off", val);
                } else {
                    if (val > subtotal) { resultLabel.setText("Discount exceeds total."); return; }
                    discountAmount = val;
                    discountDesc   = String.format("£%.2f off", val);
                }
                discountLabel.setText("Discount: -£" + String.format("%.2f", discountAmount) + " (" + discountDesc + ")");
                updateTotal();
                resultLabel.setText("✓ Discount applied.");
            } catch (NumberFormatException ex) {
                resultLabel.setText("Enter a valid number.");
            }
        });

        removeBtn.setOnAction(e -> {
            discountAmount = 0.0; discountDesc = "";
            discountLabel.setText("");
            updateTotal();
            resultLabel.setText("Discount removed.");
        });

        VBox content = new VBox(10, new HBox(15, pctBtn, fixBtn), amountField, applyBtn, removeBtn, resultLabel);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(320);
        dialog.showAndWait();
    }

    private void showSplitBillDialog() {
        if (cartItems.isEmpty()) { setStatus("Cart is empty."); return; }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Split Bill");
        dialog.setHeaderText("Divide the bill equally");

        Spinner<Integer> peopleSpinner = new Spinner<>(2, 20, 2);
        peopleSpinner.setEditable(true);
        peopleSpinner.setPrefWidth(80);

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        resultLabel.setWrapText(true);

        Button calcBtn = new Button("Calculate Split");
        calcBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        calcBtn.setMaxWidth(Double.MAX_VALUE);

        calcBtn.setOnAction(e -> {
            int people = peopleSpinner.getValue();
            double total = currentTotal();
            double perPerson = total / people;
            resultLabel.setText(String.format(
                    "Total: £%.2f  ÷  %d people\n= £%.2f each", total, people, perPerson));
        });

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Number of people:"), 0, 0);
        grid.add(peopleSpinner, 1, 0);
        grid.add(calcBtn,       0, 1, 2, 1);
        grid.add(resultLabel,   0, 2, 2, 1);
        GridPane.setHgrow(calcBtn, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private String buildReceipt(String method, double cashGiven, double change) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append("        TILL POS SYSTEM         \n");
        sb.append("================================\n");
        sb.append("Date: ").append(ts).append("\n");
        sb.append("--------------------------------\n");
        for (CartItem item : cartItems) {
            sb.append(String.format("%-18s x%d%n", item.getName(), item.getQty()));
            sb.append(String.format("  £%.2f each   Subtotal: £%.2f%n", item.getPrice(), item.getSubtotal()));
            if (item.getNotes() != null && !item.getNotes().isEmpty()) {
                sb.append("  * ").append(item.getNotes()).append("\n");
            }
        }
        sb.append("--------------------------------\n");
        double subtotal = cartItems.stream().mapToDouble(CartItem::getSubtotal).sum();
        sb.append(String.format("Subtotal:          £%.2f%n", subtotal));
        if (discountAmount > 0) {
            sb.append(String.format("Discount (%s):  -£%.2f%n", discountDesc, discountAmount));
        }
        sb.append(String.format("TOTAL:             £%.2f%n", currentTotal()));
        sb.append("--------------------------------\n");
        sb.append("Payment: ").append(method).append("\n");
        if (method.equals("Cash")) {
            sb.append(String.format("Cash given:        £%.2f%n", cashGiven));
            sb.append(String.format("Change:            £%.2f%n", change));
        }
        sb.append("================================\n");
        sb.append("      Thank you, come again!    \n");
        sb.append("================================\n");
        return sb.toString();
    }

    private void showReceiptDialog(String receipt, boolean isNew) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Receipt" : "Reprint Receipt");
        dialog.setHeaderText(isNew ? "Payment Complete — Receipt" : "Last Receipt");
        TextArea area = new TextArea(receipt);
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13;");
        area.setPrefSize(360, 420);
        dialog.getDialogPane().setContent(area);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showAdminDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Admin — Stock Management");
        dialog.setHeaderText("Stock Levels");

        TableView<Product> stockTable = new TableView<>();

        TableColumn<Product, String> pNameCol = new TableColumn<>("Product");
        pNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        pNameCol.setPrefWidth(160);

        TableColumn<Product, String> pCatCol = new TableColumn<>("Category");
        pCatCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));
        pCatCol.setPrefWidth(110);

        TableColumn<Product, Integer> pStockCol = new TableColumn<>("Stock");
        pStockCol.setCellValueFactory(d -> d.getValue().stockProperty().asObject());
        pStockCol.setPrefWidth(60);

        TableColumn<Product, String> pStatusCol = new TableColumn<>("Status");
        pStatusCol.setCellValueFactory(d -> {
            int s = d.getValue().getStock();
            return new SimpleStringProperty(s == 0 ? "❌ OUT" : s <= 5 ? "⚠ LOW" : "✓ OK");
        });
        pStatusCol.setPrefWidth(70);
        pStatusCol.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v);
                if (v != null) setStyle(
                        v.contains("OUT") ? "-fx-text-fill: #e74c3c; -fx-font-weight: bold;" :
                                v.contains("LOW") ? "-fx-text-fill: #f39c12; -fx-font-weight: bold;" :
                                        "-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            }
        });

        stockTable.getColumns().addAll(pNameCol, pCatCol, pStockCol, pStatusCol);
        stockTable.setItems(FXCollections.observableArrayList(allProducts));
        stockTable.setPrefHeight(320);

        Label hint = new Label("Select a product, then adjust stock:");
        hint.setStyle("-fx-font-weight: bold;");

        Spinner<Integer> adjustSpinner = new Spinner<>(1, 999, 1);
        adjustSpinner.setEditable(true);
        adjustSpinner.setPrefWidth(80);

        Button addStockBtn    = new Button("＋ Add Stock");
        Button removeStockBtn = new Button("－ Remove Stock");
        addStockBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        removeStockBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Label feedbackLabel = new Label();

        addStockBtn.setOnAction(e -> {
            Product sel = stockTable.getSelectionModel().getSelectedItem();
            if (sel == null) { feedbackLabel.setText("Select a product first."); return; }
            sel.setStock(sel.getStock() + adjustSpinner.getValue());
            stockTable.refresh();
            feedbackLabel.setText("✓ Stock updated for " + sel.getName());
        });

        removeStockBtn.setOnAction(e -> {
            Product sel = stockTable.getSelectionModel().getSelectedItem();
            if (sel == null) { feedbackLabel.setText("Select a product first."); return; }
            sel.setStock(Math.max(0, sel.getStock() - adjustSpinner.getValue()));
            stockTable.refresh();
            feedbackLabel.setText("✓ Stock updated for " + sel.getName());
        });

        HBox controls = new HBox(10, adjustSpinner, addStockBtn, removeStockBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(10, stockTable, hint, controls, feedbackLabel);
        content.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(460);
        dialog.showAndWait();
    }

    private void showRefundDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Return / Refund");
        dialog.setHeaderText("Process a Return or Refund");

        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Cappuccino");
        TextField qtyField = new TextField();
        qtyField.setPromptText("e.g. 1");
        ComboBox<String> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll("Customer changed mind","Wrong item","Defective / damaged","Other");
        reasonBox.setValue("Customer changed mind");

        TextArea logArea = new TextArea(buildRefundLogText());
        logArea.setEditable(false);
        logArea.setPrefRowCount(5);
        logArea.setStyle("-fx-font-size: 11;");

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

        Button processBtn = new Button("Process Refund");
        processBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13; -fx-cursor: hand;");
        processBtn.setMaxWidth(Double.MAX_VALUE);

        processBtn.setOnAction(e -> {
            String itemName = nameField.getText().trim();
            String qtyText  = qtyField.getText().trim();
            if (itemName.isEmpty() || qtyText.isEmpty()) {
                resultLabel.setText("Please fill in all fields.");
                resultLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyText);
                if (qty <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                resultLabel.setText("Quantity must be a positive number.");
                resultLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                return;
            }
            Optional<Product> match = allProducts.stream()
                    .filter(p -> p.getName().equalsIgnoreCase(itemName)).findFirst();
            if (match.isEmpty()) {
                resultLabel.setText("Product \"" + itemName + "\" not found.");
                resultLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                return;
            }
            double amount    = match.get().getPrice() * qty;
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            refundLog.add(new RefundRecord(match.get().getName(), qty, amount, reasonBox.getValue(), timestamp));
            resultLabel.setText(String.format("✓ Refund of £%.2f issued for %d x %s", amount, qty, match.get().getName()));
            resultLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            logArea.setText(buildRefundLogText());
            nameField.clear(); qtyField.clear();
            setStatus("Refund processed: £" + String.format("%.2f", amount));
        });

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Item name:"), 0, 0); grid.add(nameField,  1, 0);
        grid.add(new Label("Quantity:"),  0, 1); grid.add(qtyField,   1, 1);
        grid.add(new Label("Reason:"),    0, 2); grid.add(reasonBox,  1, 2);
        grid.add(processBtn,              0, 3, 2, 1);
        grid.add(resultLabel,             0, 4, 2, 1);
        grid.add(new Label("Recent Refunds:"), 0, 5, 2, 1);
        grid.add(logArea,                 0, 6, 2, 1);
        GridPane.setHgrow(nameField,  Priority.ALWAYS);
        GridPane.setHgrow(reasonBox,  Priority.ALWAYS);
        GridPane.setHgrow(processBtn, Priority.ALWAYS);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(420);
        dialog.showAndWait();
    }

    private String buildRefundLogText() {
        if (refundLog.isEmpty()) return "No refunds processed yet.";
        StringBuilder sb = new StringBuilder();
        for (int i = refundLog.size() - 1; i >= 0; i--) {
            RefundRecord r = refundLog.get(i);
            sb.append(String.format("[%s] %dx %s — £%.2f — %s%n", r.timestamp, r.qty, r.itemName, r.amount, r.reason));
        }
        return sb.toString();
    }

    private void showEndOfDayReport() {
        double totalRefunds = refundLog.stream().mapToDouble(r -> r.amount).sum();
        showAlert("End of Day", String.format(
                "End of Day Summary%n──────────────────%n" +
                        "Refunds processed: %d%nTotal refund value: £%.2f",
                refundLog.size(), totalRefunds));
    }

    private void addToCart(Product p) {
        for (CartItem item : cartItems) {
            if (item.getName().equals(p.getName())) {
                item.setQty(item.getQty() + 1);
                cartTable.refresh();
                updateTotal();
                return;
            }
        }
        cartItems.add(new CartItem(p.getName(), 1, p.getPrice()));
        updateTotal();
    }

    private double currentTotal() {
        double sub = cartItems.stream().mapToDouble(CartItem::getSubtotal).sum();
        return Math.max(0, sub - discountAmount);
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Total: £%.2f", currentTotal()));
    }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ── Model Classes ─────────────────────────────────────────────────────────

    public static class Product {
        private final String name, category, allergens;
        private final double price;
        private final IntegerProperty stock = new SimpleIntegerProperty(50);

        public Product(String name, double price, String category, String allergens) {
            this.name = name; this.price = price;
            this.category = category; this.allergens = allergens;
        }
        public String getName()       { return name; }
        public double getPrice()      { return price; }
        public String getCategory()   { return category; }
        public String getAllergens()   { return allergens; }
        public int    getStock()      { return stock.get(); }
        public void   setStock(int s) { stock.set(s); }
        public IntegerProperty stockProperty() { return stock; }
    }

    public static class CartItem {
        private final StringProperty  name     = new SimpleStringProperty();
        private final IntegerProperty qty      = new SimpleIntegerProperty();
        private final DoubleProperty  price    = new SimpleDoubleProperty();
        private final DoubleProperty  subtotal = new SimpleDoubleProperty();
        private String notes = "";

        public CartItem(String name, int qty, double price) {
            this.name.set(name); this.qty.set(qty);
            this.price.set(price); this.subtotal.set(qty * price);
        }
        public String getName()          { return name.get(); }
        public int    getQty()           { return qty.get(); }
        public double getPrice()         { return price.get(); }
        public double getSubtotal()      { return subtotal.get(); }
        public String getNotes()         { return notes; }
        public void   setNotes(String n) { this.notes = n; }
        public void   setQty(int q)      { qty.set(q); subtotal.set(q * price.get()); }

        public StringProperty  nameProperty()     { return name; }
        public IntegerProperty qtyProperty()      { return qty; }
        public DoubleProperty  priceProperty()    { return price; }
        public DoubleProperty  subtotalProperty() { return subtotal; }
    }

    public static class RefundRecord {
        public final String itemName, reason, timestamp;
        public final int    qty;
        public final double amount;

        public RefundRecord(String itemName, int qty, double amount, String reason, String timestamp) {
            this.itemName = itemName; this.qty = qty; this.amount = amount;
            this.reason = reason; this.timestamp = timestamp;
        }
    }
}