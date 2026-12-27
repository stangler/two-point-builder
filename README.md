[English](README.md) | [日本語](README.ja.md)

# 🏗️ Two Point Builder

A lightweight building-assistance mod for Minecraft 1.20.1 / Forge, inspired by [Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building).

---

## 📥 Installation

### 📋 Requirements

- **Minecraft Java Edition 1.20.1**
- **Forge 47.x**

### 📝 Steps

1. Download and run the **Forge installer for Minecraft 1.20.1** from the [official Forge website](https://files.minecraftforge.net/).

2. Place `twopointbuilder-1.2.0-forge-1.20.1.jar` in the following folder:

   ```
   %appdata%\.minecraft\mods\
   ```

3. Select the **Forge** profile in the Minecraft Launcher and start the game.

---

## ✨ Features

| Feature | Description |
| --- | --- |
| **📦 Box** | Builds the box enclosed by the start and end points. If the two points share an axis, it becomes a plane or a line automatically (a wall, a floor, or a straight line) |
| **☁️ Mid-air targeting** | When you aren't looking at a block, the start and end points are set 6 blocks ahead along your line of sight, so you can build in mid-air |
| **🗑️ Erase mode** | Removes blocks in bulk using the same area selection as Box (previewed with a red outline) |
| **🪞 Mirror** | Places blocks symmetrically around the player's position on the X axis, Z axis, or both (XZ) |
| **↩️ Undo/Redo** | Undo and redo both placing and erasing (up to 20 operations). Multi-block structures such as the upper half of a door are restored correctly |
| **🎯 Extended reach** | Place and remove blocks up to 32 blocks away |
| **🧩 Special block support** | Blocks whose orientation or shape varies, such as doors, stairs, glass panes, and end rods, are placed correctly based on the clicked face and the player's facing direction |
| **👁️ Preview** | Blocks to be placed are outlined in cyan, and blocks to be removed in red |
| **📐 Dimension display** | Shows the selection size (X×Y×Z) and total block count on the HUD during preview and after placement (shown for 3 seconds after placement, fading out during the last second) |

---

## ⌨️ Key Bindings

| Key | Action |
| --- | --- |
| `G` | 🔄 Cycle build mode (Normal → Box → Erase: Normal → Erase: Box → ...) |
| `H` | 🪞 Cycle mirror axis (None → X → Z → XZ → ...) |
| `Z` | ↩️ Undo (reverts the last placement or removal) |
| `Y` | 🔄 Redo (re-applies an undone operation) |
| `Escape` | ❌ Reset the start point and cancel |

> ⌨️ Key bindings can be changed in the game's "Options > Controls > Key Binds > Two Point Builder".

---

## 🪄 Usage

### 🧱 Placing blocks

1. Press **[G]** to choose a build mode (e.g., Box).
2. 🖐️ Hold a block in your hand.
3. 🟦 Right-click the **start point** → a cyan outline appears on screen.
4. 🟦 Right-click the **end point** → the blocks are placed all at once.
5. 🪞 To use mirroring, set the axis with **[H]** before the steps above.

> In **Normal mode**, a single click immediately places one block.

#### 📏 Choosing the shape in Box mode

The shape is decided by where the start and end points are.

| Start and end points | Result |
| --- | --- |
| Differ along one axis only | A straight line |
| Differ along two axes | A flat plane (a wall or a floor) |
| Differ along all three axes | A filled box |

#### ☁️ Building in mid-air

If you aren't looking at a block when you click, the point 6 blocks ahead along your line of sight is used. You can set both the start and end points in mid-air this way.

### 🗑️ Removing blocks

1. Press **[G]** repeatedly to switch to an erase mode (the HUD shows red text such as "Erase: Box").
2. 🟥 Right-click the **start point** of the area you want to remove → a red outline appears.
3. 🟥 Right-click the **end point** of the area → all blocks in the area are removed at once.

> In **Erase: Normal mode**, a single click immediately removes one block. Removals can also be undone with **[Z]**.
> Erase modes need a block to point at (mid-air targeting is not used).

### 📐 Dimension display

- During preview, the HUD shows the selection size (e.g., `5 × 3 × 2 blocks`) and the total block count.
- After a placement or removal is confirmed, the display stays for 3 seconds and fades out during the last second.
- With a single axis it is abbreviated as `5 blocks`; with two axes, as `5 blocks × 3 blocks`.

---

## 📁 Project Structure

```
src/main/java/com/example/twopointbuilder/
├── 📄 TwoPointBuilder.java          # Main class (network and key binding registration, reach repair and data cleanup on login/logout)
│
├── 📂 build/
│   ├── BuildMode.java           # Build mode enum (NORMAL/BOX + erase variants)
│   ├── MirrorAxis.java          # Mirror axis enum (NONE/X/Z/XZ)
│   ├── BuildState.java          # Client-side state management (start point, mode)
│   └── BlockCalculator.java     # Block coordinate calculation logic (core algorithm, up to 512 blocks)
│
├── 📂 client/
│   ├── ModKeyBindings.java      # Key binding definitions and registration
│   ├── ClientBuildHandler.java  # Key input and right-click handling, preview calculation, mid-air targeting
│   ├── DimensionDisplayState.java # Dimension display state (during preview, post-placement timer, fade-out)
│   ├── PreviewRenderer.java     # Ghost block outline rendering (place = cyan, erase = red)
│   └── HudRenderer.java         # Top-left HUD (mode, mirror, controls hint, dimensions, total block count)
│
├── 📂 network/
│   ├── ModNetwork.java          # Packet registration
│   ├── PlaceBlocksPacket.java   # C→S: sends the block placement list and clicked face
│   ├── DeleteBlocksPacket.java  # C→S: sends the block removal list
│   ├── UndoPacket.java          # C→S: undo request
│   ├── RedoPacket.java          # C→S: redo request
│   └── SyncModePacket.java      # C→S: build mode sync (for extended reach)
│
└── 📂 server/
    ├── PlayerBuildData.java     # Per-player data (undo/redo stacks, extended reach modifier)
    └── ServerBuildHandler.java  # Actual block placement, removal, and undo/redo handling
```

---

## 🛠️ Building

### 📋 Requirements

- **JDK 17**
- 🌐 Internet connection (Gradle downloads Forge)

### ⚙️ Commands

```
# Windows
gradlew.bat build

# Mac / Linux
./gradlew build
```

📦 After a successful build, `build/libs/twopointbuilder-1.2.0-forge-1.20.1.jar` is generated. Place it in your `.minecraft/mods/` folder.

### 🚀 Running in development

```
# Launch the client (starts the game)
./gradlew runClient

# Launch the server
./gradlew runServer
```

---

## ⚠️ Limitations

| Item | Limit |
| --- | --- |
| 📦 Blocks placed or removed at once | Up to 512 blocks |
| 📜 Undo/Redo history | Up to 20 operations |
| 🎯 Extended reach distance | Up to 32 blocks |
| ☁️ Mid-air targeting distance | 6 blocks ahead along the line of sight |

---

## ⚙️ Technical Details

| Item | Details |
| --- | --- |
| 🎮 **Minecraft** | 1.20.1 |
| 🔧 **Mod loader** | Forge 47.x |
| ☕ **Java** | 17 |
| 🧮 **Block coordinate calculation** | Implemented in `BlockCalculator.java` (Box mode: every block of the box enclosed by the two points) |
| 🌐 **Networking** | One-way C→S communication only (calculated on the client → validated and placed/removed on the server) |
| 🪞 **Mirror** | Generates symmetric coordinates around the player's block position |
| ↩️ **Undo/Redo** | Placement and removal are managed uniformly with `Map<BlockPos, BlockState>` (undoing a removal restores the original block state) |
| 🧩 **Block orientation** | The client sends the clicked face (`Direction`) to the server in the packet, and it is applied to `BlockPlaceContext` |
| 📐 **Dimension display** | `DimensionDisplayState.java` manages dimensions during preview and after placement, and `HudRenderer.java` renders them (shown for 3 seconds after placement, fading out during the last second) |
| 🎯 **Extended reach** | The server applies a +27 reach modifier (vanilla reach + 27 ≈ 32 blocks) |
| ☁️ **Mid-air targeting** | When the ray doesn't hit a block, `ClientBuildHandler.java` uses the point `AIR_TARGET_DISTANCE` (6.0) blocks ahead of the eye position along the view vector |

---

## 🔧 Extension Tips

### ➕ Adding a new build mode

1. Add a new enum value to `BuildMode.java` (if an erase variant is also needed, add the matching one with the `ERASE_` prefix).
2. Add a case to the `switch` statement in `calculate()` in `BlockCalculator.java`.
3. Implement the calculation method.

### ⭕ Example: Circle mode

```java
private static void calculateCircle(List<BlockPos> positions, BlockPos center, int radius) {
    int y = center.getY();
    for (double angle = 0; angle < 360; angle += 1.0) {
        double rad = Math.toRadians(angle);
        int x = center.getX() + (int) Math.round(radius * Math.cos(rad));
        int z = center.getZ() + (int) Math.round(radius * Math.sin(rad));
        BlockPos pos = new BlockPos(x, y, z);
        if (!positions.contains(pos)) positions.add(pos);
    }
}
```
