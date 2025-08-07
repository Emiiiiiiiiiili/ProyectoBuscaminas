package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.control.DialogPane;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Modality;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import model.Celda;
import model.TableroBuscaminas;
import persistence.PartidaService;
import persistence.PartidaDAO;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controlador principal del juego de buscaminas.
 * Maneja la interfaz de usuario y coordina la lógica del juego.
 * Sigue principios de Clean Code y SOLID.
 */
public class BuscaminasController {

    // Constantes del juego
    private static final int TAMANO_TABLERO = 20;
    private static final int TAMANO_BOTON = 25;
    private static final int TAMANO_FUENTE = 12;
    private static final int ESPACIADO_GRID = 1;
    
    // Atributos del modelo
    private TableroBuscaminas tableroLogico;
    private Button[][] botones;
    private boolean primerClic;
    private boolean juegoIniciado;
    
    // Elementos de la interfaz
    @FXML private GridPane gridTablero;
    @FXML private Label lblCierre;
    @FXML private Label lblMinasRestantes;
    @FXML private Label lblTiempo;
    @FXML private Button btnNuevoJuego;
    @FXML private Label lblEstado;
    @FXML private Button btnPista;
    @FXML private Button btnModoFacil;
    @FXML private Button btnGuardarPartida;
    @FXML private Button btnCargarPartidas;
    
    // Variables de tiempo
    private long tiempoInicio;
    private boolean cronometroActivo;
    
    // Variables para los modos de juego
    private boolean modoFacil = false;
    private int cantidadMinasOriginal = 60;
    
    // Variables para la base de datos
    private PartidaService partidaService;
    private Integer partidaId = null;
    private String nombreJugador = "Jugador";
    private boolean guardadoAutomatico = true;
    
    // ========== MÉTODOS DE EVENTOS FXML ==========
    
    @FXML
    void click(MouseEvent event) {
        cerrarAplicacion();
    }
    
    @FXML
    void enter(MouseEvent event) {
        aplicarEstiloHoverCierre();
    }
    
    @FXML
    void exited(MouseEvent event) {
        aplicarEstiloNormalCierre();
    }
    
    @FXML
    void nuevoJuego(ActionEvent event) {
        reiniciarJuego();
    }
    
    @FXML
    void mostrarPista(ActionEvent event) {
        mostrarPista();
    }
    
    @FXML
    void cambiarModoFacil(ActionEvent event) {
        cambiarModoFacil();
    }
    
    @FXML
    void guardarPartida(ActionEvent event) {
        guardarPartidaActual();
    }
    
    @FXML
    void cargarPartidas(ActionEvent event) {
        mostrarVentanaPartidasGuardadas();
    }
    

    
    @FXML
    void initialize() {
        inicializarModelos();
        inicializarServiciosBaseDatos();
        configurarGrid();
        configurarBotonNuevoJuego();
        crearBotonesTablero();
        iniciarCronometro();
    }
    
    // ========== MÉTODOS DE INICIALIZACIÓN ==========
    
    /**
     * Inicializa los modelos del juego.
     */
    private void inicializarModelos() {
        tableroLogico = new TableroBuscaminas();
        botones = new Button[TAMANO_TABLERO][TAMANO_TABLERO];
        primerClic = true;
        juegoIniciado = false;
    }
    
