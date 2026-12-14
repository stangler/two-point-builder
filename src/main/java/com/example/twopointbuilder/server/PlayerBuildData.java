package com.example.twopointbuilder.server;

import com.example.twopointbuilder.build.BuildMode;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public class PlayerBuildData {

    public static final ResourceLocation REACH_MODIFIER_ID =
            new ResourceLocation("twopointbuilder", "extended_reach");

    public static final double EXTENDED_REACH_BONUS = 27.0;

    public static final int MAX_HISTORY = 20;

    private static final Map<UUID, BuildMode> playerModes = new HashMap<>();
    private static final Map<UUID, Deque<Map<BlockPos, BlockState>>> undoStacks = new HashMap<>();
    private static final Map<UUID, Deque<Map<BlockPos, BlockState>>> redoStacks = new HashMap<>();

    public static void setMode(UUID uuid, BuildMode mode) {
        playerModes.put(uuid, mode);
    }

    public static BuildMode getMode(UUID uuid) {
        return playerModes.getOrDefault(uuid, BuildMode.NORMAL);
    }

    public static void pushPlaceUndo(UUID uuid, List<BlockPos> positions, ServerLevel level) {
        if (positions.isEmpty()) return;
        Map<BlockPos, BlockState> snapshot = new LinkedHashMap<>();
        for (BlockPos pos : positions) {
            snapshot.put(pos.immutable(), Blocks.AIR.defaultBlockState());
        }
        pushUndo(uuid, snapshot);
    }

    public static void pushEraseUndo(UUID uuid, Map<BlockPos, BlockState> snapshot) {
        if (snapshot.isEmpty()) return;
        pushUndo(uuid, snapshot);
    }

    public static boolean performUndo(UUID uuid, ServerLevel level) {
        Deque<Map<BlockPos, BlockState>> undo = undoStacks.get(uuid);
        if (undo == null || undo.isEmpty()) return false;

        Map<BlockPos, BlockState> restore = undo.pop();

        Map<BlockPos, BlockState> redoSnapshot = new LinkedHashMap<>();
        for (BlockPos pos : restore.keySet()) {
            redoSnapshot.put(pos, level.getBlockState(pos));
        }
        getRedoStack(uuid).push(redoSnapshot);

        for (Map.Entry<BlockPos, BlockState> e : restore.entrySet()) {
            level.setBlock(e.getKey(), e.getValue(), 3);
        }
        return true;
    }

    public static boolean performRedo(UUID uuid, ServerLevel level) {
        Deque<Map<BlockPos, BlockState>> redo = redoStacks.get(uuid);
        if (redo == null || redo.isEmpty()) return false;

        Map<BlockPos, BlockState> restore = redo.pop();

        Map<BlockPos, BlockState> undoSnapshot = new LinkedHashMap<>();
        for (BlockPos pos : restore.keySet()) {
            undoSnapshot.put(pos, level.getBlockState(pos));
        }
        getUndoStack(uuid).push(undoSnapshot);

        for (Map.Entry<BlockPos, BlockState> e : restore.entrySet()) {
            level.setBlock(e.getKey(), e.getValue(), 3);
        }
        return true;
    }

    public static void onPlayerLogout(UUID uuid) {
        playerModes.remove(uuid);
        undoStacks.remove(uuid);
        redoStacks.remove(uuid);
    }

    private static void pushUndo(UUID uuid, Map<BlockPos, BlockState> snapshot) {
        Deque<Map<BlockPos, BlockState>> undo = getUndoStack(uuid);
        undo.push(new LinkedHashMap<>(snapshot));
        while (undo.size() > MAX_HISTORY) undo.pollLast();
        getRedoStack(uuid).clear();
    }

    private static Deque<Map<BlockPos, BlockState>> getUndoStack(UUID uuid) {
        return undoStacks.computeIfAbsent(uuid, k -> new ArrayDeque<>());
    }

    private static Deque<Map<BlockPos, BlockState>> getRedoStack(UUID uuid) {
        return redoStacks.computeIfAbsent(uuid, k -> new ArrayDeque<>());
    }
}
