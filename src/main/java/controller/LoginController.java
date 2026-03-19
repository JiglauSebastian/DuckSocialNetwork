package controller;

import domain.User;
import service.EventService;
import service.FriendshipService;
import service.MessageService;
import service.NetworkService;
import service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;


    private UserService userService;
    private FriendshipService friendshipService;
    private NetworkService networkService;
    private MessageService messageService;
    private EventService eventService;

    private Stage stage;

    public void setServices(UserService u, FriendshipService f, NetworkService n, MessageService m, EventService e, Stage s) {
        this.userService = u;
        this.friendshipService = f;
        this.networkService = n;
        this.messageService = m;
        this.eventService = e;
        this.stage = s;
    }

    @FXML
    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Toate campurile sunt obligatorii!");
            return;
        }

        try {
            User loggedUser = userService.login(user, pass);

            if (loggedUser != null) {
                openMainWindow(loggedUser);
            } else {
                lblError.setText("Username sau parola incorecta!");
            }
        } catch (Exception e) {
            lblError.setText("Eroare la login: " + e.getMessage());
        }
    }

    private void openMainWindow(User currentUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/duck-view.fxml"));
            Scene scene = new Scene(loader.load(), 850, 700);

            DuckController controller = loader.getController();

            controller.setServices(userService, friendshipService, networkService, messageService, eventService);

            controller.setCurrentUser(currentUser);

            stage.setScene(scene);
            stage.setTitle("Duck Social Network - " + currentUser.getUsername());
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            lblError.setText("Eroare la incarcarea aplicatiei!");
        }
    }

    @FXML
    public void onOpenNewLoginWindow() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/views/login-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 400, 350);
            Stage newStage = new Stage();

            LoginController loginController = fxmlLoader.getController();

            loginController.setServices(userService, friendshipService, networkService, messageService, eventService, newStage);

            newStage.setTitle("Duck Social Network - Login 2");
            newStage.setScene(scene);
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}