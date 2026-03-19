package controller;

import domain.Message;
import domain.Page;
import domain.User;
import service.FriendshipService;
import service.MessageService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

public class ProfileController {

    @FXML private Label lblUsername;
    @FXML private Label lblEmail;
    @FXML private Label lblInitials;
    @FXML private Label lblFriendsCount;
    @FXML private Label lblPostsCount;
    @FXML private Button btnAction;

    @FXML private ListView<String> listFriends;
    @FXML private ListView<String> listPosts;

    private User currentUser; // Cine vizualizeaza
    private User profileUser; // Pe cine vizualizam

    private FriendshipService friendshipService;
    private MessageService messageService;

    private Page page;

    public void setService(FriendshipService fs, MessageService ms, User current, User target) {
        this.friendshipService = fs;
        this.messageService = ms;
        this.currentUser = current;
        this.profileUser = target;

        loadProfileData();
    }

    private void loadProfileData() {
        List<User> friends = friendshipService.getFriendsForUser(profileUser.getId());

        List<Message> posts = List.of();

        this.page = new Page(profileUser, friends, posts);

        // 2. Populam GUI din Page (Frontend)
        lblUsername.setText(page.getUser().getUsername());
        lblEmail.setText(page.getUser().getEmail());

        if (page.getUser().getUsername().length() > 0)
            lblInitials.setText(page.getUser().getUsername().substring(0, 1).toUpperCase());

        lblFriendsCount.setText(page.getFriendsCount() + " prieteni");
        lblPostsCount.setText(page.getPostsCount() + " postari");

        // Lista Prieteni
        listFriends.getItems().clear();
        for (User friend : page.getFriends()) {
            listFriends.getItems().add(friend.getUsername() + " (" + friend.getEmail() + ")");
        }

        // Lista Postari
        listPosts.getItems().clear();
        if (page.getPosts().isEmpty()) {
            listPosts.getItems().add("(Nicio postare publică)");
        } else {
            for (Message msg : page.getPosts()) {
                listPosts.getItems().add(msg.getData().toLocalDate() + ": " + msg.getMessage());
            }
        }

        updateActionButton();
    }

    private void updateActionButton() {
        // Logica butonului "Urmareste" / "Sterge Prieten"
        if (currentUser.getId().equals(profileUser.getId())) {
            btnAction.setText("Editeaza Profil");
            btnAction.setDisable(true); // Nu implementam editare acum
            return;
        }

        // Verificam relatia
        boolean areFriends = page.getFriends().stream().anyMatch(u -> u.getId().equals(currentUser.getId()));

        if (areFriends) {
            btnAction.setText("Șterge Prieten");
            btnAction.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        } else {
            // Verificam daca e cerere trimisa (optional, daca ai metoda in service)
            // Pentru simplitate, presupunem "Adauga"
            btnAction.setText("Cere Prietenie");
            btnAction.setStyle("-fx-background-color: #0095f6; -fx-text-fill: white;");
        }
    }

    @FXML
    private void handleAction() {
        if (btnAction.getText().equals("Șterge Prieten")) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Functionalitate disponibila in fereastra 'Prieteni'.");
            alert.show();
        } else if (btnAction.getText().equals("Cere Prietenie")) {
            try {
                friendshipService.addFriendRequest(currentUser.getId(), profileUser.getId());
                new Alert(Alert.AlertType.INFORMATION, "Cerere trimisa!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            }
        }
    }

    @FXML
    private void handleMessage() {
        new Alert(Alert.AlertType.INFORMATION, "Foloseste butonul 'Chat' din meniul principal pentru a vorbi cu " + profileUser.getUsername()).show();
    }
}