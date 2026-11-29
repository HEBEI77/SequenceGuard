package io.github.hebei77.sequenceguard;

import java.security.SecureRandom;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.view.EnchantmentView;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Reseeds enchanting-table offers from SecureRandom so a cracked
 * seed never predicts the next preparation.
 */
public final class EnchantGuard implements Listener {

    private final JavaPlugin plugin;
    private final SecureRandom random = new SecureRandom();

    public EnchantGuard(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareItemEnchant(PrepareItemEnchantEvent event) {
        if (!(event.getView() instanceof EnchantmentView view)) {
            return;
        }
        if (!plugin.getConfig().getBoolean("enchant.reseed-on-prepare", true)) {
            return;
        }
        view.setEnchantmentSeed(nextSeed());
    }

    private int nextSeed() {
        return random.nextInt();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEnchantViewClose(InventoryCloseEvent event) {
        // The per-view seed (Paper) is discarded with the view; the
        // player-level seed (Spigot) persists and is what vanilla rolls
        // forward from after each enchant. Re-randomize it on close so a
        // seed cracked during this session is dead afterwards.
        if (event.getInventory().getType() != InventoryType.ENCHANTING) {
            return;
        }
        if (!(event.getPlayer() instanceof org.bukkit.entity.Player player)) {
            return;
        }
        if (!plugin.getConfig().getBoolean("enchant.reseed-on-close", true)) {
            return;
        }
        player.setEnchantmentSeed(random.nextInt());
    }
}
