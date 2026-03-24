package ui.sendrequestPage;

import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.geometry.Side;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.stage.Modality;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

import model.User;
import storage.AppState;
//import app.AlidadaApp;


public class SendrequestPageController {

	
    // NaviBar buttons and icon (for page switching)
    @FXML private Button homeBtn;          // home page
    @FXML private Button accountBtn;       // account page
    @FXML private Button transactionBtn;   // transaction history
    @FXML private Button fileBtn;          // this is logout button
    @FXML private ImageView sendrequest;   // middle icon, need to highlight on this page
    
    // ===== UI for send money =====
    @FXML private Label balanceLabel;      // show user's balance

    @FXML private TextField searchField;   // type email or userId here
    @FXML private Button searchBtn;

    @FXML private Label resultName;        // display found user's name
    @FXML private Label resultEmail;       // display found user's email
    @FXML private Label notFoundLabel;     // error msg

    @FXML private VBox rightPane;          // right side money + password box

    @FXML private TextField amountField;   // the amount user wants to send
    @FXML private PasswordField passwordField; // user's login password
    @FXML private Button confirmBtn;       // final confirm button


    private User loggedUser;               // store the current logged-in user

    // receive userId/
    public void setUser(String userId) {
        this.loggedUser = AppState.getUserRegistry().getUser(userId);   // get full user object

        // make the center icon bigger so looks “current page”
        if (sendrequest != null) {
            sendrequest.setScaleX(1.15);
            sendrequest.setScaleY(1.15);
            sendrequest.setOpacity(1.0);
        }

        // show the balance on page
        balanceLabel.setText("Balance: $" + String.format("%.2f", loggedUser.getBalance()));
    }

    @FXML
    private void initialize() {
        // logout when click fileBtn
        fileBtn.setOnAction(e -> handleLogout());
        
        // enable autocomplete in search bar
        setupAutoComplete();

        // hide the right panel at the beginning (only show after searching a user)
        if (rightPane != null) {
            rightPane.setVisible(false);
        }
    }

    //page jump

    @FXML
    private void goHome() {
        try {
            // load home page fxml
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/homePage/HomePage.fxml")
            );
            Parent root = loader.load();

            // pass user info to next page
            ui.homePage.HomePageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            // switch screen
            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace(); // just print, not doing fancy error handling
        }
    }

    @FXML
    private void goAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/accountPage/AccountPage.fxml")
            );
            Parent root = loader.load();

            // pass user info
            ui.accountPage.AccountPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) accountBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goTransaction() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/transactionPage/TransactionPage.fxml")
            );
            Parent root = loader.load();

            // pass data
            ui.transactionPage.TransactionPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) transactionBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goSendrequest() {
        try {
            // reload this page
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/sendrequestPage/SendrequestPage.fxml")
            );
            Parent root = loader.load();

            SendrequestPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) sendrequest.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch() {

        String keyword = searchField.getText().trim();   // get what user typed
        notFoundLabel.setText("");
        resultName.setText("");
        resultEmail.setText("");

        // hide the right panel every time before new search
        rightPane.setVisible(false);
        rightPane.setManaged(false);

        if (keyword.isEmpty()) {
            // nothing typed
            notFoundLabel.setText("Please enter ID or Email.");
            return;
        }

        // search user by id or email
        var registry = AppState.getUserRegistry();
        User found = registry.getUser(keyword);

        if (found == null) {
            found = registry.getUserByEmail(keyword);  // try email
        }

        if (found == null) {
            // no match
            notFoundLabel.setText("User NOT found.");
            return;
        }

        if (found.getUserId().equals(loggedUser.getUserId())) {
            // can't send money to self
            notFoundLabel.setText("You cannot send money to yourself.");
            return;
        }

        // show found user info on the left
        resultName.setText("User Name: " + found.getName());
        resultEmail.setText("Email: " + found.getEmail());
        this.selectedReceiver = found;    // record the receiver

        // show right pane with fade animation (just UI effect)
        rightPane.setVisible(true);
        rightPane.setManaged(true);

        FadeTransition fade = new FadeTransition(Duration.millis(350), rightPane);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    
    private User selectedReceiver = null;

    @FXML
    private void handleConfirm() {

        if (selectedReceiver == null) {
            showAlert("Error", "No receiver selected.");
            return;
        }
        
        if (selectedReceiver.getUserId().equals(loggedUser.getUserId())) {
            showAlert("Error", "You cannot send money to yourself.");
            return;
        }

        String amountText = amountField.getText().trim();
        String pass = passwordField.getText().trim();

        // check input
        if (amountText.isEmpty() || pass.isEmpty()) {
            showAlert("Error", "Please enter amount and password.");
            return;
        }

        double amount;
        try {
            // parse the amount
            amount = Double.parseDouble(amountText);
            if (amount <= 0) throw new Exception();
        } catch (Exception e) {
            showAlert("Error", "Invalid amount.");
            return;
        }

        // verify password matches logged user
        if (!loggedUser.checkPassword(passwordField.getText())) {
            notFoundLabel.setText("Incorrect password.");
            return;
        }

        // call PaymentService to actually do the money transfer
        var service = new service.PaymentService(AppState.getUserRegistry(), AppState.getTransactionQueue());

        boolean ok = service.pay(loggedUser.getUserId(), selectedReceiver.getUserId(), amount);

        if (!ok) {
            showAlert("Error", "Payment failed. Check balance.");
            return;
        }

        // transaction complete popup
        showAlert("Success", "Transaction Completed!");

        // redirect to transaction page
        goTransaction();
    }

    private void showAlert(String title, String msg) {
        // handle all the popup message here
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    private void setupAutoComplete() {

        var registry = AppState.getUserRegistry();

        // trigger autocomplete whenever user is typing
        searchField.textProperty().addListener((obs, oldV, newV) -> {

            if (newV.isBlank()) return;

            List<String> suggestions = new ArrayList<>();

            // search both userId and email that contains keyword
            for (User u : registry.getAllUsers()) {
                if (u.getUserId().toLowerCase().contains(newV.toLowerCase()) ||
                    u.getEmail().toLowerCase().contains(newV.toLowerCase())) {

                    // show both id and email in dropdown
                    suggestions.add(u.getUserId() + "   (" + u.getEmail() + ")");
                }
            }

            // show the result
            showAutoComplete(suggestions);
        });
    }
    
    private ContextMenu autoMenu = new ContextMenu();

    private void showAutoComplete(List<String> suggestions) {

        autoMenu.getItems().clear();

        if (suggestions.isEmpty()) {
            autoMenu.hide();
            return;
        }

        // put every suggestion into menu
        for (String s : suggestions) {
            MenuItem item = new MenuItem(s);

            // when click, fill the search field with the userId only
            item.setOnAction(e -> {
                searchField.setText(s.split("\\s+")[0]); 
                autoMenu.hide();
            });

            autoMenu.getItems().add(item);
        }

        // show the dropdown under search bar
        if (!autoMenu.isShowing()) {
            autoMenu.show(searchField, Side.BOTTOM, 0, 0);
        }
    }


    //Logout（fileBtn）

    private void handleLogout() {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Logout");
        confirm.setHeaderText("Are you sure you want to Log Out?");
        confirm.initModality(Modality.APPLICATION_MODAL);

        ButtonType yes = new ButtonType("Yes");
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(yes, cancel);

        confirm.showAndWait().ifPresent(response -> {
            if (response == yes) {
                goLoginPage();
            }
        });
    }

    private void goLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/login_system/LoginPage.fxml")
            );
            Parent root = loader.load();

            // switch to login page
            Stage stage = (Stage) fileBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
