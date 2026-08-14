package fr.cleme.zonerush.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class Zone {

    private final String name;
    private final String worldName;
    private final double x;
    private final double y;
    private final double z;
    private final int radius;

    public Zone(String name, String worldName, double x, double y, double z, int radius) {
        this.name = name;
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public int getRadius() {
        return radius;
    }

    public Location getCenter() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z);
    }

    public boolean isInside(Location location) {
        World world = location.getWorld();
        
        if (world == null || !world.getName().equals(worldName)) {
            return false;
        }
        double dx = location.getX() - x;
        double dy = location.getY() - y;
        double dz = location.getZ() - z;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        return distanceSquared <= (double) radius * (double) radius;
    }
}