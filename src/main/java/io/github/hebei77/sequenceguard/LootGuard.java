package io.github.hebei77.sequenceguard;

import java.security.SecureRandom;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.loot.LootTable;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Reseed a loot table's random sequence with an unpredictable salt
 * each time a block dispenses loot from it.
 *
 * <p>Vanilla vault and trial spawner reward tables draw from per-table
 * Xoroshiro128++ sequences ({@code RandomSequences}) derived from the
 * world seed; observing ejections recovers the state and predicts all
 * future rolls. Resetting the sequence with a fresh salt (world seed
 * removed from its derivation) kills the recovered state.
 */
public final class LootGuard implements Listener {

    private final JavaPlugin plugin;
    private final SecureRandom random = new SecureRandom();
    /** Sequences reset this tick; a wave ejecting 1-2 items per tick resets once. */
    private final java.util.Map<String, Long> lastReset = new java.util.HashMap<>();

    public LootGuard(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockDispenseLoot(BlockDispenseLootEvent event) {
        if (!plugin.getConfig().getBoolean("loot.reseed-on-dispense", true)) {
            return;
        }
        if (event.isCancelled()) {
            return;
        }
        LootTable table = event.getLootTable();
        if (table == null) {
            return;
        }
        long tick = event.getBlock().getWorld().getFullTime();
        String key = table.getKey().toString();
        Long last = lastReset.get(key);
        if (last != null && last == tick) {
            return;
        }
        lastReset.put(key, tick);
        try {
            new SequenceReset().reset(key, random.nextInt());
        } catch (Throwable t) {
            plugin.getLogger().warning(
                "sequence reset failed for " + key + ": " + t);
        }
    }
}
