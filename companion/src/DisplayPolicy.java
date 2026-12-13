package local.pico.sleep;

final class DisplayPolicy {
    private long removedAt = -1;

    boolean blank(boolean enabled, boolean interactive, String sensor, String delay, long now) {
        int seconds;
        try { seconds = Integer.parseInt(delay); }
        catch (NumberFormatException bad) { seconds = -1; }
        if (!enabled || !interactive || !"1".equals(sensor) || seconds < 0 || seconds >= 65535) {
            removedAt = -1;
            return false;
        }
        if (removedAt < 0) removedAt = now;
        return now - removedAt >= seconds * 1000L;
    }
}
