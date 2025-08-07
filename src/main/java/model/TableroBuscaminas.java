package model;

import java.util.Random;
import java.util.Stack;

/**
 * Maneja la lógica del tablero de buscaminas.
 * Sigue el principio de responsabilidad única (SRP) y abierto/cerrado (OCP) de SOLID.
 */
public class TableroBuscaminas {
    private static final int TAMANO_TABLERO = 20;
    private static final int CANTIDAD_MINAS_DEFAULT = 60; // 15% del tablero
    
    private Celda[][] tablero;
    private boolean juegoTerminado;
    private boolean juegoGanado;
    private int celdasReveladas;
    private int minasMarcadas;
    private int cantidadMinas;
    
    // ========== CONSTRUCTORES ==========
    /**
     * CONSTRUCTOR por defecto que crea un tablero con 60 minas.
     * Inicializa el tablero con la cantidad estándar de minas.
     */
    public TableroBuscaminas() {
        this(CANTIDAD_MINAS_DEFAULT);
    }
    
    /**
     * CONSTRUCTOR parametrizado que permite especificar la cantidad de minas.
     * @param cantidadMinas número de minas que tendrá el tablero
     */
    public TableroBuscaminas(int cantidadMinas) {
        this.cantidadMinas = cantidadMinas;
        this.tablero = new Celda[TAMANO_TABLERO][TAMANO_TABLERO];
        inicializarTablero();
    }
    
