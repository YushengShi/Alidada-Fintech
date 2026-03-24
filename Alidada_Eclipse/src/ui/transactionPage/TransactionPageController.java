package ui.transactionPage;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.Modality;

import model.Transaction;
import model.User;
import storage.AppState;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionPageController {

    // UI Components 
    @FXML private Label welcomeLabel;   // display user's balance on top

    @FXML private Button homeBtn;       // nav to home page
    @FXML private Button accountBtn;    // nav to account page
    @FXML private Button transactionBtn; // highlight current page
    @FXML private Button fileBtn;       // logout button
    @FXML private ImageView sendrequest; // icon for send request page

    @FXML private TableView<Transaction> transactionTable; // main table listing transactions

    // table columns for different fields
    @FXML private TableColumn<Transaction, String> colStatus;
    @FXML private TableColumn<Transaction, String> colSender;
    @FXML private TableColumn<Transaction, String> colReceiver;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colTime;
    @FXML private TableColumn<Transaction, String> colAmount;

    // filter buttons (chips)
    @FXML private ToggleButton btnAll;
    @FXML private ToggleButton btnSent;
    @FXML private ToggleButton btnReceived;
    @FXML private TextField searchField; // search bar

    // Internal Data 
    private User currentUser;           // store user object
    private String currentUserId;       // store user id

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // for formatting timestamp

    // filter modes for the table
    private enum FilterMode {
        ALL, SENT, RECEIVED
    }

    private FilterMode currentFilter = FilterMode.ALL; // default show all
    private String currentSearchText = "";             // search keyword



    // initialize —— set up table columns + filter buttons + search listener
    @FXML
    public void initialize() {

        // Table column bindings

        colStatus.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStatus().name() // show enum name
                )
        );

        colSender.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getSenderId() == null ? "-" : cell.getValue().getSenderId() // null sender means system
                )
        );

        colReceiver.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getReceiverId() == null ? "-" : cell.getValue().getReceiverId()
                )
        );

        // show real transaction type (PAYMENT, DEPOSIT…)
        colType.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getType().name()
                )
        );

        colTime.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getTimestamp().format(formatter) // convert LocalDateTime to String
                )
        );

        colAmount.setCellValueFactory(cell -> {
            // amount needs "-" or "+" depending on user being sender or receiver
            Transaction t = cell.getValue();
            String value;

            if (currentUserId != null && t.getSenderId() != null
                    && currentUserId.equals(t.getSenderId())) {
                // user is sender: money going out
                value = "-" + String.format("%.2f", t.getAmount());
            } else {
                // money coming in
                value = "+" + String.format("%.2f", t.getAmount());
            }
            return new javafx.beans.property.SimpleStringProperty(value);
        });

        // message when table is empty
        transactionTable.setPlaceholder(new Label("No transactions yet"));

        // Create toggle group for filter chips
        ToggleGroup group = new ToggleGroup();
        btnAll.setToggleGroup(group);
        btnSent.setToggleGroup(group);
        btnReceived.setToggleGroup(group);
        btnAll.setSelected(true); // show all at start

        // Search listener: refilter whenever user types 
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldText, newText) -> {
                currentSearchText = (newText == null) ? "" : newText.trim().toLowerCase(); // save keyword
                loadUserTransactions(); // refresh table
            });
        }
    }


    // setUser() —— called when navigating from other pages
    public void setUser(String userId) {

        this.currentUser = AppState.getUserRegistry().getUser(userId); // get full user object
        this.currentUserId = userId; // save id to use everywhere

        if (currentUser != null) {
            // show balance on top
            welcomeLabel.setText("Your Balance :  $" +
                    String.format("%.2f", currentUser.getBalance()));

            // highlight this page in nav bar
            transactionBtn.setStyle(
                    "-fx-background-color: #003A78; -fx-background-radius: 200;"
            );

            // load all transactions that belong to this user
            loadUserTransactions();
        }
    }


    // Load all user's transactions + apply filtering + search
    private void loadUserTransactions() {
        if (currentUser == null || currentUserId == null) {
            transactionTable.getItems().clear(); // if no user, show empty
            return;
        }

        // get all user-related transactions from AppState
        List<Transaction> userTx = AppState.getUserTransactions(currentUserId)
                .stream()
                // sort by timestamp (newest first)
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .collect(Collectors.toList());

        // Apply filter chips 
        var filteredByType = userTx.stream().filter(t -> {
            switch (currentFilter) {
                case SENT:
                    // only show transactions where user is sender
                    return t.getSenderId() != null && t.getSenderId().equals(currentUserId);
                case RECEIVED:
                    // only show transactions where user is receiver
                    return t.getReceiverId() != null && t.getReceiverId().equals(currentUserId);          
                case ALL:
                default:
                    return true; // nothing filtered
            }
        });

        // Apply search filter 
        String q = currentSearchText;
        if (q != null && !q.isEmpty()) {
            filteredByType = filteredByType.filter(t -> {
                // convert fields to lowercase string to match keyword
                String sender = t.getSenderId() != null ? t.getSenderId().toLowerCase() : "";
                String receiver = t.getReceiverId() != null ? t.getReceiverId().toLowerCase() : "";
                String status = t.getStatus() != null ? t.getStatus().name().toLowerCase() : "";
                String msg = (t.getMessage() != null) ? t.getMessage().toLowerCase() : "";
                String type = t.getType().name().toLowerCase();
                String amountStr = String.format("%.2f", t.getAmount());

                // if keyword matches any of these fields, show it
                return sender.contains(q)
                        || receiver.contains(q)
                        || status.contains(q)
                        || type.contains(q)
                        || msg.contains(q)
                        || amountStr.contains(q);
            });
        }

        // update final list in UI table
        var finalList = filteredByType.collect(Collectors.toList());
        transactionTable.getItems().setAll(finalList);
    }


    // Filter chip handlers 
    @FXML
    private void filterAll() {
        currentFilter = FilterMode.ALL;   // switch filter mode
        loadUserTransactions();           // reapply filter
    }

    @FXML
    private void filterSent() {
        currentFilter = FilterMode.SENT;
        loadUserTransactions();
    }

    @FXML
    private void filterReceived() {
        currentFilter = FilterMode.RECEIVED;
        loadUserTransactions();
    }


    // Navigation 
    private void navigate(String fxmlPath) {
        try {
            // load new page
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            var controller = loader.getController();

            // try calling setUser(userId) if next page has this method
            try {
                controller.getClass()
                        .getMethod("setUser", String.class)
                        .invoke(controller, currentUserId);
            } catch (NoSuchMethodException ignore) {
                // if page doesn't have setUser, skip
            }

            // switch scenes
            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace(); // debugging only
        }
    }

    @FXML
    private void goHome() {
        navigate("/ui/homePage/HomePage.fxml");
    }

    @FXML
    private void goAccount() {
        navigate("/ui/accountPage/AccountPage.fxml");
    }

    @FXML
    private void goSendrequest(MouseEvent event) {
        navigate("/ui/sendrequestPage/SendrequestPage.fxml");
    }

    // Logout logic
    @FXML
    private void goFile() {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Logout");
        confirm.setHeaderText("Are you sure you want to Log Out?");
        confirm.initModality(Modality.APPLICATION_MODAL);

        ButtonType yes = new ButtonType("Yes");
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, cancel);

        confirm.showAndWait().ifPresent(response -> {
            if (response == yes) {
                AppState.setCurrentUser(null); // clear logged user
                goLoginPage();                // go back to login page
            }
        });
    }

    private void goLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/login_system/LoginPage.fxml"));
            Parent loginPage = loader.load();

            Stage stage = (Stage) fileBtn.getScene().getWindow();
            stage.setScene(new Scene(loginPage));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
