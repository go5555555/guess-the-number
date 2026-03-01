# Guess The Number

Java (Spring Boot) と PostgreSQL で開発した、戦略的数当てゲームのバックエンドAPIです。

## 1. プロジェクト概要
ユーザー同士が対戦し、相手が選んだ数字の合計値を予測して当てるターン制ゲームです。
リアルタイムな試合進行管理と、厳密なトランザクション管理を学習することを目的としています。

## 2. 技術スタック
- **Language:** Java 21
- **Framework:** Spring Boot 3.x
- **Database:** PostgreSQL
- **ORM:** Spring Data JPA
- **Build Tool:** Maven (or Gradle)

## 3. こだわった設計ポイント（JPAリレーション）

本プロジェクトでは、JPAのアノテーションを用いてオブジェクト間の関連を定義しています。

### 🔹 エンティティ間の関連定義（@ManyToOne）
単なる「ID（Integer）」の保持ではなく、オブジェクト参照を採用しています。

- **Matches → Players (turnPlayer / winnerPlayer)**
    - 試合から見て、現在のターンプレイヤーや勝者は常に「1人」であるため、`@ManyToOne` で定義しました。
    - **設計意図:** DB上の行（Many）からマスタデータ（One）を参照する構造を意識し、`match.getTurnPlayer().getUserName()` のように直感的にデータを取得できる設計にしました。

- **ActionHistory → Matches / Players**
    - 1つの行動履歴は、必ず特定の「1つの試合」および「1人のプレイヤー」に紐づくため、双方向ではなく単方向の `@ManyToOne` を採用しました。
    - **設計意図:** 不要な `@OneToMany` によるリスト保持を避けることで、無限ループやメモリ負荷のリスクを抑え、リポジトリ層での検索によるクリーンなデータ取得を実現しました。

## 4. データベース設計（ER図）
(ここにテーブル構成の簡単な説明や、ER図の画像を貼る)

## 5. セットアップ方法
1. PostgreSQL でデータベースを作成
2. `src/main/resources/application.properties` の接続情報を書き換え
3. `./mvnw spring-boot:run` で起動