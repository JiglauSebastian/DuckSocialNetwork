package service;

import domain.Event;
import domain.User;
import repository.EventDbRepository;

import java.time.LocalDateTime;
import java.util.Collection;

public class EventService {
    private EventDbRepository eventRepo;

    public EventService(EventDbRepository eventRepo) {
        this.eventRepo = eventRepo;
    }

    public void addEvent(String name, String desc, LocalDateTime date, String loc) {
        Event e = new Event(name, desc, date, loc);
        eventRepo.save(e);
    }

    public Collection<Event> getAllEvents() {
        return eventRepo.findAll();
    }

    /**
     * Aboneaza un utilizator la un eveniment si trimite notificare.
     * @param eventId ID-ul evenimentului
     * @param user Utilizatorul care se aboneaza (Rata sau Persoana)
     */
    public void subscribeUser(Long eventId, User user) {
        // Verificam daca e deja abonat
        if (!eventRepo.isSubscribed(eventId, user.getId())) {

            eventRepo.addSubscriber(eventId, user.getId());

            String message = "Te-ai abonat cu succes la evenimentul cu ID: " + eventId;
            user.receiveNotification("Abonare Eveniment", message);

            System.out.println("User " + user.getUsername() + " a primit notificare: " + message);
        } else {
            System.out.println("Userul este deja abonat.");
        }
    }

    public void unsubscribeUser(Long eventId, Long userId) {
        eventRepo.removeSubscriber(eventId, userId);
    }

    public boolean isUserSubscribed(Long eventId, Long userId) {
        return eventRepo.isSubscribed(eventId, userId);
    }
}