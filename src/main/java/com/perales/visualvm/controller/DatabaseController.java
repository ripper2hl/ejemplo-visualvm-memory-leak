package com.perales.visualvm.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Endpoints auxiliares para observar en tiempo real las métricas del pool de conexiones
 * HikariCP (ActiveConnections, IdleConnections, ThreadsAwaitingConnection) desde
 * la pestaña MBeans de VisualVM.
 */
@RestController
@RequestMapping("/db")
public class DatabaseController {

    private final DataSource dataSource;

    public DatabaseController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/consulta")
    public String consultaRapida() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return "Consulta ejecutada correctamente contra H2 (resultado=" + resultSet.getInt(1) + ")";
        }
    }

    @GetMapping("/lenta")
    public String consultaLenta(@RequestParam(defaultValue = "5") int segundos) throws SQLException, InterruptedException {
        int espera = Math.max(1, Math.min(segundos, 30));
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            Thread.sleep(espera * 1000L);
            return "Conexión retenida durante " + espera + " segundos y liberada correctamente";
        }
    }
}
