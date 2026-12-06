package web;

import model.User;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Keeps logged-in users in memory, keyed by a random session token. */
public final class Sessions {
    private final Map<String, User> store = new ConcurrentHashMap<>();

    public String create(User user) {
        String token = UUID.randomUUID().toString();
        store.put(token, user);
        return token;
    }

    public User get(String token) {
        return token == null ? null : store.get(token);
    }

    public void remove(String token) {
        if (token != null) store.remove(token);
    }
}
