package service;

import domain.Message;
import domain.User;
import repository.Repository;
import repository.UserDbRepository;
import utils.events.ChangeEventType;
import utils.events.MessageChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MessageService implements Observable<MessageChangeEvent> {
    private Repository<Long, Message> repo;
    private UserDbRepository userRepo;

    private List<Observer<MessageChangeEvent>> observers = new ArrayList<>();

    public MessageService(Repository<Long, Message> repo, UserDbRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    // Metodele Observable
    @Override
    public void addObserver(Observer<MessageChangeEvent> e) { observers.add(e); }
    @Override
    public void removeObserver(Observer<MessageChangeEvent> e) { observers.remove(e); }
    @Override
    public void notifyObservers(MessageChangeEvent t) { observers.forEach(o -> o.update(t)); }

    public void sendMessage(Long fromId, List<Long> toIds, String text, Long replyToId) {
        User fromUser = userRepo.findOne(fromId);
        List<User> toUsers = new ArrayList<>();
        toIds.forEach(id -> toUsers.add(userRepo.findOne(id)));

        Message m = new Message(fromUser, toUsers, text);
        m.setData(LocalDateTime.now());

        if (replyToId != null) {
            Message replyMsg = repo.findOne(replyToId);
            m.setReply(replyMsg);
        }

        repo.save(m);


        MessageChangeEvent event = new MessageChangeEvent(ChangeEventType.ADD, m);
        notifyObservers(event);
    }

    public List<Message> getConversation(Long id1, Long id2) {
        return ((java.util.Collection<Message>)repo.findAll()).stream()
                .filter(m -> {
                    // Mesaje trimise de id1 catre id2
                    boolean from1to2 = m.getFrom().getId().equals(id1) &&
                            m.getTo().stream().anyMatch(u -> u.getId().equals(id2));
                    // Mesaje trimise de id2 catre id1
                    boolean from2to1 = m.getFrom().getId().equals(id2) &&
                            m.getTo().stream().anyMatch(u -> u.getId().equals(id1));
                    return from1to2 || from2to1;
                })
                .sorted(Comparator.comparing(Message::getData))
                .collect(Collectors.toList());
    }
}