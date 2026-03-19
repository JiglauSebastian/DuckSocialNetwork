import config.Config;
import controller.LoginController;
import domain.*;
import repository.*;
import service.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class GuiMain extends Application {

    // Serviciile aplicatiei
    private static UserService userService;
    private static FriendshipService friendshipService;
    private static NetworkService networkService;
    private static MessageService messageService;
    private static EventService eventService; // Serviciul nou pentru evenimente

    private static Connection connection;

    public static void main(String[] args) {
        initServices();
        launch(args);
    }

    private static void initServices() {
        Properties props = Config.getProperties();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.username");
        String pass = props.getProperty("db.password");

        try {
            connection = DriverManager.getConnection(url, user, pass);


            UserFactory userFactory = new UserFactory();
            Validator<User> userValidator = new UserValidator();


            UserDbRepository userRepo = new UserDbRepository(connection);


            Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new FriendshipDbRepository(connection);


            Repository<Long, Message> messageRepo = new MessageDbRepository(connection, userRepo);

            EventDbRepository eventRepo = new EventDbRepository(connection);


            userService = UserService.getInstance();
            userService.init(userRepo, userValidator, userFactory);

            friendshipService = FriendshipService.getInstance();
            friendshipService.init(friendshipRepo, userRepo);

            networkService = NetworkService.getInstance();
            networkService.init(userRepo, friendshipRepo);

            messageService = new MessageService(messageRepo, userRepo);

            eventService = new EventService(eventRepo);

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Nu s-a putut conecta la baza de date! Verificati fisierul config.properties.");
            System.exit(1);
        }
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(GuiMain.class.getResource("/views/login-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 400, 350);

        LoginController controller = fxmlLoader.getController();

        controller.setServices(userService, friendshipService, networkService, messageService, eventService, stage);

        stage.setTitle("Duck Social Network - Login");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}