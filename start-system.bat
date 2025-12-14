@echo off
echo ========================================
echo   SISTEMA DE GESTION DE FARMACIAS
echo   Inicializando microservicios...
echo ========================================

echo.
echo [1/4] Verificando Docker...
docker --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Docker no está instalado o no está en el PATH
    pause
    exit /b 1
) else (
    echo ✓ Docker encontrado
)

echo.
echo [2/4] Verificando Docker Compose...
docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Docker Compose no está instalado
    pause
    exit /b 1
) else (
    echo ✓ Docker Compose encontrado
)

echo.
echo [3/4] Limpiando contenedores anteriores...
docker-compose down -v

echo.
echo [4/4] Iniciando servicios...
echo Esto puede tomar varios minutos la primera vez...
docker-compose up --build -d

echo.
echo ========================================
echo   SERVICIOS INICIADOS CORRECTAMENTE
echo ========================================
echo.
echo URLs de acceso:
echo   • Frontend:          http://localhost:3000
echo   • Catalog Service:   http://localhost:8081/catalog-service
echo   • Inventory Service: http://localhost:8082/inventory-service
echo   • Sales Service:     http://localhost:8083/sales-service
echo   • Customer Service:  http://localhost:8084/customer-service
echo.
echo Bases de datos MySQL:
echo   • Catalog DB:    localhost:3307
echo   • Inventory DB:  localhost:3308
echo   • Sales DB:      localhost:3309
echo   • Customer DB:   localhost:3310
echo   • Usuario: root / Contraseña: admin123
echo.
echo Para ver logs: docker-compose logs -f [servicio]
echo Para detener: docker-compose down
echo.
pause
