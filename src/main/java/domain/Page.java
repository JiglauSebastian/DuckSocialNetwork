package domain;

import java.util.List;

public class Page {
    private User user;
    private List<User> friends;
    private List<Message> posts; // Vom considera mesajele trimise ca "Postari" momentan

    public Page(User user, List<User> friends, List<Message> posts) {
        this.user = user;
        this.friends = friends;
        this.posts = posts;
    }

    public User getUser() { return user; }
    public List<User> getFriends() { return friends; }
    public List<Message> getPosts() { return posts; }

    public int getFriendsCount() { return friends.size(); }
    public int getPostsCount() { return posts.size(); }
}