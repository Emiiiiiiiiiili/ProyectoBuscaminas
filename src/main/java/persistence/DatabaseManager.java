package persistence;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Clase para manejar las conexiones a la base de datos MySQL.
 * Utiliza HikariCP para el pool de conexiones siguiendo principios SOLID.
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static DatabaseManager instance;
    private HikariDataSource dataSource;
    
    // Configuración de la base de datos
    private static final String DB_URL = "jdbc:mysql://localhost:3306/buscaminas_db";
    private static final String DB_USER = "buscaminas_user";
    private static final String DB_PASSWORD = "buscaminas123";
    private static final int MAX_POOL_SIZE = 10;
    
    /**
     * Constructor privado para implementar Singleton.
     */
    private DatabaseManager() {
        initializeDataSource();
    }
    
    /**
     * Obtiene la instancia única de DatabaseManager (Singleton).
     * @return instancia de DatabaseManager
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * Inicializa el pool de conexiones HikariCP.
     */
    private void initializeDataSource() {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(DB_URL);
            config.setUsername(DB_USER);
            config.setPassword(DB_PASSWORD);
            config.setMaximumPoolSize(MAX_POOL_SIZE);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            
            dataSource = new HikariDataSource(config);
            logger.info("Pool de conexiones inicializado correctamente");
        } catch (Exception e) {
            logger.error("Error al inicializar el pool de conexiones: {}", e.getMessage());
            throw new RuntimeException("No se pudo inicializar la base de datos", e);
        }
    }
    
    /**
     * Obtiene una conexión del pool.
     * @return Connection objeto de conexión
     * @throws SQLException si hay error al obtener la conexión
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource no inicializado");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Cierra el pool de conexiones.
     */
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Pool de conexiones cerrado");
        }
    }
    
    /**
     * Verifica si la base de datos está disponible.
     * @return true si la conexión es exitosa, false en caso contrario
     */
    public boolean isDatabaseAvailable() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            logger.error("Error al verificar la disponibilidad de la base de datos: {}", e.getMessage());
            return false;
        }
    }
} 