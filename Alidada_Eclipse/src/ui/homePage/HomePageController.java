package ui.homePage;

import javafx.scene.layout.FlowPane;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import model.Transaction;
import java.time.LocalDateTime;
import model.Item;
//import storage.ItemRepository; // technically not needed if only AppState is used, but fine to keep
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
//import javafx.scene.layout.FlowPane;       // if not already
import javafx.scene.layout.StackPane;
import javafx.scene.control.ToggleButton;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
//import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.stage.Modality;
import model.Offer;
import model.User;
import storage.AppState;
import storage.OfferRepository;
import java.util.Queue;
import java.util.ArrayDeque;
import javafx.scene.control.ScrollPane;
//import javafx.scene.control.ToggleButton;

import java.util.List;

//import app.AlidadaApp;
//import javafx.animation.KeyFrame;
//import javafx.animation.Timeline;
//import javafx.util.Duration;
import javafx.scene.layout.Region;
//import javafx.scene.layout.HBox;
import java.util.ArrayList;

public class HomePageController {

    @FXML
    private Label welcomeLabel;

    @FXML private VBox feedBox;
    @FXML private ScrollPane homeScroll;
    // NaviBar buttons
    @FXML private Button homeBtn;
    @FXML private Button accountBtn;
    @FXML private Button transactionBtn;
    @FXML private Button fileBtn;   // ← change to Logout 
    
    private HBox heroContainer = new HBox();    // container for rolling banner
    private Timeline heroTimeline;
    private List<Offer> offers = new ArrayList<>();
//    private int currentHeroIndex = 0; // without queue implementation
    private Queue<Offer> heroQueue = new ArrayDeque<>();


    private User loggedUser;

    public void setUser(String userId) {
        this.loggedUser = AppState.getUserRegistry().getUser(userId);

        if (loggedUser != null) {
            welcomeLabel.setText("Welcome: " + loggedUser.getUserId());
        } else {
            welcomeLabel.setText("Welcome: (unknown)");
        }

        homeBtn.setStyle("-fx-background-color: #003A78; -fx-background-radius: 200;");

        // make sure offers list exists
        if (offers == null || offers.isEmpty()) {
            offers = OfferRepository.getAllOffers();
        }

        // initialize hero queue from offers
        heroQueue.clear();
        heroQueue.addAll(offers);
        
        // now that we know loggedUser is set, rebuild the feed
        buildHomeFeed();
        startHeroRotation();   // if you already created a timeline, optionally stop it first
    }


    @FXML
    private void initialize() {
        // fileBtn is not used as changepage here
        fileBtn.setOnAction(e -> handleLogout());

//        buildHomeFeed();      // builds hero + sections
//        startHeroRotation();  // start rolling banner
        
     // load offers once; no user-specific stuff here
        offers = OfferRepository.getAllOffers();
        
    }

