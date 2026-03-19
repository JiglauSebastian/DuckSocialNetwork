package domain;


/**
 * Implementeaza Factory Pattern pentru crearea de utilizatori.
 */
public class UserFactory {
    public Persoana createPersoana(String user, String email, String pass, String nume, String prenume,
                                   String dataNasterii, String ocupatie, int empatie) {
        return new Persoana(user, email, pass, nume, prenume, dataNasterii, ocupatie, empatie);
    }

    public Duck createDuck(String user, String email, String pass, TipRata tip, double v, double r) {
        switch (tip) {
            case SWIMMING:
                return new SwimmingDuck(user, email, pass, v, r);
            case FLYING:
                return new FlyingDuck(user, email, pass, v, r);
            case FLYING_AND_SWIMMING:
                return new FlyingAndSwimmingDuck(user, email, pass, v, r);
            default:
                throw new IllegalArgumentException("Tip de rata invalid.");
        }
    }
}
