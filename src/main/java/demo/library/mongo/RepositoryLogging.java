package demo.library.mongo;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.annotation.Priority;
import jakarta.data.repository.Query;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Default;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.interceptor.Interceptor;

/**
 * MongoDB 版: リポジトリの呼び出し(メソッド名・引数・JDQL)を標準出力へ書き出す。標準 API (CDI + 動的プロキシ) だけで実装。
 * プロバイダが生成した MongoBookRepository を包み、@Alternative として注入させる。
 */
@ApplicationScoped
public class RepositoryLogging {

    @Produces
    @Alternative
    @Priority(Interceptor.Priority.APPLICATION)
    @ApplicationScoped
    MongoBookRepository loggingRepository(BeanManager beanManager) {
        MongoBookRepository target = findProviderRepository(beanManager);
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() != Object.class) log(method, args);
            return invoke(target, method, args);
        };
        return (MongoBookRepository) Proxy.newProxyInstance(
                MongoBookRepository.class.getClassLoader(), new Class<?>[] { MongoBookRepository.class }, handler);
    }

    /** Jakarta Data プロバイダが登録した(このクラス以外の) MongoBookRepository を探す */
    private static MongoBookRepository findProviderRepository(BeanManager beanManager) {
        Bean<?> bean = beanManager.getBeans(MongoBookRepository.class, Default.Literal.INSTANCE).stream()
                .filter(b -> !b.isAlternative())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No provider implementation of MongoBookRepository"));
        return (MongoBookRepository) beanManager.getReference(
                bean, MongoBookRepository.class, beanManager.createCreationalContext(bean));
    }

    private static void log(Method method, Object[] args) {
        List<Object> values = args == null ? List.of() : Arrays.asList(args);
        Query query = method.getAnnotation(Query.class);
        System.out.println("[Repository] " + method.getName() + " " + format(values)
                + (query == null ? "" : " " + query.value()));
    }

    private static String format(Object value) {
        return switch (value) {
            case String s -> "'" + s + "'";
            case Book b -> "Book" + format(Arrays.asList(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublishedYear()));
            case List<?> list -> list.stream().map(RepositoryLogging::format).collect(Collectors.joining(", ", "[", "]"));
            case null, default -> String.valueOf(value);
        };
    }

    private static Object invoke(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
