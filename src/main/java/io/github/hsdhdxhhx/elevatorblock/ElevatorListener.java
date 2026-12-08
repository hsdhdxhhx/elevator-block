package io.github.hsdhdxhhx.elevatorblock;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ElevatorListener implements Listener {

    private static final String USE_PERMISSION = "elevatorblock.use";

    private final ElevatorBlockPlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public ElevatorListener(ElevatorBlockPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerJump(PlayerJumpEvent event) {
        Player player = event.getPlayer();
        tryTeleport(player, event.getFrom(), 1);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return;
        }
        Player player = event.getPlayer();
        if (player.isFlying()) {
            return;
        }
        tryTeleport(player, player.getLocation(), -1);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        cooldowns.remove(event.getPlayer().getUniqueId());
    }

    private void tryTeleport(Player player, Location origin, int direction) {
        if (!player.hasPermission(USE_PERMISSION)) {
            return;
        }

        ElevatorConfig config = plugin.getElevatorConfig();
        World world = origin.getWorld();
        if (world == null || config.isWorldDisabled(world.getName())) {
            return;
        }

        Block standingBlock = origin.clone().subtract(0.0, 0.1, 0.0).getBlock();
        Material startMaterial = standingBlock.getType();
        if (!config.isElevatorBlock(startMaterial)) {
            return;
        }

        long now = System.currentTimeMillis();
        long cooldownMs = config.getCooldownMs();
        if (cooldownMs > 0L) {
            Long lastUse = cooldowns.get(player.getUniqueId());
            if (lastUse != null && (now - lastUse) < cooldownMs) {
                return;
            }
        }

        Block targetBlock = findTargetElevator(world, standingBlock, startMaterial, direction, config);
        if (targetBlock == null) {
            return;
        }

        Location destination = origin.clone();
        destination.setY(targetBlock.getY() + 1.0);

        player.teleport(destination);
        player.setFallDistance(0.0f);
        Vector velocity = player.getVelocity();
        if (velocity.getY() != 0.0) {
            player.setVelocity(velocity.setY(0.0));
        }

        if (cooldownMs > 0L) {
            cooldowns.put(player.getUniqueId(), now);
        }

        if (config.isPlaySound()) {
            world.playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 0.6f, direction > 0 ? 1.2f : 0.9f);
        }
    }

    private Block findTargetElevator(World world, Block startBlock, Material startMaterial, int direction, ElevatorConfig config) {
        int x = startBlock.getX();
        int z = startBlock.getZ();
        int startY = startBlock.getY();
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight() - 3;

        int minDistance = config.getMinDistance();
        int maxDistance = config.getMaxDistance();
        boolean requireSame = config.isRequireSameBlockType();

        for (int distance = minDistance; distance <= maxDistance; distance++) {
            int candidateY = startY + (distance * direction);
            if (candidateY < minY || candidateY > maxY) {
                break;
            }

            Block candidate = world.getBlockAt(x, candidateY, z);
            Material candidateType = candidate.getType();
            if (requireSame) {
                if (candidateType != startMaterial) {
                    continue;
                }
            } else if (!config.isElevatorBlock(candidateType)) {
                continue;
            }

            Block feetSpace = world.getBlockAt(x, candidateY + 1, z);
            Block headSpace = world.getBlockAt(x, candidateY + 2, z);
            if (isSafeSpace(feetSpace) && isSafeSpace(headSpace)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isSafeSpace(Block block) {
        return block.isPassable() && !block.isLiquid();
    }
}
