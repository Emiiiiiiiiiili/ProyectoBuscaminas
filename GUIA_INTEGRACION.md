# 🎮 Guía de Integración - Base de Datos Buscaminas

## ✅ **Integración Completada**

He integrado exitosamente las funcionalidades de base de datos en tu juego de buscaminas. Aquí tienes todo lo que se ha implementado:

### 🔧 **Funcionalidades Agregadas**

#### 1. **Guardado Automático**
- Se guarda automáticamente después de cada movimiento
- Se guarda después de marcar/desmarcar celdas
- Se crea una nueva partida automáticamente al iniciar el juego

#### 2. **Guardado Manual**
- Botón "💾 Guardar" para guardar manualmente
- Crea nueva partida si no existe una
- Actualiza partida existente si ya hay una

#### 3. **Carga de Partidas**
- Botón "📂 Cargar" para abrir ventana de partidas guardadas
- Lista todas las partidas disponibles
- Permite cargar partidas específicas

#### 4. **Gestión de Partidas**
- Ventana dedicada para gestionar partidas
- Ver progreso de cada partida
- Eliminar partidas no deseadas

### 🎯 **Cómo Usar las Nuevas Funcionalidades**

#### **Guardado Automático**
- Simplemente juega normalmente
- La partida se guarda automáticamente después de cada movimiento
- No necesitas hacer nada adicional

#### **Guardado Manual**
1. Haz clic en el botón "💾 Guardar"
2. Se creará una nueva partida o se actualizará la existente
3. Recibirás una confirmación

#### **Cargar Partidas**
1. Haz clic en el botón "📂 Cargar"
2. Se abrirá una ventana con todas las partidas guardadas
3. Selecciona una partida y haz clic en "Cargar Partida"

### 🗄️ **Base de Datos**

#### **Acceso a phpMyAdmin**
- URL: `http://localhost:8081`
- Usuario: `buscaminas_user`
- Contraseña: `buscaminas123`

#### **Tablas Creadas**
- `partidas`: Información general de cada partida
- `celdas_partida`: Estado de cada celda del tablero

### 🔄 **Flujo de Trabajo**

1. **Iniciar Base de Datos**:
   ```bash
   docker-compose up -d
   ```

2. **Ejecutar el Juego**:
   ```bash
   ./mvnw javafx:run
   ```

3. **Jugar y Guardar**:
   - El juego guarda automáticamente
   - Usa los botones para guardar/cargar manualmente

### 📊 **Información Guardada**

Para cada partida se guarda:
- ✅ Nombre del jugador
- ✅ Fecha de creación y última modificación
- ✅ Cantidad de minas
- ✅ Celdas reveladas y minas marcadas
- ✅ Estado del juego (en curso, terminado, ganado)
- ✅ Estado completo de cada celda del tablero

### 🎨 **Interfaz Actualizada**

Se agregaron dos nuevos botones:
- **💾 Guardar**: Guarda la partida actual
- **📂 Cargar**: Abre la ventana de partidas guardadas

### 🔧 **Código Integrado**

#### **Variables Agregadas**:
```java
private PartidaService partidaService;
private Integer partidaId = null;
private String nombreJugador = "Jugador";
private boolean guardadoAutomatico = true;
```

#### **Métodos Agregados**:
- `guardarPartidaActual()`: Guarda la partida manualmente
- `guardarAutomaticamente()`: Guarda automáticamente
- `mostrarVentanaPartidasGuardadas()`: Abre ventana de partidas
- `cargarPartida(int id)`: Carga una partida específica
- `crearNuevaPartida()`: Crea nueva partida

### 🚀 **Próximos Pasos**

1. **Probar el Juego**:
   - Ejecuta el juego y prueba las nuevas funcionalidades
   - Verifica que las partidas se guarden correctamente

2. **Personalizar**:
   - Modifica el nombre del jugador
   - Ajusta la frecuencia de guardado automático
   - Personaliza la interfaz según tus preferencias

3. **Mejorar**:
   - Agregar diálogo para nombre del jugador
   - Implementar estadísticas de partidas
   - Agregar funcionalidad de exportar/importar

### 🛠️ **Comandos Útiles**

```bash
# Iniciar base de datos
docker-compose up -d

# Compilar proyecto
./mvnw clean compile

# Ejecutar juego
./mvnw javafx:run

# Ver logs de base de datos
docker-compose logs -f

# Detener base de datos
docker-compose down
```

### 🎯 **Verificación**

Para verificar que todo funciona:

1. **Base de Datos**:
   - Accede a `http://localhost:8081`
   - Verifica que las tablas estén creadas

2. **Juego**:
   - Ejecuta el juego
   - Haz algunos movimientos
   - Usa el botón "Guardar"
   - Verifica en phpMyAdmin que se guardó

3. **Carga**:
   - Usa el botón "Cargar"
   - Verifica que aparezcan las partidas guardadas

### 📝 **Notas Importantes**

- La base de datos debe estar ejecutándose para que funcionen las nuevas características
- Si la base de datos no está disponible, los botones se deshabilitarán automáticamente
- El guardado automático es silencioso para no interrumpir el juego
- Los errores de base de datos se muestran en alertas informativas

¡Tu juego de buscaminas ahora tiene persistencia completa de partidas! 🎉 