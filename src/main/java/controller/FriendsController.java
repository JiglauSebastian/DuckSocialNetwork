package controller;

import domain.User;
import service.FriendshipService;
import service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class FriendsController {

    // Tabel Prieteni
    @FXML private TableView<User> tableFriends;
    @FXML private TableColumn<User, String> colFriendUser;
    @FXML private TableColumn<User, String> colFriendEmail;

    // Tabel Cereri
    @FXML private TableView<User> tableRequests;
    @FXML private TableColumn<User, String> colReqUser;
    @FXML private TableColumn<User, String> colReqEmail;

    private FriendshipService friendshipService;
    private UserService userService;
    private User currentUser;
    private Stage stage;

    private ObservableList<User> modelFriends = FXCollections.observableArrayList();
    private ObservableList<User> modelRequests = FXCollections.observableArrayList();

    public void setService(FriendshipService friendshipService, UserService userService, User currentUser, Stage stage) {
        this.friendshipService = friendshipService;
        this.userService = userService;
        this.currentUser = currentUser;
        this.stage = stage;
        loadData();
    }

    @FXML
    public void initialize() {
        colFriendUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFriendEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableFriends.setItems(modelFriends);

        colReqUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colReqEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableRequests.setItems(modelRequests);
    }

    private void loadData() {
        modelFriends.setAll(friendshipService.getFriendsForUser(currentUser.getId()));

        modelRequests.setAll(friendshipService.getPendingRequests(currentUser.getId()));
    }

    @FXML
    private void handleDeleteFriend() {
        User selected = tableFriends.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecteaza un prieten de sters!");
            return;
        }

        try {
            friendshipService.rejectFriendRequest(currentUser.getId(), selected.getId());
            friendshipService.rejectFriendRequest(selected.getId(), currentUser.getId());
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAcceptRequest() {
        User sender = tableRequests.getSelectionModel().getSelectedItem();
        if (sender == null) {
            showAlert("Selecteaza o cerere!");
            return;
        }
        try {
            friendshipService.acceptFriendRequest(currentUser.getId(), sender.getId());
            showAlert("Cerere acceptata! Acum sunteti prieteni.");
            loadData();
        } catch (Exception e) {
            showAlert("Eroare: " + e.getMessage());
        }
    }

    @FXML
    private void handleRejectRequest() {
        User sender = tableRequests.getSelectionModel().getSelectedItem();
        if (sender == null) {
            showAlert("Selecteaza o cerere!");
            return;
        }
        try {
            friendshipService.rejectFriendRequest(currentUser.getId(), sender.getId());
            showAlert("Cerere respinsa.");
            loadData();
        } catch (Exception e) {
            showAlert("Eroare: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}