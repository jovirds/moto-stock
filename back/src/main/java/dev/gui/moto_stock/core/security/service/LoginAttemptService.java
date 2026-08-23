package dev.gui.moto_stock.core.security.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private final int MAX_ATTEMPTS = 5;
    private final long BLOCK_TIME_MS = 15 * 60 * 1000; 

    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();
    private final Map<String, Long> blockTimeCache = new ConcurrentHashMap<>();

    public void loginSucceeded(String key) {
        attemptsCache.remove(key);
        blockTimeCache.remove(key);
    }

    public void loginFailed(String key) {
        int attempts = attemptsCache.getOrDefault(key, 0) + 1;
        attemptsCache.put(key, attempts);
        if (attempts >= MAX_ATTEMPTS) {
            blockTimeCache.put(key, System.currentTimeMillis() + BLOCK_TIME_MS);
        }
    }

    public boolean isBlocked(String key) {
        if (!blockTimeCache.containsKey(key)) {
            return false;
        }
        long expiration = blockTimeCache.get(key);
        if (System.currentTimeMillis() > expiration) {
            blockTimeCache.remove(key);
            attemptsCache.remove(key);
            return false;
        }
        return true;
    }
}