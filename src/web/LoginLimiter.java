package web;

import java.util.HashMap;
import java.util.Map;

/**
 * Pauses sign-in after too many wrong passwords. Three wrong passwords for the same account and role
 * lock that account for 30 seconds. The lock is kept on the server, so a page refresh does not clear it.
 * shortcut: kept in memory, so a restart clears every lock; move to the database with the sessions.
 */
public final class LoginLimiter {
    public static final int MAX_FAILURES = 3;
    public static final long LOCK_MILLIS = 30_000;

    private static final class Entry {
        int failures;
        long lockedUntil;
    }

    private final Map<String, Entry> entries = new HashMap<>();

    /** Seconds left on the lock for this key, or 0 when sign-in may be tried. */
    public synchronized int secondsLeft(String key) {
        Entry e = entries.get(key);
        if (e == null) return 0;
        long left = e.lockedUntil - System.currentTimeMillis();
        if (left > 0) return (int) Math.ceil(left / 1000.0);
        e.lockedUntil = 0;
        return 0;
    }

    /** Counts a wrong password. Returns true when this failure starts a lock. */
    public synchronized boolean failed(String key) {
        Entry e = entries.computeIfAbsent(key, k -> new Entry());
        if (e.lockedUntil > System.currentTimeMillis()) return false;
        e.failures++;
        if (e.failures >= MAX_FAILURES) {
            e.failures = 0;
            e.lockedUntil = System.currentTimeMillis() + LOCK_MILLIS;
            return true;
        }
        return false;
    }

    /** A correct sign-in clears the count and any lock. */
    public synchronized void succeeded(String key) {
        entries.remove(key);
    }
}
