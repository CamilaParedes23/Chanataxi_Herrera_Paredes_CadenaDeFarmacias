@echo off
echo ========================================
echo   SISTEMA DE GESTION DE FARMACIAS
echo   Deteniendo microservicios...
echo ========================================

echo.
echo Deteniendo todos los servicios...
docker-compose down

echo.
echo ¿Desea eliminar también los volúmenes de datos? (s/n)
set /p choice="Opción: "

if /i "%choice%"=="s" (
    echo Eliminando volúmenes...
    docker-compose down -v
    echo ✓ Volúmenes eliminados
) else (
    echo ✓ Volúmenes conservados
)

echo.
echo ========================================
echo   SISTEMA DETENIDO CORRECTAMENTE
echo ========================================
echo.
pause
