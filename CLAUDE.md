# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## プロジェクト概要

Minecraft 26.1.2 / NeoForge 26.1.2.84 向けの簡易建築支援Mod。Effortless Building の軽量版で、ブロックの一括配置・削除・ミラー・Undo/Redo を提供する。
クライアント側で建築計算を行い、サーバー側で実際のブロック設置/削除を処理するアーキテクチャ。

## ビルド・実行コマンド

```bash
./gradlew build       # ビルド → build/libs/twopointbuilder-1.0.0.jar
./gradlew runClient   # テスト用クライアント起動
./gradlew runServer   # テスト用サーバー起動
```

JDK 25必須。Gradle Wrapper 付き（`gradlew` / `gradlew.bat`）。

## NeoForge 26.x 移行の主要ポイント

- ビルドプラグイン: `net.neoforged.gradle.userdev` 7.x（旧 moddev 2.x ではない）
- `ResourceLocation` → `Identifier` に全置換
- `@EventBusSubscriber` は廃止 → `TwoPointBuilder` コンストラクタで `modEventBus.addListener()` / `NeoForge.EVENT_BUS.addListener()` に登録
- パケットの `StreamCodec` は `FriendlyByteBuf` を使用（旧 `ByteBuf`）
- クライアント送信は `ClientPacketDistributor.sendToServer()`（旧 `PacketDistributor`）

## アーキテクチャ

### パッケージ構造

| パッケージ | 役割 |
|---|---|
| `build/` | コアロジック — ブロック座標計算 (`BlockCalculator`)、モード列挙、状態管理 |
| `client/` | クライアント専用 — キー入力処理、HUD、プレビューレンダリング |
| `network/` | パケット定義と登録（C→S単方向通信） |
| `server/` | サーバー専用 — ブロック配置実行、Undo/Redo管理、イベントハンドリング |

### データフロー

```
キー入力/右クリック (ClientBuildHandler)
  → BlockCalculator.calculate() で座標リスト生成
  → PlaceBlocksPacket / DeleteBlocksPacket としてサーバーに送信 (C→S)
  → ServerBuildHandler.handlePlaceBlocks/handleDeleteBlocks で実際のブロック操作
  → PlayerBuildData に Undo/Redo 履歴を保存
```

### コアクラス

- **`BlockCalculator`**: 全ビルドモードのアルゴリズム（LINE = Bresenham的補間、WALL = 長辺検出して垂直展開、FLOOR = Y固定水平矩形、CUBE = 3次元BB）。ミラー処理（プレイヤー座標中心に反転）も実装。結果は最大512ブロックまで切り詰め。
- **`BuildMode`**: 10モードの列挙型（NORMAL/LINE/WALL/FLOOR/CUBE の通常版と ERASE_* 削除版）。`isErase()` は ordinal ベースの判定。`toBaseMode()` で削除モード→ベースモードのマッピング。
- **`BuildState`**: クライアント側のステートレス静的フィールド（今のモード、始点座標、ミラー設定）。
- **`ClientBuildHandler`**: 拡張リーチ（32ブロック）で右クリックを取得。削除モードはブロックを直接ターゲット。配置モードは面の隣接位置をターゲット。2クリック範囲選択方式。
- **`ServerBuildHandler`**: クライアント渡しの `clickedFace` Direction で `BlockPlaceContext` を明示的生成（エンドロッドなどのブロックが正しく配置される）。配置後の副作用生成ブロックも検出してUndo対象に追加。
- **`PlayerBuildData`**: UUID ごとの Undo/Redo スタック（最大20操作）と拡張リーチ管理。Undo は「Map<BlockPos, BlockState> にクリーンアップ」で配置/削減両方に対応。

### パケット一覧

- `PlaceBlocksPacket`: C→S BlockPos リスト＋クリック面(Direction)
- `DeleteBlocksPacket`: C→S BlockPos リスト
- `UndoPacket` / `RedoPacket`: C→S 空パケ（トリガのみ）
- `SyncModePacket`: C→S 拡張リーチ用にモード同期

## 拡張方法

新モード追加:
1. `BuildMode.java` に enum 値追加（削除版も `ERASE_*` で）
2. `BlockCalculator.calculate()` のswitchに追記
3. 専用計算メソッドを実装（`calculateXxx` パターンに従う）
## コミットメッセージ

- コミットメッセージは英語で書く
- Conventional Commits 形式のプレフィックスを付ける（feat: / fix: / docs: / refactor: / chore: など）
- 1行目は命令形・50文字程度まで（例: `fix: restore preview rendering for NeoForge 26.4`）
