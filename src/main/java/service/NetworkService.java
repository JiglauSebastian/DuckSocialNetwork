package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.*;

public class NetworkService {

    private static final NetworkService instance = new NetworkService();
    private NetworkService() {}
    public static NetworkService getInstance() { return instance; }

    private Repository<Long, User> userRepo;
    private Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public void init(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    private Map<Long, List<Long>> getAdjacencyList() {
        Map<Long, List<Long>> adj = new HashMap<>();

        // Initializam lista pentru toti userii
        userRepo.findAll().forEach(user -> adj.put(user.getId(), new ArrayList<>()));

        // Construim graful pe baza prieteniilor
        friendshipRepo.findAll().forEach(f -> {
            // CORECTIA ESTE AICI: Folosim getId().getLeft() / getRight()
            Long u1 = f.getId().getLeft();
            Long u2 = f.getId().getRight();

            if (adj.containsKey(u1) && adj.containsKey(u2)) {
                adj.get(u1).add(u2);
                adj.get(u2).add(u1);
            }
        });
        return adj;
    }

    public int getNumberOfCommunities() {
        Map<Long, List<Long>> adj = getAdjacencyList();
        Set<Long> visited = new HashSet<>();
        int count = 0;

        for (Long userId : adj.keySet()) {
            if (!visited.contains(userId)) {
                count++;
                bfs(userId, adj, visited);
            }
        }
        return count;
    }

    public List<User> getMostSociableCommunity() {
        Map<Long, List<Long>> adj = getAdjacencyList();
        Set<Long> visited = new HashSet<>();
        List<Long> maxCommunity = new ArrayList<>();

        for (Long userId : adj.keySet()) {
            if (!visited.contains(userId)) {
                List<Long> currentCommunity = new ArrayList<>();
                bfsCollect(userId, adj, visited, currentCommunity);
                if (currentCommunity.size() > maxCommunity.size()) {
                    maxCommunity = currentCommunity;
                }
            }
        }

        // Convertim ID-urile in Useri
        List<User> result = new ArrayList<>();
        for (Long id : maxCommunity) {
            User u = userRepo.findOne(id);
            if (u != null) result.add(u);
        }
        return result;
    }

    private void bfs(Long startNode, Map<Long, List<Long>> adj, Set<Long> visited) {
        Queue<Long> q = new LinkedList<>();
        q.add(startNode);
        visited.add(startNode);
        while (!q.isEmpty()) {
            Long node = q.poll();
            for (Long neighbor : adj.get(node)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    q.add(neighbor);
                }
            }
        }
    }

    private void bfsCollect(Long startNode, Map<Long, List<Long>> adj, Set<Long> visited, List<Long> community) {
        Queue<Long> q = new LinkedList<>();
        q.add(startNode);
        visited.add(startNode);
        community.add(startNode);

        while (!q.isEmpty()) {
            Long node = q.poll();
            for (Long neighbor : adj.get(node)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    community.add(neighbor);
                    q.add(neighbor);
                }
            }
        }
    }
}