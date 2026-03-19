package domain;

/**
 * Clasa concreta pentru o rata care poate si zbura, si inota.
 */
public class FlyingAndSwimmingDuck extends Duck implements Zburator, Inotator {
    public FlyingAndSwimmingDuck(String username, String email, String password, double viteza, double rezistenta) {
        super(username, email, password, viteza, rezistenta);
    }
    @Override
    public void inoata() { System.out.println(getUsername() + " (Hybrid) inoata!"); }
    @Override
    public void zboara() { System.out.println(getUsername() + " (Hybrid) zboara!"); }
    @Override
    public TipRata getTip() {
        return TipRata.FLYING_AND_SWIMMING;
    }
    @Override
    public String toString() {
        return "HybridDuck{ID=" + getId() + ", user='" + getUsername() + "'}";
    }
}