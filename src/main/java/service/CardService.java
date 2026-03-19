package service;

import domain.*;
import repository.Repository;
import repository.CardDbRepository;
import java.util.Collection;

public class CardService {
    private static final CardService instance = new CardService();
    private CardService() {}
    public static CardService getInstance() { return instance; }

    private Repository<Long, Card<?>> cardRepo;
    private Repository<Long, User> userRepo;

    public void init(Repository<Long, Card<?>> cardRepo, Repository<Long, User> userRepo) {
        this.cardRepo = cardRepo;
        this.userRepo = userRepo;
    }

    public void createSwimmingCard(String nume) {
        SwimmingCard card = new SwimmingCard(nume);
        cardRepo.save(card);
    }

    public void removeCard(Long id) {
        if (cardRepo.delete(id) == null) {
            throw new RuntimeException("Cardul nu exista sau nu a putut fi sters.");
        }
    }

    public Card<?> findCard(Long id) {
        return cardRepo.findOne(id);
    }

    public void addDuckToCard(Long duckId, Long cardId) {
        Card<?> card = findCard(cardId);
        User user = userRepo.findOne(duckId);

        if (card == null) throw new RuntimeException("Cardul nu exista.");
        if (user == null) throw new RuntimeException("Rata nu exista.");

        if (card instanceof SwimmingCard) {
            if (user instanceof Inotator) {
                // Adaugam relatia in DB
                if (cardRepo instanceof CardDbRepository) {
                    ((CardDbRepository) cardRepo).addMemberToCard(cardId, duckId);
                }
                ((SwimmingCard) card).adaugaInotator((Inotator) user);
            } else {
                throw new RuntimeException("Acest card accepta doar rate care pot inota.");
            }
        } else {
            throw new RuntimeException("Tip de card necunoscut.");
        }
    }

    public void showCardPerformance(Long cardId) {
        Card<?> card = findCard(cardId);
        if (card == null) return;
        System.out.println("Performanta medie a cardului '" + card.getNumeCard() + "': " +
                String.format("%.2f", card.getPerformantaMedie()));
    }

    public Collection<Card<?>> getAllCards() {
        return cardRepo.findAll();
    }
}