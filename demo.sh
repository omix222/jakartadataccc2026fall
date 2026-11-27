#!/usr/bin/env bash
# 登壇中に順番に叩くリクエスト集。RDB でも MongoDB でも同じ手順で動く。
#   ./demo.sh         → RDB   (/api/rdb/books)
#   ./demo.sh mongo   → MongoDB (/api/mongo/books)
set -u
STORE=${1:-rdb}
BASE=${BASE:-http://localhost:9080/api/$STORE/books}
step() { echo; echo "### $1"; echo "\$ curl $2"; curl -s "$2"; echo; read -r -p "(Enter で次へ)" _; }

step "0. どのストアで動いている？"           "$BASE/store"
step "1. ページング + ソート (1ページ目)"     "$BASE?page=1&size=3"
step "   ページング + ソート (2ページ目)"     "$BASE?page=2&size=3"
step "2. メソッド名規約: findByAuthor"        "$BASE/author/Kent%20Beck"
step "   メソッド名規約: countByAuthor"       "$BASE/author/Martin%20Fowler/count"
step "3. @Find + @By (publishedYear 順)"      "$BASE/find/Kent%20Beck"
step "4. JDQL: 2006年以降"                    "$BASE/since/2006"

echo; echo "### 5. save (upsert)"
curl -s -X POST -H 'Content-Type: application/json' \
  -d '{"isbn":"978-4-00-000000-0","title":"Jakarta Data 入門","author":"JJUG","publishedYear":2026}' "$BASE"
echo
step "   追加した本を取得"                    "$BASE/978-4-00-000000-0"
curl -s -X DELETE "$BASE/978-4-00-000000-0" && echo "deleted"
