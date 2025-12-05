# プロジェクト README

このプロジェクトは、バックエンドAPI（Spring Boot）とフロントエンドUI（Vue.js）で構成されています。
開発は`api`チームと`ui`チームに分かれて進められます。
`api`と`ui`の個別の開発環境までは用意できなかったので、担当の内容だけ修正するようにしてください。

---

## API 開発 (Spring Boot)

`api`ディレクトリで作業します。

### 準備
プロジェクトの依存関係をインストールし、ビルドします。
```bash
cd api
./mvnw clean install
```

### 開発サーバーの実行
開発用にアプリケーションを起動します。 (`-pl spnohin` オプションで実行対象のモジュールを指定します)
```bash
cd api
./mvnw -pl spnohin spring-boot:run
```

### 本番用ビルド
本番環境向けのjarファイルを生成します。ファイルは`api/target/`ディレクトリに出力されます。
```bash
cd api
./mvnw clean package
```

---

## UI 開発 (Vue.js)

`ui`ディレクトリで作業します。

### 準備
プロジェクトの依存関係をインストールします。
```bash
cd ui
yarn install --frozen-lockfile
```

### 開発サーバーの実行
開発用にサーバーを起動します。
```bash
cd ui
yarn serve
```

### 本番用ビルド
本番環境向けの静的ファイルを生成します。ファイルは`ui/dist/`ディレクトリに出力されます。
```bash
cd ui
yarn build
```

### ビルドされたUIファイルの配置
UIをビルドした後、生成された`index.html`ファイルをAPIの静的リソースディレクトリにコピーします。
```bash
cp ui/dist/index.html api/spnohin/src/main/resources/static/
```

---

## Gemini CLI の利用

Gemini CLIを起動して、開発作業を支援させることができます。

### 起動とログイン手順

1. ターミナルでgeminiと入力し、Gemini CLIを起動します。
2. コンソールに表示されるURLをクリックし、ブラウザで開きます。
3. 認証画面でIVISアカウントを選択してログインします。
4. ログイン後、ブラウザに表示される認証コードをコピーします。
5. コピーしたコードをターミナルの入力欄に貼り付け、Enterキーを押します。

これでGeminiとの対話セッションが開始されます。