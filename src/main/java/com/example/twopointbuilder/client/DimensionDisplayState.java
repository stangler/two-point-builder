package com.example.twopointbuilder.client;

import net.minecraft.core.BlockPos;

/**
 * Client-side singleton that manages the dimension display state.
 * Keeps dimensions both during preview and after placement (timer).
 */
public class DimensionDisplayState {

    public static final DimensionDisplayState INSTANCE = new DimensionDisplayState();

    /** Number of ticks to keep showing dimensions after placement (20 ticks = 1 second) */
    private static final int DISPLAY_TICKS = 60; // 3 seconds

    // Dimension values to display (in blocks)
    private int sizeX = 0;
    private int sizeY = 0;
    private int sizeZ = 0;

    // Area corners for 3D display
    private BlockPos corner1 = null;
    private BlockPos corner2 = null;

    // Whether a preview is active
    private boolean inPreview = false;

    // Post-placement timer (hidden when it reaches 0)
    private int displayTimer = 0;

    private DimensionDisplayState() {}

    // -------------------------------------------------------
    // Preview update (called every frame from ClientBuildHandler)
    // -------------------------------------------------------

    /** Call during preview. Updated every frame. */
    public void updatePreview(BlockPos pos1, BlockPos pos2) {
        this.corner1 = pos1;
        this.corner2 = pos2;
        this.sizeX = Math.abs(pos2.getX() - pos1.getX()) + 1;
        this.sizeY = Math.abs(pos2.getY() - pos1.getY()) + 1;
        this.sizeZ = Math.abs(pos2.getZ() - pos1.getZ()) + 1;
        this.inPreview = true;
    }

    /** Call when the preview ends (e.g., on cancel) */
    public void clearPreview() {
        this.inPreview = false;
        // If the timer is still running, the display continues
    }

    // -------------------------------------------------------
    // On placement confirmation (called from ClientBuildHandler)
    // -------------------------------------------------------

    /** Call when a placement is confirmed. Resets the timer and keeps the display going. */
    public void onPlaced(BlockPos pos1, BlockPos pos2) {
        this.corner1 = pos1;
        this.corner2 = pos2;
        this.sizeX = Math.abs(pos2.getX() - pos1.getX()) + 1;
        this.sizeY = Math.abs(pos2.getY() - pos1.getY()) + 1;
        this.sizeZ = Math.abs(pos2.getZ() - pos1.getZ()) + 1;
        this.inPreview = false;
        this.displayTimer = DISPLAY_TICKS;
    }

    // -------------------------------------------------------
    // Tick update (called from ClientTickEvent)
    // -------------------------------------------------------

    public void tick() {
        if (displayTimer > 0) {
            displayTimer--;
        }
    }

    // -------------------------------------------------------
    // Render check
    // -------------------------------------------------------

    /** Whether dimensions should be shown (during preview OR timer remaining) */
    public boolean shouldDisplay() {
        return (inPreview || displayTimer > 0) && corner1 != null && corner2 != null;
    }

    /** Returns the remaining timer as 0.0–1.0 (for fade-out) */
    public float getFadeAlpha() {
        if (inPreview) return 1.0f;
        return Math.min(1.0f, displayTimer / 20.0f); // Fade during the last second
    }

    // -------------------------------------------------------
    // Getter
    // -------------------------------------------------------

    public int getSizeX() { return sizeX; }
    public int getSizeY() { return sizeY; }
    public int getSizeZ() { return sizeZ; }
    public BlockPos getCorner1() { return corner1; }
    public BlockPos getCorner2() { return corner2; }
    public boolean isInPreview() { return inPreview; }
}