    @FXML
    private void goTransaction() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/transactionPage/TransactionPage.fxml")
            );
            Parent root = loader.load();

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
    private void goAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ui/accountPage/AccountPage.fxml")
            );
            Parent root = loader.load();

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
    private void goSendrequest() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/sendrequestPage/SendrequestPage.fxml"));
            Parent root = loader.load();

            ui.sendrequestPage.SendrequestPageController controller = loader.getController();
            controller.setUser(loggedUser.getUserId());

            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
                getClass().getResource("/ui/login_system/LoginPage.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    private Node createOfferCard(Offer offer) {

        // Outer HBox container
        HBox card = new HBox(16);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);"
        );

        ImageView imgView = new ImageView();
        try {
            imgView.setImage(new Image(getClass().getResourceAsStream(offer.getImagePath())));
        } catch (Exception e) {
            System.out.println("⚠ Missing offer image: " + offer.getImagePath());
        }
        imgView.setFitWidth(64);
        imgView.setFitHeight(64);
        imgView.setPreserveRatio(true);

        Label titleLabel = new Label(offer.getTitle());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label(offer.getSubtitle());
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");
        subtitleLabel.setMaxWidth(550); // prevents stretching on wide monitors

        VBox textBox = new VBox(4, titleLabel, subtitleLabel);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Button ctaBtn = new Button(offer.getCtaText());
        ctaBtn.setStyle(
            "-fx-background-color: #003A78;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 20;" +
            "-fx-padding: 6 14;"
        );

        card.setOnMouseEntered(e -> { //hovering effects
            card.setScaleX(1.01);
            card.setScaleY(1.01);
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        // Add children to card
        card.getChildren().addAll(imgView, textBox, ctaBtn);
        return card;
    }
    
    private void buildHomeFeed() {

        if (feedBox == null) return;
        feedBox.getChildren().clear();

        // Load offers
        offers = OfferRepository.getAllOffers();
        if (offers == null || offers.isEmpty()) return;



        Label featuredLabel = new Label("Featured offers");
        featuredLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        featuredLabel.setPadding(new Insets(0, 0, 8, 4));
        feedBox.getChildren().add(featuredLabel);



        if (heroContainer == null) {
            heroContainer = new HBox();
            heroContainer.setAlignment(Pos.CENTER_LEFT);
        }
        heroContainer.setPadding(new Insets(0, 16, 8, 16));

        if (heroQueue.isEmpty()) {
            // if queue somehow empty, refill from offers
            heroQueue.addAll(offers);
        }

        Offer firstHero = heroQueue.peek();   // just look, don’t consume yet
        if (firstHero != null) {
            heroContainer.getChildren().setAll(createOfferCard(firstHero));
        }

        feedBox.getChildren().add(heroContainer);



        Button moreBtn = new Button("Show more offers");
        moreBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #003A78;" +
                "-fx-underline: true;"
        );
        moreBtn.setPadding(new Insets(0, 0, 12, 4));
        moreBtn.setOnAction(e -> openOfferPage());

        feedBox.getChildren().add(moreBtn);



        feedBox.getChildren().add(createRecentActivitySection());

        feedBox.getChildren().add(createRecommendedSection());
//        feedBox.getChildren().add(debugShowAllItems()); // solely for debug purposes

    }
    
    private void startHeroRotation() {
        if (heroQueue == null || heroQueue.size() <= 1) return;

        if (heroTimeline != null) {
            heroTimeline.stop();
        }
        heroContainer.setOpacity(1.0);

        heroTimeline = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> showNextHero())
        );
        heroTimeline.setCycleCount(Timeline.INDEFINITE);
        heroTimeline.play();
    }


    
    private void showNextHero() {
        if (heroQueue == null || heroQueue.isEmpty()) return;

        // FIFO: take the first offer
        Offer next = heroQueue.poll();
        if (next == null) return;

        // put it back at the end so the list cycles
        heroQueue.offer(next);

        Node newCard = createOfferCard(next);

        // fade-out then swap then fade-in
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), heroContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), heroContainer);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeOut.setOnFinished(ev -> {
            heroContainer.getChildren().setAll(newCard);
            fadeIn.play();
        });

        fadeOut.play();
    }


    private Node createRecentActivitySection() {
        VBox section = new VBox(8);
        section.setPadding(new Insets(20, 16, 0, 16));

        Label header = new Label("Recent activity");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        header.setPadding(new Insets(0, 0, 4, 4));

        // no user yet
        if (loggedUser == null) {
            Label msg = new Label("Log in to see your recent activity.");
            msg.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");
            section.getChildren().addAll(header, msg);
            return section;
        }

        var all = AppState.getUserTransactions(loggedUser.getUserId());
        if (all == null || all.isEmpty()) {
            Label msg = new Label("No transactions yet in the last 30 days.");
            msg.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");
            section.getChildren().addAll(header, msg);
            return section;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusMonths(1);

        double total = 0.0;
        int count = 0;

        for (Transaction t : all) {
            if (t.getTimestamp() != null && !t.getTimestamp().isBefore(start)) {
                total += t.getAmount();
                count++;
            }
        }

        Label msg;
        if (count == 0) {
            msg = new Label("No transactions in the last 30 days.");
        } else {
            msg = new Label(String.format(
                    "In the last 30 days, you made %d transactions totaling $%.2f.",
                    count, total
            ));
        }
        msg.setStyle("-fx-font-size: 13px; -fx-text-fill: #555;");

        // card-style container
        VBox card = new VBox(msg);
        card.setPadding(new Insets(12));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, #00000014, 8, 0, 0, 2);"
        );

        section.getChildren().addAll(header, card);
        return section;
    }
    
    private void openOfferPage() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/offerPage/OfferPage.fxml"));
            Parent root = loader.load();

            ui.offerPage.OfferPageController controller = loader.getController();
            if (loggedUser != null) {
                controller.setUser(loggedUser.getUserId());
            }

            Stage stage = (Stage) homeBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    
    // Recommended Item Section

    private Node createRecommendedSection() { // use flowpane to prevent blanks
        VBox section = new VBox(8);
        section.setPadding(new Insets(20, 16, 16, 16));

        Label header = new Label("Recommended for you");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        header.setPadding(new Insets(0, 0, 4, 4));

        FlowPane flow = new FlowPane();
        flow.setHgap(12);
        flow.setVgap(12);
        flow.setPrefWrapLength(450);

        List<Item> items = AppState.getRecommendedItemsForCurrentUser();

        for (Item item : items) {
            VBox card = createItemCard(item);
            flow.getChildren().add(card);
        }

        section.getChildren().addAll(header, flow);
        return section;
    }


    private VBox createItemCard(Item item) {
        String baseStyle =
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);";

        VBox card = new VBox(6);
        card.setPadding(new Insets(10));
        card.setAlignment(Pos.TOP_LEFT);
        card.setPrefWidth(210);   // tweak if you need
        card.setStyle(baseStyle);


        ImageView imageView = new ImageView();
        try {
            Image img = new Image(
                    getClass().getResourceAsStream(item.getImagePath()),
                    150, 120, true, true
            );
            imageView.setImage(img);
        } catch (Exception e) {
            System.out.println("⚠ Missing item image: " + item.getImagePath());
        }


        Label merchant = new Label(item.getMerchantName());
        merchant.setStyle("-fx-font-size: 11px; -fx-text-fill: #777;");

        Label title = new Label(item.getTitle());
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Label meta = new Label(item.getPriceText() + " · " + item.getCashbackText());
        meta.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        Button closeBtn = new Button("✕");
        closeBtn.setFocusTraversable(false);
        closeBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 14px;");

        ToggleButton heartBtn = new ToggleButton("♡");
        heartBtn.setFocusTraversable(false);
        heartBtn.setStyle(
                "-fx-background-radius: 999;" +
                "-fx-background-color: transparent;" +
                "-fx-font-size: 14px;"
        );

        if (AppState.isFavoriteItem(item.getItemId())) {
            applyItemHeartStyle(heartBtn, true);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bottomRow = new HBox(8, closeBtn, spacer, heartBtn);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        card.setOnMouseEntered(e -> {
            card.setScaleX(1.02);
            card.setScaleY(1.02);
            card.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 16;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 14, 0, 0, 4);"
            );
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setStyle(baseStyle);
        });

        closeBtn.setOnAction(e -> {
            Pane parent = (Pane) card.getParent();
            if (parent == null) return;

            double scrollPos = 0.0;
            if (homeScroll != null) {       // remember current scroll position BEFORE layout changes
                scrollPos = homeScroll.getVvalue();
            }
            final double finalScrollPos = scrollPos;

            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), card);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(ev -> {
                parent.getChildren().remove(card);

                AppState.removeRecommendedItem(item);
                AppState.pushDismissedItem(item);

                if (homeScroll != null) {               // restore scroll so the page doesn't jump to the top
                    homeScroll.setVvalue(finalScrollPos); 
                }

                // toast with Undo
                showToast("Item removed", true, () -> {
                    Item restored = AppState.popLastDismissedItem();
                    if (restored != null) {
                        VBox restoredCard = createItemCard(restored);
                        restoredCard.setOpacity(0);
                        parent.getChildren().add(restoredCard);
                        AppState.addRecommendedItem(restored);

                        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), restoredCard);
                        fadeIn.setFromValue(0.0);
                        fadeIn.setToValue(1.0);
                        fadeIn.play();

                        if (homeScroll != null) {
                            homeScroll.setVvalue(finalScrollPos);
                        }
                    }
                });
            });

            fadeOut.play();
        });

        heartBtn.selectedProperty().addListener((obs, oldVal, newVal) -> {
            applyItemHeartStyle(heartBtn, newVal);
            if (newVal) {
                AppState.addFavoriteItem(item.getItemId());
                showToast("Added to favorites", false, null);
            } else {
                AppState.removeFavoriteItem(item.getItemId());
                // optional: showToast("Removed from favorites", false, null);
            }
        });

        card.getChildren().addAll(imageView, merchant, title, meta, bottomRow);
        return card;
    }

    private void applyItemHeartStyle(ToggleButton heartBtn, boolean selected) {
        if (selected) {
            heartBtn.setText("♥");
            heartBtn.setStyle(
                    "-fx-background-radius: 999;" +
                    "-fx-background-color: #003A78;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 14px;"
            );
        } else {
            heartBtn.setText("♡");
            heartBtn.setStyle(
                    "-fx-background-radius: 999;" +
                    "-fx-background-color: transparent;" +
                    "-fx-font-size: 14px;"
            );
        }
    }

    // pop up message
    private void showToast(String message, boolean showUndo, Runnable undoAction) {
        if (homeBtn == null || homeBtn.getScene() == null) return;

        Parent root = homeBtn.getScene().getRoot();
        if (!(root instanceof Pane pane)) return;

        HBox toast = new HBox(12);
        toast.setPadding(new Insets(8, 16, 8, 16));
        toast.setStyle(
                "-fx-background-color: rgba(0,0,0,0.85);" +
                "-fx-background-radius: 20;"
        );
        toast.setOpacity(0);

        Label label = new Label(message);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        toast.getChildren().addAll(label, spacer);

        if (showUndo && undoAction != null) {
            Button undoBtn = new Button("Undo");
            undoBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #FFD54F;" +
                    "-fx-font-size: 12px;"
            );
            toast.getChildren().add(undoBtn);

            undoBtn.setOnAction(e -> {
                undoAction.run();
                pane.getChildren().remove(toast); // remove toast immediately
            });
        }

        if (pane instanceof StackPane stack) {
            // Easiest case: StackPane can position it for us
            StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
            StackPane.setMargin(toast, new Insets(0, 0, 24, 0));
            stack.getChildren().add(toast);
        } else {
            // Generic Pane (e.g., AnchorPane): add first, then set layout once
            pane.getChildren().add(toast);

            // Wait until after layout so width/height are valid
            Platform.runLater(() -> {
                double x = (pane.getWidth() - toast.getWidth()) / 2.0;
                double y = pane.getHeight() - 60.0; // ~60px above bottom

                // Clamp to keep on screen just in case
                x = Math.max(x, 16);
                y = Math.max(y, 16);

                toast.setLayoutX(x);
                toast.setLayoutY(y);
            });
        }


        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition stay = new PauseTransition(Duration.seconds(2.5));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), toast);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> pane.getChildren().remove(toast));

        SequentialTransition seq = new SequentialTransition(fadeIn, stay, fadeOut);
        seq.play();
    }

}
