# Sistema de Gestión para Cadena de Farmacias

## Descripción
Sistema completo de gestión para una cadena de farmacias implementado con arquitectura de microservicios usando Spring Boot y React.

## Arquitectura
- **4 Microservicios Backend** (Java 17 + Spring Boot)
- **1 Frontend SPA** (React)
- **Bases de datos independientes** (MySQL por microservicio)
- **Containerización completa** con Docker

## Microservicios

### 1. Catalog Service (Puerto 8081)
- Gestión de medicamentos, categorías y laboratorios
- Base de datos: `pharmacy_catalog_db`
- Endpoints principales:
  - `/catalog-service/api/medicamentos`
  - `/catalog-service/api/categorias`
  - `/catalog-service/api/laboratorios`

### 2. Inventory Service (Puerto 8082)
- Gestión de sucursales, inventario y movimientos
- Base de datos: `pharmacy_inventory_db`
- Endpoints principales:
  - `/inventory-service/api/sucursales`
  - `/inventory-service/api/stocks`
  - `/inventory-service/api/movimientos`

### 3. Sales Service (Puerto 8083)
- Gestión de ventas y punto de venta
- Base de datos: `pharmacy_sales_db`
- Endpoints principales:
  - `/sales-service/api/ventas`
  - `/sales-service/api/detalles-venta`

### 4. Customer Service (Puerto 8084)
- Gestión de clientes y prescripciones médicas
- Base de datos: `pharmacy_customer_db`
- Endpoints principales:
  - `/customer-service/api/clientes`
  - `/customer-service/api/prescripciones`

### 5. Frontend React (Puerto 3000)
- SPA con React
- Consume todas las APIs REST
- Vistas: Dashboard, Medicamentos, Inventarios, Ventas

## Requisitos
- Java 17
- Maven 3.6+
- Docker & Docker Compose
- Node.js 16+ (para el frontend)
- MySQL 8.0

## Instalación y Ejecución

### Opción 1: Con Docker (Recomendado)
```bash
# Clonar y navegar al proyecto
cd cadenaDeFarmacias

# Construir y ejecutar todos los servicios
docker-compose up --build

# Para ejecutar en segundo plano
docker-compose up -d --build
```

### Opción 2: Ejecución Local
```bash
# 1. Crear las bases de datos MySQL
CREATE DATABASE pharmacy_catalog_db;
CREATE DATABASE pharmacy_inventory_db;
CREATE DATABASE pharmacy_sales_db;
CREATE DATABASE pharmacy_customer_db;

# 2. Ejecutar cada microservicio
cd catalog-service
./mvnw spring-boot:run

cd ../inventory-service
./mvnw spring-boot:run

cd ../sales-service
./mvnw spring-boot:run

cd ../customer-service
./mvnw spring-boot:run

# 3. Ejecutar frontend
cd ../frontend-react
npm install
npm start
```

## URLs de Acceso
- **Catalog Service**: http://localhost:8081/catalog-service
- **Inventory Service**: http://localhost:8082/inventory-service
- **Sales Service**: http://localhost:8083/sales-service
- **Customer Service**: http://localhost:8084/customer-service
- **Frontend**: http://localhost:3000

## Funcionalidades Principales

### Gestión de Medicamentos
- CRUD completo de medicamentos
- Búsqueda avanzada (nombre, principio activo, categoría, laboratorio)
- Gestión de categorías y laboratorios
- Validaciones de negocio

### Gestión de Inventario
- CRUD de sucursales
- Control de stock por sucursal
- Alertas de stock bajo/alto
- Historial de movimientos de inventario
- Transferencias entre sucursales

### Punto de Venta
- Registro de ventas
- Detalles de venta
- Métodos de pago
- Reportes básicos de ventas

### Gestión de Clientes
- CRUD de clientes
- Prescripciones médicas
- Historial de compras

## Características Técnicas
- **Validaciones**: Bean Validation (JSR-303)
- **Manejo de Errores**: GlobalExceptionHandler centralizado
- **Base de Datos**: JPA/Hibernate con MySQL
- **Documentación**: Swagger/OpenAPI
- **CORS**: Configurado para desarrollo
- **Logging**: Configurado para debugging

## Estructura del Proyecto
```
cadenaDeFarmacias/
├── catalog-service/          # Microservicio de catálogo
├── inventory-service/        # Microservicio de inventario
├── sales-service/           # Microservicio de ventas
├── customer-service/        # Microservicio de clientes
├── frontend-react/          # Frontend React
├── docker-compose.yml       # Orquestación de servicios
├── pom.xml                 # Parent POM
└── README.md               # Este archivo
```

## Comandos Útiles

### Docker
```bash
# Ver logs de un servicio
docker-compose logs catalog-service

# Reiniciar un servicio
docker-compose restart inventory-service

# Parar todos los servicios
docker-compose down

# Limpiar volúmenes
docker-compose down -v
```

### Maven
```bash
# Compilar todos los módulos
mvn clean compile

# Ejecutar tests
mvn test

# Generar JARs
mvn clean package
```

## Configuración de Base de Datos
Cada microservicio usa su propia base de datos MySQL:
- **Usuario**: root
- **Contraseña**: admin123
- **Puertos**: 3307, 3308, 3309, 3310 (respectivamente)

## Desarrollo
Para desarrollo local, cada microservicio puede ejecutarse independientemente. Las configuraciones están en `application.properties` de cada servicio.

## Contacto
- **Proyecto**: Sistema de Gestión para Cadena de Farmacias
- **Tecnologías**: Java 17, Spring Boot, React, MySQL, Docker
- **Arquitectura**: Microservicios
