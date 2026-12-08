package io.github.hsdhdxhhx.elevatorblock;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ElevatorConfig {

    private final ElevatorBlockPlugin plugin;

    private Set<Material> elevatorBlocks = EnumSet.of(Material.IRON_BLOCK);
    private int minDistance = 2;
    private int maxDistance = 64;
    private long cooldownMs = 400L;
    private boolean playSound = true;
    private boolean requireSameBlockType = true;
    private Set<String> disabledWorlds = Collections.emptySet();

    public ElevatorConfig(ElevatorBlockPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();

        EnumSet<Material> parsedBlocks = EnumSet.noneOf(Material.class);
        List<String> blockNames = config.getStringList("elevator-blocks");
        for (String name : blockNames) {
            if (name == null || name.isBlank()) {
                continue;
            }
            Material material = Material.matchMaterial(name.trim());
            if (material != null && material.isBlock()) {
                parsedBlocks.add(material);
            } else {
                plugin.getLogger().warning("Invalid elevator block material in config.yml: " + name);
            }
        }
        if (parsedBlocks.isEmpty()) {
            parsedBlocks.add(Material.IRON_BLOCK);
        }
        this.elevatorBlocks = Collections.unmodifiableSet(parsedBlocks);

        this.minDistance = Math.max(1, config.getInt("min-distance", 2));
        this.maxDistance = Math.max(this.minDistance, config.getInt("max-distance", 64));
        this.cooldownMs = Math.max(0L, config.getLong("cooldown-ms", 400L));
        this.playSound = config.getBoolean("play-sound", true);
        this.requireSameBlockType = config.getBoolean("require-same-block-type", true);

        Set<String> worlds = new HashSet<>();
        for (String world : config.getStringList("disabled-worlds")) {
            if (world != null && !world.isBlank()) {
                worlds.add(world.trim().toLowerCase(Locale.ROOT));
            }
        }
        this.disabledWorlds = Collections.unmodifiableSet(worlds);
    }

    public boolean isElevatorBlock(Material material) {
        return elevatorBlocks.contains(material);
    }

    public int getMinDistance() {
        return minDistance;
    }

    public int getMaxDistance() {
        return maxDistance;
    }

    public long getCooldownMs() {
        return cooldownMs;
    }

    public boolean isPlaySound() {
        return playSound;
    }

    public boolean isRequireSameBlockType() {
        return requireSameBlockType;
    }

    public boolean isWorldDisabled(String worldName) {
        return disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }
}
