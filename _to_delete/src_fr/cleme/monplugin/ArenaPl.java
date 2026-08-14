package fr.cleme.monplugin;

import org.bukkit.plugin.java.JavaPlugin;

import fr.cleme.monplugin.command.ArenaCommand;
import fr.cleme.monplugin.listener.ArenaListener;
import fr.cleme.monplugin.manager.ArenaManager;
import fr.cleme.monplugin.manager.StatsManager;

public class ArenaPl extends JavaPlugin {

	@Override
	public void onEnable() {
		this.getLogger().info("ArenaPl activé !");

		final StatsManager statsManager = new StatsManager(this);
		final ArenaManager arenaManager = new ArenaManager(this, statsManager);
		this.getCommand("arena").setExecutor(new ArenaCommand(arenaManager));
		this.getServer().getPluginManager().registerEvents(new ArenaListener(arenaManager), this);
	}

	@Override
	public void onDisable() {
		this.getLogger().info("ArenaPl désactivé !");
	}

}