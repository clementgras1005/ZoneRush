package fr.cleme.monplugin.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import fr.cleme.monplugin.manager.ArenaManager;
import fr.cleme.monplugin.model.ArenaKit;
import fr.cleme.monplugin.model.KitMenuHolder;

public class ArenaListener implements Listener{
	
	private final ArenaManager arenaManager;
	
	public ArenaListener (ArenaManager arenaManager) {
		this.arenaManager = arenaManager;
	}
	
	@EventHandler
	public void onEntityDeath(EntityDeathEvent event) {
		this.arenaManager.handleMobDeath(event.getEntity());
	}
	
	@EventHandler
	public void onPlayerDeath(PlayerDeathEvent event) {
		this.arenaManager.handlePlayerDeath(event.getEntity());
	}
	
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		this.arenaManager.handlePlayerQuit(event.getPlayer());
	}
	
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if (!(event.getInventory().getHolder() instanceof KitMenuHolder)) {
			return;
		}

		event.setCancelled(true);

		final ItemStack clicked = event.getCurrentItem();
		if (clicked == null || clicked.getType() == Material.AIR) {
			return;
		}

		final Player player = (Player) event.getWhoClicked();
		player.closeInventory();

		if (clicked.getType() == Material.IRON_SWORD) {
			this.arenaManager.chooseKit(player, ArenaKit.WARRIOR);
		} else if (clicked.getType() == Material.BOW) {
			this.arenaManager.chooseKit(player, ArenaKit.ARCHER);
		}
	}

}