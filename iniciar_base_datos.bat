@echo off
echo ========================================
echo Iniciando Base de Datos Buscaminas
echo ========================================

echo.
echo Verificando si Docker está instalado...
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Docker no está instalado o no está en el PATH
    echo Por favor instala Docker Desktop desde: https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)

echo Docker encontrado. Iniciando servicios...

echo.
echo Deteniendo contenedores existentes (si los hay)...
docker-compose down

echo.
echo Iniciando MySQL y phpMyAdmin...
docker-compose up -d

echo.
echo Esperando a que los servicios estén listos...
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo Servicios iniciados correctamente!
echo ========================================
echo.
echo MySQL está disponible en: localhost:3306
echo phpMyAdmin está disponible en: http://localhost:8080
echo.
echo Credenciales de phpMyAdmin:
echo - Usuario: buscaminas_user
echo - Contraseña: buscaminas123
echo.
echo Para detener los servicios, ejecuta: docker-compose down
echo.
pause 