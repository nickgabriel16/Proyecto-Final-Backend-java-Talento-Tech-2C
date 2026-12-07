# TechLab Store — Proyecto Final Back-End en Java (Spring Boot + MySQL + Front-End Web)

Aplicación completa de **E-Commerce y Sistema de Gestión** desarrollada con **Java + Spring Boot 3 + JPA/Hibernate + MySQL** y un **Frontend Web HTML5/CSS3/JS** integrado.

## Estructura de Paquetes (Modular)

- `com.techlab.productos`: `Producto`, subclases `Bebida` y `Comida` (herencia y polimorfismo), `ProductoRepository`, `ProductoService`, `ProductoController` y DTOs.
- `com.techlab.categorias`: `Categoria`, `CategoriaRepository`, `CategoriaService`, `CategoriaController`.
- `com.techlab.pedidos`: `Pedido`, `LineaPedido`, `EstadoPedido`, `PedidoRepository`, `PedidoService`, `PedidoController` y DTOs.
- `com.techlab.usuarios`: `Usuario`, `UsuarioRepository`, `UsuarioService`, `UsuarioController`.
- `com.techlab.excepciones`: `StockInsuficienteException`, `RecursoNoEncontradoException`, `ValidacionNegocioException`, `GlobalExceptionHandler`.
- `com.techlab.config`: `CorsConfig` y `DataSeeder` (datos iniciales automáticos).
- `src/main/resources/static`: Frontend web (`index.html`, `css/styles.css`, `js/app.js`).

## Cómo Ejecutar el Proyecto

### Opción A: Con MySQL (Recomendado para entrega / producción)
1. Levantá MySQL 8 con Docker:
   ```bash
   docker compose up -d
   ```
   *(O creá una base de datos local en MySQL puerto `3306`, usuario `root`, sin contraseña — o editá `src/main/resources/application.properties`.)*
2. Ejecutá la aplicación:
   ```bash
   mvn spring-boot:run
   ```
3. Abrí el navegador en: **http://localhost:8080**

### Opción B: Modo rápido sin instalar MySQL (Perfil `h2` compatible con MySQL)
Si querés probar inmediatamente sin levantar un servidor MySQL:
```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=h2"
```

### Ejecutar Tests Automatizados
```bash
mvn test
```

## Endpoints Principales de la API REST

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/productos` | Lista productos (filtros `?nombre=` o `?categoriaId=`) |
| `GET` | `/api/productos/{id}` | Obtiene detalle individual de un producto |
| `GET` | `/api/productos/buscar?q=` | Busca por ID o por nombre |
| `GET` | `/api/productos/alertas-stock` | Reporte de productos con stock mínimo |
| `POST` | `/api/productos` | Crea un nuevo producto |
| `PUT` / `PATCH` | `/api/productos/{id}` | Actualiza producto completo o parcial (precio/stock) |
| `DELETE` | `/api/productos/{id}` | Elimina un producto |
| `GET/POST/PUT/DELETE` | `/api/categorias` | CRUD completo de categorías |
| `GET/POST` | `/api/pedidos` | Lista pedidos o crea uno validando y descontando stock |
| `PATCH` | `/api/pedidos/{id}/estado` | Cambia estado (`pendiente`, `confirmado`, `enviado`, `entregado`, `cancelado`) |
| `GET/POST` | `/api/usuarios` | Lista o crea usuarios |
| `GET` | `/api/usuarios/{id}/pedidos` | Historial de pedidos de un usuario |
