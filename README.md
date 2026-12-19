[English](README.md) | [日本語](README.ja.md)

# 🏗️ Two Point Builder

A lightweight building-assistance mod for Minecraft 26.4 / NeoForge, inspired by [Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building).

---

## 📥 Installation

### 📋 Requirements

- **Minecraft Java Edition 26.4**
- **NeoForge 26.4.0.25-beta**

### 📝 Steps

1. Download and run the **NeoForge 26.4.0.25-beta** installer from the [official NeoForge website](https://neoforged.net/).

2. Place `twopointbuilder-1.0.0.jar` in the following folder:

   ```
   %appdata%\.minecraft\mods\
   ```

3. Select the **NeoForge 26.4.0.25-beta** profile in the Minecraft Launcher and start the game.

---

## ✨ Features

| Feature | Description |
| --- | --- |
| **📏 Line** | Places blocks along a straight line between the start and end points |
| **🧱 Wall** | Places a vertical wall between the start and end points |
| **🏢 Floor** | Places a horizontal floor enclosed by the start and end points |
| **📦 Cube** | Fills the entire bounding box between the start and end points |
| **🗑️ Erase mode** | Removes blocks in bulk using the same area selection as the modes above (previewed with a red outline) |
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
| `G` | 🔄 Cycle build mode (Normal → Line → Wall → Floor → Cube → Erase: Normal → Erase: Line → ...) |
| `H` | 🪞 Cycle mirror axis (None → X → Z → XZ → ...) |
| `Z` | ↩️ Undo (reverts the last placement or removal) |
| `Y` | 🔄 Redo (re-applies an undone operation) |
| `Escape` | ❌ Reset the start point and cancel |

> ⌨️ Key bindings can be changed in the game's "Options > Controls > Two Point Builder".

---

## 🪄 Usage

> 範囲指定モードでは、空中でも始点・終点を指定可能（視線方向6ブロック先）。

### 🧱 Placing blocks

1. Press **[G]** to choose a build mode (e.g., Wall).
2. 🖐️ Hold a block in your hand.
3. 🟦 Right-click the **start point** of the wall → a cyan outline appears on screen.
4. 🟦 Right-click the **end point** of the wall → the blocks are placed all at once.
5. 🪞 To use mirroring, set the axis with **[H]** before the steps above.

> In **Normal mode**, a single click immediately places one block.

### 🗑️ Removing blocks

1. Press **[G]** repeatedly to switch to an erase mode (the HUD shows red text such as "Erase: Cube").
2. 🟥 Right-click the **start point** of the area you want to remove → a red outline appears.
3. 🟥 Right-click the **end point** of the area → all blocks in the area are removed at once.

> In **Erase: Normal mode**, a single click immediately removes one block. Removals can also be undone with **[Z]**.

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
│   ├── BuildMode.java           # Build mode enum (NORMAL/LINE/WALL/FLOOR/CUBE + 5 erase modes)
│   ├── MirrorAxis.java          # Mirror axis enum (NONE/X/Z/XZ)
│   ├── BuildState.java          # Client-side state management (start point, mode)
│   └── BlockCalculator.java     # Block coordinate calculation logic (core algorithm, up to 512 blocks)
│
├── 📂 client/
│   ├── ModKeyBindings.java      # Key binding definitions and registration
│   ├── ClientBuildHandler.java  # Key input and right-click handling, preview calculation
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

- **JDK 25**
- 🌐 Internet connection (Gradle downloads NeoForge)

### ⚙️ Commands

```
# Windows
gradlew.bat build

# Mac / Linux
./gradlew build
```

📦 After a successful build, `build/libs/twopointbuilder-1.0.0.jar` is generated. Place it in your `.minecraft/mods/` folder.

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

---

## ⚙️ Technical Details

| Item | Details |
| --- | --- |
| 🎮 **Minecraft** | 26.4 |
| 🔧 **Mod loader** | NeoForge 26.4.0.25-beta |
| ☕ **Java** | 25 |
| 🧮 **Block coordinate calculation** | Per-mode algorithms implemented in `BlockCalculator.java` |
| 🌐 **Networking** | One-way C→S communication only (calculated on the client → validated and placed/removed on the server) |
| 🪞 **Mirror** | Generates symmetric coordinates around the player's block position |
| ↩️ **Undo/Redo** | Placement and removal are managed uniformly with `Map<BlockPos, BlockState>` (undoing a removal restores the original block state) |
| 🧩 **Block orientation** | The client sends the clicked face (`Direction`) to the server in the packet, and it is applied to `BlockPlaceContext` |
| 📐 **Dimension display** | `DimensionDisplayState.java` manages dimensions during preview and after placement, and `HudRenderer.java` renders them (shown for 3 seconds after placement, fading out during the last second) |
| 🎯 **Extended reach** | The server applies a +27 modifier to `Attributes.BLOCK_INTERACTION_RANGE` (vanilla 5 + 27 = 32 blocks) |

---

## 🔧 Extension Tips

### ➕ Adding a new build mode

1. Add a new enum value to `BuildMode.java` (if an erase variant is also needed, add the matching one with the `ERASE_` prefix).
2. Add a case to the `switch` statement in `calculate()` in `BlockCalculator.java`.
3. Implement the calculation method.

### ⭕ Example: Circle mode

```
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
