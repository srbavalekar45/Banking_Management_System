package bank.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class Db {
    private final String url, user, password;

    public Db(String url, String user, String password) {
        this.url = url; this.user = user; this.password = password;
    }

    public static Db fromFile(Path file) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        return new Db(p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Creates the tables if they do not exist. */
    public void initSchema(Path schema) throws IOException, SQLException {
        try (Connection c = open(); Statement s = c.createStatement()) {
            for (String sql : Files.readString(schema).split(";"))
                if (!sql.isBlank()) s.execute(sql);
        }
    }
}
