package ui.login_system;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.homePage.HomePageController;
import model.User;
import storage.AppState;
import storage.UserRegistryADT;  

import java.util.prefs.Preferences;

public class LoginController {


    @FXML private TextField iDfield;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private ImageView passwordEye;

    @FXML private Button loginbtn;
    @FXML private CheckBox saveIDcheck;


    @FXML private VBox loginbar;
    @FXML private VBox registerBox;
    @FXML private VBox forgotBox;

    @FXML private TextField regUserIdField;
    @FXML private TextField regNameField;
    @FXML private TextField regEmailField;

    @FXML private PasswordField regPasswordField;
    @FXML private TextField regPasswordVisibleField;
    @FXML private ImageView regPasswordEye;

    @FXML private PasswordField regConfirmField;
    @FXML private TextField regConfirmVisibleField;
    @FXML private ImageView regConfirmEye;


    @FXML private TextField forgotUserIdField;

    @FXML private PasswordField forgotNewPasswordField;
    @FXML private TextField forgotNewPasswordVisibleField;
    @FXML private ImageView forgotNewPasswordEye;

    @FXML private PasswordField forgotConfirmField;
    @FXML private TextField forgotConfirmVisibleField;
    @FXML private ImageView forgotConfirmEye;

    @FXML private PasswordField forgotOldPasswordField;
    @FXML private TextField forgotOldPasswordVisibleField;
    @FXML private ImageView forgotOldPasswordEye;

    @FXML private Button verifyOldPwdBtn;


    @FXML private VBox newPwdArea;


    private final UserRegistryADT registry = AppState.getUserRegistry();


    private Preferences prefs = Preferences.userNodeForPackage(LoginController.class);


    @FXML
    private void initialize() {

        showLoginView();

        boolean saved = prefs.getBoolean("saveUserId", false);
        String savedId = prefs.get("savedUserId", "");

        if (saved && !savedId.isEmpty()) {
            iDfield.setText(savedId);
            saveIDcheck.setSelected(true);
        }
    }


    private void showLoginView() {  //changing show view
        loginbar.setVisible(true);  loginbar.setManaged(true);
        registerBox.setVisible(false); registerBox.setManaged(false);
        forgotBox.setVisible(false);  forgotBox.setManaged(false);
    }

    @FXML private void showRegisterView() {
        loginbar.setVisible(false); loginbar.setManaged(false);
        registerBox.setVisible(true); registerBox.setManaged(true);
        forgotBox.setVisible(false); forgotBox.setManaged(false);
    }

    @FXML private void showForgotView() {
        loginbar.setVisible(false); loginbar.setManaged(false);
        registerBox.setVisible(false); registerBox.setManaged(false);
        forgotBox.setVisible(true); forgotBox.setManaged(true);
    }

    @FXML private void backToLoginFromRegister() { showLoginView(); }
    @FXML private void backToLoginFromForgot() { showLoginView(); }


