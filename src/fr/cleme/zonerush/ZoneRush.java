package fr.cleme.zonerush;

import org.bukkit.plugin.java.JavaPlugin;

import fr.cleme.zonerush.command.ZoneRushCommand;
import fr.cleme.zonerush.listener.ZoneRushListener;
import fr.cleme.zonerush.manager.RoundManager;
import fr.cleme.zonerush.manager.ScoreManager;
import fr.cleme.zonerush.manager.ZoneManager;

public class ZoneRush extends JavaPlugin {

    private static ZoneRush instance;
    private ZoneManager zoneManager;
    private ScoreManager scoreManager;
    private RoundManager roundManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        zoneManager = new ZoneManager(this);
        zoneManager.load();

        scoreManager = new ScoreManager(this);
        scoreManager.load();

        roundManager = new RoundManager(this);
        roundManager.start();

        getCommand("zone").setExecutor(new ZoneRushCommand(this));
        getServer().getPluginManager().registerEvents(new ZoneRushListener(this), this);

        getLogger().info("ZoneRush active.");
    }

    @Override
    public void onDisable() {
        if (roundManager != null) {
            roundManager.stop();
        }
        if (zoneManager != null) {
            zoneManager.save();
        }
        if (scoreManager != null) {
            scoreManager.save();
        }
        getLogger().info("ZoneRush desactive.");
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public static ZoneRush getInstance() {
        return instance;
    }
}