package io.github.hebei77.sequenceguard;

import org.bukkit.plugin.java.JavaPlugin;

public final class SequenceGuard extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getConfig().getBoolean("enchant.enabled", true)) {
            getServer().getPluginManager().registerEvents(
                new EnchantGuard(this), this);
        }
        if (getConfig().getBoolean("loot.enabled", true)) {
            getServer().getPluginManager().registerEvents(
                new LootGuard(this), this);
            getServer().getPluginManager().registerEvents(
                new ChestGuard(this), this);
            getServer().getPluginManager().registerEvents(
                new GlobalReseed(this), this);
        }
    }
}
