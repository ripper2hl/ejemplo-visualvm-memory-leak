package com.perales.visualvm;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class DemoVisualVmApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoVisualVmApplication.class, args);
    }

    /**
     * Inicializa el pool de HikariCP al arrancar para que sus MBeans
     * (com.zaxxer.hikari) aparezcan de inmediato en la pestaña MBeans de VisualVM.
     */
    @Bean
    CommandLineRunner inicializarPoolHikari(JdbcTemplate jdbcTemplate) {
        return args -> jdbcTemplate.queryForObject("SELECT 1", Integer.class);
    }
}
