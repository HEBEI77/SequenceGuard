package io.github.hebei77.sequenceguard;

import java.security.SecureRandom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Periodically resets every random sequence in the world with a fresh
 * salt from SecureRandom.
 *
 * <p>All 1,447 vanilla loot tables in 26.3 declare a random_sequence
 * (fishing, piglin bartering, mob drops, generated chests, vaults),
 * so one global reset covers all of them. Any state recovered from
 * observed rolls is dead after each reset; the interval bounds how
 * long any prediction can stay valid.
 */
public final class GlobalReseed implements Listener {

    private final JavaPlugin plugin;
    private final SecureRandom random = new SecureRandom();
    private SequenceReset resetter;

    public GlobalReseed(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Builds the reflective resetter once the server is loaded, and
     * starts the periodic reset. Runs on the first tick after load, so
     * freshly created or freshly booted worlds are decoupled from the
     * world seed immediately, then every interval. Interval in seconds
     * from {@code loot.global-reseed-interval-seconds}; 0 or negative
     * disables the task.
     */
    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        try {
            resetter = new SequenceReset();
        } catch (ReflectiveOperationException e) {
            plugin.getLogger().severe(
                "cannot reach RandomSequences; global reseed disabled: " + e);
            return;
        }
        long seconds = plugin.getConfig().getLong(
            "loot.global-reseed-interval-seconds", 60);
        if (seconds <= 0) {
            // still do the one startup reset
            resetNow();
            return;
        }
        Bukkit.getScheduler().runTaskTimer(
            plugin, this::resetNow, 1L, seconds * 20L);
    }

    private void resetNow() {
        try {
            int salt = random.nextInt();
            resetter.resetAll(salt);
            plugin.getLogger().info("global sequence reset done");
        } catch (Throwable t) {
            plugin.getLogger().warning("global sequence reset failed: " + t);
        }
    }
}
