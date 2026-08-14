package fr.cleme.monplugin.manager;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import fr.cleme.monplugin.model.ArenaKit;
import fr.cleme.monplugin.model.ArenaSession;
import fr.cleme.monplugin.model.KitMenuHolder;

public class ArenaManager {

	private final JavaPlugin plugin;
	private Location spawnLocation;
	private final Map<UUID, ArenaSession> activeSessions = new HashMap<>();
	private final StatsManager statsManager;
	
	public ArenaManager(JavaPlugin plugin, StatsManager statsManager) {
		this.plugin = plugin;
		this.statsManager = statsManager;
		this.loadSpawn();
	}

	public void setSpawn(Location location) {
		this.spawnLocation = location;

		final FileConfiguration config = this.plugin.getConfig();
		config.set("spawn.world", location.getWorld().getName());
		config.set("spawn.x", location.getX());
		config.set("spawn.y", location.getY());
		config.set("spawn.z", location.getZ());
		config.set("spawn.yaw", location.getYaw());
		config.set("spawn.pitch", location.getPitch());
		this.plugin.saveConfig();
	}

	public Location getSpawn() {
		return this.spawnLocation;
	}

	private void loadSpawn() {
		final FileConfiguration config = this.plugin.getConfig();
		final String worldName = config.getString("spawn.world");
		if (worldName == null) {
			return;
		}

		final World world = this.plugin.getServer().getWorld(worldName);
		if (world == null) {
			return;
		}

		final double x = config.getDouble("spawn.x");
		final double y = config.getDouble("spawn.y");
		final double z = config.getDouble("spawn.z");
		final float yaw = (float) config.getDouble("spawn.yaw");
		final float pitch = (float) config.getDouble("spawn.pitch");

		this.spawnLocation = new Location(world, x, y, z, yaw, pitch);
	}
	
	public void startWaveLoop(Player player, ArenaSession session) {
		final BukkitTask task = this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, () -> {
			if (!session.getAliveMobs().isEmpty()) {
				return;
			}

			session.nextWave();
			this.spawnWave(session, player.getWorld());
		}, 0L, 100L);
		
