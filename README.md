# DBP_IP

ユーザーが入力した気分を分析し、その感情に近い楽曲を PostgreSQL から選んで Spotify のプレイリストを作成する Java デスクトップアプリケーションです。Gemini API による感情分析に失敗した場合は、画面上で選択した感情を使うルールベース方式に切り替わります。

## 主な機能

- 自由記述された気分を Gemini API で8種類の感情スコアに変換
- 感情スコアとデータベース内の楽曲情報を比較し、最大10曲を推薦
- Gemini API が利用できない場合のルールベース推薦
- Spotify OAuth 認証を使った非公開プレイリストの作成
- Spotify データセットの取り込み、歌詞取得、歌詞の感情・ジャンル分析を行う管理画面

## 使用技術

- Java 17
- Maven
- Java Swing
- PostgreSQL
- Gemini API (`google-genai`)
- Spotify Web API
- LRCLIB API / Lyrics.ovh API
- Gson / OpenCSV

## 必要な環境

- JDK 17
- Maven 3.x
- PostgreSQL
- Spotify Developer アプリ
- Gemini API キー
- Web ブラウザ（Spotify 認証に使用）

## セットアップ

### 1. データベースの準備

PostgreSQL でデータベース、ユーザー、テーブルを作成します。現在の接続先は `src/main/java/db/SqlManager.java` に定義されています。

```sql
CREATE DATABASE finalkadai;
CREATE USER dbp_ip WITH PASSWORD '任意の安全なパスワード';
GRANT ALL PRIVILEGES ON DATABASE finalkadai TO dbp_ip;
```

`finalkadai` に接続して、次のテーブルを作成してください。

```sql
CREATE TABLE musicdata (
    track_id     TEXT PRIMARY KEY,
    title        TEXT,
    artists      TEXT,
    lyrics       TEXT,
    bpm          DOUBLE PRECISION,
    popularity   INTEGER,
    emotion_json TEXT,
    genre        TEXT,
    energy       DOUBLE PRECISION,
    valence      DOUBLE PRECISION
);
```

接続情報に合わせて `SqlManager.java` のURL、ユーザー名、パスワードを設定します。

### 2. API 設定

以下のクラスに、利用する環境の認証情報を設定します。

- `src/main/java/collectData/GeminiApi.java`: Gemini API キー
- `src/main/java/collectData/SpotifyUserPlaylistApi.java`: Spotify Client ID / Client Secret

Spotify Developer Dashboard では Redirect URI に次を登録してください。

```text
http://127.0.0.1:8888/callback
```


### 3. ビルド

プロジェクトのルートディレクトリで実行します。

```powershell
mvn clean compile
```

## 起動方法

PostgreSQL を起動した状態で、次のコマンドを実行します。

```powershell
mvn exec:java "-Dexec.mainClass=controller.MainController"
```

起動後の流れは次のとおりです。

1. 画面に現在の気分を入力します。
2. 必要に応じてジャンルを選択します。
3. Gemini が感情を分析し、データベースから候補曲を検索します。
4. ブラウザで Spotify にログインし、アクセスを許可します。
5. ログインしたユーザーのアカウントに非公開プレイリストが作成されます。

## データの準備

推薦には、`musicdata` テーブルに以下の情報が登録されている必要があります。

- Spotify Track ID
- 曲名、アーティスト名
- 歌詞
- `happy`、`sad`、`angry`、`relaxed`、`energetic`、`romantic`、`hopeful`、`lonely` の感情値を含むJSON

`src/main/resources/archive/spotify-tracks-dataset-detailed.csv` に楽曲データセットが含まれています。管理者用画面では、データセットの登録、歌詞取得、Gemini による分析などを実行できます。起動したターミナルで `a` を入力すると管理者用画面が開きます。

## ディレクトリ構成

```text
DBP_IP/
├─ pom.xml
└─ src/main/
   ├─ java/
   │  ├─ controller/   # アプリケーションの起点
   │  ├─ gui/          # Swing GUI
   │  ├─ data/         # データモデル
   │  ├─ db/           # PostgreSQL操作
   │  ├─ collectData/  # API連携とデータ収集
   │  ├─ output/       # 推薦処理とプレイリスト作成
   │  └─ HTTP/         # HTTPリクエスト処理
   └─ resources/       # ジャンルタグと楽曲データセット
```

## 注意事項

- Spotify 認証時にローカルポート `8888` を使用します。他のアプリが使用している場合は終了してください。
- 外部APIの利用にはインターネット接続が必要です。
- APIの仕様、利用制限、料金は各サービスの最新情報を確認してください。
- 一部のコンソールメッセージや文字列に文字化けが残っている場合があります。

