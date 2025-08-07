package model;

/**
 * Representa una celda individual del tablero de buscaminas.
 * Sigue el principio de responsabilidad única (SRP) de SOLID.
 */
public class Celda {
    private boolean esaMina;
    private boolean estaRevelada;
    private boolean estaMarcada;
    private int minasAdyacentes;
    
    // ========== CONSTRUCTOR ==========
    /**
     * Constructor por defecto que inicializa una celda vacía.
     * Establece todos los valores en su estado inicial.
     */
    public Celda() {
        this.esaMina = false;
        this.estaRevelada = false;
        this.estaMarcada = false;
        this.minasAdyacentes = 0;
    }
    
    // ========== GETTERS ==========
    /**
     * GETTER: Verifica si la celda contiene una mina.
     * @return true si la celda es una mina, false en caso contrario
     */
    public boolean esMina() {
        return esaMina;
    }
    
    /**
     * GETTER: Verifica si la celda ha sido revelada.
     * @return true si la celda está revelada, false en caso contrario
     */
    public boolean estaRevelada() {
        return estaRevelada;
    }
    
    /**
     * GETTER: Verifica si la celda está marcada con una bandera.
     * @return true si la celda está marcada, false en caso contrario
     */
    public boolean estaMarcada() {
        return estaMarcada;
    }
    
    /**
     * GETTER: Obtiene el número de minas adyacentes a esta celda.
     * @return número de minas en las celdas vecinas
     */
    public int getMinasAdyacentes() {
        return minasAdyacentes;
    }
    
    // ========== SETTERS ==========
    /**
     * SETTER: Establece esta celda como una mina.
     * Cambia el estado de la celda para indicar que contiene una mina.
     */
    public void establecerComoMina() {
        this.esaMina = true;
    }
    
    /**
     * SETTER: Marca la celda como revelada.
     * Cambia el estado de la celda para indicar que ha sido descubierta.
     */
    public void revelar() {
        this.estaRevelada = true;
    }
    
    /**
     * SETTER: Alterna el estado de marcado de la celda.
     * Si está marcada, la desmarca; si no está marcada, la marca.
     */
    public void alternarMarcado() {
        this.estaMarcada = !this.estaMarcada;
    }
    
    /**
     * SETTER: Incrementa el contador de minas adyacentes.
     * Se usa durante la inicialización del tablero para calcular las minas vecinas.
     */
    public void incrementarMinasAdyacentes() {
        this.minasAdyacentes++;
    }
    
    // ========== MÉTODOS DE UTILIDAD ==========
    /**
     * Verifica si la celda está vacía (sin mina y sin minas adyacentes).
     * @return true si la celda es segura y no tiene minas vecinas
     */
    public boolean esVacia() {
        return !esaMina && minasAdyacentes == 0;
    }
    
    /**
     * Verifica si la celda tiene minas adyacentes.
     * @return true si la celda no es mina pero tiene minas vecinas
     */
    public boolean tieneMinasAdyacentes() {
        return !esaMina && minasAdyacentes > 0;
    }
    
    /**
     * SETTER: Reinicia la celda a su estado inicial.
     * Restablece todos los valores a false/0.
     */
    public void reiniciar() {
        this.esaMina = false;
        this.estaRevelada = false;
        this.estaMarcada = false;
        this.minasAdyacentes = 0;
    }
} 