		session.setWaveTask(task);
	}
	
	private void spawnWave(ArenaSession session, World world) {
		final int mobCount = session.getCurrentWave() + 3;
		for (int i = 0; i < mobCount; i++) {
			final Location spawnAt = this.spawnLocation.clone().add((Math.random() * 6) - 3, 0, (Math.random() * 6) - 3);
			final LivingEntity mob = (LivingEntity) world.spawnEntity(spawnAt, EntityType.ZOMBIE);
			session.getAliveMobs().add(mob);
		}
	}
	
	public boolean startSession(Player player) {
		if (this.spawnLocation == null) {
			return false;
		}
		
		if (this.activeSessions.containsKey(player.getUniqueId())) {
			return false;
		}
		
		final ArenaSession session = new ArenaSession(player.getUniqueId(), player.getLocation());
		this.activeSessions.put(player.getUniqueId(), session);
		player.teleport(this.spawnLocation);
		this.startWaveLoop(player, session);
		this.startScoreboardLoop(player, session);
		return true;
	}
	
	public boolean stopSession(Player player) {
		final ArenaSession session = this.endSession(player);
		if (session == null) {
			return false;
		}

		player.teleport(session.getPreviousLocation());
		return true;
	}
	
	public void handlePlayerDeath(Player player) {
		this.endSession(player);
	}
	
	public void handlePlayerQuit(Player player) {
		this.endSession(player);
	}
	
	private ArenaSession endSession(Player player) {
		final ArenaSession session = this.activeSessions.remove(player.getUniqueId());
		if (session == null) {
			return null;
		}
		
		if (session.getWaveTask() != null) {
			session.getWaveTask().cancel();
		}
		
		if (session.getScoreboardTask() != null) {
			session.getScoreboardTask().cancel();
		}
		
		for (final LivingEntity mob : session.getAliveMobs()) {
			mob.remove();
		}
		
		session.getAliveMobs().clear();
		
		player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
		
		this.statsManager.updateBestWave(player.getUniqueId(), session.getCurrentWave());
		final int bestWave = this.statsManager.getBestWave(player.getUniqueId());
		player.sendMessage(ChatColor.GOLD + "Vague atteinte : " + session.getCurrentWave() + ChatColor.GRAY + " (record : " + bestWave + ")");
		
		return session;
	}
	
	public boolean inSession(Player player) {
		return this.activeSessions.containsKey(player.getUniqueId());
	}
	
	public void handleMobDeath(LivingEntity entity) {
		for (final ArenaSession session : this.activeSessions.values()) {
			session.getAliveMobs().remove(entity);
		}
	}
	
	private void startScoreboardLoop(Player player, ArenaSession session) {
		final BukkitTask task = this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, () -> {
			this.updateScoreboard(player, session);
		}, 0L, 20L);

		session.setScoreboardTask(task);
	}

	private void updateScoreboard(Player player, ArenaSession session) {
		final Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
		final Objective objective = scoreboard.registerNewObjective("arena", "dummy");
		objective.setDisplaySlot(DisplaySlot.SIDEBAR);
		objective.setDisplayName(ChatColor.GOLD + "Arène");

		final long elapsedSeconds = (System.currentTimeMillis() - session.getStartTime()) / 1000L;
		final String time = String.format("%02d:%02d", elapsedSeconds / 60L, elapsedSeconds % 60L);

		objective.getScore(Bukkit.getOfflinePlayer("Vague: " + session.getCurrentWave())).setScore(3);
		objective.getScore(Bukkit.getOfflinePlayer("Mobs: " + session.getAliveMobs().size())).setScore(2);
		objective.getScore(Bukkit.getOfflinePlayer("Temps: " + time)).setScore(1);

		player.setScoreboard(scoreboard);
	}
	
	public boolean openKitMenu(Player player) {
		if (this.spawnLocation == null) {
			return false;
		}
		
		if (this.activeSessions.containsKey(player.getUniqueId())) {
			return false;
		}
		
		final Inventory menu = Bukkit.createInventory(new KitMenuHolder(), 9, ChatColor.DARK_GRAY + "Choisis ton kit");
		
		final ItemStack warriorKit = new ItemStack(Material.IRON_SWORD);
		final ItemMeta warriorMeta = warriorKit.getItemMeta();
		warriorMeta.setDisplayName(ChatColor.RED + "Kit Guerrier");
		warriorMeta.setLore(Arrays.asList(ChatColor.GRAY + "Épée + armure en fer"));
		warriorKit.setItemMeta(warriorMeta);

		final ItemStack archerKit = new ItemStack(Material.BOW);
		final ItemMeta archerMeta = archerKit.getItemMeta();
		archerMeta.setDisplayName(ChatColor.GREEN + "Kit Archer");
		archerMeta.setLore(Arrays.asList(ChatColor.GRAY + "Arc + flèches"));
		archerKit.setItemMeta(archerMeta);

		menu.setItem(3, warriorKit);
		menu.setItem(5, archerKit);

		player.openInventory(menu);
		return true;
	}
	
	public void chooseKit(Player player, ArenaKit kit) {
		player.getInventory().clear();

		switch (kit) {
			case WARRIOR:
				player.getInventory().addItem(new ItemStack(Material.IRON_SWORD));
				player.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));
				player.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
				player.getInventory().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
				player.getInventory().setBoots(new ItemStack(Material.IRON_BOOTS));
				break;
			case ARCHER:
				player.getInventory().addItem(new ItemStack(Material.BOW));
				player.getInventory().addItem(new ItemStack(Material.ARROW, 64));
				break;
		}

		this.startSession(player);
	}

}