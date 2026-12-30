package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A terrain snapshot. Each step consumes part of the same budget, even around bends. */
public final class CloudSpread {
    public record Range(int open, int tunnel) {
        public Range {
            open = Mth.clamp(open, 1, 64);
            tunnel = Mth.clamp(tunnel, open, 96);
        }
    }

    public record Cell(int x, int y, int z, int height, float cost, boolean narrow) {}
    private final List<Cell> cells = new ArrayList<>();
    private final Cell[] grid;
    private final int minX, minZ, side;
    private final Range range;
    private final AABB bounds;

    public List<Cell> cells() { return cells; }
    public Range range() { return range; }
    public AABB bounds() { return bounds; }

    /** Positive inside the current front, zero outside or on a different floor. */
    public float depth(Vec3 point, float front) {
        int x = Mth.floor(point.x) - minX, z = Mth.floor(point.z) - minZ;
        if (x < 0 || z < 0 || x >= side || z >= side) return 0;
        Cell c = grid[z * side + x];
        if (c == null || point.y < c.y - 1 || point.y > c.y + c.height || c.cost > front) return 0;
        return .5f + (front - c.cost) * (c.narrow ? range.tunnel : range.open);
    }

    /** Match exposure at the player's feet even when the third-person camera clears the cloud. */
    public float obscurity(Vec3 eye, Vec3 feet, float front) {
        float exposure = depth(feet, front);
        if (exposure > 0) return Math.min(1f, .65f + .2f * exposure);
        return Math.min(1f, depth(eye, front) / 2.5f);
    }

    public CloudSpread(Level level, BlockPos origin, Range range) {
        this(origin, range, terrain(level));
    }

    CloudSpread(BlockPos origin, Range range, Terrain ground) {
        this.range = range;
        int limit = range.tunnel;
        minX = origin.getX() - limit;
        minZ = origin.getZ() - limit;
        side = 2 * limit + 1;
        grid = new Cell[side * side];
        int y = ground.floor(origin.getX(), origin.getY(), origin.getZ(), 16);
        var queue = new PriorityQueue<Cell>(Comparator.comparingDouble(Cell::cost));
        if (y != Integer.MIN_VALUE)
            queue.add(ground.cell(origin.getX(), y, origin.getZ(), 0));
        int low = origin.getY(), high = low, extent = 0;
        float[] best = new float[grid.length];
        Arrays.fill(best, Float.POSITIVE_INFINITY);
        while (!queue.isEmpty()) {
            Cell from = queue.poll();
            int index = (from.z - minZ) * side + from.x - minX;
            if (grid[index] != null) continue;
            grid[index] = from;
            cells.add(from);
            low = Math.min(low, from.y);
            high = Math.max(high, from.y + from.height);
            extent = Math.max(extent, Math.max(Math.abs(from.x - origin.getX()), Math.abs(from.z - origin.getZ())));
            float step = 1f / (from.narrow ? limit : range.open);
            for (int dz = -1; dz <= 1; dz++) for (int dx = -1; dx <= 1; dx++) {
                boolean diagonal = dx != 0 && dz != 0;
                float cost = from.cost + step * (diagonal ? Mth.SQRT_OF_TWO : 1);
                if (cost > 1.00001f) continue;
                int next = index + dz * side + dx;
                if (grid[next] != null || best[next] <= cost) continue;
                int x = from.x + dx, z = from.z + dz;
                int floor = ground.floor(x, from.y, z, 3);
                if (floor == Integer.MIN_VALUE || (floor > from.y && from.height == 1)) continue;
                // Never slip diagonally through the seam between two solid blocks.
                int passage = Math.max(floor, from.y);
                if (diagonal && (ground.solid(x, passage, from.z) || ground.solid(from.x, passage, z))) continue;
                best[next] = cost;
                queue.add(ground.cell(x, floor, z, Math.min(cost, 1)));
            }
        }
        bounds = new AABB(origin.getX() - extent, low - 1, origin.getZ() - extent,
            origin.getX() + extent + 1, high + 1, origin.getZ() + extent + 1);
    }

    private static Terrain terrain(Level level) {
        var pos = new BlockPos.MutableBlockPos();
        return (x, y, z) -> {
            pos.set(x, y, z);
            if (!level.hasChunkAt(pos)) return true;
            var state = level.getBlockState(pos);
            return !state.isAir() && (!state.getFluidState().isEmpty() || !state.getCollisionShape(level, pos).isEmpty());
        };
    }

    @FunctionalInterface
    interface Terrain {
        boolean solid(int x, int y, int z);

        default int floor(int x, int y, int z, int drop) {
            if (solid(x, y, z)) return solid(x, y + 1, z) ? Integer.MIN_VALUE : y + 1;
            for (int h = y; h >= y - drop; h--) if (solid(x, h - 1, z)) return h;
            return Integer.MIN_VALUE;
        }

        default Cell cell(int x, int y, int z, float cost) {
            int height = 1;
            while (height < 5 && !solid(x, y + height, z)) height++;
            boolean narrow = enclosed(x, y, z, 1, 0) || enclosed(x, y, z, 0, 1);
            return new Cell(x, y, z, height, cost, narrow);
        }

        // Opposing walls, at most five walkable blocks between them. One wall alone is open air.
        private boolean enclosed(int x, int y, int z, int dx, int dz) {
            int left = 1;
            while (left <= 5 && !solid(x - dx * left, y, z - dz * left)) left++;
            for (int right = 1; right + left <= 6; right++)
                if (solid(x + dx * right, y, z + dz * right)) return true;
            return false;
        }
    }
}
