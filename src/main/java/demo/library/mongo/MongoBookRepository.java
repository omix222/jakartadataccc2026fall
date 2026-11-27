package demo.library.mongo;

import demo.library.BookRepository;
import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.Repository;

/**
 * Eclipse JNoSQL が実装する。クエリは BookRepository に共通定義。
 * JNoSQL 1.1.4 は BasicRepository を「直接」extends したものしか標準リポジトリと認識しないため、重ねて書いている。
 */
@Repository(provider = "Eclipse JNoSQL")
public interface MongoBookRepository extends BookRepository<Book>, BasicRepository<Book, String> {
}
