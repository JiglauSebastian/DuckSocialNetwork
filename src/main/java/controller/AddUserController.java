package controller;

import domain.TipRata;
import service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AddUserController {

    @FXML private TextField txtUsername, txtEmail, txtNume, txtPrenume, txtDataNasterii, txtOcupatie;
    @FXML private PasswordField txtPass;
    @FXML private ComboBox<String> comboUserType;
    @FXML private ComboBox<TipRata> comboDuckType;
    @FXML private VBox containerPersoana, containerDuck;
    @FXML private Spinner<Integer> spinEmpatie;
    @FXML private Spinner<Double> spinViteza, spinRezistenta;

    private UserService userService;
    private Stage stage;
    private boolean userAdded = false; // Flag pentru refresh in parinte

    public void setService(UserService userService, Stage stage) {
        this.userService = userService;
        this.stage = stage;
    }

    @FXML
    public void initialize() {
        comboUserType.getItems().addAll("PERSOANA", "DUCK");
        comboDuckType.getItems().setAll(TipRata.values());

        // Listener pentru schimbarea formularului
        comboUserType.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("PERSOANA".equals(newVal)) {
                containerPersoana.setVisible(true);
                containerDuck.setVisible(false);
            } else {
                containerPersoana.setVisible(false);
                containerDuck.setVisible(true);
            }
        });
        comboUserType.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleSave() {
        try {
            String user = txtUsername.getText();
            String email = txtEmail.getText();
            String pass = txtPass.getText();
            String type = comboUserType.getValue();

            if ("PERSOANA".equals(type)) {
                String nume = txtNume.getText();
                String prenume = txtPrenume.getText();
                String data = txtDataNasterii.getText();
                String ocupatie = txtOcupatie.getText();
                int empatie = spinEmpatie.getValue();

                userService.addPersoana(user, email, pass, nume, prenume, data, ocupatie, empatie);
            } else {
                TipRata tipRata = comboDuckType.getValue();
                double viteza = spinViteza.getValue();
                double rezistenta = spinRezistenta.getValue();

                userService.addDuck(user, email, pass, tipRata, viteza, rezistenta);
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Utilizator salvat cu succes!");
            alert.showAndWait();
            userAdded = true;
            stage.close();

        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleCancel() {
        stage.close();
    }

    public boolean isUserAdded() {
        return userAdded;
    }
}
