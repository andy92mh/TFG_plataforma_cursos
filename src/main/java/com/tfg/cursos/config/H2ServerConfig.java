package com.tfg.cursos.config;

import org.h2.tools.Server;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.SQLException;

/**
 * Servidor TCP de H2 para conectar desde IntelliJ. Se puede desactivar con
 * app.h2.tcp.enabled=false (lo hacen las pruebas para no chocar con el puerto).
 */
@Configuration
@ConditionalOnProperty(name = "app.h2.tcp.enabled", havingValue = "true", matchIfMissing = true)
public class H2ServerConfig {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public Server h2TcpServer() throws SQLException {
        return Server.createTcpServer(
                "-tcp",
                "-tcpPort", "9092"
        );
    }
}
