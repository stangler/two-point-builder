package com.example.twopointbuilder.build;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Computes the list of block positions for the current build mode
 *
 * Behavior of each mode:
 *  LINE  : blocks on the straight line between the start and end points (interpolated along the longest axis)
 *  WALL  : a vertical wall between the start and end points (extends along the axis with the larger horizontal distance)
 *  FLOOR : a horizontal floor enclosed by the start and end points (Y is fixed to the start point)
 *  CUBE  : the entire bounding box enclosed by the start and end points
 */
public class BlockCalculator {

    /** Maximum number of blocks per operation (to limit load) */
    public static final int MAX_BLOCKS = 512;

    /**
     * Computes the list of block positions
     *
     * @param mode      build mode
     * @param start     start point
     * @param end       end point
     * @param mirror    mirror axis
     * @param playerPos player position used as the mirror center
     * @return list of block positions to place
     */
    public static List<BlockPos> calculate(BuildMode mode, BlockPos start, BlockPos end,
                                           MirrorAxis mirror, BlockPos playerPos) {
        List<BlockPos> positions = new ArrayList<>();

        switch (mode) {
            case LINE  -> calculateLine(positions, start, end);
            case WALL  -> calculateWall(positions, start, end);
            case FLOOR -> calculateFloor(positions, start, end);
            case CUBE  -> calculateCube(positions, start, end);
            default    -> positions.add(start);
        }

        // Mirroring
        if (mirror != MirrorAxis.NONE) {
            applyMirror(positions, mirror, playerPos);
        }

        // Limit check
        if (positions.size() > MAX_BLOCKS) {
            return positions.subList(0, MAX_BLOCKS);
        }

        return positions;
    }

    // ─────────────────────────────────────────────
    // Per-mode calculation logic
    // ─────────────────────────────────────────────

    /** LINE: straight line from start to end */
    private static void calculateLine(List<BlockPos> positions, BlockPos start, BlockPos end) {
        int dx = end.getX() - start.getX();
        int dy = end.getY() - start.getY();
        int dz = end.getZ() - start.getZ();
        int steps = Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz));

        if (steps == 0) {
            positions.add(start);
            return;
        }

        Set<BlockPos> seen = new HashSet<>();
        for (int i = 0; i <= steps; i++) {
            int x = start.getX() + (int) Math.round((double) dx * i / steps);
            int y = start.getY() + (int) Math.round((double) dy * i / steps);
            int z = start.getZ() + (int) Math.round((double) dz * i / steps);
            BlockPos pos = new BlockPos(x, y, z);
            if (seen.add(pos)) positions.add(pos);
        }
    }

    /**
     * WALL: vertical wall between the start and end points
     * Extends along the axis with the larger horizontal distance (dx vs dz), and also along Y
     */
    private static void calculateWall(List<BlockPos> positions, BlockPos start, BlockPos end) {
        int minY = Math.min(start.getY(), end.getY());
        int maxY = Math.max(start.getY(), end.getY());

        int dx = Math.abs(end.getX() - start.getX());
        int dz = Math.abs(end.getZ() - start.getZ());

        if (dx >= dz) {
            // Extend along the X axis (Z fixed to the start point's Z)
            int minX = Math.min(start.getX(), end.getX());
            int maxX = Math.max(start.getX(), end.getX());
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    positions.add(new BlockPos(x, y, start.getZ()));
                }
            }
        } else {
            // Extend along the Z axis (X fixed to the start point's X)
            int minZ = Math.min(start.getZ(), end.getZ());
            int maxZ = Math.max(start.getZ(), end.getZ());
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    positions.add(new BlockPos(start.getX(), y, z));
                }
            }
        }
    }

    /** FLOOR: horizontal floor enclosed by the start and end points (Y = start point's Y) */
    private static void calculateFloor(List<BlockPos> positions, BlockPos start, BlockPos end) {
        int y = start.getY();
        int minX = Math.min(start.getX(), end.getX());
        int maxX = Math.max(start.getX(), end.getX());
        int minZ = Math.min(start.getZ(), end.getZ());
        int maxZ = Math.max(start.getZ(), end.getZ());

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                positions.add(new BlockPos(x, y, z));
            }
        }
    }

    /** CUBE: fills the entire bounding box enclosed by the start and end points */
    private static void calculateCube(List<BlockPos> positions, BlockPos start, BlockPos end) {
        int minX = Math.min(start.getX(), end.getX());
        int maxX = Math.max(start.getX(), end.getX());
        int minY = Math.min(start.getY(), end.getY());
        int maxY = Math.max(start.getY(), end.getY());
        int minZ = Math.min(start.getZ(), end.getZ());
        int maxZ = Math.max(start.getZ(), end.getZ());

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    positions.add(new BlockPos(x, y, z));
                }
            }
        }
    }

    // ─────────────────────────────────────────────
    // Mirroring
    // ─────────────────────────────────────────────

    /**
     * Mirroring: adds reflected copies of the existing block positions around the player position
     *
     * Mirror directions:
     *  X-axis mirror → flips the Z coordinate (east-west symmetry)
     *  Z-axis mirror → flips the X coordinate (north-south symmetry)
     *  XZ-axis mirror → flips both X and Z, plus the diagonal copy
     */
    private static void applyMirror(List<BlockPos> positions, MirrorAxis mirror, BlockPos playerPos) {
        int baseCount = positions.size();
        Set<BlockPos> existing = new HashSet<>(positions);

        for (int i = 0; i < baseCount; i++) {
            BlockPos pos = positions.get(i);

            if (mirror == MirrorAxis.X || mirror == MirrorAxis.XZ) {
                // Flip the Z coordinate (around the player's Z)
                BlockPos mZ = new BlockPos(pos.getX(), pos.getY(),
                        2 * playerPos.getZ() - pos.getZ());
                if (existing.add(mZ)) positions.add(mZ);
            }

            if (mirror == MirrorAxis.Z || mirror == MirrorAxis.XZ) {
                // Flip the X coordinate (around the player's X)
                BlockPos mX = new BlockPos(2 * playerPos.getX() - pos.getX(),
                        pos.getY(), pos.getZ());
                if (existing.add(mX)) positions.add(mX);
            }

            if (mirror == MirrorAxis.XZ) {
                // Flip both X and Z (diagonal mirror)
                BlockPos mXZ = new BlockPos(2 * playerPos.getX() - pos.getX(),
                        pos.getY(), 2 * playerPos.getZ() - pos.getZ());
                if (existing.add(mXZ)) positions.add(mXZ);
            }
        }
    }
}
