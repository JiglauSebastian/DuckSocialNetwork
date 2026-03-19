package domain;

public class UserValidator implements Validator<User> {
    @Override
    public void validate(User user) throws ValidationException {
        String errors = "";
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            errors += "Username-ul nu poate fi gol.\n";
        }
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            errors += "Email invalid.\n";
        }
        if (user instanceof Persoana && ((Persoana) user).getNume().isEmpty()) {
            errors += "Numele persoanei nu poate fi gol.\n";
        }
        if (user instanceof Duck && ((Duck) user).getViteza() <= 0) {
            errors += "Viteza ratei trebuie sa fie pozitiva.\n";
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
