package demo.library;

import java.util.List;
import java.util.Map;

import jakarta.data.Order;
import jakarta.data.Sort;
import jakarta.data.page.Page;
import jakarta.data.page.PageRequest;
import jakarta.data.repository.BasicRepository;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;

/** REST API の共通部分。ストアごとのサブクラス (rdb / mongo) がリポジトリを渡す。 */
public abstract class BookResourceBase<B> {

    /** いま扱っているストアの説明 */
    protected abstract String storeName();

    protected abstract BasicRepository<B, String> repository();

    protected abstract List<B> findByAuthor(String author);

    protected abstract long countByAuthor(String author);

    protected abstract List<B> byAuthor(String author);

    protected abstract List<B> publishedSince(int year);

    /** このリソースが扱うストア (rdb / mongo) */
    @GET
    @Path("/store")
    public Map<String, String> store() {
        return Map.of("store", storeName());
    }

    /** ページング + ソート: ?page=1&size=3 */
    @GET
    public Map<String, Object> list(@QueryParam("page") @DefaultValue("1") long page,
                                    @QueryParam("size") @DefaultValue("3") int size) {
        Page<B> result = repository().findAll(
                PageRequest.ofPage(page).size(size),
                Order.by(Sort.asc("title")));
        return Map.of(
                "store", storeName(),
                "page", page,
                "totalElements", result.totalElements(),
                "hasNext", result.hasNext(),
                "content", result.content());
    }

    @GET
    @Path("/{isbn}")
    public B get(@PathParam("isbn") String isbn) {
        return repository().findById(isbn).orElseThrow(NotFoundException::new);
    }

    /** ① メソッド名規約クエリ */
    @GET
    @Path("/author/{author}")
    public List<B> byAuthorMethodName(@PathParam("author") String author) {
        return findByAuthor(author);
    }

    @GET
    @Path("/author/{author}/count")
    public Map<String, Long> countByAuthorPath(@PathParam("author") String author) {
        return Map.of("count", countByAuthor(author));
    }

    /** ② @Find + @By */
    @GET
    @Path("/find/{author}")
    public List<B> byAuthorFind(@PathParam("author") String author) {
        return byAuthor(author);
    }

    /** ③ JDQL */
    @GET
    @Path("/since/{year}")
    public List<B> since(@PathParam("year") int year) {
        return publishedSince(year);
    }

    @POST
    public B save(B book) {
        return repository().save(book);
    }

    @DELETE
    @Path("/{isbn}")
    public void delete(@PathParam("isbn") String isbn) {
        repository().deleteById(isbn);
    }
}
