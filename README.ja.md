[English](README.md) | 日本語

# 🏗️ Two Point Builder

Minecraft 1.20.1 / Forge 向けの簡易建築支援Mod。
[Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building) にインスパイアされた軽量版です。

---

## 📥 インストール方法

### 📋 必要なもの

- **Minecraft Java Edition 1.20.1**
- **Forge 47.x**

### 📝 手順

1. [Forge 公式サイト](https://files.minecraftforge.net/) から **Minecraft 1.20.1 用の Forge** のインストーラーをダウンロードして実行する
2. `twopointbuilder-1.2.0-forge-1.20.1.jar` を以下のフォルダに置く

   ```
   %appdata%\.minecraft\mods\
   ```
3. Minecraft Launcher で **Forge** プロファイルを選択して起動する

---

## ✨ 機能一覧

| 機能 | 説明 |
| --- | --- |
| **📦 Box** | 始点と終点で囲まれた直方体を配置。2点の軸が揃うと自動で平面や直線になる（壁・床・直線） |
| **☁️ 空中指定** | ブロックを見ていないときは、視線方向6ブロック先を始点・終点にできる。空中でも建築可能 |
| **🗑️ 削除モード** | Boxと同じ範囲指定でブロックを一括削除（赤いアウトラインでプレビュー） |
| **🪞 ミラー** | プレイヤー位置を中心に X軸 / Z軸 / XZ軸 対称配置 |
| **↩️ Undo/Redo** | 配置・削除どちらも取り消し・やり直し可能（最大20操作）。ドアの上半分など複数ブロックで構成されるブロックも正しく取り消し |
| **🎯 拡張リーチ** | 最大32ブロック先にブロックを配置・削除可能 |
| **🧩 特殊ブロック対応** | ドア・階段・ガラスペイン・エンドロッドなど向きや形状が変わるブロックも、クリックした面とプレイヤーの向きを反映して正しく配置 |
| **👁️ プレビュー** | 配置予定ブロックをシアン色、削除予定ブロックを赤色のアウトラインで可視化 |
| **📐 寸法表示** | プレビュー中・配置後に選択範囲の寸法（X×Y×Z）と合計ブロック数をHUDに表示（配置後は3秒間表示され、最後の1秒でフェードアウト） |

---

## ⌨️ キーバインド

| キー | 操作 |
| --- | --- |
| `G` | 🔄 ビルドモードを切り替え (Normal → Box → 削除: Normal → 削除: Box → ...) |
| `H` | 🪞 ミラー軸を切り替え (None → X → Z → XZ → ...) |
| `Z` | ↩️ Undo（直前の配置・削除を取り消す） |
| `Y` | 🔄 Redo（取り消した操作をやり直す） |
| `Escape` | ❌ 始点をリセットしてキャンセル |

> ⌨️ キーバインドはゲームの「設定 > コントロール > キー設定 > Two Point Builder」から変更できます。

---

## 🪄 使い方

### 🧱 ブロックを配置する

1. **[G]** キーでビルドモードを選ぶ（例: Box）
2. 🖐️ 手にブロックを持つ
3. 🟦 **始点**を右クリック → 画面にシアン色のアウトラインが表示される
4. 🟦 **終点**を右クリック → ブロックが一括配置される
5. 🪞 ミラーを使う場合は **[H]** で軸を設定してから上記を行う

> **Normal モード**の場合は1クリックで即座に1ブロック配置されます。

#### 📏 Boxモードでの形の決まり方

始点と終点の位置関係で、形が自動で決まります。

| 始点と終点 | できる形 |
| --- | --- |
| 1つの軸だけが違う | 直線 |
| 2つの軸が違う | 平面（壁や床） |
| 3つの軸すべてが違う | 中身の詰まった直方体 |

#### ☁️ 空中で建築する

ブロックを見ていない状態でクリックすると、視線方向6ブロック先の位置が使われます。始点・終点ともに空中で指定できます。

### 🗑️ ブロックを削除する

1. **[G]** キーを何度か押して削除モードに切り替える（HUDに赤文字で「削除: Box」等と表示される）
2. 🟥 削除したい範囲の**始点**を右クリック → 赤いアウトラインが表示される
3. 🟥 範囲の**終点**を右クリック → 範囲内のブロックが一括削除される

> **削除: Normal モード**の場合は1クリックで即座に1ブロック削除されます。
> 削除した操作も **[Z]** キーで Undo できます。
> 削除モードは、ブロックを見ている必要があります（空中指定は使われません）。

### 📐 寸法表示

- プレビュー中は選択範囲の寸法（例: `5 × 3 × 2 ブロック`）と合計ブロック数がHUDに表示されます
- 配置・削除確定後も3秒間表示が継続され、最後の1秒でフェードアウトします
- 1軸のみの場合は `5 ブロック`、2軸の場合は `5ブロック × 3ブロック` のように省略表示されます

---

## 📁 プロジェクト構成

```
src/main/java/com/example/twopointbuilder/
├── 📄 TwoPointBuilder.java          # メインクラス（ネットワーク・キーバインド登録、ログイン/ログアウト時のリーチ修復・データクリーンアップ）
│
├── 📂 build/
│   ├── BuildMode.java           # ビルドモード列挙 (NORMAL/BOX + 削除モード)
│   ├── MirrorAxis.java          # ミラー軸列挙 (NONE/X/Z/XZ)
│   ├── BuildState.java          # クライアント側状態管理 (始点・モード)
│   └── BlockCalculator.java     # ブロック座標計算ロジック (コアアルゴリズム、最大512ブロック)
│
├── 📂 client/
│   ├── ModKeyBindings.java      # キーバインド定義・登録
│   ├── ClientBuildHandler.java  # キー入力・右クリックの処理、プレビュー計算、空中指定
│   ├── DimensionDisplayState.java # 寸法表示の状態管理（プレビュー中・配置後のタイマー・フェードアウト）
│   ├── PreviewRenderer.java     # ゴーストブロックのアウトライン描画（配置=シアン・削除=赤）
│   └── HudRenderer.java         # 画面左上のHUD表示（モード・ミラー・操作ヒント・寸法・合計ブロック数）
│
├── 📂 network/
│   ├── ModNetwork.java          # パケット登録
│   ├── PlaceBlocksPacket.java   # C→S: ブロック配置リスト・クリック面送信
│   ├── DeleteBlocksPacket.java  # C→S: ブロック削除リスト送信
│   ├── UndoPacket.java          # C→S: Undo要求
│   ├── RedoPacket.java          # C→S: Redo要求
│   └── SyncModePacket.java      # C→S: ビルドモード同期 (拡張リーチ用)
│
└── 📂 server/
    ├── PlayerBuildData.java     # プレイヤーごとのデータ (Undo/Redoスタック、拡張リーチ修飾子)
    └── ServerBuildHandler.java  # 実際のブロック配置・削除・Undo/Redo処理
```

---

## 🛠️ ビルド方法

### 📋 必要なもの

- **JDK 17**
- 🌐 インターネット接続 (Gradle が Forge をダウンロード)

### ⚙️ コマンド

```bash
# Windows
gradlew.bat build

# Mac / Linux
./gradlew build
```

📦 ビルド成功後、`build/libs/twopointbuilder-1.2.0-forge-1.20.1.jar` が生成されます。
これを `.minecraft/mods/` フォルダに置いてください。

### 🚀 開発時の起動

```bash
# クライアント起動 (ゲームが立ち上がる)
./gradlew runClient

# サーバー起動
./gradlew runServer
```

---

## ⚠️ 制限事項

| 項目 | 制限値 |
| --- | --- |
| 📦 一度に配置・削除できるブロック数 | 最大 512 ブロック |
| 📜 Undo/Redo 履歴数 | 最大 20 操作 |
| 🎯 拡張リーチ距離 | 最大 32 ブロック |
| ☁️ 空中指定の距離 | 視線方向 6 ブロック先 |

---

## ⚙️ 技術仕様

| 項目 | 詳細 |
| --- | --- |
| 🎮 **Minecraft** | 1.20.1 |
| 🔧 **ModLoader** | Forge 47.x |
| ☕ **Java** | 17 |
| 🧮 **ブロック座標計算** | `BlockCalculator.java` で実装（Boxモード: 2点で囲まれた直方体の全ブロック） |
| 🌐 **ネットワーク** | C→S のみの単方向通信 (クライアントで計算 → サーバーで検証・配置/削除) |
| 🪞 **ミラー** | プレイヤーのブロック座標を中心に対称座標を生成 |
| ↩️ **Undo/Redo** | 配置・削除どちらも `Map<BlockPos, BlockState>` で統一管理（削除Undoは元のブロック状態を復元） |
| 🧩 **ブロックの向き** | クライアントがクリックした面 (`Direction`) をパケットでサーバーに送信し、`BlockPlaceContext` に反映 |
| 📐 **寸法表示** | `DimensionDisplayState.java` でプレビュー中・配置後の寸法を管理し、`HudRenderer.java` で描画（配置後3秒表示・最後の1秒でフェードアウト） |
| 🎯 **拡張リーチ** | サーバー側で +27 のリーチ修飾子を適用（バニラのリーチ + 27 ≒ 32ブロック） |
| ☁️ **空中指定** | 視線がブロックに当たらない場合、`ClientBuildHandler.java` が目の位置から視線方向へ `AIR_TARGET_DISTANCE`（6.0）ブロック先の位置を使用 |

---

## 🔧 拡張のヒント

### ➕ 新しいビルドモードを追加する

1. `BuildMode.java` に新しい列挙値を追加（削除モードも必要なら `ERASE_` プレフィックスで対応するものも追加）
2. `BlockCalculator.java` の `calculate()` のswitch文にケースを追加
3. 計算メソッドを実装する

### ⭕ Circle (円) モードの例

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
