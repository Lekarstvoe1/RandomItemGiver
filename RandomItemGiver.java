package com.sander.randomgiver;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomItemGiver extends JavaPlugin {
    private BukkitTask task;
    private final Random random = new Random();
    private List<Material> materials = new ArrayList<>();

    @Override
    public void onEnable() {
        rebuildMaterialList();
        getLogger().info("RandomItemGiver enabled.");
    }

    @Override
    public void onDisable() {
        stopGiving();
        getLogger().info("RandomItemGiver disabled.");
    }

    private void rebuildMaterialList() {
        materials.clear();
        for (Material m : Material.values()) {
            if (m == Material.AIR) continue;
            try { new ItemStack(m, 1); materials.add(m); }
            catch (Throwable ignored) {}
        }
    }

    private void startGiving() {
        if (task != null && !task.isCancelled()) return;

        task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (materials.isEmpty()) rebuildMaterialList();
            Material chosen = materials.get(random.nextInt(materials.size()));
            ItemStack stack = new ItemStack(chosen, 1);
            for (Player p : Bukkit.getOnlinePlayers()) {
                var leftover = p.getInventory().addItem(stack);
                if (!leftover.isEmpty()) p.getWorld().dropItemNaturally(p.getLocation(), stack);
            }
        }, 0L, 200L);

        Bukkit.broadcastMessage("§aRandom item giving ENABLED.");
    }

    private void stopGiving() {
        if (task != null) {
            task.cancel();
            task = null;
            Bukkit.broadcastMessage("§cRandom item giving DISABLED.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eUsage: /randomgive <on|off|reload>");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "on": case "start":
                startGiving();
                sender.sendMessage("§aStarted.");
                return true;
            case "off": case "stop":
                stopGiving();
                sender.sendMessage("§cStopped.");
                return true;
            case "reload":
                rebuildMaterialList();
                sender.sendMessage("§aReloaded.");
                return true;
        }
        return true;
    }
}
