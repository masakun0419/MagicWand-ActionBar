# MagicWand Plugin (日本語 + ActionBar 対応版)

Paper 1.19.4 向けの「杖で魔法を使う」プラグインです。
このバージョンでは **アイテム名・lore・メッセージ送信をすべて Adventure Component で行い**、
日本語が文字化けしないようにしています。

また、チャット欄を埋めないように、以下の方針でメッセージを出し分けています。

- 重要な通知（コマンド結果・エラーなど）: チャット欄 (`sendMessage(Component)`)
- それ以外（クールタイム・魔法ヒットログなど）: ActionBar (`sendActionBar(Component)`)

## 主な仕様

### 基本動作

- 杖（BLAZE_ROD + CustomModelData）を右クリックすると魔法を発動
- MP はなく、クールタイムで使用制限を管理
- 杖ごとに使用できる魔法は 1 種類
- 各魔法には個別のクールタイムが設定可能（`config.yml` で調整）

### 実装済みの魔法

| 魔法名 | タイプ | 説明 | デフォルトクールタイム |
|--------|--------|------|----------------------|
| メテオ | METEOR | 指定距離の地点に隕石を落とし、範囲内の敵にダメージと火傷を与える | 20秒 |
| サンダー | THUNDER | 指定範囲内の敵に雷ダメージを与える | 10秒 |
| ウォーターボール | WATERBALL | 水の球を発射し、命中した敵にダメージとノックバックを与える | 3秒 |
| ファイヤーボール | FIREBALL | 火の球を発射し、命中した敵にダメージと火傷を与える | 3秒 |
| ランダムバフ | RANDOM_BUFF | プレイヤーを右クリックしてランダムなバフを付与する | 30秒 |
| ヒール | HEAL | 範囲内のプレイヤーを回復する | 15秒 |

### 魔法の識別方法

各魔法の杖は `CustomModelData` で識別されます：

- メテオ: CustomModelData = 1001
- サンダー: CustomModelData = 1002
- ウォーターボール: CustomModelData = 1003
- ファイヤーボール: CustomModelData = 1004
- ランダムバフ: CustomModelData = 1005
- ヒール: CustomModelData = 1006

## プロジェクト構造

```
MagicWand-ActionBar-JP-Paper1.19.4/
├── pom.xml                                    # Maven 設定ファイル
├── README.md                                  # このファイル
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── masakun/
        │           └── magicwand/
        │               ├── MagicWandPlugin.java          # メインプラグインクラス
        │               ├── command/
        │               │   └── GiveWandCommand.java     # /givewand コマンド実装
        │               ├── listener/
        │               │   ├── WandUseListener.java      # 杖の使用を検知するリスナー
        │               │   └── BuffListener.java         # ランダムバフ用のリスナー
        │               ├── magic/
        │               │   ├── Magic.java                # 魔法インターフェース
        │               │   ├── MagicType.java            # 魔法タイプの列挙型
        │               │   └── implement/
        │               │       ├── MeteorMagic.java     # メテオ魔法の実装
        │               │       ├── ThunderMagic.java    # サンダー魔法の実装
        │               │       ├── WaterBallMagic.java  # ウォーターボール魔法の実装
        │               │       ├── FireBallMagic.java    # ファイヤーボール魔法の実装
        │               │       ├── RandomBuffMagic.java  # ランダムバフ魔法の実装
        │               │       └── HealMagic.java       # ヒール魔法の実装
        │               └── manager/
        │                   ├── WandManager.java          # 杖の管理（生成・識別）
        │                   └── CooldownManager.java     # クールタイム管理
        └── resources/
            ├── plugin.yml                     # プラグイン情報・コマンド定義
            └── config.yml                     # 魔法の設定ファイル
```

## クラス構成と役割

### コアクラス

- **`MagicWandPlugin`**: プラグインのエントリーポイント。マネージャーやリスナーの初期化を行う
- **`WandManager`**: 杖の生成・識別を担当。CustomModelData と MagicType のマッピングを管理
- **`CooldownManager`**: プレイヤーごと・魔法タイプごとのクールタイムを管理

### コマンド

- **`GiveWandCommand`**: `/givewand` コマンドを処理。指定した魔法の杖をプレイヤーに付与

