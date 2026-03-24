package ui.accountPage;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Modality;
import model.User;
import storage.AppState;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.animation.TranslateTransition;
import javafx.animation.ParallelTransition;

public class AccountPageController {

    // NaviBar
    @FXML private Button homeBtn;
    @FXML private Button accountBtn;
    @FXML private Button transactionBtn;
    @FXML private Button fileBtn;
    @FXML private ImageView sendrequest;

    @FXML private TextField checkUserIdField;
    @FXML private PasswordField checkPasswordField;
    @FXML private Button securityCheckBtn;
    @FXML private VBox securitycheckbox;
    // left blur
    @FXML private Pane blurMask;

    @FXML private Label displayUserId;
    @FXML private Label emailDisplay;
    @FXML private Label passwordDisplay;
    @FXML private Label balanceLabel;

    @FXML private HBox emailRowBox;
    @FXML private ImageView emailEditIcon;
    @FXML private TextField emailEditField;
    @FXML private Button emailConfirmBtn;

    @FXML private HBox passwordRowBox;
    @FXML private ImageView passwordEditIcon;
    @FXML private TextField passwordEditField;
    @FXML private Button passwordConfirmBtn;

    @FXML private TextField depositAmountField;
    @FXML private TextField depositFromField;
    @FXML private TextField depositCodeField;
    @FXML private Button depositBtn;

    private User loggedUser;


    public void setUser(String userId) {
        this.loggedUser = AppState.getUserRegistry().getUser(userId);

        if (loggedUser == null) return;

        // highlight current page button
        accountBtn.setStyle("-fx-background-color: #003A78; -fx-background-radius: 200;");

        displayUserId.setText(loggedUser.getUserId());
        emailDisplay.setText(loggedUser.getEmail());
        passwordDisplay.setText(loggedUser.getPassword());
        balanceLabel.setText(String.format("$ %.2f", loggedUser.getBalance()));

        blurMask.setVisible(true);
    }

    @FXML
    private void initialize() {

        // Logout (fileBtn)
        if (fileBtn != null) {
            fileBtn.setOnAction(e -> handleLogout());
        }

        emailEditField.setVisible(false);
        emailConfirmBtn.setVisible(false);

        passwordEditField.setVisible(false);
        passwordConfirmBtn.setVisible(false);
    }

    @FXML
    private void goHome() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/homePage/HomePage.fxml"));
            Parent root = loader.load();

            ui.homePage.HomePageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void goAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/accountPage/AccountPage.fxml"));
            Parent root = loader.load();

            AccountPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) accountBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void goTransaction() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/transactionPage/TransactionPage.fxml"));
            Parent root = loader.load();

            ui.transactionPage.TransactionPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) transactionBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void goSendrequest() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/sendrequestPage/SendrequestPage.fxml"));
            Parent root = loader.load();

            ui.sendrequestPage.SendrequestPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) accountBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void verifySecurity() { //leftside security validation
        String id = checkUserIdField.getText().trim();
        String pwd = checkPasswordField.getText().trim();

        if (id.isEmpty() || pwd.isEmpty()) return;
        if (loggedUser == null) return;

        if (loggedUser.getUserId().equals(id) && loggedUser.checkPassword(pwd)) {

            FadeTransition fadeBlur = new FadeTransition(Duration.millis(800), blurMask);
            fadeBlur.setFromValue(1.0);
            fadeBlur.setToValue(0.0);
            fadeBlur.setOnFinished(e -> blurMask.setVisible(false));

            // left box move away
            FadeTransition fadeLeft = new FadeTransition(Duration.millis(600), securitycheckbox);
            fadeLeft.setFromValue(1.0);
            fadeLeft.setToValue(0.0);

            TranslateTransition slideLeft = new TranslateTransition(Duration.millis(600), securitycheckbox);
            slideLeft.setFromX(0);
            slideLeft.setToX(-200);   // key to left move 

            ParallelTransition disappear = new ParallelTransition(fadeLeft, slideLeft);
            disappear.setOnFinished(e -> securitycheckbox.setVisible(false));

          
            fadeBlur.play();
            disappear.play();

        } else {
            Alert a = new Alert(Alert.AlertType.ERROR, "Incorrect ID or Password.");
            a.show();
        }
    }


    // change email and change password

    @FXML
    private void startEditEmail() {
        emailEditField.setText(loggedUser.getEmail());

        emailEditField.setVisible(true);
        emailConfirmBtn.setVisible(true);
        emailDisplay.setVisible(false);
        emailEditIcon.setVisible(false);
    }

    @FXML
    private void confirmEditEmail() {
        String newEmail = emailEditField.getText().trim();
        if (!newEmail.isEmpty()) {
            loggedUser.setEmail(newEmail);
            emailDisplay.setText(newEmail);
        }

        emailEditField.setVisible(false);
        emailConfirmBtn.setVisible(false);
        emailDisplay.setVisible(true);
        emailEditIcon.setVisible(true);

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setHeaderText("Email Updated");
        ok.setContentText("Your email has been successfully changed.");
        ok.show();
    }


    @FXML
    private void startEditPassword() {
        passwordEditField.setText(loggedUser.getPassword());

        passwordEditField.setVisible(true);
        passwordConfirmBtn.setVisible(true);
        passwordDisplay.setVisible(false);
        passwordEditIcon.setVisible(false);
    }

    @FXML
    private void confirmEditPassword() {
        String newPwd = passwordEditField.getText().trim();
        if (!newPwd.isEmpty()) {
            loggedUser.setPassword(newPwd);
            passwordDisplay.setText(newPwd);
        }

        passwordEditField.setVisible(false);
        passwordConfirmBtn.setVisible(false);
        passwordDisplay.setVisible(true);
        passwordEditIcon.setVisible(true);

        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setHeaderText("Password Updated");
        ok.setContentText("Your password has been successfully changed.");
        ok.show();
    }


    // deposit process

    @FXML
    private void handleDeposit() {
        String amountText = depositAmountField.getText().trim();
        if (amountText.isEmpty()) return;

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) throw new Exception();
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Invalid amount.");
            a.show();
            return;
        }

        loggedUser.addBalance(amount);
        balanceLabel.setText(String.format("$ %.2f", loggedUser.getBalance()));

        Alert ok = new Alert(Alert.AlertType.INFORMATION, "Deposit Successful!");
        ok.show();
    }

    @FXML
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
                    getClass().getResource("/ui/login_system/LoginPage.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) accountBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
