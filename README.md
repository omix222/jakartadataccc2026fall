# Jakarta Data 1.0 デモ（JJUG CCC 2026 Fall）

**RDB（PostgreSQL）と MongoDB を1つのアプリに同居させ、同じ書き方の `BookRepository` で両方を動かす** Open Liberty 用 Maven プロジェクトです。

## 構成

```
src/main/java/demo/library/
  BookRepository.java     ← 主役。RDB / MongoDB 共通のクエリ定義（BookRepository<B>）
  BookResourceBase.java   ← REST API の共通部分
  SampleBooks.java        ← サンプル6冊（共通）
  rdb/
    Book.java             ← @jakarta.persistence.Entity
    RdbBookRepository.java  ← @Repository(provider = "Liberty") を付けて継承するだけ
    BookResource.java     ← /api/rdb/books
    SampleData.java       ← 起動時にサンプルを投入
    LoggingDataSource.java, SqlLogProxy.java  ← 発行 SQL を標準出力へ
  mongo/
    Book.java             ← @jakarta.nosql.Entity
    MongoBookRepository.java  ← @Repository(provider = "Eclipse JNoSQL") を付けて継承するだけ
    BookResource.java     ← /api/mongo/books
    SampleData.java       ← 起動時にサンプルを投入
    RepositoryLogging.java  ← リポジトリの呼び出しを標準出力へ
src/main/liberty/config/server.xml  ← data-1.0（組み込みプロバイダ）+ PostgreSQL
src/main/resources/META-INF/microprofile-config.properties  ← MongoDB の接続先
```

1つのサーバーで2つの Jakarta Data プロバイダが動き、`@Repository(provider = ...)` とエンティティのアノテーションで担当が分かれます。

|                | RDB                                 | MongoDB                                      |
| -------------- | ----------------------------------- | -------------------------------------------- |
| エンティティ   | `jakarta.persistence.Entity`        | `jakarta.nosql.Entity`                       |
| プロバイダ     | Open Liberty 組み込み（`data-1.0`） | Eclipse JNoSQL（WAR に同梱）                 |
| 接続設定       | server.xml の `DefaultDataSource`   | `microprofile-config.properties`             |
| 標準出力のログ | `[SQL] ...`（SQL とバインド値）     | `[Repository] ...`（メソッド名・引数・JDQL） |

## 動かし方

前提: JDK 21、Maven 3.9 以上、Docker

```bash
docker compose up -d            # PostgreSQL と MongoDB を起動

mvn liberty:dev                 # RDB と MongoDB の両方が動く

./demo.sh                       # 別ターミナルで。RDB 側を Enter で1ステップずつ
./demo.sh mongo                 # MongoDB 側
```

両ストアの中身は `http://localhost:9080/books`（Servlet の一覧画面）で並べて確認できます。

API は `http://localhost:9080/api/rdb/books` と `http://localhost:9080/api/mongo/books` 配下で、どちらも同じエンドポイントを持ちます。

| エンドポイント                            | 見せる機能                                               |
| ----------------------------------------- | -------------------------------------------------------- |
| `GET /store`                              | このリソースがどちらのストアを扱っているか               |
| `GET /?page=1&size=3`                     | `findAll(PageRequest, Order)` によるページングとソート   |
| `GET /author/{author}` / `.../count`      | メソッド名規約クエリ（`findByAuthor` / `countByAuthor`） |
| `GET /find/{author}`                      | `@Find` + `@By` + `@OrderBy`                             |
| `GET /since/{year}`                       | JDQL（`@Query`）                                         |
| `POST /`, `GET /{isbn}`, `DELETE /{isbn}` | `BasicRepository` の CRUD                                |

### curl コマンド集

`BASE` を切り替えれば、同じコマンドで RDB と MongoDB の両方を叩けます。**最初に `BASE=...` の行を実行してください**（未設定のまま curl を実行すると `curl: option : blank argument where content is expected` になります）。

```bash
BASE=http://localhost:9080/api/rdb/books      # RDB
# BASE=http://localhost:9080/api/mongo/books  # MongoDB

curl -s "$BASE/store"                          # どちらのストアか
curl -s "$BASE?page=1&size=3"                  # ページング + ソート（title 昇順）
curl -s "$BASE/author/Kent%20Beck"             # findByAuthor
curl -s "$BASE/author/Martin%20Fowler/count"   # countByAuthor
curl -s "$BASE/find/Kent%20Beck"               # @Find + @By + @OrderBy
curl -s "$BASE/since/2006"                     # JDQL（@Query）

# CRUD（save は upsert）
curl -s -X POST -H 'Content-Type: application/json' -d '{"isbn":"978-4-00-000000-0","title":"Jakarta Data 入門","author":"JJUG","publishedYear":2026}' "$BASE"
curl -s "$BASE/978-4-00-000000-0"
curl -s -X DELETE "$BASE/978-4-00-000000-0"
```

サンプルデータは共通3冊 + ストアごとに異なる3冊なので、同じクエリでも結果が変わります。

| クエリ                                 | RDB                        | MongoDB                |
| -------------------------------------- | -------------------------- | ---------------------- |
| `/author/Kent%20Beck`                  | XP Explained, TDD          | TDD, Tidy First?       |
| `/author/Martin%20Fowler/count`        | `{"count":2}`              | `{"count":1}`          |

MongoDB（JNoSQL 1.1.4）では、`?page=` のページングと `/since/{year}`（JDQL の `ORDER BY`）が 500 になります。

## 登壇での見せどころ

```bash
cd src/main/java/demo/library
diff rdb/Book.java mongo/Book.java                  # import とアノテーションだけ
cat BookRepository.java rdb/RdbBookRepository.java mongo/MongoBookRepository.java
```

エンティティの差分は import とアノテーションだけ、クエリ定義（`BookRepository`）は1つを共有し、ストアごとの違いは `provider` だけ、というのが「現在地」の一番わかりやすい絵になります。ただし JNoSQL 1.1.4 は `BasicRepository` を直接 extends したインターフェイスしか認識しないため、`MongoBookRepository` だけ `BasicRepository<Book, String>` も重ねて書いています（これもプロバイダ間の差のネタになります）。逆に言えば **エンティティは共通化できない**（Jakarta Persistence と Jakarta NoSQL の2つのエンティティモデルを再利用する仕様のため）点も、そのまま話のネタにできます。

## 未検証の点（作成時に手元でビルドできなかったため）

- 依存バージョン（`pom.xml` の properties）は最新を確認できていません。特に `jnosql.version` は Jakarta Data 1.0 正式版に対応した新しい 1.1.x 系に上げることを推奨します。
- JNoSQL 1.1.4 では、MongoDB 側のメソッド名規約クエリと `@Find` は動きますが、ページング（`GET /?page=`）と JDQL の `ORDER BY`（`GET /since/{year}`）は 500 になります。これ自体が「プロバイダ間の差」として発表ネタになります。
- `jakarta.data-api` は WAR から除外し、Liberty の `data-1.0` が提供する API に寄せています。