    /**
     * Inicializa los servicios de base de datos.
     */
    private void inicializarServiciosBaseDatos() {
        try {
            partidaService = new PartidaService();
            if (!partidaService.isDatabaseAvailable()) {
                mostrarAlerta("Advertencia", "La base de datos no está disponible. Las funcionalidades de guardado estarán deshabilitadas.");
                btnGuardarPartida.setDisable(true);
                btnCargarPartidas.setDisable(true);
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo inicializar la base de datos: " + e.getMessage());
            btnGuardarPartida.setDisable(true);
            btnCargarPartidas.setDisable(true);
        }
    }
    
    /**
     * Configura las propiedades del grid del tablero.
     */
    private void configurarGrid() {
        gridTablero.setHgap(ESPACIADO_GRID);
        gridTablero.setVgap(ESPACIADO_GRID);
        gridTablero.setAlignment(Pos.CENTER);
    }
    
    /**
     * Configura los efectos hover del botón Nuevo Juego.
     */
    private void configurarBotonNuevoJuego() {
        btnNuevoJuego.setStyle(EstilosUI.ESTILO_BOTON_NUEVO_JUEGO);
        
        btnNuevoJuego.setOnMouseEntered(e -> 
            btnNuevoJuego.setStyle(EstilosUI.ESTILO_BOTON_NUEVO_JUEGO_HOVER));
        
        btnNuevoJuego.setOnMouseExited(e -> 
            btnNuevoJuego.setStyle(EstilosUI.ESTILO_BOTON_NUEVO_JUEGO));
    }
    
    /**
     * Crea y configura todos los botones del tablero.
     */
    private void crearBotonesTablero() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                Button boton = crearBotonTablero(fila, columna);
                botones[fila][columna] = boton;
                gridTablero.add(boton, columna, fila);
            }
        }
    }
    
    /**
     * Crea un botón individual del tablero con sus propiedades y eventos.
     */
    private Button crearBotonTablero(int fila, int columna) {
        Button boton = new Button();
        configurarPropiedadesBoton(boton);
        configurarEstilosBoton(boton);
        configurarEventosBoton(boton, fila, columna);
        return boton;
    }
    
    /**
     * Configura las propiedades básicas de un botón.
     */
    private void configurarPropiedadesBoton(Button boton) {
        boton.setFont(Font.font("Arial", TAMANO_FUENTE));
        boton.setPrefSize(TAMANO_BOTON, TAMANO_BOTON);
        boton.setMinSize(TAMANO_BOTON, TAMANO_BOTON);
        boton.setMaxSize(TAMANO_BOTON, TAMANO_BOTON);
    }
    
    /**
     * Configura los estilos y efectos hover de un botón.
     */
    private void configurarEstilosBoton(Button boton) {
        boton.setStyle(EstilosUI.obtenerEstiloBotonBuscaminas());
        
        boton.setOnMouseEntered(e -> {
            if (!tableroLogico.isJuegoTerminado() || !boton.getText().equals("💣")) {
                boton.setStyle(EstilosUI.obtenerEstiloBotonBuscaminasHover());
            }
        });
        
        boton.setOnMouseExited(e -> {
            if (!boton.getText().equals("🚩") && !boton.getText().equals("💣")) {
                boton.setStyle(EstilosUI.obtenerEstiloBotonBuscaminas());
            } else if (boton.getText().equals("🚩")) {
                // Mantener el estilo de bandera cuando el mouse sale
                boton.setStyle(EstilosUI.obtenerEstiloBotonMarcado());
            }
        });
    }
    
    /**
     * Configura los eventos de clic de un botón.
     */
    private void configurarEventosBoton(Button boton, int fila, int columna) {
        boton.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                manejarClicIzquierdo(fila, columna);
            } else if (e.getButton() == MouseButton.SECONDARY) {
                manejarClicDerecho(fila, columna);
            }
        });
    }
    
    // ========== MÉTODOS DE LÓGICA DEL JUEGO ==========
    
    /**
     * Maneja el clic izquierdo (revelar celda).
     */
    private void manejarClicIzquierdo(int fila, int columna) {
        if (tableroLogico.isJuegoTerminado()) {
            return;
        }
        
        if (primerClic) {
            iniciarJuego(fila, columna);
        }
        
        if (tableroLogico.revelarCelda(fila, columna)) {
            // Actualizar todas las celdas que fueron reveladas por el algoritmo de inundación
            actualizarTodasLasCeldasReveladas();
            actualizarInterfaz();
            
            // Guardar automáticamente después de cada movimiento
            guardarAutomaticamente();
            
            if (tableroLogico.isJuegoTerminado()) {
                manejarFinJuego();
            }
        } else if (tableroLogico.getCelda(fila, columna) != null && 
                   tableroLogico.getCelda(fila, columna).esMina()) {
            revelarTodasLasMinas();
            manejarFinJuego();
        }
    }
    
    /**
     * Maneja el clic derecho (marcar celda).
     */
    private void manejarClicDerecho(int fila, int columna) {
        if (tableroLogico.isJuegoTerminado()) {
            return;
        }
        
        if (tableroLogico.marcarCelda(fila, columna)) {
            actualizarBotonMarcado(fila, columna);
            actualizarInterfaz();
            
            // Guardar automáticamente después de marcar/desmarcar
            guardarAutomaticamente();
        }
    }
    
    /**
     * Inicia el juego con el primer clic.
     */
    private void iniciarJuego(int fila, int columna) {
        tableroLogico.colocarMinas(fila, columna);
        primerClic = false;
        juegoIniciado = true;
        tiempoInicio = System.currentTimeMillis();
        cronometroActivo = true;
        lblEstado.setText("¡Juego iniciado!");
        
        // Crear nueva partida automáticamente al iniciar
        crearNuevaPartida();
    }
    
    /**
     * Actualiza un botón después de ser revelado.
     */
    private void actualizarBotonRevelado(int fila, int columna) {
        Button boton = botones[fila][columna];
        Celda celda = tableroLogico.getCelda(fila, columna);
        
        if (celda.esMina()) {
            mostrarImagenMina(boton);
        } else if (celda.tieneMinasAdyacentes()) {
            boton.setText(String.valueOf(celda.getMinasAdyacentes()));
            boton.setStyle(EstilosUI.obtenerEstiloBotonNumero(celda.getMinasAdyacentes()));
        } else {
            boton.setText("");
            boton.setStyle(EstilosUI.obtenerEstiloBotonRevelado());
        }
        
        boton.setDisable(true);
    }
    
    /**
     * Actualiza un botón después de ser marcado.
     */
    private void actualizarBotonMarcado(int fila, int columna) {
        Button boton = botones[fila][columna];
        Celda celda = tableroLogico.getCelda(fila, columna);
        
        if (celda.estaMarcada()) {
            // Usar imagen de banderita en lugar del emoji
            boton.setText("");
            boton.setStyle(EstilosUI.obtenerEstiloBotonMarcado());
            // Cargar y establecer la imagen de la banderita
            try {
                javafx.scene.image.Image imagenBanderita = new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/images/Banderita.png")
                );
                javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(imagenBanderita);
                imageView.setFitWidth(16);
                imageView.setFitHeight(16);
                boton.setGraphic(imageView);
            } catch (Exception e) {
                // Fallback al emoji si no se puede cargar la imagen
                boton.setText("🚩");
                boton.setGraphic(null);
            }
        } else {
            boton.setText("");
            boton.setGraphic(null);
            boton.setStyle(EstilosUI.obtenerEstiloBotonBuscaminas());
        }
    }
    
    /**
     * Actualiza todas las celdas que fueron reveladas por el algoritmo de inundación.
     */
    private void actualizarTodasLasCeldasReveladas() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                Celda celda = tableroLogico.getCelda(fila, columna);
                Button boton = botones[fila][columna];
                
                if (celda.estaRevelada() && !boton.isDisabled()) {
                    if (celda.esMina()) {
                        mostrarImagenMina(boton);
                    } else if (celda.tieneMinasAdyacentes()) {
                        boton.setText(String.valueOf(celda.getMinasAdyacentes()));
                        boton.setStyle(EstilosUI.obtenerEstiloBotonNumero(celda.getMinasAdyacentes()));
                    } else {
                        boton.setText("");
                        boton.setStyle(EstilosUI.obtenerEstiloBotonRevelado());
                    }
                    boton.setDisable(true);
                }
            }
        }
    }
    
    /**
     * Revela todas las minas al final del juego.
     */
    private void revelarTodasLasMinas() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                Celda celda = tableroLogico.getCelda(fila, columna);
                Button boton = botones[fila][columna];
                
                if (celda.esMina() && !celda.estaMarcada()) {
                    mostrarImagenMina(boton);
                    // Desactivar efectos hover para las minas
                    boton.setOnMouseEntered(null);
                    boton.setOnMouseExited(null);
                } else if (celda.estaRevelada() && !celda.esMina()) {
                    // Mostrar celdas reveladas que no son minas
                    if (celda.tieneMinasAdyacentes()) {
                        boton.setText(String.valueOf(celda.getMinasAdyacentes()));
                        boton.setStyle(EstilosUI.obtenerEstiloBotonNumero(celda.getMinasAdyacentes()));
                    } else {
                        boton.setText("");
                        boton.setStyle(EstilosUI.obtenerEstiloBotonRevelado());
                    }
                }
                boton.setDisable(true);
            }
        }
    }
    
    /**
     * Maneja el fin del juego.
     */
    private void manejarFinJuego() {
        cronometroActivo = false;
        
        // Pequeña pausa para que el usuario vea el resultado antes de la alerta
        Platform.runLater(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            if (tableroLogico.isJuegoGanado()) {
                mostrarAlerta("¡Victoria!", "¡Felicidades! Has ganado el juego.");
                lblEstado.setText("¡Victoria!");
               
            } else {
                mostrarAlerta("¡Game Over!", "Has perdido. ¡Inténtalo de nuevo!");
                lblEstado.setText("¡Perdiste!");
               
            }
        });
    }
    
    /**
     * Maneja el fin del juego sin alerta (alternativa).
     */
    private void manejarFinJuegoSinAlerta() {
        cronometroActivo = false;
        
        if (tableroLogico.isJuegoGanado()) {
            lblEstado.setText("¡Victoria! - Presiona 'Nuevo Juego' para continuar");
            lblEstado.setStyle("-fx-text-fill: #388E3C; -fx-font-size: 16px; -fx-font-weight: bold;");
        } else {
            lblEstado.setText("¡Game Over! - Presiona 'Nuevo Juego' para intentar de nuevo");
            lblEstado.setStyle("-fx-text-fill: #D32F2F; -fx-font-size: 16px; -fx-font-weight: bold;");
        }
    }
    
    // ========== MÉTODOS DE INTERFAZ ==========
    
    /**
     * Actualiza la interfaz con la información del juego.
     */
    private void actualizarInterfaz() {
        int minasRestantes = tableroLogico.getCantidadMinas() - tableroLogico.getMinasMarcadas();
        lblMinasRestantes.setText("Minas: " + minasRestantes);
    }
    
    /**
     * Inicia el cronómetro del juego.
     */
    private void iniciarCronometro() {
        Thread cronometro = new Thread(() -> {
            while (true) {
                if (cronometroActivo && juegoIniciado) {
                    long tiempoTranscurrido = (System.currentTimeMillis() - tiempoInicio) / 1000;
                    Platform.runLater(() -> lblTiempo.setText("Tiempo: " + tiempoTranscurrido + "s"));
                }
                
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        cronometro.setDaemon(true);
        cronometro.start();
    }
    
    /**
     * Muestra una alerta con el título y mensaje especificados.
     */
    private void mostrarAlerta(String titulo, String mensaje) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(titulo);
            alert.setHeaderText(null);
            alert.setContentText(mensaje);
            
            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.setStyle(EstilosUI.ESTILO_ALERTA);
            
            // Configurar para que aparezca en el centro y por encima de todo
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.initOwner(gridTablero.getScene().getWindow());
            
            alert.showAndWait();
        });
    }
    
    /**
     * Aplica el estilo hover al botón de cierre.
     */
    private void aplicarEstiloHoverCierre() {
        lblCierre.setStyle("-fx-text-fill:red;");
    }
    
    /**
     * Aplica el estilo normal al botón de cierre.
     */
    private void aplicarEstiloNormalCierre() {
        lblCierre.setStyle("-fx-text-fill:Black;");
    }
    
    /**
     * Cierra la aplicación.
     */
    private void cerrarAplicacion() {
        Platform.exit();
        System.exit(0);
    }
    
    // ========== MÉTODOS DE REINICIO ==========
    
    /**
     * Reinicia completamente el juego.
     */
    private void reiniciarJuego() {
        reiniciarModelos();
        reiniciarInterfaz();
        reiniciarBotones();
        iniciarCronometro();
        
        // Resetear variables de partida
        partidaId = null;
        nombreJugador = "Jugador";
        guardadoAutomatico = true;
    }
    
    /**
     * Reinicia los modelos del juego.
     */
    private void reiniciarModelos() {
        tableroLogico.reiniciar();
        primerClic = true;
        juegoIniciado = false;
        cronometroActivo = false;
    }
    
    /**
     * Reinicia la interfaz del juego.
     */
    private void reiniciarInterfaz() {
        lblEstado.setText("¡Preparado para jugar!");
        lblEstado.setStyle("-fx-text-fill: #212121; -fx-font-size: 16px; -fx-font-weight: bold;");
        lblMinasRestantes.setText("Minas: " + tableroLogico.getCantidadMinas());
        lblTiempo.setText("Tiempo: 0s");
        btnNuevoJuego.setText("😊");
    }
    
    /**
     * Reinicia los estilos de los botones.
     */
    private void reiniciarBotones() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                Button boton = botones[fila][columna];
                boton.setText("");
                boton.setGraphic(null);
                boton.setStyle(EstilosUI.obtenerEstiloBotonBuscaminas());
                boton.setDisable(false);
                configurarEstilosBoton(boton);
            }
        }
    }
    
    // ========== MÉTODOS DE AYUDA ==========
    
    /**
     * Muestra una pista al usuario cuando está atascado.
     */
    private void mostrarPista() {
        if (!juegoIniciado || tableroLogico.isJuegoTerminado()) {
            mostrarAlerta("Pista", "Debes iniciar el juego primero.");
            return;
        }
        
        // Buscar una celda segura para revelar
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                Celda celda = tableroLogico.getCelda(fila, columna);
                if (!celda.estaRevelada() && !celda.estaMarcada() && !celda.esMina()) {
                    // Revelar esta celda como pista
                    tableroLogico.revelarCelda(fila, columna);
                    actualizarTodasLasCeldasReveladas();
                    actualizarInterfaz();
                    mostrarAlerta("Pista", "¡He revelado una celda segura para ti!");
                    return;
                }
            }
        }
        
        mostrarAlerta("Pista", "No hay celdas seguras obvias. ¡Sigue intentando!");
    }
    
    /**
     * Cambia al modo fácil (menos minas).
     */
    private void cambiarModoFacil() {
        if (juegoIniciado && !tableroLogico.isJuegoTerminado()) {
            mostrarAlerta("Modo Fácil", "No puedes cambiar el modo durante el juego.");
            return;
        }
        
        modoFacil = !modoFacil;
        if (modoFacil) {
            cantidadMinasOriginal = 60;
            tableroLogico = new TableroBuscaminas(30); // 30 minas en lugar de 60
            btnModoFacil.setText("🌱 Fácil ✓");
            lblEstado.setText("Modo Fácil activado - 30 minas");
        } else {
            tableroLogico = new TableroBuscaminas(60); // Volver a 60 minas
            btnModoFacil.setText("🌱 Fácil");
            lblEstado.setText("Modo Normal - 60 minas");
        }
        
        reiniciarInterfaz();
    }
    
    /**
     * Muestra la imagen de mina en un botón.
     */
    private void mostrarImagenMina(Button boton) {
        boton.setText("");
        boton.setStyle(EstilosUI.obtenerEstiloBotonMina());
        // Cargar y establecer la imagen de la mina
        try {
            javafx.scene.image.Image imagenMina = new javafx.scene.image.Image(
                getClass().getResourceAsStream("/images/Mina.png")
            );
            javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(imagenMina);
            imageView.setFitWidth(16);
            imageView.setFitHeight(16);
            boton.setGraphic(imageView);
        } catch (Exception e) {
            // Fallback al emoji si no se puede cargar la imagen
            boton.setText("💣");
            boton.setGraphic(null);
        }
    }
    
    // ========== MÉTODOS DE BASE DE DATOS ==========
    
    /**
     * Guarda la partida actual en la base de datos.
     */
    private void guardarPartidaActual() {
        if (!juegoIniciado) {
            mostrarAlerta("Guardar Partida", "Debes iniciar el juego primero.");
            return;
        }
        
        try {
            if (partidaId == null) {
                // Crear nueva partida
                partidaId = partidaService.guardarPartida(nombreJugador, tableroLogico);
                mostrarAlerta("Partida Guardada", "Se ha creado una nueva partida con ID: " + partidaId);
            } else {
                // Actualizar partida existente
                partidaService.actualizarPartida(partidaId, tableroLogico);
                mostrarAlerta("Partida Actualizada", "Se ha actualizado la partida con ID: " + partidaId);
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo guardar la partida: " + e.getMessage());
        }
    }
    
    /**
     * Guarda automáticamente la partida después de cada movimiento.
     */
    private void guardarAutomaticamente() {
        if (guardadoAutomatico && juegoIniciado) {
            try {
                if (partidaId != null) {
                    // Actualizar partida existente
                    partidaService.actualizarPartida(partidaId, tableroLogico);
                } else if (primerClic == false) {
                    // Crear nueva partida si no existe una
                    partidaId = partidaService.guardarPartida(nombreJugador, tableroLogico);
                }
            } catch (Exception e) {
                // Silenciar errores de guardado automático para no interrumpir el juego
                System.err.println("Error en guardado automático: " + e.getMessage());
            }
        }
    }
    
    /**
     * Muestra un menú de selección de partidas guardadas.
     */
    private void mostrarVentanaPartidasGuardadas() {
        try {
            List<PartidaDAO.PartidaInfo> partidas = partidaService.obtenerPartidasGuardadas();
            
            if (partidas.isEmpty()) {
                mostrarAlerta("Partidas Guardadas", "No hay partidas guardadas.");
                return;
            }
            
            // Crear ventana modal personalizada
            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(gridTablero.getScene().getWindow());
            modalStage.setTitle("Partidas Guardadas");
            modalStage.setResizable(false);
            modalStage.setMinWidth(500);
            modalStage.setMinHeight(400);
            
            // Crear contenido de la ventana
            VBox content = new VBox(15);
            content.setPadding(new Insets(25));
            content.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-width: 1;");
            content.setAlignment(Pos.TOP_CENTER);
            
            // Título
            Label titleLabel = new Label("Partidas Guardadas");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");
            titleLabel.setAlignment(Pos.CENTER);
            
            // Subtítulo con instrucciones
            Label subtitleLabel = new Label("Haz clic en 'Cargar' para continuar una partida o 'Eliminar' para borrarla");
            subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666; -fx-font-style: italic;");
            subtitleLabel.setAlignment(Pos.CENTER);
            subtitleLabel.setWrapText(true);
            
            // Lista de partidas con scroll
            VBox partidasList = new VBox(5);
            partidasList.setStyle("-fx-background-color: #f9f9f9; -fx-padding: 10; -fx-border-color: #ddd; -fx-border-width: 1;");
            partidasList.setPrefHeight(250);
            partidasList.setMaxHeight(250);
            
            // ScrollPane para la lista de partidas
            javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane(partidasList);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
            scrollPane.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
            
            for (PartidaDAO.PartidaInfo partida : partidas) {
                HBox partidaItem = new HBox(15);
                partidaItem.setAlignment(Pos.CENTER_LEFT);
                partidaItem.setPadding(new Insets(12));
                partidaItem.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1; -fx-cursor: hand; -fx-background-radius: 5; -fx-border-radius: 5;");
                
                // Información de la partida
                VBox partidaInfo = new VBox(2);
                partidaInfo.setPrefWidth(300);
                
                // Marcar si es la partida actualmente cargada
                String indicadorActual = (this.partidaId != null && this.partidaId == partida.getId()) ? " (ACTUAL)" : "";
                
                Label nombreLabel = new Label("Partida " + partida.getId() + " - " + partida.getNombreJugador() + indicadorActual);
                nombreLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
                nombreLabel.setWrapText(true);
                
                Label estadoLabel = new Label("Estado: " + partida.getEstadoPartida());
                estadoLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
                
                Label progresoLabel = new Label("Progreso: " + partida.getCeldasReveladas() + "/400 celdas");
                progresoLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
                
                partidaInfo.getChildren().addAll(nombreLabel, estadoLabel, progresoLabel);
                
                // Contenedor para los botones
                HBox botonesContainer = new HBox(5);
                botonesContainer.setAlignment(Pos.CENTER_RIGHT);
                botonesContainer.setPrefWidth(150);
                
                // Botón cargar
                Button cargarBtn = new Button("Cargar");
                cargarBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-min-width: 60;");
                
                // Evento para cargar la partida
                cargarBtn.setOnAction(e -> {
                    cargarPartida(partida.getId());
                    modalStage.close();
                });
                
                // Botón eliminar
                Button eliminarBtn = new Button("Eliminar");
                eliminarBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-min-width: 60;");
                
                // Evento para eliminar la partida
                eliminarBtn.setOnAction(e -> {
                    eliminarPartida(partida.getId(), partidasList, partidaItem);
                });
                
                botonesContainer.getChildren().addAll(cargarBtn, eliminarBtn);
                partidaItem.getChildren().addAll(partidaInfo, botonesContainer);
                partidasList.getChildren().add(partidaItem);
            }
            
            // Botón cerrar
            Button cerrarBtn = new Button("Cerrar");
            cerrarBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-min-width: 100;");
            cerrarBtn.setOnAction(e -> modalStage.close());
            
            content.getChildren().addAll(titleLabel, subtitleLabel, scrollPane, cerrarBtn);
            
            // Crear escena y mostrar
            Scene scene = new Scene(content, 500, 450);
            modalStage.setScene(scene);
            modalStage.showAndWait();
            
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudieron cargar las partidas guardadas: " + e.getMessage());
        }
    }
    
    /**
     * Solicita el nombre del jugador para una nueva partida.
     */
    private String solicitarNombreJugador() {
        // Implementación simple - en una versión más avanzada podrías usar un diálogo
        return "Jugador_" + System.currentTimeMillis();
    }
    
    /**
     * Crea una nueva partida con el nombre del jugador.
     */
    private void crearNuevaPartida() {
        nombreJugador = solicitarNombreJugador();
        partidaId = null; // Resetear ID para nueva partida
        guardadoAutomatico = true;
    }
    
    /**
     * Carga una partida existente desde la base de datos.
     */
    private void cargarPartida(int id) {
        try {
            TableroBuscaminas tableroCargado = partidaService.cargarPartida(id);
            tableroLogico = tableroCargado;
            partidaId = id;
            
            // Actualizar la interfaz con el tablero cargado
            actualizarTodasLasCeldasReveladas();
            actualizarInterfaz();
            
            // Reiniciar el juego para que funcione correctamente con la partida cargada
            primerClic = false;
            juegoIniciado = true;
            cronometroActivo = true;
            
            mostrarAlerta("Partida Cargada", "Se ha cargado la partida con ID: " + id + ". Los cambios se guardarán automáticamente.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar la partida: " + e.getMessage());
        }
    }
    
    /**
     * Elimina una partida de la base de datos y actualiza la interfaz.
     * @param partidaId ID de la partida a eliminar
     * @param partidasList contenedor de la lista de partidas
     * @param partidaItem elemento de la interfaz a eliminar
     */
    private void eliminarPartida(int partidaId, VBox partidasList, HBox partidaItem) {
        try {
            // Mostrar confirmación antes de eliminar
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar Eliminación");
            confirmacion.setHeaderText(null);
            
            String mensajeConfirmacion;
            if (this.partidaId != null && this.partidaId == partidaId) {
                mensajeConfirmacion = "¿Estás seguro de que quieres eliminar esta partida? Está actualmente cargada y se perderá el progreso.";
            } else {
                mensajeConfirmacion = "¿Estás seguro de que quieres eliminar esta partida? Esta acción no se puede deshacer.";
            }
            
            confirmacion.setContentText(mensajeConfirmacion);
            
            // Configurar para que aparezca por encima de la ventana modal
            confirmacion.initModality(Modality.APPLICATION_MODAL);
            confirmacion.initOwner(gridTablero.getScene().getWindow());
            
            DialogPane dialogPane = confirmacion.getDialogPane();
            dialogPane.setStyle(EstilosUI.ESTILO_ALERTA);
            
            Optional<ButtonType> resultado = confirmacion.showAndWait();
            
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                // Eliminar de la base de datos
                partidaService.eliminarPartida(partidaId);
                
                // Eliminar de la interfaz
                partidasList.getChildren().remove(partidaItem);
                
                // Si la partida eliminada es la que está cargada actualmente, resetear
                if (this.partidaId != null && this.partidaId == partidaId) {
                    this.partidaId = null;
                    reiniciarJuego();
                }
                
                mostrarAlerta("Partida Eliminada", "La partida ha sido eliminada exitosamente.");
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo eliminar la partida: " + e.getMessage());
        }
    }
    

} 