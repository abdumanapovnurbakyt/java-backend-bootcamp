package org.example.week2.day9;

import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("org.example.week2.day9")
public class AppConfig {

    @Bean
    public DataSource dataSource() {
        String password = System.getenv("DB_PASSWORD");

        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl("jdbc:postgresql://localhost:5432/booking");
        ds.setUser("postgres");
        ds.setPassword(password);
        return ds;
    }
}