### リスナー

- **`WandUseListener`**: プレイヤーの右クリックを検知し、魔法を発動（ランダムバフ除く）
- **`BuffListener`**: ランダムバフ用のプレイヤー右クリック処理

### 魔法システム

- **`Magic`**: すべての魔法が実装するインターフェース
- **`MagicType`**: 魔法タイプの列挙型（表示名も保持）
- **`*Magic`**: 各魔法の実装クラス。`config.yml` から設定を読み込んで動作

## コマンド

### `/givewand <magic|ALL> [player]`

魔法の杖を付与するコマンドです。

**パラメータ:**
- `<magic>`: 魔法タイプ（`METEOR`, `THUNDER`, `WATERBALL`, `FIREBALL`, `RANDOM_BUFF`, `HEAL`）または `ALL`
- `[player]`: 付与先のプレイヤー名（省略時はコマンド実行者）

**使用例:**
```
/givewand METEOR                    # 自分にメテオの杖を付与
/givewand THUNDER PlayerName        # PlayerName にサンダーの杖を付与
/givewand ALL                       # 自分に全ての魔法の杖を付与
```

**パーミッション:**
- `magicwand.give` (デフォルト: OP)

## 設定ファイル

`config.yml` で各魔法のパラメータを調整できます。

### メテオ (meteor)
- `damage`: ダメージ量（デフォルト: 12）
- `radius`: 効果範囲（ブロック、デフォルト: 5）
- `distance`: 発動距離（ブロック、デフォルト: 15）
- `fire_ticks`: 火傷の持続時間（ティック、デフォルト: 100）
- `particle_density`: パーティクルの密度（デフォルト: 20）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 20000）

### サンダー (thunder)
- `damage`: ダメージ量（デフォルト: 8）
- `radius`: 効果範囲（ブロック、デフォルト: 10）
- `particle_density`: パーティクルの密度（デフォルト: 30）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 10000）

### ウォーターボール (waterball)
- `damage`: ダメージ量（デフォルト: 6）
- `max_distance`: 最大射程（ブロック、デフォルト: 20）
- `knockback`: ノックバック強度（デフォルト: 1.2）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 3000）

### ファイヤーボール (fireball)
- `damage`: ダメージ量（デフォルト: 7）
- `max_distance`: 最大射程（ブロック、デフォルト: 20）
- `fire_ticks`: 火傷の持続時間（ティック、デフォルト: 80）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 3000）

### ランダムバフ (random_buff)
- `duration_seconds`: バフの持続時間（秒、デフォルト: 180）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 30000）

### ヒール (heal)
- `heal_ratio`: 回復率（最大HPに対する割合、デフォルト: 0.3 = 30%）
- `radius`: 効果範囲（ブロック、デフォルト: 10）
- `cooldown`: クールタイム（ミリ秒、デフォルト: 15000）

## ビルド

### 前提条件

- Java 17 以上
- Maven 3.6 以上

### ビルド手順

```bash
mvn package
```

ビルドが成功すると、`target/MagicWand-1.0.0.jar` が生成されます。
このファイルをサーバーの `plugins/` ディレクトリに配置してください。

## 技術的な詳細

### Adventure API の使用

このプラグインは **Adventure API** を使用して日本語の文字化けを防いでいます。

- アイテム名・lore: `Component` を使用
- チャットメッセージ: `sendMessage(Component)` を使用
- ActionBar: `sendActionBar(Component)` を使用

### エンコーディング設定

- `pom.xml` でソースコードエンコーディングを **UTF-8** に固定
- Maven コンパイラプラグインでも UTF-8 を指定

これにより、Paper 1.19.4 / Purpur 1.19.4 でもチャット・ActionBar・アイテム名が文字化けしません。

### CustomModelData による識別

各魔法の杖は `BLAZE_ROD` アイテムに `CustomModelData` を設定することで識別されます。
リソースパックで各魔法に異なる見た目を設定できます。

### クールタイム管理

- プレイヤーごと・魔法タイプごとにクールタイムを管理
- メモリ内で管理（サーバー再起動でリセット）
- 残り時間は ActionBar で表示

## ライセンス

このプロジェクトのライセンス情報は含まれていません。使用前に確認してください。
