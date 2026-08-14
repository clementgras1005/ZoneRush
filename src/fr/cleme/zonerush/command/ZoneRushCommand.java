package fr.cleme.zonerush.command;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import fr.cleme.zonerush.ZoneRush;
import fr.cleme.zonerush.manager.ZoneManager;
import fr.cleme.zonerush.model.Zone;

public class ZoneRushCommand implements CommandExecutor {

    private final ZoneRush plugin;

    public ZoneRushCommand(ZoneRush plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage : /zone <create|remove|list|where|score|top>");
            return true;
        }

        String action = args[0].toLowerCase();

        if (action.equals("create")) {
            handleCreate(sender, args);
            return true;
        }
        if (action.equals("remove")) {
            handleRemove(sender, args);
            return true;
        }
        if (action.equals("list")) {
            handleList(sender);
            return true;
        }
        if (action.equals("where")) {
            handleWhere(sender);
            return true;
        }
        if (action.equals("score")) {
        	handleScore(sender);
        	return true;
        }
        if (action.equals("top")) {
        	handleTop(sender);
        	return true;
        }

        sender.sendMessage(ChatColor.RED + "Sous-commande inconnue. Usage : /zone <create|remove|list|where|score|top>");
        return true;
    }

    private void handleCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit etre executee par un joueur.");
            return;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("zonerush.admin")) {
            player.sendMessage(ChatColor.RED + "Tu n'as pas la permission de creer une zone.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage : /zone create <nom>");
            return;
        }

        String name = args[1];
        ZoneManager zoneManager = plugin.getZoneManager();

        if (zoneManager.hasZone(name)) {
            player.sendMessage(ChatColor.RED + "Une zone nommee '" + name + "' existe deja.");
            return;
        }

        int radius = plugin.getConfig().getInt("zone.rayon-defaut", 10);
        zoneManager.createZone(name, player.getLocation(), radius);
        player.sendMessage(ChatColor.GREEN + "Zone '" + name + "' creee ici, rayon " + radius + " blocs.");
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit etre executee par un joueur.");
            return;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("zonerush.admin")) {
            player.sendMessage(ChatColor.RED + "Tu n'as pas la permission de supprimer une zone.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage : /zone remove <nom>");
            return;
        }

        String name = args[1];
        if (!plugin.getZoneManager().removeZone(name)) {
            player.sendMessage(ChatColor.RED + "Aucune zone nommee '" + name + "'.");
            return;
        }
        player.sendMessage(ChatColor.GREEN + "Zone '" + name + "' supprimee.");
    }

    private void handleList(CommandSender sender) {
        ZoneManager zoneManager = plugin.getZoneManager();

        if (zoneManager.getZones().isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "Aucune zone n'est definie.");
            return;
        }

        sender.sendMessage(ChatColor.GOLD + "Zones (" + zoneManager.getZones().size() + ") :");
        for (Zone zone : zoneManager.getZones()) {
            sender.sendMessage(ChatColor.GRAY + " - " + zone.getName() + " (" + zone.getWorldName() + ", "
                    + Math.round(zone.getX()) + ", " + Math.round(zone.getY()) + ", " + Math.round(zone.getZ())
                    + "), rayon " + zone.getRadius());
        }
    }

    private void handleWhere(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit etre executee par un joueur.");
            return;
        }
        Player player = (Player) sender;

        Location location = player.getLocation();
        Zone zone = plugin.getZoneManager().findZoneAt(location);

        if (zone == null) {
            player.sendMessage(ChatColor.YELLOW + "Tu n'es dans aucune zone.");
            return;
        }
        player.sendMessage(ChatColor.GREEN + "Tu es dans la zone '" + zone.getName() + "'.");
    }
    
    private void handleScore(CommandSender sender) {
    	if(!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit etre executee par un joueur.");
            return;
    	}
    	Player player = (Player) sender;
    	
    	int score = plugin.getScoreManager().getScore(player.getName());
    	player.sendMessage(ChatColor.GOLD + "Ton score : " + score + " points.");
    }
    
    private void handleTop(CommandSender sender) {
        List<String> top = plugin.getScoreManager().getTop(5);

        if (top.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "Aucun score pour le moment.");
            return;
        }

        sender.sendMessage(ChatColor.GOLD + "Top " + top.size() + " :");
        int rank = 1;
        for (String playerName : top) {
            int score = plugin.getScoreManager().getScore(playerName);
            sender.sendMessage(ChatColor.GRAY + " " + rank + ". " + playerName + " - " + score + " points");
            rank++;
        }
    }
}