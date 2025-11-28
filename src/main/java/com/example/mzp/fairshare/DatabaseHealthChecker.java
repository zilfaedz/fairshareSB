package com.example.mzp.fairshare;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class DatabaseHealthChecker {
    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthChecker.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthChecker(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @PostConstruct
    public void checkDatabase() {
        try (Connection c = dataSource.getConnection()) {
            log.info("Connected to database: {}", c.getMetaData().getURL());
            try (ResultSet rs = c.getMetaData().getTables(c.getCatalog(), null, "%", new String[]{"TABLE"})) {
                int count = 0;
                while (rs.next()) {
                    String t = rs.getString("TABLE_NAME");
                    log.debug("Found table: {}", t);
                    count++;
                }
                if (count == 0) {
                    log.warn("No tables found in database - please verify schema and that the db user has permissions to create/alter tables");
                } else {
                    log.info("Found {} table(s) in the configured DB", count);
                }
            }

            // A simple sample query against users (safe: returns empty list if no data)
            try {
                int num = jdbcTemplate.queryForObject("select count(*) from users", Integer.class);
                log.info("Users table row count: {}", num);
            } catch (Exception ex) {
                log.warn("Could not query 'users' table: {}", ex.getMessage());
            }
        } catch (SQLException ex) {
            log.error("Unable to open database connection - please verify your DB URL/username/password and that the DB server is running: {}", ex.getMessage());
        }
    }
}
