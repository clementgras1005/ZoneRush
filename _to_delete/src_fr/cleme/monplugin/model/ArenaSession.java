package fr.cleme.monplugin.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitTask;

public class ArenaSession {
	
	private final UUID uuid;
	private final Location previousLocation;
	private final Set<LivingEntity> aliveMobs = new HashSet<>();
	private int currentWave = 0;
	private BukkitTask waveTask;
	private final long startTime = System.currentTimeMillis();
	private BukkitTask scoreBoardTask;
	
	public ArenaSession(UUID uuid, Location location) {
		this.uuid = uuid;
		this.previousLocation = location;
	}
	
	public UUID getUuid() {
		return this.uuid;
	}
	
	public Location getPreviousLocation() {
		return this.previousLocation;
	}
	
	public Set<LivingEntity> getAliveMobs() {
		return this.aliveMobs;
	}
	
	public int getCurrentWave() {
		return this.currentWave;
	}
	
	public void nextWave() {
		this.currentWave++;
	}
	
	public BukkitTask getWaveTask() {
		return this.waveTask;
	}
	
	public void setWaveTask(BukkitTask waveTask) {
		this.waveTask = waveTask;
	}
	
	public long getStartTime() {
		return this.startTime;
	}
	
	public BukkitTask getScoreboardTask() {
		return this.scoreBoardTask;
	}
	
	public void setScoreboardTask(BukkitTask scoreboardTask) {
		this.scoreBoardTask = scoreboardTask;
	}

}
