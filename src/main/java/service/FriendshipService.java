package service;

import domain.Friendship;
import domain.FriendshipStatus;
import domain.Tuple;
import domain.User;
import repository.FriendshipDbRepository;
import repository.Repository;
import repository.UserDbRepository;
import utils.events.ChangeEventType;
import utils.events.FriendshipChangeEvent;
import utils.observer.Observable;

import java.util.ArrayList;
import java.util.List;

// 1. Implementam Observable
public class FriendshipService implements Observable<FriendshipChangeEvent> {

    private static final FriendshipService instance = new FriendshipService();
    private FriendshipService() {}
    public static FriendshipService getInstance() { return instance; }

    private FriendshipDbRepository friendshipRepo;
    private UserDbRepository userRepo;


    private List<utils.observer.Observer<FriendshipChangeEvent>> observers = new ArrayList<>();

    @Override
    public void addObserver(utils.observer.Observer<FriendshipChangeEvent> e) {
        observers.add(e);
    }
    @Override
    public void removeObserver(utils.observer.Observer<FriendshipChangeEvent> e) {
        observers.remove(e);
    }
    @Override
    public void notifyObservers(FriendshipChangeEvent t) {
        observers.forEach(o -> o.update(t));
    }

    public void init(Repository<Tuple<Long, Long>, Friendship> friendshipRepo, Repository<Long, User> userRepo) {
        this.friendshipRepo = (FriendshipDbRepository) friendshipRepo;
        this.userRepo = (UserDbRepository) userRepo;
    }

    public void addFriendRequest(Long id1, Long id2) {
        if (getFriendship(id1, id2) != null || getFriendship(id2, id1) != null) {
            throw new RuntimeException("Exista deja o relatie!");
        }
        Friendship f = new Friendship(new Tuple<>(id1, id2));
        friendshipRepo.save(f);

        notifyObservers(new FriendshipChangeEvent(ChangeEventType.ADD, f));
    }

    public void acceptFriendRequest(Long id1, Long id2) {
        Friendship f = getFriendship(id2, id1);
        if (f == null) throw new RuntimeException("Nu exista cerere!");
        f.setStatus(FriendshipStatus.APPROVED);
        friendshipRepo.updateFriendship(f);

        notifyObservers(new FriendshipChangeEvent(ChangeEventType.UPDATE, f));
    }

    public void rejectFriendRequest(Long id1, Long id2) {
        Friendship f = getFriendship(id2, id1);
        if (f != null) {
            friendshipRepo.delete(f.getId());
            notifyObservers(new FriendshipChangeEvent(ChangeEventType.DELETE, f));
        }
    }

    private Friendship getFriendship(Long id1, Long id2) {
        return friendshipRepo.findOne(new Tuple<>(id1, id2));
    }

    public List<User> getFriendsForUser(Long userId) {
        List<User> friends = new ArrayList<>();
        friendshipRepo.findAll().forEach(f -> {
            if (f.getStatus() == FriendshipStatus.APPROVED) {
                if (f.getId().getLeft().equals(userId)) friends.add(userRepo.findOne(f.getId().getRight()));
                else if (f.getId().getRight().equals(userId)) friends.add(userRepo.findOne(f.getId().getLeft()));
            }
        });
        return friends;
    }

    public List<User> getPendingRequests(Long userId) {
        List<User> requests = new ArrayList<>();
        friendshipRepo.findAll().forEach(f -> {
            if (f.getStatus() == FriendshipStatus.PENDING && f.getId().getRight().equals(userId)) {
                requests.add(userRepo.findOne(f.getId().getLeft()));
            }
        });
        return requests;
    }
}