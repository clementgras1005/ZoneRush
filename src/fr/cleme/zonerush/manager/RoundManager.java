package fr.cleme.zonerush.manager;

import java.util.List;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import fr.cleme.zonerush.ZoneRush;
import fr.cleme.zonerush.model.Zone;
import java.util.Random;

public class RoundManager {

    private final ZoneRush plugin;
    private final Random random = new Random();
    private BukkitRunnable presenceTask;
    private BukkitRunnable roundEndTask;

    public RoundManager(ZoneRush plugin) {
        this.plugin = plugin;
    }

    public void start() {
        startPresenceTask();
        startRound();
    }

    public void stop() {
        if (presenceTask != null) {
            presenceTask.cancel();
            presenceTask = null;
        }
        if (roundEndTask != null) {
            roundEndTask.cancel();
            roundEndTask = null;
        }
    }

    private void startPresenceTask() {
        int intervalSeconds = plugin.getConfig().getInt("manche.intervalle-presence-secondes", 5);
        long intervalTicks = intervalSeconds * 20L;

        presenceTask = new BukkitRunnable() {
            @Override
            public void run() {
                givePresencePoints();
            }
        };
        presenceTask.runTaskTimer(plugin, intervalTicks, intervalTicks);
    }

    private void givePresencePoints() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            Zone zone = plugin.getZoneManager().findZoneAt(player.getLocation());
            if (zone != null) {
                plugin.getScoreManager().addPoints(player.getName(), 1);
            }
        }
    }

    private void startRound() {
        int dureeSecondes = plugin.getConfig().getInt("manche.duree-secondes", 600);
        long delayTicks = dureeSecondes * 20L;

        roundEndTask = new BukkitRunnable() {
            @Override
            public void run() {
                endRound();
                startRound();
            }
        };
        roundEndTask.runTaskLater(plugin, delayTicks);
    }

    private void endRound() {
        List<String> top3 = plugin.getScoreManager().getTop(3);

        if (top3.isEmpty()) {
            plugin.getServer().broadcastMessage(ChatColor.GOLD + "Fin de la manche : personne n'a marque de points.");
        } else {
            plugin.getServer().broadcastMessage(ChatColor.GOLD + "=== Fin de la manche ===");
            int rank = 1;
            for (String playerName : top3) {
                int score = plugin.getScoreManager().getScore(playerName);
                plugin.getServer().broadcastMessage(ChatColor.YELLOW + " " + rank + ". " + playerName + " - " + score + " points");
                rank++;
            }
            giveReward(top3.get(0));
        }

        plugin.getScoreManager().resetAll();
        plugin.getScoreManager().save();

        plugin.getServer().broadcastMessage(ChatColor.GOLD + "Une nouvelle manche commence !");
    }

    private void giveReward(String playerName) {
        Player winner = plugin.getServer().getPlayer(playerName);
        if (winner == null) {
            plugin.getLogger().info("Le gagnant " + playerName + " n'est plus connecte, recompense non distribuee.");
            return;
        }

        List<String> rewardItems = plugin.getConfig().getStringList("manche.recompense");
        if (rewardItems.isEmpty()) {
            plugin.getLogger().warning("Aucune recompense dans la config, rien a donner.");
            return;
        }

        String chosen;
        try {
            chosen = drawWeighted(rewardItems);
        } catch (RuntimeException e) {
            plugin.getLogger().warning("Config de recompense invalide (attendu MATERIAU:QUANTITE:POIDS) : " + e.getMessage());
            return;
        }

        String[] parts = chosen.split(":");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null) {
            plugin.getLogger().warning("Materiau inconnu dans la config : " + parts[0]);
            return;
        }

        int amount = Integer.parseInt(parts[1]);

        ItemStack item = new ItemStack(material, amount);
        Map<Integer, ItemStack> leftovers = winner.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            winner.getWorld().dropItem(winner.getLocation(), leftover);
        }

        winner.sendMessage(ChatColor.GREEN + "Tu as gagne la manche ! Recompense : " + amount + "x " + material.name());
    }

    private String drawWeighted(List<String> entries) {
        int totalWeight = 0;
        for (String entry : entries) {
            totalWeight += Integer.parseInt(entry.split(":")[2]);
        }

        int roll = random.nextInt(totalWeight);
        int cumulative = 0;

        for (String entry : entries) {
            cumulative += Integer.parseInt(entry.split(":")[2]);
            if (roll < cumulative) {
                return entry;
            }
        }

        return entries.get(entries.size() - 1);
    }
}