    @FXML
    private void handleLogin() {      // login logic

        String userId = iDfield.getText().trim();
        String pwd = passwordField.isVisible()
                ? passwordField.getText().trim()
                : passwordVisibleField.getText().trim();

        if (userId.isEmpty() || pwd.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Login Failed", "User ID and password cannot be empty.");
            return;
        }

        if (registry.authenticate(userId, pwd)) {

            if (saveIDcheck.isSelected()) {
                prefs.putBoolean("saveUserId", true);
                prefs.put("savedUserId", userId);
            } else {
                prefs.putBoolean("saveUserId", false);
                prefs.remove("savedUserId");
            }

            try {
                FXMLLoader loader =
                        new FXMLLoader(getClass().getResource("/ui/homePage/HomePage.fxml"));

                Parent homeRoot = loader.load();

                HomePageController controller = loader.getController();
                controller.setUser(userId);

                Stage stage = (Stage) loginbtn.getScene().getWindow();
                stage.setScene(new Scene(homeRoot));
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid user ID or password.");
        }
    }


    @FXML
    private void handleRegister() { //register logic

        String userId = regUserIdField.getText().trim();
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();

        String pwd = regPasswordField.isVisible()
                ? regPasswordField.getText().trim()
                : regPasswordVisibleField.getText().trim();

        String confirm = regConfirmField.isVisible()
                ? regConfirmField.getText().trim()
                : regConfirmVisibleField.getText().trim();

        if (userId.isEmpty() || name.isEmpty() || email.isEmpty() || pwd.isEmpty() || confirm.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Register Failed", "All fields must be filled.");
            return;
        }

        if (!pwd.equals(confirm)) {
            showAlert(Alert.AlertType.WARNING, "Register Failed", "Password and Confirm Password do not match.");
            return;
        }

        if (registry.userExists(userId)) {
            showAlert(Alert.AlertType.WARNING, "Register Failed", "User ID already exists.");
            return;
        }

        User newUser = new User(userId, name, email, pwd, 0.0, "user");
        boolean ok = registry.registerUser(newUser);

        if (ok) {
            showAlert(Alert.AlertType.INFORMATION, "Register Success", "User registered successfully, please log in.");
            clearRegisterFields();
            showLoginView();
        } else {
            showAlert(Alert.AlertType.ERROR, "Register Failed", "Unexpected error when registering user.");
        }
    }

    private void clearRegisterFields() {
        regUserIdField.clear();
        regNameField.clear();
        regEmailField.clear();
        regPasswordField.clear();
        regPasswordVisibleField.clear();
        regConfirmField.clear();
        regConfirmVisibleField.clear();
    }


    @FXML
    private void handleResetPassword() { //forget password logic

        // we must valid old password first
        if (!newPwdArea.isVisible()) {
            showAlert(Alert.AlertType.WARNING, "Reset Failed", "Please verify your old password first.");
            return;
        }

        String userId = forgotUserIdField.getText().trim();

        String newPwd = forgotNewPasswordField.isVisible()
                ? forgotNewPasswordField.getText().trim()
                : forgotNewPasswordVisibleField.getText().trim();

        String confirm = forgotConfirmField.isVisible()
                ? forgotConfirmField.getText().trim()
                : forgotConfirmVisibleField.getText().trim();

        if (userId.isEmpty() || newPwd.isEmpty() || confirm.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Reset Failed", "All fields must be filled.");
            return;
        }

        if (!newPwd.equals(confirm)) {
            showAlert(Alert.AlertType.WARNING, "Reset Failed", "New Password and Confirm Password do not match.");
            return;
        }

        if (!registry.userExists(userId)) {
            showAlert(Alert.AlertType.WARNING, "Reset Failed", "User ID does not exist.");
            return;
        }

        boolean ok = registry.resetPassword(userId, newPwd);

        if (ok) {
            showAlert(Alert.AlertType.INFORMATION, "Reset Success", "Password has been reset, please log in.");
            clearForgotFields();
            showLoginView();
        } else {
            showAlert(Alert.AlertType.ERROR, "Reset Failed", "Unexpected error when resetting password.");
        }
    }

    @FXML
    private void verifyOldPassword() {
        String userId = forgotUserIdField.getText().trim();

        String oldPwd = forgotOldPasswordField.isVisible()
                ? forgotOldPasswordField.getText().trim()
                : forgotOldPasswordVisibleField.getText().trim();

        if (userId.isEmpty() || oldPwd.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Verify Failed", "User ID and Old Password cannot be empty.");
            return;
        }

        if (!registry.userExists(userId)) {
            showAlert(Alert.AlertType.WARNING, "Verify Failed", "User ID does not exist.");
            return;
        }

        if (!registry.authenticate(userId, oldPwd)) {
            showAlert(Alert.AlertType.ERROR, "Verify Failed", "Old Password is incorrect.");
            return;
        }

        // verification success
        showAlert(Alert.AlertType.INFORMATION, "Verified", "Old password verified. Please enter new password.");

        newPwdArea.setVisible(true);
        newPwdArea.setManaged(true);

        verifyOldPwdBtn.setDisable(true);

        forgotOldPasswordField.setDisable(true);
        forgotOldPasswordVisibleField.setDisable(true);
        forgotUserIdField.setDisable(true);
    }

    private void clearForgotFields() {
        forgotUserIdField.clear();
        forgotNewPasswordField.clear();
        forgotNewPasswordVisibleField.clear();
        forgotConfirmField.clear();
        forgotConfirmVisibleField.clear();
    }

    // able to change the password status of 6 password field
    private void togglePasswordPair(PasswordField pf, TextField tf, ImageView eye) {
        if (pf.isVisible()) {
            tf.setText(pf.getText());
            pf.setVisible(false); pf.setManaged(false);
            tf.setVisible(true);  tf.setManaged(true);
            eye.setImage(new Image(getClass().getResource("/ui/icons&pictures/eye_open.png").toString()));
        } else {
            pf.setText(tf.getText());
            tf.setVisible(false); tf.setManaged(false);
            pf.setVisible(true);  pf.setManaged(true);
            eye.setImage(new Image(getClass().getResource("/ui/icons&pictures/eye_close.png").toString()));
        }
    }

    @FXML private void togglePasswordVisibility() {
        togglePasswordPair(passwordField, passwordVisibleField, passwordEye);
    }

    @FXML private void toggleRegPasswordVisibility() {
        togglePasswordPair(regPasswordField, regPasswordVisibleField, regPasswordEye);
    }

    @FXML private void toggleRegConfirmVisibility() {
        togglePasswordPair(regConfirmField, regConfirmVisibleField, regConfirmEye);
    }

    @FXML private void toggleForgotNewVisibility() {
        togglePasswordPair(forgotNewPasswordField, forgotNewPasswordVisibleField, forgotNewPasswordEye);
    }

    @FXML private void toggleForgotConfirmVisibility() {
        togglePasswordPair(forgotConfirmField, forgotConfirmVisibleField, forgotConfirmEye);
    }

    @FXML
    private void toggleForgotOldVisibility() {
        togglePasswordPair(forgotOldPasswordField,
                forgotOldPasswordVisibleField,
                forgotOldPasswordEye);
    }


    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
