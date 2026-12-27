[English](README.md) | 日本語

# 🏗️ Two Point Builder

Minecraft 26.4 / NeoForge 向けの簡易建築支援Mod。
[Effortless Building](https://www.curseforge.com/minecraft/mc-mods/effortless-building) にインスパイアされた軽量版です。

---

## 📥 インストール方法

### 📋 必要なもの

- **Minecraft Java Edition 26.4**
- **NeoForge 26.4.0.25-beta**

### 📝 手順

1. [NeoForge 公式サイト](https://neoforged.net/) から **NeoForge 26.4.0.25-beta** のインストーラーをダウンロードして実行する
2. `twopointbuilder-1.2.0-neoforge-26.4.jar` を以下のフォルダに置く

   ```
   %appdata%\.minecraft\mods\
   ```
3. Minecraft Launcher で **NeoForge 26.4.0.25-beta** プロファイルを選択して起動する

---

## ✨ 機能一覧

| 機能 | 説明 |
| --- | --- |
| **📦 Normal** | クリックした位置に1ブロックを配置 |
| **📦 Box** | 始点と終点のバウンディングボックス全体を埋める。2点が1軸上に揃う場合は線や平面になる |
| **🗑️ Erase: Normal** | クリックした位置の1ブロックを削除 |
| **🗑️ Erase: Box** | 始点と終点のバウンディングボックス内のブロックを一括削除 |
| **🪞 ミラー** | プレイヤー位置を中心に X軸 / Z軸 / XZ軸 対称配置 |
| **↩️ Undo/Redo** | 配置・削除どちらも取り消し・やり直し可能（最大20操作） |
| **🎯 拡張リーチ** | 最大32ブロック先にブロックを配置・削除可能 |
| **🧩 特殊ブロック対応** | ドア・階段・ガラスペイン・エンドロッドなど向きが変わるブロックも、クリックした面とプレイヤーの向きを反映して正しく配置 |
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

> ⌨️ キーバインドはゲームの「設定 > コントロール > Two Point Builder」から変更できます。

---

## 🪄 使い方


### 🧱 ブロックを配置する（Box モード）

1. **[G]** キーで Box モードを選ぶ
2. 🖐️ 手にブロックを持つ
3. 🟦 **始点**を右クリック → 画面にシアン色のアウトラインが表示される
4. 🟦 **終点**を右クリック → ブロックが一括配置される
5. 🪞 ミラーを使う場合は **[H]** で軸を設定してから上記を行う

> **Normal モード**の場合は1クリックで即座に1ブロック配置されます。

### 🗑️ ブロックを削除する

1. **[G]** キーを何度か押して削除モードに切り替える（HUDに赤文字で「削除: Box」等と表示される）
2. 🟥 削除したい範囲の**始点**を右クリック → 赤いアウトラインが表示される
3. 🟥 範囲の**終点**を右クリック → 範囲内のブロックが一括削除される

> **削除: Normal モード**の場合は1クリックで即座に1ブロック削除されます。
> 削除した操作も **[Z]** キーで Undo できます。

### 📐 寸法表示

- プレビュー中は選択範囲の寸法（例: `5 × 3 × 2 ブロック`）と合計ブロック数がHUDに表示されます
- 配置・削除確定後も3秒間表示が継続され、最後の1秒でフェードアウトします
- 1軸のみの場合は `5 ブロック`、2軸の場合は `5ブロック × 3ブロック` のように省略表示されます

---

## 📁 プロジェクト構成

```
src/main/java/com/example/twopointbuilder/
├── 📄 TwoPointBuilder.java          # メインクラス（Mod初期化、ネットワーク・キーバインド登録、リーチ修復・データクリーンアップ）
│
├── 📂 build/
│   ├── BuildMode.java           # ビルドモード列挙 (NORMAL/BOX + 削除モード)
│   ├── MirrorAxis.java          # ミラー軸列挙 (NONE/X/Z/XZ)
│   ├── BuildState.java          # クライアント側状態管理 (始点・モード)
│   └── BlockCalculator.java     # ブロック座標計算ロジック (BOX埋め、最大512ブロック)
│
├── 📂 client/
│   ├── ModKeyBindings.java      # キーバインド定義・登録
│   ├── ClientBuildHandler.java  # キー入力・右クリックの処理、プレビュー計算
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

- **JDK 25**
- 🌐 インターネット接続 (Gradle が NeoForge をダウンロード)

### ⚙️ コマンド

```bash
# Windows
gradlew.bat build

# Mac / Linux
./gradlew build
```

📦 ビルド成功後、`build/libs/twopointbuilder-1.2.0-neoforge-26.4.jar` が生成されます。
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

---

## ⚙️ 技術仕様

| 項目 | 詳細 |
| --- | --- |
| 🎮 **Minecraft** | 26.4 |
| 🔧 **ModLoader** | NeoForge 26.4.0.25-beta |
| ☕ **Java** | 25 |
| 🧮 **ブロック座標計算** | `BlockCalculator.java` でモードごとにアルゴリズムを実装 |
| 🌐 **ネットワーク** | C→S のみの単方向通信 (クライアントで計算 → サーバーで検証・配置/削除) |
| 🪞 **ミラー** | プレイヤーのブロック座標を中心に対称座標を生成 |
| ↩️ **Undo/Redo** | 配置・削除どちらも `Map<BlockPos, BlockState>` で統一管理（削除Undoは元のブロック状態を復元） |
| 🧩 **ブロックの向き** | クライアントがクリックした面 (`Direction`) をパケットでサーバーに送信し、`BlockPlaceContext` に反映 |
| 📐 **寸法表示** | `DimensionDisplayState.java` でプレビュー中・配置後の寸法を管理し、`HudRenderer.java` で描画（配置後3秒表示・最後の1秒でフェードアウト） |
| 🎯 **拡張リーチ** | サーバー側で `Attributes.BLOCK_INTERACTION_RANGE` に +27 のモディファイアを適用（バニラ5 + 27 = 32ブロック） |

---

## 🔧 拡張のヒント

### ➕ 新しいビルドモードを追加する

1. `BuildMode.java` に新しい列挙値を追加（削除モードも必要なら `ERASE_` プレフィックスで対応するものも追加）
2. `BlockCalculator.java` の `calculate()` のswitch文にケースを追加
3. 計算メソッドを実装する
