package fr.cleme.zonerush.manager;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import fr.cleme.zonerush.model.Zone;

public class ZoneManager {

    private final Plugin plugin;
    private final File dataFile;
    private final Map<String, Zone> zones = new LinkedHashMap<String, Zone>();

    public ZoneManager(Plugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public boolean createZone(String name, Location center, int radius) {
        if (hasZone(name)) {
            return false;
        }
        Zone zone = new Zone(name, center.getWorld().getName(), center.getX(), center.getY(), center.getZ(), radius);
        zones.put(name.toLowerCase(), zone);
        return true;
    }

    public boolean removeZone(String name) {
        return zones.remove(name.toLowerCase()) != null;
    }

    public boolean hasZone(String name) {
        return zones.containsKey(name.toLowerCase());
    }

    public Zone getZone(String name) {
        return zones.get(name.toLowerCase());
    }

    public Collection<Zone> getZones() {
        return zones.values();
    }

    public Zone findZoneAt(Location location) {
        for (Zone zone : zones.values()) {
            if (zone.isInside(location)) {
                return zone;
            }
        }
        return null;
    }

    public void load() {
        zones.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = data.getConfigurationSection("zones");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            String path = "zones." + key + ".";
            String world = data.getString(path + "world");
            
            double x = data.getDouble(path + "x");
            double y = data.getDouble(path + "y");
            double z = data.getDouble(path + "z");
            int radius = data.getInt(path + "radius");
            zones.put(key.toLowerCase(), new Zone(key, world, x, y, z, radius));
        }
        plugin.getLogger().info(zones.size() + " zone(s) chargee(s) depuis data.yml.");
    }

    public void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Zone zone : zones.values()) {
            String path = "zones." + zone.getName() + ".";
            data.set(path + "world", zone.getWorldName());
            data.set(path + "x", zone.getX());
            data.set(path + "y", zone.getY());
            data.set(path + "z", zone.getZ());
            data.set(path + "radius", zone.getRadius());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Impossible de sauvegarder data.yml : " + e.getMessage());
        }
    }
}