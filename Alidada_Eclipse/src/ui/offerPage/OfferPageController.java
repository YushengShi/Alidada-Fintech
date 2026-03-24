package ui.offerPage;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import model.Offer;
import model.User;
import storage.AppState;
import storage.OfferRepository;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.util.Duration;
//import java.util.List;
import java.util.Queue;
import java.util.ArrayDeque;


public class OfferPageController {

    @FXML private Label welcomeLabel;

    @FXML private Button homeBtn;        // will be "Back"
    @FXML private Button accountBtn;     // disabled here
    @FXML private Button transactionBtn; // disabled here
    @FXML private Button fileBtn;        // disabled here
    @FXML private HBox bottomNavBar;

    @FXML private VBox offerListBox;
    @FXML private Button showMoreBtn;
    @FXML
    private void loadMoreOffers() {
        loadNextOffers(PAGE_SIZE);
    }

    private User loggedUser;
    private static final int PAGE_SIZE = 8;   // can be customized
    private Queue<Offer> offerQueue = new ArrayDeque<>();


    public void setUser(String userId) {
        this.loggedUser = AppState.getUserRegistry().getUser(userId);

        if (loggedUser != null) {
            welcomeLabel.setText("Welcome: " + loggedUser.getUserId());
        } else {
            welcomeLabel.setText("Offers");
        }

        buildOfferList();
    }

    @FXML
    private void initialize() {
        setupBottomNav();
        // disable navbar to make visually appealing
//        bottomNavBar.setVisible(false);
//        bottomNavBar.setManaged(false);
        if (showMoreBtn != null) {
            showMoreBtn.setOnAction(e -> loadNextOffers(PAGE_SIZE));
        }
    }

    /** Configure the bottom navbar: left = Back, others disabled */
    private void setupBottomNav() {
        // 1) use your own icon for "Back"
        try {
            // TODO: change the path to your actual back icon file
            Image backIcon = new Image(
                    getClass().getResourceAsStream("/ui/icons&pictures/back.png")
            );
            ImageView backView = new ImageView(backIcon);
            backView.setFitWidth(28);
            backView.setFitHeight(28);
            homeBtn.setGraphic(backView);
            homeBtn.setText(""); // icon only
        } catch (Exception e) {
            // if icon missing, just fall back to text
            homeBtn.setText("Back");
        }

        // 2) disable the other buttons
        accountBtn.setDisable(true);
        transactionBtn.setDisable(true);
        fileBtn.setDisable(true);

        // optional: visually dim them
        accountBtn.setOpacity(0.4);
        transactionBtn.setOpacity(0.4);
        fileBtn.setOpacity(0.4);

        // 3) make homeBtn behave as "Back to Home" with transition/animation
        homeBtn.setOnAction(e -> {
            // small press animation
            ScaleTransition shrink = new ScaleTransition(Duration.millis(100), homeBtn);
            shrink.setToX(0.92);
            shrink.setToY(0.92);

            ScaleTransition expand = new ScaleTransition(Duration.millis(120), homeBtn);
            expand.setToX(1.0);
            expand.setToY(1.0);

            SequentialTransition seq = new SequentialTransition(shrink, expand);
            seq.setOnFinished(ev -> goHome());  // navigate after animation
            seq.play();
        });

    }

//    private void buildOfferList() { // without queue
//        offerListBox.getChildren().clear();
//
//        List<Offer> offers = OfferRepository.getAllOffers();
//        if (offers == null || offers.isEmpty()) {
//            Label empty = new Label("No offers available at this time.");
//            empty.setPadding(new Insets(16));
//            offerListBox.getChildren().add(empty);
//            return;
//        }
//
//        for (Offer offer : offers) {
//            offerListBox.getChildren().add(createOfferCard(offer));
//        }
//    }
    
    private void buildOfferList() {
        offerListBox.getChildren().clear();

        // Fill the queue from repository
        offerQueue.clear();
        offerQueue.addAll(OfferRepository.getAllOffers());

        if (offerQueue.isEmpty()) {
            Label empty = new Label("No offers available at this time.");
            empty.setPadding(new Insets(16));
            offerListBox.getChildren().add(empty);
            return;
        }

        // Load the first page from the queue
        loadNextOffers(PAGE_SIZE);
    }
    
    private void loadNextOffers(int count) { // helper that loads next offer using queue
        int loaded = 0;

        while (!offerQueue.isEmpty() && loaded < count) {
            Offer offer = offerQueue.poll();    // FIFO
            offerListBox.getChildren().add(createOfferCard(offer));
            loaded++;
        }
    }


    private HBox createOfferCard(Offer offer) {
        HBox card = new HBox(16);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, #00000014, 8, 0, 0, 2);"
        );

        ImageView img = new ImageView();
        try {
            img.setImage(new Image(getClass().getResourceAsStream(offer.getImagePath())));
        } catch (Exception e) {
            System.out.println("⚠ Missing offer image: " + offer.getImagePath());
        }
        img.setFitWidth(64);
        img.setFitHeight(64);
        img.setPreserveRatio(true);

        Label title = new Label(offer.getTitle());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label subtitle = new Label(offer.getSubtitle());
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");
        subtitle.setMaxWidth(550);

        VBox textBox = new VBox(4, title, subtitle);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Button cta = new Button(offer.getCtaText());
        cta.setStyle(
                "-fx-background-color: #003A78;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 6 14;"
        );

        card.getChildren().addAll(img, textBox, cta);
        
     // ===== Hover animation =====
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.02);
            card.setScaleY(1.02);
            card.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 16;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 12, 0, 0, 4);"
            );
        });

        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 16;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 8, 0, 0, 2);"
            );
        });

        return card;
    }

    // ===== navigation back to home =====
    @FXML
    private void goHome() { navigate("/ui/homePage/HomePage.fxml"); }

    // account / transaction stay disabled on this page
    @FXML
    private void goAccount() { /* disabled in this page */ }

    @FXML
    private void goTransaction() { /* disabled in this page */ }

    private void navigate(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (loggedUser != null) {
                controller.getClass()
                        .getMethod("setUser", String.class)
                        .invoke(controller, loggedUser.getUserId());
            }

            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
