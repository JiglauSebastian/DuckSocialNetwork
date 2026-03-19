package service;

import domain.*;
import repository.Repository;
import repository.UserDbRepository;
import repository.paging.Page;
import repository.paging.PageImplementation;
import repository.paging.Pageable;
import repository.paging.PageableImplementation;

import java.util.ArrayList;
import java.util.Collection;

public class UserService {

    private static final UserService instance = new UserService();
    private UserService() {}
    public static UserService getInstance() { return instance; }

    private Repository<Long, User> userRepo;
    private Validator<User> userValidator;
    private UserFactory userFactory;

    public void init(Repository<Long, User> userRepo, Validator<User> userValidator, UserFactory userFactory) {
        this.userRepo = userRepo;
        this.userValidator = userValidator;
        this.userFactory = userFactory;
    }

    public void addPersoana(String user, String email, String pass, String nume, String prenume,
                            String dataNasterii, String ocupatie, int empatie) {
        String hashedPassword = utils.PasswordUtil.hashPassword(pass);
        Persoana p = userFactory.createPersoana(user, email, hashedPassword, nume, prenume, dataNasterii, ocupatie, empatie);
        userValidator.validate(p);
        userRepo.save(p);
    }

    public void addDuck(String user, String email, String pass, TipRata tip, double v, double r) {
        String hashedPassword = utils.PasswordUtil.hashPassword(pass);
        Duck d = userFactory.createDuck(user, email, hashedPassword, tip, v, r);
        userValidator.validate(d);
        userRepo.save(d);
    }

    public User removeUser(Long id) {
        User u = userRepo.delete(id);
        if (u == null) throw new ValidationException("Utilizatorul nu exista.");
        return u;
    }

    public User findUser(Long id) {
        return userRepo.findOne(id);
    }

    public Collection<User> getAllUsers() {
        return userRepo.findAll();
    }


    public User login(String username, String password) {
        return getAllUsers().stream()
                .filter(u -> u.getUsername().equals(username))
                .filter(u -> utils.PasswordUtil.verifyPassword(password, u.getPassword()))
                .findFirst()
                .orElse(null);
    }


    public Page<User> getUsersOnPage(int pageNumber, int pageSize, String tipFilter) {
        if (!(userRepo instanceof UserDbRepository)) {
            throw new UnsupportedOperationException("Filtrarea si paginarea functioneaza doar cu DB Repository.");
        }
        UserDbRepository dbRepo = (UserDbRepository) userRepo;
        Pageable pageable = new PageableImplementation(pageNumber, pageSize);

        if ("PERSOANA".equals(tipFilter) || "PERSOANE".equals(tipFilter)) {
            Page<Persoana> personPage = dbRepo.findAllPersonsPaged(pageable);
            return new PageImplementation<>(new ArrayList<>(personPage.getContent().toList()), personPage.getTotalElementCount());
        }


        /*

         */
        TipRata tip = null;
        if (tipFilter != null && !tipFilter.equals("TOATE") && !tipFilter.equals("RATE") && !tipFilter.equals("RATE (TOATE)")) {
            try {
                tip = TipRata.valueOf(tipFilter);
            } catch (IllegalArgumentException e) {
            }
        }

        Page<Duck> duckPage = dbRepo.findAllDucksPaged(pageable, tip);
        return new PageImplementation<>(new ArrayList<>(duckPage.getContent().toList()), duckPage.getTotalElementCount());
    }

    public void showEventHistory(Long userId) {
        User u = findUser(userId);
        if (u == null) return;
        System.out.println("Istoric evenimente pentru " + u.getUsername() + ":");
        u.getEventHistory().forEach(System.out::println);
    }
}