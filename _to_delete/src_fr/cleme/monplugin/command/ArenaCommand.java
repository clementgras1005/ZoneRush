package fr.cleme.monplugin.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import fr.cleme.monplugin.manager.ArenaManager;

public class ArenaCommand implements CommandExecutor {

	private final ArenaManager arenaManager;

	public ArenaCommand(ArenaManager arenaManager) {
		this.arenaManager = arenaManager;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!(sender instanceof Player)) {
			sender.sendMessage(ChatColor.RED + "Cette commande doit être exécutée par un joueur.");
			return true;
		}

		final Player player = (Player) sender;

		if (args.length == 0) {
			player.sendMessage(ChatColor.YELLOW + "Usage: /arena <start|stop|setspawn>");
			return true;
		}

		final String action = args[0].toLowerCase();

		switch (action) {
		case "start":
			if (this.arenaManager.openKitMenu(player)) {
				player.sendMessage(ChatColor.GREEN + "Choisis ton kit !");
			} else if (this.arenaManager.getSpawn() == null) {
				player.sendMessage(ChatColor.RED + "Aucun spawn défini. Utilise /arena setspawn d'abord.");
			} else {
				player.sendMessage(ChatColor.RED + "Tu es déjà en arène.");
			}
				break;
			case "stop":
				if (this.arenaManager.stopSession(player)) {
					player.sendMessage(ChatColor.RED + "Arène : partie arrêtée.");
				} else {
					player.sendMessage(ChatColor.RED + "Tu n'es pas en arène.");
				}
				break;
			case "setspawn":
				if (!player.hasPermission("arena.admin")) {
					player.sendMessage(ChatColor.RED + "Tu n'as pas la permission");
					break;
				}
				this.arenaManager.setSpawn(player.getLocation());
				player.sendMessage(ChatColor.AQUA + "Arène : spawn défini !");
				break;
			default:
				player.sendMessage(ChatColor.YELLOW + "Usage: /arena <start|stop|setspawn>");
				break;
		}

		return true;
	}

}