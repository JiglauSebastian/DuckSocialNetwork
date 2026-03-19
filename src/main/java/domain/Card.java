package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Clasa de baza abstracta si generica pentru Card.
 * @param <T> Tipul de rata pe care il poate contine cardul (constrans la Duck)
 */
public abstract class Card<T extends Duck> extends Entity<Long> {
    private String numeCard;
    private List<T> membri;

    public Card(String numeCard) {
        this.numeCard = numeCard;
        this.membri = new ArrayList<>();
    }

    public void adaugaMembru(T duck) {
        membri.add(duck);
        duck.setCard(this);
    }

    public void eliminaMembru(T duck) {
        membri.remove(duck);
        duck.setCard(null);
    }

    public double getPerformantaMedie() {
        if (membri.isEmpty()) return 0;
        double sumaViteze = 0;
        double sumaRezistente = 0;
        for (Duck d : membri) {
            sumaViteze += d.getViteza();
            sumaRezistente += d.getRezistenta();
        }
        return (sumaViteze / membri.size()) + (sumaRezistente / membri.size());
    }

    public String getNumeCard() { return numeCard; }
    public List<T> getMembri() { return membri; }

    @Override
    public String toString() {
        return "Card{ID=" + getId() + ", Nume='" + numeCard + "', Membri=" + membri.size() + "}";
    }
}
