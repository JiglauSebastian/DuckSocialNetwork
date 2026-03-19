package controller;

import domain.Duck;
import domain.Persoana;
import domain.TipRata;
import domain.User;
import service.*;
import repository.paging.Page;
import utils.events.FriendshipChangeEvent;
import utils.observer.Observer;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class DuckController implements Observer<FriendshipChangeEvent> {

    @FXML private ComboBox<String> comboTipRata;
    @FXML private ComboBox<Integer> comboPageSize;
    @FXML private TableView<User> tableRate;

    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colTip;
    @FXML private TableColumn<User, Double> colViteza;
    @FXML private TableColumn<User, Double> colRezistenta;
    @FXML private TableColumn<User, String> colNume;
    @FXML private TableColumn<User, String> colPrenume;

    @FXML private Button btnPrev, btnNext;
    @FXML private Label lblPageInfo;

    private UserService userService;
    private FriendshipService friendshipService;
    private NetworkService networkService;
    private MessageService messageService;
    private EventService eventService;

    private User currentUser;
    private ObservableList<User> modelUsers = FXCollections.observableArrayList();
    private int currentPage = 0;
    private int pageSize = 5;
    private int totalElements = 0;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        colTip.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Duck) return new SimpleStringProperty(((Duck) u).getTip().name());
            return new SimpleStringProperty("-");
        });
        colViteza.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Duck) return new SimpleObjectProperty<>(((Duck) u).getViteza());
            return null;
        });
        colRezistenta.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Duck) return new SimpleObjectProperty<>(((Duck) u).getRezistenta());
            return null;
        });
        colNume.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Persoana) return new SimpleStringProperty(((Persoana) u).getNume());
            return new SimpleStringProperty("-");
        });
        colPrenume.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            if (u instanceof Persoana) return new SimpleStringProperty(((Persoana) u).getPrenume());
            return null;
        });

        comboTipRata.getItems().add("RATE (TOATE)");
        comboTipRata.getItems().add("PERSOANE");
        comboTipRata.getItems().add("-----------------");
        for (TipRata tip : TipRata.values()) comboTipRata.getItems().add(tip.name());
        comboTipRata.getSelectionModel().selectFirst();

        comboPageSize.getItems().addAll(3, 5, 10, 20);
        comboPageSize.setValue(5);

        comboTipRata.valueProperty().addListener((obs, oldVal, newVal) -> { currentPage = 0; loadData(); });
        comboPageSize.valueProperty().addListener((obs, oldVal, newVal) -> { pageSize = newVal; currentPage = 0; loadData(); });
        tableRate.setItems(modelUsers);
    }

    public void setServices(UserService u, FriendshipService f, NetworkService n, MessageService m, EventService e) {
        this.userService = u;
        this.friendshipService = f;
        this.networkService = n;
        this.messageService = m;
        this.eventService = e;

        friendshipService.addObserver(this);
        loadData();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        checkForPendingRequests();
    }

    private void checkForPendingRequests() {
        if (friendshipService == null || currentUser == null) return;
        List<User> requests = friendshipService.getPendingRequests(currentUser.getId());
        if (!requests.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Notificari");
            alert.setHeaderText("Ai cereri de prietenie noi!");
            alert.setContentText("Ai " + requests.size() + " cereri in asteptare. Verifica sectiunea 'Prieteni'.");
            alert.show();
        }
    }

    @Override
    public void update(FriendshipChangeEvent friendshipChangeEvent) {
        Long u2 = friendshipChangeEvent.getData().getId().getRight();
        if (currentUser != null && u2.equals(currentUser.getId())) {
            if (friendshipChangeEvent.getType() == utils.events.ChangeEventType.ADD) {
                javafx.application.Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ai primit o noua cerere de prietenie!");
                    alert.show();
                });
            }
        }
    }

    private void loadData() {
        if (userService == null) return;
        String filtru = comboTipRata.getValue();
        String tipPentruService = filtru;
        if ("RATE (TOATE)".equals(filtru) || "-----------------".equals(filtru)) tipPentruService = "TOATE";
        Page<User> page = userService.getUsersOnPage(currentPage, pageSize, tipPentruService);
        modelUsers.setAll(page.getContent().toList());
        totalElements = page.getTotalElementCount();
        updatePaginationControls();
    }

    private void updatePaginationControls() {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        if (totalPages == 0) totalPages = 1;
        lblPageInfo.setText("Pagina " + (currentPage + 1) + " din " + totalPages + " (Total: " + totalElements + ")");
        btnPrev.setDisable(currentPage == 0);
        btnNext.setDisable((currentPage + 1) >= totalPages);
    }

    @FXML public void onPreviousPage() { if (currentPage > 0) { currentPage--; loadData(); } }
    @FXML public void onNextPage() { int totalPages = (int) Math.ceil((double) totalElements / pageSize); if (currentPage < totalPages - 1) { currentPage++; loadData(); } }

    @FXML
    public void onAddUser() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/add-user-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Adauga Utilizator");
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setScene(new Scene(loader.load()));
            AddUserController ctrl = loader.getController();
            ctrl.setService(userService, stage);
            stage.showAndWait();
            if (ctrl.isUserAdded()) loadData();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    public void onDeleteUser() {
        User selected = tableRate.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Selecteaza un utilizator!"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Stergi " + selected.getUsername() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) { userService.removeUser(selected.getId()); loadData(); }
    }

    @FXML
    public void onManageFriends() {
        User selected = tableRate.getSelectionModel().getSelectedItem();
        if (selected == null || (currentUser != null && selected.getId().equals(currentUser.getId()))) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/friends-view.fxml"));
                Stage stage = new Stage();
                stage.setTitle("Prieteni");
                stage.initModality(Modality.WINDOW_MODAL);
                stage.setScene(new Scene(loader.load()));
                FriendsController ctrl = loader.getController();
                ctrl.setService(friendshipService, userService, currentUser, stage);
                stage.showAndWait();
            } catch (IOException e) { e.printStackTrace(); }
        } else {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Trimiti cerere catre " + selected.getUsername() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait();
            if (confirm.getResult() == ButtonType.YES) {
                try {
                    friendshipService.addFriendRequest(currentUser.getId(), selected.getId());
                    showAlert("Cerere trimisa!");
                } catch (Exception e) { showAlert("Eroare: " + e.getMessage()); }
            }
        }
    }

    @FXML
    public void onOpenChat() {
        User selected = tableRate.getSelectionModel().getSelectedItem();

        // Validare: Trebuie sa avem un utilizator selectat si sa nu fim noi insine
        if (selected == null) {
            showAlert("Selecteaza un utilizator pentru a deschide chat-ul!");
            return;
        }

        if (selected.getId().equals(currentUser.getId())) {
            showAlert("Nu poti deschide o conversatie cu tine insuti!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/chat-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Chat cu " + selected.getUsername());
            stage.setScene(new Scene(loader.load()));

            ChatController ctrl = loader.getController();
            // Corectie: Pasam MessageService, User-ul logat si Partenerul selectat
            ctrl.setService(messageService, currentUser, selected);

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Eroare la deschiderea ferestrei de chat: " + e.getMessage());
        }
    }

    @FXML public void onOpenEvents() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/events-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Evenimente");
            stage.setScene(new Scene(loader.load()));
            EventController ctrl = loader.getController();
            ctrl.setService(eventService, currentUser);
            stage.show();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML public void onShowCommunities() { if (networkService != null) showAlert("Comunitati: " + networkService.getNumberOfCommunities()); }
    @FXML public void onShowMostSociable() { if (networkService == null) return; var com = networkService.getMostSociableCommunity(); showAlert("Top Comunitate: " + com.size() + " membri"); }
    private void showAlert(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }

    @FXML
    public void onViewProfile() {
        User selected = tableRate.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecteaza un utilizator pentru a-i vedea profilul!");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/profile-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            ProfileController ctrl = loader.getController();
            ctrl.setService(friendshipService, messageService, currentUser, selected);
            stage.setTitle("Profil: " + selected.getUsername());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) { e.printStackTrace(); }
    }
}