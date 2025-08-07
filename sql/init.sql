-- Script de inicialización para la base de datos del Buscaminas
-- Crea las tablas necesarias para almacenar partidas y estados del juego

USE buscaminas_db;

-- Tabla para almacenar las partidas
CREATE TABLE IF NOT EXISTS partidas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_jugador VARCHAR(100) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_ultima_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    cantidad_minas INT NOT NULL DEFAULT 60,
    celdas_reveladas INT NOT NULL DEFAULT 0,
    minas_marcadas INT NOT NULL DEFAULT 0,
    juego_terminado BOOLEAN NOT NULL DEFAULT FALSE,
    juego_ganado BOOLEAN NOT NULL DEFAULT FALSE,
    tiempo_juego INT DEFAULT 0, -- tiempo en segundos
    estado_partida ENUM('en_curso', 'pausada', 'terminada', 'ganada') DEFAULT 'en_curso'
);

-- Tabla para almacenar el estado de cada celda del tablero
CREATE TABLE IF NOT EXISTS celdas_partida (
    id INT AUTO_INCREMENT PRIMARY KEY,
    partida_id INT NOT NULL,
    fila INT NOT NULL,
    columna INT NOT NULL,
    es_mina BOOLEAN NOT NULL DEFAULT FALSE,
    esta_revelada BOOLEAN NOT NULL DEFAULT FALSE,
    esta_marcada BOOLEAN NOT NULL DEFAULT FALSE,
    minas_adyacentes INT NOT NULL DEFAULT 0,
    FOREIGN KEY (partida_id) REFERENCES partidas(id) ON DELETE CASCADE,
    UNIQUE KEY unique_celda (partida_id, fila, columna)
);

-- Índices para mejorar el rendimiento
CREATE INDEX idx_partidas_fecha ON partidas(fecha_creacion);
CREATE INDEX idx_partidas_estado ON partidas(estado_partida);
CREATE INDEX idx_celdas_partida ON celdas_partida(partida_id);

-- Insertar datos de ejemplo (opcional)
INSERT INTO partidas (nombre_jugador, cantidad_minas, estado_partida) VALUES 
('Jugador Ejemplo', 60, 'en_curso'); 