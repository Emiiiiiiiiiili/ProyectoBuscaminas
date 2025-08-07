package persistence;

import model.TableroBuscaminas;

import java.sql.SQLException;
import java.util.List;

/**
 * Servicio para manejar las operaciones de partidas.
 * Actúa como capa intermedia entre el controlador y la base de datos.
 * Sigue el principio de responsabilidad única (SRP) de SOLID.
 */
public class PartidaService {
    private final PartidaDAO partidaDAO;
    
    /**
     * Constructor que inicializa el DAO.
     */
    public PartidaService() {
        this.partidaDAO = new PartidaDAO();
    }
    
    /**
     * Guarda una nueva partida en la base de datos.
     * @param nombreJugador nombre del jugador
     * @param tablero tablero actual del juego
     * @return ID de la partida creada
     * @throws RuntimeException si hay error en la base de datos
     */
    public int guardarPartida(String nombreJugador, TableroBuscaminas tablero) {
        try {
            return partidaDAO.guardarPartida(nombreJugador, tablero);
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la partida: " + e.getMessage(), e);
        }
    }
    
    /**
     * Actualiza el estado de una partida existente.
     * @param partidaId ID de la partida a actualizar
     * @param tablero tablero actual del juego
     * @throws RuntimeException si hay error en la base de datos
     */
    public void actualizarPartida(int partidaId, TableroBuscaminas tablero) {
        try {
            partidaDAO.actualizarPartida(partidaId, tablero);
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la partida: " + e.getMessage(), e);
        }
    }
    
    /**
     * Carga una partida desde la base de datos.
     * @param partidaId ID de la partida a cargar
     * @return TableroBuscaminas con el estado guardado
     * @throws RuntimeException si hay error en la base de datos
     */
    public TableroBuscaminas cargarPartida(int partidaId) {
        try {
            return partidaDAO.cargarPartida(partidaId);
        } catch (SQLException e) {
            throw new RuntimeException("Error al cargar la partida: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtiene la lista de partidas guardadas.
     * @return Lista de información de partidas
     * @throws RuntimeException si hay error en la base de datos
     */
    public List<PartidaDAO.PartidaInfo> obtenerPartidasGuardadas() {
        try {
            return partidaDAO.obtenerPartidasGuardadas();
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener las partidas guardadas: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina una partida de la base de datos.
     * @param partidaId ID de la partida a eliminar
     * @throws RuntimeException si hay error en la base de datos
     */
    public void eliminarPartida(int partidaId) {
        try {
            partidaDAO.eliminarPartida(partidaId);
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar la partida: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verifica si la base de datos está disponible.
     * @return true si la base de datos está disponible, false en caso contrario
     */
    public boolean isDatabaseAvailable() {
        return DatabaseManager.getInstance().isDatabaseAvailable();
    }
} 