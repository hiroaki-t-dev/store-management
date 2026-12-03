# 売上管理システム（Store Management）

## 概要

JavaとSpring Bootで開発した店舗向けの売上管理Webアプリケーションです。店舗全体の売上、商品、スタッフ、売上目標を管理し、管理者とスタッフの権限に応じた機能を提供します。

個人開発を通じて、Webアプリケーションの設計・実装、データベース連携、認証・認可、入力値検証への理解を深めることを目的としています。

![管理者ダッシュボード](screenshots/admin-dashboard.png)

## 主な機能

| 管理者 | スタッフ |
| --- | --- |
| 売上・売上明細の管理 | 自身の売上実績・履歴の確認 |
| 商品・スタッフ・ユーザー管理 | 売上推移の確認 |
| 月次売上集計・売上目標管理 | 個人売上目標の管理 |
| スタッフ別売上ランキング | パスワード変更 |
| 監査ログの閲覧 | マイダッシュボード |

共通機能：ログイン・ログアウト、権限別アクセス制御、入力値検証、初回パスワード変更制御。

## 使用技術

| 分類 | 技術 |
| --- | --- |
| 言語 | Java 21、JavaScript |
| フレームワーク | Spring Boot 4.1.2、Spring MVC |
| 画面 | Thymeleaf、HTML、CSS、Chart.js |
| データアクセス | Spring Data JPA、Hibernate |
| DB | MySQL 8.0以降 |
| セキュリティ | Spring Security、BCrypt |
| 入力値検証 | Jakarta Bean Validation |
| ビルド・開発環境 | Maven、Eclipse |

## 設計・実装のポイント

- Controller、Service、Repositoryに責務を分離。
- DTOを利用したフォーム入力と入力値検証。
- 管理者とスタッフの権限に応じた機能の提供。
- 売上明細の管理と売上集計・目標達成率の表示。
- 売上操作の変更前後の情報を監査ログに記録。
- 認証情報を環境変数で管理し、パスワードをハッシュ化して保存。

## データベース構成

| テーブル | 内容 |
| --- | --- |
| staff | スタッフ情報 |
| users | ユーザーアカウント |
| products | 商品情報 |
| sales | 売上情報 |
| sales_details | 売上明細 |
| sales_targets | 店舗全体の売上目標 |
| staff_sales_targets | スタッフ別売上目標 |
| audit_logs | 操作履歴 |

## セットアップ

### 1. 必要な環境

Java 21、MySQL 8.0以降。Maven Wrapperを使用する場合は依存関係取得のためのネット接続が必要です。

### 2. データベースの構築

新規環境で、MySQL Workbenchなどから `database/schema.sql` を実行します。`store_management` データベースと8テーブルが作成されます。既存テーブルがある環境への再実行は想定していません。

### 3. DB接続ユーザーの作成

MySQLの管理権限を持つユーザーで実行します。以下は新規ユーザー作成例です。パスワードは任意の安全な値に置き換えてください。

```sql
CREATE USER 'store_app'@'localhost' IDENTIFIED BY 'YOUR_DB_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON store_management.* TO 'store_app'@'localhost';
```

### 4. 環境変数の設定

| 環境変数 | 内容 |
| --- | --- |
| DB_PASSWORD | store_app のパスワード |
| INITIAL_ADMIN_USERNAME | 初期管理者のログインID |
| INITIAL_ADMIN_NAME | 初期管理者の表示名 |
| INITIAL_ADMIN_PASSWORD | 初期管理者のパスワード |

Windows PowerShellでの設定例（値は適宜変更）：

```powershell
$env:DB_PASSWORD = 'YOUR_DB_PASSWORD'
$env:INITIAL_ADMIN_USERNAME = 'admin'
$env:INITIAL_ADMIN_NAME = '管理者'
$env:INITIAL_ADMIN_PASSWORD = 'YOUR_ADMIN_PASSWORD'
```

Eclipseから起動する場合は実行構成の環境変数にも設定してください。ADMIN権限のユーザーが存在しない場合、起動時に初期管理者が作成されます。

### 5. 起動

プロジェクトのルートで実行します。

Windows PowerShell：

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
./mvnw spring-boot:run
```

ブラウザで http://localhost:8080/login にアクセスし、設定した初期管理者の認証情報でログインします。初期状態では業務データは登録されていません。

## 画面イメージ

### 売上ランキング

スタッフ別売上をグラフで可視化します。

![売上ランキング](screenshots/sales-ranking.png)

### 売上一覧

売上情報の確認・編集・削除ができます。

![売上一覧](screenshots/sales-list.png)

### 月次売上一覧

月ごとの売上と目標達成率を確認できます。

![月次売上一覧](screenshots/monthly-sales.png)

### スタッフ別売上一覧

月間・年間のスタッフ別売上を確認できます。

![スタッフ別売上一覧](screenshots/staff-sales.png)

### ログイン

認証後、権限に応じた画面を利用できます。

![ログイン](screenshots/login.png)

### 監査ログ

売上操作の日時・操作者・変更前後の情報を確認できます。

![監査ログ](screenshots/audit-log.png)

### マイダッシュボード

スタッフ自身の売上・目標・達成率を確認できます。

![マイダッシュボード](screenshots/my-dashboard.png)

### 売上登録

複数商品の選択・数量入力・小計表示に対応しています。

![売上登録](screenshots/sales-form.png)

### 入力エラー

入力不備に応じたメッセージを表示します。

![入力エラー](screenshots/validation-error.png)

## 公開時の注意

認証情報や実データを含むSQLダンプは公開せず、テーブル構造のみの `database/schema.sql` を使用します。

## テスト

JUnit 5およびMockitoを使用し、Service層の単体テストを実装しています。

| テストクラス | テスト件数 |
|---|---:|
| StaffServiceTest | 7 |
| ProductServiceTest | 12 |
| SalesServiceTest | 13 |
| SalesTargetServiceTest | 8 |
| StaffSalesTargetServiceTest | 13 |
| 合計 | 53 |

### 主な検証内容

- 正常系・異常系・境界値の検証
- 売上金額の計算およびオーバーフロー対策
- 権限に応じた売上情報のアクセス制御
- スタッフの在籍状態および商品の販売状態の検証
- 売上目標の重複登録防止
- 監査ログ記録処理の呼び出し確認
- 不正な入力時に保存処理が実行されないことの確認

Mockitoを使用してRepositoryなどの依存先をモック化することで、実際のデータベースに依存せず、Service層の業務ロジックを検証できる構成としています。

### テスト実行方法

EclipseからJUnitテストを実行するか、プロジェクトのルートディレクトリで以下のコマンドを実行します。

```bash
./mvnw test
```

Windowsの場合：

```bat
mvnw.cmd test
```

なお、Spring Bootの起動確認テストを含めて実行する場合は、データベース接続および必要な環境変数の設定が必要です。
