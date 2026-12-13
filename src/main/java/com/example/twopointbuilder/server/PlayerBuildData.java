package com.example.twopointbuilder.server;

import com.example.twopointbuilder.build.BuildMode;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * Manages per-player build data on the server side
 *
 * Data held:
 *  - Current build mode
 *  - Undo stack (up to 20 operations)
 *  - Redo stack
 *
 * Undo/Redo entries are managed uniformly as Map<BlockPos, BlockState>:
 *   - Undo of a placement: { pos → AIR }    → undo restores air
 *   - Undo of a removal: { pos → original state } → undo restores the original block
 *   Both are unified as "restore to the state stored in the map value".
 */
public class PlayerBuildData {

    /** Extended reach modifier ID */
    public static final Identifier REACH_MODIFIER_ID =
            Identifier.fromNamespaceAndPath("twopointbuilder", "extended_reach");

    /** Distance added by extended reach (vanilla default 5 + 27 = 32 blocks) */
    public static final double EXTENDED_REACH_BONUS = 27.0;

    /** Maximum number of entries kept in the Undo/Redo stacks */
    public static final int MAX_HISTORY = 20;

    // ─────────────────────────────────────────────
    // Per-player data (UUID → data)
    // ─────────────────────────────────────────────

    private static final Map<UUID, BuildMode>                            playerModes = new HashMap<>();
    private static final Map<UUID, Deque<Map<BlockPos, BlockState>>>     undoStacks  = new HashMap<>();
    private static final Map<UUID, Deque<Map<BlockPos, BlockState>>>     redoStacks  = new HashMap<>();

    // ─────────────────────────────────────────────
    // Build mode
    // ─────────────────────────────────────────────

    public static void setMode(UUID uuid, BuildMode mode) {
        playerModes.put(uuid, mode);
    }

    public static BuildMode getMode(UUID uuid) {
        return playerModes.getOrDefault(uuid, BuildMode.NORMAL);
    }

    // ─────────────────────────────────────────────
    // Undo / Redo stack operations
    // ─────────────────────────────────────────────

    /**
     * Pushes a block placement operation onto the Undo stack.
     * Stores the information needed to restore these positions to air on undo.
     */
    public static void pushPlaceUndo(UUID uuid, List<BlockPos> positions, ServerLevel level) {
        if (positions.isEmpty()) return;
        Map<BlockPos, BlockState> snapshot = new LinkedHashMap<>();
        for (BlockPos pos : positions) {
            snapshot.put(pos.immutable(), Blocks.AIR.defaultBlockState());
        }
        pushUndo(uuid, snapshot);
    }

    /**
     * Pushes a block removal operation onto the Undo stack.
     * Stores the information needed to restore these positions to their original state on undo.
     */
    public static void pushEraseUndo(UUID uuid, Map<BlockPos, BlockState> snapshot) {
        if (snapshot.isEmpty()) return;
        pushUndo(uuid, snapshot);
    }

    /**
     * Performs an undo.
     * Restores blocks according to the entry popped from the stack.
     * Pushes the pre-restore state onto the Redo stack.
     */
    public static boolean performUndo(UUID uuid, ServerLevel level) {
        Deque<Map<BlockPos, BlockState>> undo = undoStacks.get(uuid);
        if (undo == null || undo.isEmpty()) return false;

        Map<BlockPos, BlockState> restore = undo.pop();

        // For redo: capture the current state before restoring
        Map<BlockPos, BlockState> redoSnapshot = new LinkedHashMap<>();
        for (BlockPos pos : restore.keySet()) {
            redoSnapshot.put(pos, level.getBlockState(pos));
        }
        getRedoStack(uuid).push(redoSnapshot);

        // Perform the restore
        for (Map.Entry<BlockPos, BlockState> e : restore.entrySet()) {
            level.setBlock(e.getKey(), e.getValue(), 3);
        }
        return true;
    }

    /**
     * Performs a redo.
     * Restores blocks according to the entry popped from the stack.
     * Pushes the pre-restore state onto the Undo stack.
     */
    public static boolean performRedo(UUID uuid, ServerLevel level) {
        Deque<Map<BlockPos, BlockState>> redo = redoStacks.get(uuid);
        if (redo == null || redo.isEmpty()) return false;

        Map<BlockPos, BlockState> restore = redo.pop();

        // For undo: capture the current state before restoring
        Map<BlockPos, BlockState> undoSnapshot = new LinkedHashMap<>();
        for (BlockPos pos : restore.keySet()) {
            undoSnapshot.put(pos, level.getBlockState(pos));
        }
        getUndoStack(uuid).push(undoSnapshot);

        // Perform the restore
        for (Map.Entry<BlockPos, BlockState> e : restore.entrySet()) {
            level.setBlock(e.getKey(), e.getValue(), 3);
        }
        return true;
    }

    // ─────────────────────────────────────────────
    // Cleanup on player logout
    // ─────────────────────────────────────────────

    public static void onPlayerLogout(UUID uuid) {
        playerModes.remove(uuid);
        undoStacks.remove(uuid);
        redoStacks.remove(uuid);
    }

    // ─────────────────────────────────────────────
    // Internal helpers
    // ─────────────────────────────────────────────

    private static void pushUndo(UUID uuid, Map<BlockPos, BlockState> snapshot) {
        Deque<Map<BlockPos, BlockState>> undo = getUndoStack(uuid);
        undo.push(new LinkedHashMap<>(snapshot));
        while (undo.size() > MAX_HISTORY) undo.pollLast();
        // Clear redo when a new operation is pushed
        getRedoStack(uuid).clear();
    }

    private static Deque<Map<BlockPos, BlockState>> getUndoStack(UUID uuid) {
        return undoStacks.computeIfAbsent(uuid, k -> new ArrayDeque<>());
    }

    private static Deque<Map<BlockPos, BlockState>> getRedoStack(UUID uuid) {
        return redoStacks.computeIfAbsent(uuid, k -> new ArrayDeque<>());
    }
}
