package org.example.config; // <-- CORRECCIÓN #2: Paquete correcto

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Slf4j
@EnableTransactionManagement
@EnableJpaRepositories(
        entityManagerFactoryRef = "dbEntityManagerFactory",
        transactionManagerRef = "dbTransactionManager",
        basePackages = {"org.example.repository"} // Asegúrate que este sea tu paquete principal
)
public class DataSourceConfig {

    @Value("${spring.primary.datasource.username}")
    private String usuarioDB;
    @Value("${spring.primary.datasource.password}")
    private String passwordDB;
    @Value("${spring.primary.datasource.url}")
    private String urlDB;
    @Value("${db-connection-maxidle}")
    private Integer maxIdle;
    @Value("${db-connection-minidle}")
    private Integer minIdle;
    @Value("${db-connection-active}")
    private Integer active;

    @Bean(name = "dbDataSource")
    public DataSource dbDataSource() {
        HikariConfig config = new HikariConfig();
        try {
            config.setJdbcUrl(urlDB);
            config.setUsername(usuarioDB);
            config.setPassword(passwordDB);
            config.setMaximumPoolSize(active);
            config.setMinimumIdle(minIdle);
            config.setIdleTimeout(600000); // 10 minutos
            // <-- CORRECCIÓN #1: La llave de cierre del 'try' va aquí
        } catch (Exception e) {
            log.error("Ha ocurrido un error al crear la conexion a sacDataSource, a causa de: {}", e.getMessage());
            // Es mejor lanzar una excepción para que la aplicación no inicie si la BD falla
            throw new RuntimeException("Error al configurar el DataSource", e);
        }
        return new HikariDataSource(config);
    }

    @Primary
    @Bean(name = "dbEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean dbEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dbDataSource());
        em.setPackagesToScan("org.example.entity"); // Paquete donde están tus @Entity
        em.setPersistenceUnitName("application");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.show-sql", "true"); // Lo cambié a 'true' para que veas las consultas SQL al probar
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        em.setJpaPropertyMap(properties);

        return em;
    }

    @Primary
    @Bean(name = "dbTransactionManager")
    public PlatformTransactionManager dbTransactionManager(@Qualifier("dbEntityManagerFactory") EntityManagerFactory dbEntityManagerFactory) {
        return new JpaTransactionManager(dbEntityManagerFactory);
    }
}