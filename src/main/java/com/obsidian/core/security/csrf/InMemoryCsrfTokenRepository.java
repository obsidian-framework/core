package com.obsidian.core.security.csrf;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of CSRF token repository.
 * Stores tokens in a concurrent hash map for thread-safe access.
 */
public class InMemoryCsrfTokenRepository implements CsrfTokenRepository
{
    /** Token storage map (sessionId -> token) */
    private final Map<String, CsrfToken> tokens = new ConcurrentHashMap<>();

    /** Minimum time between two purges in milliseconds */
    private static final long PURGE_INTERVAL_MS = 60_000;

    /** Time of the last purge */
    private final AtomicLong lastPurge = new AtomicLong(System.currentTimeMillis());

    /**
     * Generates and stores new CSRF token. Expired tokens are purged at most once a minute.
     *
     * @param sessionId Session identifier
     * @return Generated token
     */
    @Override
    public CsrfToken generateToken(String sessionId)
    {
        purgeExpired();
        CsrfToken token = new CsrfToken();
        tokens.put(sessionId, token);
        return token;
    }

    /**
     * Gets token for session, removing if expired.
     *
     * @param sessionId Session identifier
     * @return Token or null if not found or expired
     */
    @Override
    public CsrfToken getToken(String sessionId)
    {
        CsrfToken token = tokens.get(sessionId);
        if (token != null && token.isExpired()) {
            tokens.remove(sessionId);
            return null;
        }
        return token;
    }

    /**
     * Validates token matches stored token for session.
     *
     * @param sessionId Session identifier
     * @param token Token to validate
     * @return true if valid, false otherwise
     */
    @Override
    public boolean validateToken(String sessionId, String token)
    {
        CsrfToken storedToken = getToken(sessionId);
        if (storedToken == null) {
            return false;
        }
        return storedToken.getToken().equals(token);
    }

    /**
     * Removes token for session.
     *
     * @param sessionId Session identifier
     */
    @Override
    public void removeToken(String sessionId) {
        tokens.remove(sessionId);
    }

    /**
     * Removes the tokens of sessions that never came back.
     */
    private void purgeExpired()
    {
        long now = System.currentTimeMillis();
        long last = lastPurge.get();
        if (now - last < PURGE_INTERVAL_MS || !lastPurge.compareAndSet(last, now)) return;
        tokens.values().removeIf(CsrfToken::isExpired);
    }
}