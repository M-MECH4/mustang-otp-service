package com.mustang.otp.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URISyntaxException;

@Configuration
public class DataSourceConfig {

    private static final Logger logger = LoggerFactory.getLogger(DataSourceConfig.class);

    @Value("${DATABASE_URL:}")
    private String databaseUrl;

    @Value("${SPRING_DATASOURCE_URL:}")
    private String springDatasourceUrl;

    @Value("${SPRING_DATASOURCE_USERNAME:postgres}")
    private String springDatasourceUsername;

    @Value("${SPRING_DATASOURCE_PASSWORD:postgres}")
    private String springDatasourcePassword;

    @Bean
    @Primary
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();

        if (databaseUrl != null && !databaseUrl.isBlank()) {
            logger.info("Configuring DataSource from Heroku DATABASE_URL");
            try {
                String cleanUrl = databaseUrl;
                if (cleanUrl.startsWith("postgres://")) {
                    cleanUrl = "postgresql://" + cleanUrl.substring("postgres://".length());
                }

                URI dbUri = new URI(cleanUrl);
                String username = "";
                String password = "";
                if (dbUri.getUserInfo() != null) {
                    String[] userInfo = dbUri.getUserInfo().split(":", 2);
                    username = userInfo[0];
                    if (userInfo.length > 1) {
                        password = userInfo[1];
                    }
                }

                int port = dbUri.getPort() != -1 ? dbUri.getPort() : 5432;
                String host = dbUri.getHost();
                String path = dbUri.getPath();

                String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + path;
                if (!jdbcUrl.contains("sslmode")) {
                    jdbcUrl += "?sslmode=require";
                }

                config.setJdbcUrl(jdbcUrl);
                config.setUsername(username);
                config.setPassword(password);
                config.setDriverClassName("org.postgresql.Driver");

                logger.info("Configured JDBC URL for Heroku PostgreSQL: host={}, port={}, db={}", host, port, path);
            } catch (URISyntaxException e) {
                logger.error("Failed to parse DATABASE_URL: {}", e.getMessage(), e);
                throw new RuntimeException("Invalid DATABASE_URL", e);
            }
        } else {
            logger.info("Configuring DataSource from standard properties");
            config.setJdbcUrl(springDatasourceUrl.isEmpty() ? "jdbc:postgresql://localhost:5432/mustang_otp" : springDatasourceUrl);
            config.setUsername(springDatasourceUsername);
            config.setPassword(springDatasourcePassword);
            config.setDriverClassName("org.postgresql.Driver");
        }

        config.setMaximumPoolSize(10);
        return new HikariDataSource(config);
    }
}
