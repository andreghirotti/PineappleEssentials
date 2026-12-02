package com.thrones.pineappleEssentials;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.scheduler.BukkitRunnable;

public class LeafCascade {
    private static final BlockFace[] FACES = {
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    private final Main plugin;

    public LeafCascade(Main plugin) {
        this.plugin = plugin;
    }

    public void start(Block origin, long delay) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            for (BlockFace face : FACES) {
                Block neighbor = origin.getRelative(face);
                if (neighbor.getBlockData() instanceof Leaves leaves
                        && !leaves.isPersistent()
                        && leaves.getDistance() == 7) {
                    neighbor.breakNaturally();
                    start(neighbor, delay);
                }
            }
        }, delay);
    }
    private static final int RADIUS = 7;

    public void sweep(Block origin, long period, int maxRuns) {
        new BukkitRunnable() {
            int runs = 0;

            @Override
            public void run() {
                runs++;
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        for (int dy = -3; dy <= 12; dy++) {
                            Block b = origin.getRelative(dx, dy, dz);
                            if (b.getBlockData() instanceof Leaves leaves
                                    && !leaves.isPersistent()
                                    && leaves.getDistance() == 7) {
                                b.breakNaturally();
                            }
                        }
                    }
                }
                if (runs >= maxRuns) cancel();
            }
        }.runTaskTimer(plugin, 1L, period);
    }
}