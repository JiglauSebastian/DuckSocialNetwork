package domain;
/**
 * Clasa concreta pentru o rata care zboara.
 */
public class FlyingDuck extends Duck implements Zburator {
    public FlyingDuck(String username, String email, String password, double viteza, double rezistenta) {
        super(username, email, password, viteza, rezistenta);
    }
    @Override
    public void zboara() { System.out.println(getUsername() + " zboara!"); }
    @Override
    public TipRata getTip() {
        return TipRata.FLYING;
    }
    @Override
    public String toString() {
        return "FlyingDuck{ID=" + getId() + ", user='" + getUsername() + "'}";
    }
}