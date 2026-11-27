package demo.library.rdb;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** JDBC の Connection / Statement を動的プロキシで包み、実行される SQL とバインド値を標準出力へ出す */
final class SqlLogProxy {

    /** SQL を実行(またはバッチに積む)メソッド */
    private static final Set<String> EXECUTE = Set.of(
            "execute", "executeQuery", "executeUpdate", "executeLargeUpdate", "addBatch");

    private SqlLogProxy() {
    }

    static Connection wrap(Connection target) {
        return proxy(Connection.class, (p, m, args) -> {
            Object result = invoke(target, m, args);
            if (result instanceof PreparedStatement ps && args[0] instanceof String sql) {
                return prepared(m.getReturnType(), ps, sql);
            }
            if (result instanceof Statement st) {
                return statement(m.getReturnType(), st);
            }
            return result;
        });
    }

    /** createStatement で作られた Statement: execute*(sql) の引数を出力する */
    private static Object statement(Class<?> type, Statement target) {
        return proxy(type, (p, m, args) -> {
            if (EXECUTE.contains(m.getName()) && args != null && args[0] instanceof String sql) {
                log(sql, Map.of());
            }
            return invoke(target, m, args);
        });
    }

    /** prepareStatement / prepareCall で作られた Statement: setXxx の値を覚えておき、実行時に SQL と一緒に出力する */
    private static Object prepared(Class<?> type, PreparedStatement target, String sql) {
        Map<Integer, Object> params = new TreeMap<>();
        return proxy(type, (p, m, args) -> {
            String name = m.getName();
            if (name.startsWith("set") && args != null && args.length >= 2 && args[0] instanceof Integer index) {
                params.put(index, name.equals("setNull") ? null : args[1]);
            } else if (name.equals("clearParameters")) {
                params.clear();
            } else if (EXECUTE.contains(name) && args == null) {
                log(sql, params);
            }
            return invoke(target, m, args);
        });
    }

    private static void log(String sql, Map<Integer, Object> params) {
        String values = params.values().stream()
                .map(v -> v instanceof String s ? "'" + s + "'" : String.valueOf(v))
                .collect(Collectors.joining(", ", " [", "]"));
        System.out.println("[SQL] " + sql + (params.isEmpty() ? "" : values));
    }

    private static Object invoke(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(
                SqlLogProxy.class.getClassLoader(), new Class<?>[] { type }, handler));
    }
}
