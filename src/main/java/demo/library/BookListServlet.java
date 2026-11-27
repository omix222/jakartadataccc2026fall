package demo.library;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import demo.library.mongo.MongoBookRepository;
import demo.library.rdb.RdbBookRepository;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** デモ用: RDB と MongoDB に入っている本の一覧を並べて表示する画面 (/books) */
@WebServlet("/books")
public class BookListServlet extends HttpServlet {

    private record Row(String isbn, String title, String author, int publishedYear) {}

    @Inject
    RdbBookRepository rdb;

    @Inject
    MongoBookRepository mongo;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Row> rdbRows = rdb.findAll()
                .map(b -> new Row(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublishedYear())).toList();
        List<Row> mongoRows = mongo.findAll()
                .map(b -> new Row(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublishedYear())).toList();

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang=\"ja\"><head><meta charset=\"UTF-8\"><title>Books</title>"
                + "<style>body{font-family:sans-serif;margin:2em}table{border-collapse:collapse;margin-bottom:2em}"
                + "th,td{border:1px solid #999;padding:4px 10px}th{background:#eee}</style></head><body>");
        table(out, "RDB (PostgreSQL)", rdbRows);
        table(out, "MongoDB", mongoRows);
        out.println("</body></html>");
    }

    private static void table(PrintWriter out, String caption, List<Row> rows) {
        out.println("<h2>" + escape(caption) + "（" + rows.size() + " 件）</h2>");
        out.println("<table><tr><th>ISBN</th><th>タイトル</th><th>著者</th><th>出版年</th></tr>");
        rows.stream()
                .sorted((a, b) -> a.title().compareTo(b.title()))
                .forEach(r -> out.println("<tr><td>" + escape(r.isbn()) + "</td><td>" + escape(r.title())
                        + "</td><td>" + escape(r.author()) + "</td><td>" + r.publishedYear() + "</td></tr>"));
        out.println("</table>");
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
