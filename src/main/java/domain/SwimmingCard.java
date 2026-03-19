package domain;

/**
 * Un card concret care accepta doar rate care pot inota.
 * * 1. Extinde Card<Duck>, ceea ce inseamna ca lista sa interna este List<Duck>.
 * Acest lucru respecta constrangerea <T extends Duck> a clasei parinte.
 * 2. Suprascrie metoda "adaugaMembru" pentru a impune o regula suplimentara.
 */
public class SwimmingCard extends Card<Duck> {

    public SwimmingCard(String numeCard) {
        super(numeCard);
    }

    @Override
    public void adaugaMembru(Duck duck) {
        if (duck instanceof Inotator) {
            super.adaugaMembru(duck);
        } else {
            throw new ValidationException("Cardul '" + getNumeCard() + "' accepta doar rate care pot inota.");
        }
    }

    public void adaugaInotator(Inotator duck) {
        if (duck instanceof Duck) {
            super.adaugaMembru((Duck) duck);
        } else {
            throw new ValidationException("Tipul trimis nu este o rata.");
        }
    }
}
