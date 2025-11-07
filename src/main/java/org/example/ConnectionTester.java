package org.example;

import org.example.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ConnectionTester implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConnectionTester.class);

    // Inyectamos el Repositorio en lugar del DataSource
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void run(String... args) throws Exception {
        LOGGER.info("=================================================");
        LOGGER.info("== PROBANDO CONEXIÓN Y CONFIGURACIÓN DE JPA... ==");
        LOGGER.info("=================================================");

        try {
            // Hacemos una operación real en la base de datos, como contar registros.
            long count = usuarioRepository.count();
            LOGGER.info("✅ ¡CONEXIÓN Y JPA CONFIGURADOS CORRECTAMENTE!");
            LOGGER.info("   -> Se encontraron {} registros en la tabla 'usuarios'.", count);
        } catch (Exception e) {
            LOGGER.error("❌ ERROR AL CONECTAR O CONSULTAR LA BASE DE DATOS:", e);
        }

        LOGGER.info("=================================================");
    }
}