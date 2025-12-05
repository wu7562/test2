
# VS Code 開発コンテナ利用ガイド（docker-api-dev）

このドキュメントは、VS Code の **Dev Containers** を用いた開発手順、ブランチ運用ルール、トラブルシュートをまとめたものです。  
**UI と API で開発コンテナを分けていません**。修正対象を取り違えないよう、十分に注意してください。

---

## 1. リポジトリのチェックアウト

> ✅ Git URL: https://dev.azure.com/NoukiZaiko2023/nouki-application/_git/spnouhin-app-web?path=%2F&version=GBfeature&_a=contents

```bash
# 任意の作業ディレクトリへ移動
cd ~/work

# リポジトリを取得(soursetreeなどツールを使っている場合は適宜ツールで操作してください)
git clone "https://dev.azure.com/NoukiZaiko2023/nouki-application/_git/spnouhin-app-web"
cd spnouhin-app-web
```

---

## 2. VS Code で開発コンテナを起動

1. **リポジトリ直下**にある **`docker-api-dev/` フォルダ**を VS Code で開きます。
2. 画面右下や左下のステータスバーから **「コンテナで開く」** または **「コンテナで再度開く」** をクリックします。
3. ウィンドウが再読み込みされ、**開発コンテナ内**で VS Code が起動します。

> 🔍 **API / UI の起動方法については、ワークスペース直下の `README.md` を参照してください。**

---

## 3. ブランチ運用ルール

- **必ず `feature` ブランチから派生**して作業用ブランチを切ってください。
- **ローカルでコミットする前**に、**`feature` に更新がないか `fetch` で確認**し、**更新があれば先に `rebase`** して取り込みます。

```bash
# リモート情報の更新
git fetch --all --prune

# 最新の feature へ
git checkout feature
git pull --ff-only origin feature

# 作業ブランチ作成
git checkout -b feature/ABC-123-fix-auth

# 作業・コミット
...

# コミット前に rebase
git fetch --all --prune

# feature を更新
git checkout feature
git pull --ff-only origin feature

# 自ブランチへ戻って rebase
git checkout feature/ABC-123-fix-auth
git rebase origin/feature

# push（初回は --force-with-lease）
git push -u origin feature/ABC-123-fix-auth --force-with-lease
```

---

## 4. UI / API 共通コンテナの注意点（重要）

このリポジトリでは **UI と API を分けた開発コンテナにしていません**。

- **修正対象（UI か API か）を常に明確に**して作業する。
- **ディレクトリ/サービス名を毎回確認**する。
- **テストやローカル実行で変更の影響範囲を確認**する。

---

## 5. トラブルシュート

うまく起動・動作しない場合は、以下を確認してください：

1. Docker が起動しているか
2. ポート競合がないか
3. Dev Containers の再ビルド（キャッシュなし含む）
4. コンテナ/ボリュームのクリーンアップ
5. 権限エラーの確認
6. Windows/WSL2 の設定確認
7. ネットワーク疎通確認
8. **それでも解決しない場合は、花田（@花田 龍樹）までご連絡ください。**

---
