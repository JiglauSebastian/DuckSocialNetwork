/*
import domain.*;
import repository.*;
import service.*;
import ui.Console;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        Properties props = new Properties();
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                System.out.println("Nu am gasit config.properties! Verificati folderul resources.");
                return;
            }
            props.load(input);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        final String url = props.getProperty("db.url");
        final String user = props.getProperty("db.username");
        final String pass = props.getProperty("db.password");


        UserFactory userFactory = new UserFactory();
        Validator<User> userValidator = new UserValidator();

        try {
            Connection connection = DriverManager.getConnection(url, user, pass);

            Repository<Long, User> userRepo = new UserDbRepository(connection);
            Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new FriendshipDbRepository(connection);
            Repository<Long, Card<?>> cardRepo = new CardDbRepository(connection);
            Repository<Long, Event> eventRepo = new EventDbRepository(connection);

            UserService.getInstance().init(userRepo, userValidator, userFactory);
            FriendshipService.getInstance().init(friendshipRepo, userRepo);
            NetworkService.getInstance().init(userRepo, friendshipRepo);
            CardService.getInstance().init(cardRepo, userRepo);
            EventService.getInstance().init(eventRepo, userRepo);


            Console console = new Console();
            console.run();

            connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}*/
