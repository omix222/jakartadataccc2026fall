package demo.library;

import java.util.List;

import jakarta.data.repository.BasicRepository;
import jakarta.data.repository.By;
import jakarta.data.repository.Find;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Param;
import jakarta.data.repository.Query;

/**
 * デモの主役。RDB / MongoDB 共通のクエリ定義。
 *
 * - 実装クラスは書かない。Jakarta Data プロバイダが生成する。
 * - どのプロバイダが実装するかは、これを継承する rdb / mongo のサブインターフェイスの @Repository(provider) で決まる。
 */
public interface BookRepository<B> extends BasicRepository<B, String> {

    // ① メソッド名規約クエリ (Query by Method Name)
    List<B> findByAuthor(String author);

    long countByAuthor(String author);

    // ② アノテーションによる自動クエリ (@Find + @By)
    @Find
    @OrderBy("publishedYear")
    List<B> byAuthor(@By("author") String author);

    // ③ JDQL (Jakarta Data Query Language)
    @Query("WHERE publishedYear >= :year ORDER BY publishedYear")
    List<B> publishedSince(@Param("year") int year);

    // ④ ページングとソートは BasicRepository の findAll(PageRequest, Order) を使う
}
