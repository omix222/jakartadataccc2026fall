package demo.library.rdb;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.ServiceLoader;
import java.util.logging.Logger;

import javax.sql.DataSource;

/**
 * RDB 版: 発行される SQL を標準出力へ書き出す DataSource。Java 標準 API (JDBC) だけで実装。
 * server.xml の DefaultDataSource から使う。接続先は url / user / password プロパティで受け取る。
 */
public class LoggingDataSource implements DataSource {

    private String url;
    private String user;
    private String password;
    private PrintWriter logWriter;
    private int loginTimeout;

    public void setUrl(String url) { this.url = url; }
    public void setUser(String user) { this.user = user; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public Connection getConnection() throws SQLException {
        return getConnection(user, password);
    }

    @Override
    public Connection getConnection(String username, String pwd) throws SQLException {
        Properties props = new Properties();
        if (username != null) props.setProperty("user", username);
        if (pwd != null) props.setProperty("password", pwd);
        return SqlLogProxy.wrap(findDriver().connect(url, props));
    }

    /** 同じライブラリにある JDBC ドライバを ServiceLoader で探す */
    private Driver findDriver() throws SQLException {
        for (Driver driver : ServiceLoader.load(Driver.class, getClass().getClassLoader())) {
            if (driver.acceptsURL(url)) return driver;
        }
        throw new SQLException("No JDBC driver found for " + url);
    }

    @Override public PrintWriter getLogWriter() { return logWriter; }
    @Override public void setLogWriter(PrintWriter out) { this.logWriter = out; }
    @Override public void setLoginTimeout(int seconds) { this.loginTimeout = seconds; }
    @Override public int getLoginTimeout() { return loginTimeout; }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Not a wrapper for " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return iface.isInstance(this); }
}
