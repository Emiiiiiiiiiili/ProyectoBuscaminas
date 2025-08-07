# Base de Datos para Buscaminas

Este documento explica cómo configurar y usar la base de datos MySQL para guardar y reanudar partidas del juego Buscaminas.

## Requisitos Previos

1. **Docker Desktop**: Debes tener Docker Desktop instalado en tu sistema
   - Descarga desde: https://www.docker.com/products/docker-desktop
   - Instala y reinicia tu computadora

2. **Java 21**: El proyecto requiere Java 21 o superior

## Configuración Inicial

### Paso 1: Iniciar la Base de Datos

Ejecuta el script de inicio:

```bash
# En Windows
iniciar_base_datos.bat

# En Linux/Mac
./iniciar_base_datos.sh
```

O manualmente:

```bash
docker-compose up -d
```

### Paso 2: Verificar que los Servicios Estén Funcionando

1. **MySQL**: Debe estar disponible en `localhost:3306`
2. **phpMyAdmin**: Debe estar disponible en `http://localhost:8080`

Credenciales de phpMyAdmin:
- Usuario: `buscaminas_user`
- Contraseña: `buscaminas123`

## Estructura de la Base de Datos

### Tabla: `partidas`
Almacena información general de cada partida:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | INT | ID único de la partida |
| nombre_jugador | VARCHAR(100) | Nombre del jugador |
| fecha_creacion | TIMESTAMP | Fecha de creación |
| fecha_ultima_modificacion | TIMESTAMP | Última modificación |
| cantidad_minas | INT | Número de minas en el tablero |
| celdas_reveladas | INT | Celdas descubiertas |
| minas_marcadas | INT | Minas marcadas con bandera |
| juego_terminado | BOOLEAN | Si el juego terminó |
| juego_ganado | BOOLEAN | Si el jugador ganó |
| tiempo_juego | INT | Tiempo en segundos |
| estado_partida | ENUM | Estado actual |

### Tabla: `celdas_partida`
Almacena el estado de cada celda del tablero:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | INT | ID único de la celda |
| partida_id | INT | ID de la partida (FK) |
| fila | INT | Fila en el tablero |
| columna | INT | Columna en el tablero |
| es_mina | BOOLEAN | Si contiene una mina |
| esta_revelada | BOOLEAN | Si está descubierta |
| esta_marcada | BOOLEAN | Si está marcada |
| minas_adyacentes | INT | Número de minas vecinas |

## Funcionalidades Implementadas

### 1. Guardar Partida
- Guarda el estado completo del tablero
- Incluye información del jugador y progreso
- Se ejecuta automáticamente al hacer cambios

### 2. Cargar Partida
- Restaura el estado exacto del tablero
- Mantiene el progreso del jugador
- Permite continuar desde donde se quedó

### 3. Listar Partidas Guardadas
- Muestra todas las partidas disponibles
- Incluye información de progreso
- Permite filtrar por estado

### 4. Eliminar Partida
- Elimina partidas completas
- Incluye confirmación de seguridad
- Limpia datos relacionados

## Clases Principales

### `DatabaseManager`
- Maneja las conexiones a la base de datos
- Implementa pool de conexiones con HikariCP
- Patrón Singleton para gestión centralizada

### `PartidaDAO`
- Acceso a datos de partidas
- Operaciones CRUD completas
- Manejo de transacciones

### `PartidaService`
- Capa de servicio para operaciones de partidas
- Manejo de excepciones
- Validaciones de negocio

### `PartidasGuardadasController`
- Controlador de la interfaz de usuario
- Gestión de la tabla de partidas
- Interacción con el usuario

## Uso en el Juego

### Guardar Automáticamente
```java
// En el controlador principal
private PartidaService partidaService = new PartidaService();

// Después de cada movimiento
public void onCeldaClick(int fila, int columna) {
    // Lógica del juego...
    
    // Guardar automáticamente
    if (partidaId != null) {
        partidaService.actualizarPartida(partidaId, tablero);
    }
}
```

### Cargar Partida
```java
// Cargar partida existente
TableroBuscaminas tablero = partidaService.cargarPartida(partidaId);
```

### Nueva Partida
```java
// Crear nueva partida
int partidaId = partidaService.guardarPartida("Nombre Jugador", tablero);
```

## Comandos Útiles

### Iniciar Servicios
```bash
docker-compose up -d
```

### Detener Servicios
```bash
docker-compose down
```

### Ver Logs
```bash
docker-compose logs -f
```

### Reiniciar Base de Datos
```bash
docker-compose down
docker volume rm proyectobuscaminas_mysql_data
docker-compose up -d
```

## Solución de Problemas

### Error de Conexión
1. Verifica que Docker esté ejecutándose
2. Comprueba que los puertos 3306 y 8080 estén libres
3. Revisa los logs: `docker-compose logs`

### Error de Compilación
1. Ejecuta: `./mvnw clean compile`
2. Verifica que las dependencias estén descargadas
3. Comprueba el archivo `module-info.java`

### Base de Datos No Inicializada
1. Detén los servicios: `docker-compose down`
2. Elimina el volumen: `docker volume rm proyectobuscaminas_mysql_data`
3. Reinicia: `docker-compose up -d`

## Próximas Mejoras

1. **Backup Automático**: Respaldos periódicos de la base de datos
2. **Estadísticas**: Historial de partidas y estadísticas del jugador
3. **Múltiples Jugadores**: Soporte para varios jugadores
4. **Sincronización**: Sincronización en la nube
5. **Exportar/Importar**: Funcionalidad para exportar partidas

## Notas Técnicas

- **Pool de Conexiones**: HikariCP para mejor rendimiento
- **Transacciones**: Uso de transacciones para consistencia
- **Prepared Statements**: Prevención de SQL injection
- **Logging**: SLF4J para registro de eventos
- **Manejo de Errores**: Excepciones personalizadas y logging 