package io.github.hebei77.sequenceguard;

import java.security.SecureRandom;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Rerolls container loot with server-side entropy.
 *
 * <p>Generated-chest loot (bastions, end cities, ancient cities) is
 * drawn from its named random sequence, like every vanilla loot
 * table. A cracked world seed derives that sequence, so the table's
 * contents are predictable before anyone opens it. This listener
 * regenerates the loot through a private SecureRandom-seeded source
 * (an explicit random overrides the named sequence in
 * {@code LootContext.Builder#create}), which closes the prediction
 * window for chest loot entirely rather than bounding it to the
 * global reseed interval.
 */
public final class ChestGuard implements Listener {

    private final JavaPlugin plugin;
    private final SecureRandom random = new SecureRandom();

    public ChestGuard(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLootGenerate(LootGenerateEvent event) {
        if (!plugin.getConfig().getBoolean("loot.reroll-generated", true)) {
            return;
        }
        // A plugin (including this one) asked for loot explicitly; leave it.
        if (event.isPlugin()) {
            return;
        }
        // Regenerate: the event is fired before the loot is placed, and
        // populateLoot rolls a fresh list with the given source.
        java.util.Random fresh = new java.util.Random(random.nextLong());
        event.setLoot(event.getLootTable().populateLoot(
            fresh, event.getLootContext()));
    }
}
