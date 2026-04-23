package com.fluxsync.backend.auth;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryUserStore {
    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();

    public InMemoryUserStore() {
        users.put("admin", new UserAccount("admin", "admin123", false, null));
        users.put("demo", new UserAccount("demo", "demo123", false, null));
    }

    public Optional<UserAccount> findByUserId(String userId) {
        return Optional.ofNullable(users.get(userId));
    }

    public void save(UserAccount account) {
        users.put(account.userId(), account);
    }
}
