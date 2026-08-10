package com.fastcrystal.plugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class FastCrystalPlugin extends JavaPlugin {

    private CrystalListener crystalListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        crystalListener = new CrystalListener(this);
        getServer().getPluginManager().registerEvents(crystalListener, this);
        getLogger().info("FastCrystal enabled - cooldown: " + getConfig().getInt("cooldown-ticks")
                + " ticks, bypass-obstruction: " + getConfig().getBoolean("bypass-obstruction"));
    }

    @Override
    public void onDisable() {
        getLogger().info("FastCrystal disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("fastcrystal")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                crystalListener.reloadSettings();
                sender.sendMessage("§a[FastCrystal] Config reloaded.");
                return true;
            }
            sender.sendMessage("§7Usage: /fastcrystal reload");
            return true;
        }
        return false;
    }
}
