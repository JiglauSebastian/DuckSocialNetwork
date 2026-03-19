package domain;

/**
 * O clasa simpla (Value Object) pentru a stoca datele unui culoar.
 * Necesara pentru RaceEvent.
 */
public class Culoar {
    private int id;
    private double distanta;
    private Duck rata; // Rata alocata

    public Culoar(int id, double distanta) {
        this.id = id;
        this.distanta = distanta;
    }

    public int getId() { return id; }
    public double getDistanta() { return distanta; }
    public Duck getRata() { return rata; }
    public void setRata(Duck rata) { this.rata = rata; }

    public double getTimp() {
        if (this.rata == null) return Double.MAX_VALUE;
        return this.rata.calculeazaTimp(this.distanta);
    }
}