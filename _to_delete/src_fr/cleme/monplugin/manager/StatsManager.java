package fr.cleme.monplugin.manager;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class StatsManager {

	private final JavaPlugin plugin;
	private final File file;
	private final YamlConfiguration config;

	public StatsManager(JavaPlugin plugin) {
		this.plugin = plugin;
		this.file = new File(plugin.getDataFolder(), "stats.yml");
		this.config = YamlConfiguration.loadConfiguration(this.file);
	}

	public int getBestWave(UUID uuid) {
		return this.config.getInt(uuid.toString() + ".bestWave", 0);
	}

	public void updateBestWave(UUID uuid, int wave) {
		if (wave <= this.getBestWave(uuid)) {
			return;
		}

		this.config.set(uuid.toString() + ".bestWave", wave);
		this.save();
	}

	private void save() {
		try {
			this.config.save(this.file);
		} catch (IOException exception) {
			this.plugin.getLogger().warning("Impossible de sauvegarder stats.yml : " + exception.getMessage());
		}
	}

}