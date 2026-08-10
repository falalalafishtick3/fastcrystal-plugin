package com.fastcrystal.plugin;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrystalListener implements Listener {

    private final FastCrystalPlugin plugin;
    private final Map<UUID, Long> lastPlace = new HashMap<>();

    private int cooldownTicks;
    private boolean bypassObstruction;
    private boolean requirePermission;

    public CrystalListener(FastCrystalPlugin plugin) {
        this.plugin = plugin;
        reloadSettings();
    }

    public void reloadSettings() {
        cooldownTicks = plugin.getConfig().getInt("cooldown-ticks", 0);
        bypassObstruction = plugin.getConfig().getBoolean("bypass-obstruction", true);
        requirePermission = plugin.getConfig().getBoolean("require-permission", false);
    }

    @EventHandler(ignoreCancelled = false)
    public void onPlace(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.END_CRYSTAL) return;

        Player player = event.getPlayer();

        if (requirePermission && !player.hasPermission("fastcrystal.bypass")) return;
        if (!bypassObstruction) return; // let vanilla handle placement normally

        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        Material type = clicked.getType();
        if (type != Material.OBSIDIAN && type != Material.BEDROCK && type != Material.RESPAWN_ANCHOR) {
            return; // not a valid crystal base, let vanilla reject it normally
        }

        // enforce cooldown
        long now = System.currentTimeMillis();
        Long last = lastPlace.get(player.getUniqueId());
        long minGapMs = cooldownTicks * 50L;
        if (last != null && (now - last) < minGapMs) {
            event.setCancelled(true);
            return;
        }

        Block above = clicked.getRelative(0, 1, 0);
        if (above.getType() != Material.AIR && above.getType() != Material.FIRE) {
            return; // space is solid, can't place here regardless
        }

        // Cancel vanilla handling and place the crystal ourselves, ignoring the
        // vanilla entity-overlap ("obstructed") check.
        event.setCancelled(true);

        Location spawnLoc = above.getLocation().add(0.5, 0.0, 0.5);
        EnderCrystal crystal = player.getWorld().spawn(spawnLoc, EnderCrystal.class);
        crystal.setShowingBottom(type != Material.RESPAWN_ANCHOR);

        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        lastPlace.put(player.getUniqueId(), now);
    }
}
