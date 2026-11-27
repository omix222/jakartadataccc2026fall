package demo.library;

import java.util.List;
import java.util.stream.Stream;

/** 起動時に各ストアへ投入するサンプル。共通3冊 + ストアごとに異なる3冊で、デモの結果に差が出るようにしている */
public record SampleBooks(String isbn, String title, String author, int publishedYear) {

    private static final List<SampleBooks> COMMON = List.of(
            new SampleBooks("978-0321146533", "Test Driven Development: By Example", "Kent Beck", 2002),
            new SampleBooks("978-0134757599", "Refactoring", "Martin Fowler", 2018),
            new SampleBooks("978-0134685991", "Effective Java", "Joshua Bloch", 2018));

    public static final List<SampleBooks> RDB = concat(List.of(
            new SampleBooks("978-0321278654", "Extreme Programming Explained", "Kent Beck", 2004),
            new SampleBooks("978-0321127426", "Patterns of Enterprise Application Architecture", "Martin Fowler", 2002),
            new SampleBooks("978-0321349606", "Java Concurrency in Practice", "Brian Goetz", 2006)));

    public static final List<SampleBooks> MONGO = concat(List.of(
            new SampleBooks("978-1098151249", "Tidy First?", "Kent Beck", 2023),
            new SampleBooks("978-0321125217", "Domain-Driven Design", "Eric Evans", 2003),
            new SampleBooks("978-1491954461", "MongoDB: The Definitive Guide", "Shannon Bradshaw", 2019)));

    private static List<SampleBooks> concat(List<SampleBooks> own) {
        return Stream.concat(COMMON.stream(), own.stream()).toList();
    }
}
