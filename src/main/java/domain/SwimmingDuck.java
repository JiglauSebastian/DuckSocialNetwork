package domain;


/**
 * Clasa concreta pentru o rata care inoata.
 */
public class SwimmingDuck extends Duck implements Inotator {
    public SwimmingDuck(String username, String email, String password, double viteza, double rezistenta) {
        super(username, email, password, viteza, rezistenta);
    }
    @Override
    public void inoata() { System.out.println(getUsername() + " inoata!"); }
    @Override
    public String toString() {
        return "SwimmingDuck{ID=" + getId() + ", user='" + getUsername() + "'}";
    }
    @Override
    public TipRata getTip() {
        return TipRata.SWIMMING;
    }
}
