package fr.cleme.zonerush.listener;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import fr.cleme.zonerush.ZoneRush;
import fr.cleme.zonerush.model.Zone;

public class ZoneRushListener implements Listener {

    private final ZoneRush plugin;
    private static final long MESSAGE_COOLDOWN_MS = 2000L;

    private final Map<String, Long> lastMessageAt = new HashMap<String, Long>();
    private final Map<String, Integer> pendingPoints = new HashMap<String, Integer>();

    public ZoneRushListener(ZoneRush plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
    	Zone zone = plugin.getZoneManager().findZoneAt(event.getBlock().getLocation());
    	if (zone == null) {
    		return;
    	}

    	Material type = event.getBlock().getType();

    	ConfigurationSection pointsSection = plugin.getConfig().getConfigurationSection("points");
    	if (pointsSection == null || !pointsSection.contains(type.name())) {
    		return;
    	}

    	int points = pointsSection.getInt(type.name());
    	if (points <= 0) {
    		return;
    	}

    	Player player = event.getPlayer();
    	plugin.getScoreManager().addPoints(player.getName(), points);

    	notifyPlayer(player, points);
    }

    public void notifyPlayer(Player player, int points) {
        String name = player.getName();

        int pending = getPendingPoints(name) + points;
        pendingPoints.put(name, pending);

        long now = System.currentTimeMillis();
        Long last = lastMessageAt.get(name);

        if (last != null && now - last < MESSAGE_COOLDOWN_MS) {
            return;
        }

        player.sendMessage(ChatColor.GREEN + "+" + pending + " points !");
        lastMessageAt.put(name, now);
        pendingPoints.put(name, 0);
    }

    private int getPendingPoints(String name) {
        Integer value = pendingPoints.get(name);
        return value == null ? 0 : value.intValue();
    }
}