    // ========== MÉTODOS PRIVADOS ==========
    /**
     * Inicializa el tablero con celdas vacías.
     */
    private void inicializarTablero() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                tablero[fila][columna] = new Celda();
            }
        }
    }
    
    /**
     * Coloca las minas en posiciones aleatorias del tablero.
     */
    public void colocarMinas(int filaPrimerClic, int columnaPrimerClic) {
        Random random = new Random();
        int minasColocadas = 0;
        
        while (minasColocadas < cantidadMinas) {
            int fila = random.nextInt(TAMANO_TABLERO);
            int columna = random.nextInt(TAMANO_TABLERO);
            
            // Evitar colocar mina en la primera celda clickeada
            if (!tablero[fila][columna].esMina() && 
                (fila != filaPrimerClic || columna != columnaPrimerClic)) {
                tablero[fila][columna].establecerComoMina();
                minasColocadas++;
            }
        }
        
        calcularMinasAdyacentes();
    }
    
    /**
     * Calcula el número de minas adyacentes para cada celda.
     */
    private void calcularMinasAdyacentes() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                if (!tablero[fila][columna].esMina()) {
                    int minasAdyacentes = contarMinasAdyacentes(fila, columna);
                    for (int i = 0; i < minasAdyacentes; i++) {
                        tablero[fila][columna].incrementarMinasAdyacentes();
                    }
                }
            }
        }
    }
    
    /**
     * Cuenta las minas en las celdas adyacentes.
     */
    private int contarMinasAdyacentes(int fila, int columna) {
        int contador = 0;
        
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                int nuevaFila = fila + df;
                int nuevaColumna = columna + dc;
                
                if (esPosicionValida(nuevaFila, nuevaColumna) && 
                    tablero[nuevaFila][nuevaColumna].esMina()) {
                    contador++;
                }
            }
        }
        
        return contador;
    }
    
    /**
     * Verifica si una posición está dentro de los límites del tablero.
     */
    private boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < TAMANO_TABLERO && 
               columna >= 0 && columna < TAMANO_TABLERO;
    }
    
    /**
     * Revela una celda y sus adyacentes si es necesario.
     */
    public boolean revelarCelda(int fila, int columna) {
        if (!esPosicionValida(fila, columna) || 
            tablero[fila][columna].estaRevelada() || 
            tablero[fila][columna].estaMarcada()) {
            return false;
        }
        
        Celda celda = tablero[fila][columna];
        celda.revelar();
        celdasReveladas++;
        
        if (celda.esMina()) {
            juegoTerminado = true;
            return false;
        }
        
        if (celda.esVacia()) {
            revelarCeldasAdyacentes(fila, columna);
        }
        
        verificarVictoria();
        return true;
    }
    
    /**
     * Revela las celdas adyacentes usando algoritmo de inundación.
     */
    private void revelarCeldasAdyacentes(int fila, int columna) {
        Stack<int[]> pila = new Stack<>();
        pila.push(new int[]{fila, columna});
        
        while (!pila.isEmpty()) {
            int[] posicion = pila.pop();
            int f = posicion[0];
            int c = posicion[1];
            
            for (int df = -1; df <= 1; df++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nuevaFila = f + df;
                    int nuevaColumna = c + dc;
                    
                    if (esPosicionValida(nuevaFila, nuevaColumna)) {
                        Celda celdaAdyacente = tablero[nuevaFila][nuevaColumna];
                        
                        if (!celdaAdyacente.estaRevelada() && !celdaAdyacente.estaMarcada()) {
                            celdaAdyacente.revelar();
                            celdasReveladas++;
                            
                            if (celdaAdyacente.esVacia()) {
                                pila.push(new int[]{nuevaFila, nuevaColumna});
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Marca o desmarca una celda.
     */
    public boolean marcarCelda(int fila, int columna) {
        if (!esPosicionValida(fila, columna) || tablero[fila][columna].estaRevelada()) {
            return false;
        }
        
        Celda celda = tablero[fila][columna];
        boolean estabaMarcada = celda.estaMarcada();
        celda.alternarMarcado();
        
        if (estabaMarcada) {
            minasMarcadas--;
        } else {
            minasMarcadas++;
        }
        
        verificarVictoria();
        return true;
    }
    
    /**
     * Verifica si el jugador ha ganado el juego.
     */
    private void verificarVictoria() {
        int celdasSeguras = TAMANO_TABLERO * TAMANO_TABLERO - cantidadMinas;
        if (celdasReveladas == celdasSeguras) {
            juegoGanado = true;
            juegoTerminado = true;
        }
    }
    
    /**
     * Reinicia el juego.
     */
    public void reiniciar() {
        for (int fila = 0; fila < TAMANO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMANO_TABLERO; columna++) {
                tablero[fila][columna].reiniciar();
            }
        }
        
        juegoTerminado = false;
        juegoGanado = false;
        celdasReveladas = 0;
        minasMarcadas = 0;
    }
    
    // ========== GETTERS ==========
    /**
     * GETTER: Obtiene una celda específica del tablero.
     * @param fila posición de la fila
     * @param columna posición de la columna
     * @return la celda en la posición especificada, o null si la posición no es válida
     */
    public Celda getCelda(int fila, int columna) {
        return esPosicionValida(fila, columna) ? tablero[fila][columna] : null;
    }
    
    /**
     * GETTER: Obtiene el tamaño del tablero.
     * @return el tamaño del tablero (20x20)
     */
    public int getTamano() {
        return TAMANO_TABLERO;
    }
    
    /**
     * GETTER: Obtiene la cantidad total de minas en el tablero.
     * @return número de minas colocadas en el tablero
     */
    public int getCantidadMinas() {
        return cantidadMinas;
    }
    
    /**
     * GETTER: Verifica si el juego ha terminado.
     * @return true si el juego terminó (victoria o derrota), false en caso contrario
     */
    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }
    
    /**
     * GETTER: Verifica si el jugador ganó el juego.
     * @return true si el jugador ganó, false en caso contrario
     */
    public boolean isJuegoGanado() {
        return juegoGanado;
    }
    
    /**
     * GETTER: Obtiene el número de celdas reveladas.
     * @return cantidad de celdas que han sido descubiertas
     */
    public int getCeldasReveladas() {
        return celdasReveladas;
    }
    
    /**
     * GETTER: Obtiene el número de minas marcadas por el jugador.
     * @return cantidad de minas que el jugador ha marcado con banderas
     */
    public int getMinasMarcadas() {
        return minasMarcadas;
    }
} 