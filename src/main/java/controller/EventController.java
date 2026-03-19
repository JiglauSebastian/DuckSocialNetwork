package controller;

import domain.Event;
import domain.User;
import service.EventService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;

public class EventController {

    @FXML private TableView<Event> tableEvents;
    @FXML private TableColumn<Event, String> colName;
    @FXML private TableColumn<Event, String> colDesc;
    @FXML private TableColumn<Event, String> colLocation;
    @FXML private TableColumn<Event, String> colDate;
    @FXML private TableColumn<Event, String> colStatus;

    @FXML private TextField txtName;
    @FXML private TextField txtLocation;
    @FXML private DatePicker datePicker;

    private EventService eventService;
    private User currentUser;
    private ObservableList<Event> model = FXCollections.observableArrayList();

    public void setService(EventService eventService, User currentUser) {
        this.eventService = eventService;
        this.currentUser = currentUser;
        loadData();
    }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));

        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDate().toString().replace("T", " ")));

        // Afisam daca userul e abonat sau nu
        colStatus.setCellValueFactory(cellData -> {
            boolean isSub = eventService.isUserSubscribed(cellData.getValue().getId(), currentUser.getId());
            return new SimpleStringProperty(isSub ? "ABONAT" : "-");
        });

        tableEvents.setItems(model);
    }

    private void loadData() {
        model.setAll(eventService.getAllEvents());
        tableEvents.refresh();
    }

    @FXML
    private void handleSubscribe() {
        Event selected = tableEvents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecteaza un eveniment!");
            return;
        }

        // MODIFICARE: Pasam intregul user pentru a putea primi notificarea
        eventService.subscribeUser(selected.getId(), currentUser);

        showAlert("Te-ai abonat cu succes! Verifica consola pentru notificare.");
        loadData();
    }

    @FXML
    private void handleUnsubscribe() {
        Event selected = tableEvents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selecteaza un eveniment!");
            return;
        }
        eventService.unsubscribeUser(selected.getId(), currentUser.getId());
        showAlert("Te-ai dezabonat.");
        loadData();
    }

    @FXML
    private void handleAddEvent() {
        String name = txtName.getText();
        String loc = txtLocation.getText();
        var date = datePicker.getValue();

        if (name.isEmpty() || loc.isEmpty() || date == null) {
            showAlert("Completeaza toate campurile!");
            return;
        }

        LocalDateTime ldt = date.atTime(12, 0);
        eventService.addEvent(name, "Eveniment creat de " + currentUser.getUsername(), ldt, loc);

        txtName.clear();
        txtLocation.clear();
        datePicker.setValue(null);
        loadData();
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}