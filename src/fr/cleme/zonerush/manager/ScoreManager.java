package fr.cleme.zonerush.manager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public class ScoreManager {
	private final Plugin plugin;
	private final File dataFile;
	private final Map<String, Integer> scores = new LinkedHashMap<String, Integer>();
	
	public ScoreManager(Plugin plugin) {
		this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "scores.yml");
	}
	
	public List<String> getTop(int n) {
	    List<String> top = new ArrayList<String>();
	    Map<String, Integer> remaining = new HashMap<String, Integer>(scores);

	    for (int i = 0; i < n; i++) {
	        String bestName = null;
	        int bestScore = Integer.MIN_VALUE;

	        for (String name : remaining.keySet()) {
	            int score = remaining.get(name);
	            if (score > bestScore) {
	                bestScore = score;
	                bestName = name;
	            }
	        }

	        if (bestName == null) {
	            break;
	        }

	        top.add(bestName);
	        remaining.remove(bestName);
	    }

	    return top;
	}

    public void load() {
        if (!dataFile.exists()) {
            return;
        }

        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = data.getConfigurationSection("scores");
        if (section == null) {
            return;
        }

        for (String playerName : section.getKeys(false)) {
            scores.put(playerName, section.getInt(playerName));
        }
    }

    public void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (String playerName : scores.keySet()) {
            data.set("scores." + playerName, scores.get(playerName));
        }

        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Impossible de sauvegarder scores.yml : " + e.getMessage());
        }
    }
	
	public void addPoints(String playerName, int points) {
	    if (points == 0) {
	        return;
	    }

	    int current = getScore(playerName);
	    int newScore = current + points;
	    scores.put(playerName, Integer.valueOf(newScore));
	}
	
	public int getScore(String playerName) {
		if (!(scores.containsKey(playerName))) {
			return 0;
		}
		
		return scores.get(playerName);
	}
	
    public void resetAll() {
        scores.clear();
    }
	
}
