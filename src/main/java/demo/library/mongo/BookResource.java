package demo.library.mongo;

import java.util.List;

import demo.library.BookResourceBase;
import jakarta.data.repository.BasicRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Eclipse JNoSQL + MongoDB の REST API: /api/mongo/books */
@Path("/mongo/books")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource extends BookResourceBase<Book> {

    @Inject
    MongoBookRepository books;

    @Override
    protected String storeName() { return "mongo (Eclipse JNoSQL + MongoDB)"; }

    @Override
    protected BasicRepository<Book, String> repository() { return books; }

    @Override
    protected List<Book> findByAuthor(String author) { return books.findByAuthor(author); }

    @Override
    protected long countByAuthor(String author) { return books.countByAuthor(author); }

    @Override
    protected List<Book> byAuthor(String author) { return books.byAuthor(author); }

    @Override
    protected List<Book> publishedSince(int year) { return books.publishedSince(year); }
}
