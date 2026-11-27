package demo.library.rdb;

import java.util.List;
import java.util.logging.Logger;

import demo.library.SampleBooks;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

/** 起動時に Open Liberty built-in provider + PostgreSQL へサンプルデータを投入する。save は upsert なので何度起動しても同じ状態になる。 */
@ApplicationScoped
public class SampleData {

    private static final Logger LOG = Logger.getLogger(SampleData.class.getName());

    @Inject
    RdbBookRepository books;

    void onStart(@Observes @Initialized(ApplicationScoped.class) Object ignored) {
        List<Book> saved = books.saveAll(SampleBooks.RDB.stream()
                .map(s -> new Book(s.isbn(), s.title(), s.author(), s.publishedYear()))
                .toList());
        LOG.info(() -> "Sample data loaded (rdb): " + saved.size() + " books");
    }
}
