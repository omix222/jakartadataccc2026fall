package demo.library.rdb;

import demo.library.BookRepository;
import jakarta.data.repository.Repository;

/** Open Liberty 組み込みプロバイダが実装する。クエリは BookRepository に共通定義。 */
@Repository(provider = "Liberty")
public interface RdbBookRepository extends BookRepository<Book> {
}
