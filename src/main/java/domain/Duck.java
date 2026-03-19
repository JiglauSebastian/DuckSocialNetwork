package domain;

public abstract class Duck extends User implements Comparable<Duck> {
    private double viteza;
    private double rezistenta;
    private Card<?> card;

    public Duck(String username, String email, String password, double viteza, double rezistenta) {
        super(username, email, password);
        this.viteza = viteza;
        this.rezistenta = rezistenta;
    }

    public abstract TipRata getTip();

    public double getViteza() { return viteza; }
    public double getRezistenta() { return rezistenta; }
    public Card<?> getCard() { return card; }
    public void setCard(Card<?> card) { this.card = card; }

    public double calculeazaTimp(double distanta) {
        return (viteza == 0) ? Double.MAX_VALUE : (2 * distanta) / viteza;
    }
    @Override
    public int compareTo(Duck o) {
        if (this.rezistenta > o.rezistenta) return -1;
        if (this.rezistenta < o.rezistenta) return 1;
        if (this.viteza > o.viteza) return -1;
        if (this.viteza < o.viteza) return 1;
        return 0;
    }
}