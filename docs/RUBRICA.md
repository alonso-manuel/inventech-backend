# Revisión contra la rúbrica

Evidencia de cada criterio de evaluación, para la sustentación.
Repositorios: `inventech-backend` (Spring Boot) e `inventech-frontend` (Angular).

## 1. Servicio REST de login con usuario y contraseña en la BD y BCryptPasswordEncoder (6 pts)

| Qué se pide | Evidencia |
|---|---|
| Usuario y contraseña en la base de datos | Tabla `usuario` (`password_hash`, BCrypt `$2a$10$...`) · `model/Usuario.java` · `repository/UsuarioRepository.java` |
| Servicio REST de login | `POST /api/auth/login` · `controller/AuthController.java` · `service/AuthService.java` |
| BCryptPasswordEncoder | `security/SecurityConfig.java` (`passwordEncoder()` y `DaoAuthenticationProvider`) · `UsuarioService` cifra al crear y al cambiar la contraseña |
| Respuesta | Token **JWT** (HS256, 8 horas) con el rol · `security/JwtService.java` |
| Seguridad de las demás rutas | Sin token → 401, rol sin permiso → 403 · `@PreAuthorize` en los controladores |
| Prueba | `AuthControllerTest`: login correcto 200, contraseña incorrecta 401, datos vacíos 400, sin token 401, ADMIN 200, ALMACENERO 403 |
| Demostración | Swagger: `POST /api/auth/login` con `admin@inventech.pe` / `Inventech2026*` → **Authorize** · Frontend: pantalla de login |

## 2. Pruebas de la capa de datos: insertar, actualizar, eliminar y listar (6 pts)

`./mvnw test` → **44 pruebas en verde** contra `InventechDB` (cada una revierte sus cambios).

| Clase | Insertar | Actualizar | Eliminar | Listar | Extra |
|---|---|---|---|---|---|
| `UsuarioRepositoryTest` | ✓ | ✓ | ✓ | ✓ | buscar por correo |
| `CategoriaRepositoryTest` | ✓ | ✓ | ✓ | ✓ | subcategoría con plantilla N:M |
| `MarcaRepositoryTest` | ✓ | ✓ | ✓ | ✓ | |
| `ProductoRepositoryTest` | ✓ | ✓ | ✓ | ✓ | ficha técnica en cascada y búsqueda paginada |
| `AlmacenRepositoryTest` | ✓ | ✓ | ✓ | ✓ | |
| `ProveedorRepositoryTest` | ✓ | ✓ | ✓ | ✓ | búsqueda por RUC y razón social |

Además: `CompraServiceTest` (serie repetida → rollback, anulación) y `OperacionesServiceTest`
(compra → salida → devolución → traslado → ajuste; el kardex cuadra con el stock).

## 3. Servicios REST GET, POST, PUT y DELETE que persisten en la BD (6 pts)

70 endpoints documentados en Swagger (http://localhost:8080/swagger-ui.html), en el `README.md` y en la colección
`docs/Inventech.postman_collection.json` (69 peticiones).

| Recurso | GET | POST | PUT | DELETE |
|---|---|---|---|---|
| `/api/usuarios` | ✓ | ✓ | ✓ | ✓ (desactiva) |
| `/api/categorias` | ✓ | ✓ | ✓ | ✓ |
| `/api/subcategorias` | ✓ | ✓ | ✓ | ✓ |
| `/api/marcas` | ✓ | ✓ | ✓ | ✓ |
| `/api/caracteristicas` | ✓ | ✓ | ✓ | ✓ |
| `/api/productos` | ✓ | ✓ | ✓ | ✓ |
| `/api/almacenes` | ✓ | ✓ | ✓ | ✓ |
| `/api/proveedores` | ✓ | ✓ | ✓ | ✓ |
| `/api/compras` | ✓ | ✓ | ✓ (anular) | — (se anulan) |
| `/api/salidas` | ✓ | ✓ | ✓ (anular) | — (se anulan) |
| `/api/devoluciones`, `/api/traslados`, `/api/ajustes` | ✓ | ✓ | — | — |

Persistencia: Spring Data JPA + Hibernate sobre SQL Server. Validaciones con Bean Validation (400),
reglas de negocio (409), errores en formato ProblemDetail. Cada operación de stock es transaccional y deja su
movimiento en el kardex.

## 4. Angular consume todos los servicios (6 pts)

Cada recurso tiene su servicio `XxxApi` en `inventech-frontend/src/app/services` y su pantalla:

| Servicio | Pantalla | GET | POST | PUT | DELETE |
|---|---|---|---|---|---|
| `AuthApi` | Login | ✓ | ✓ | | |
| `UsuarioApi` | Usuarios | ✓ | ✓ | ✓ | ✓ |
| `AuditoriaApi` | Auditoría | ✓ | | | |
| `CategoriaApi` / `SubcategoriaApi` | Categorías | ✓ | ✓ | ✓ | ✓ |
| `MarcaApi` | Marcas | ✓ | ✓ | ✓ | ✓ |
| `CaracteristicaApi` | Características | ✓ | ✓ | ✓ | ✓ |
| `ProductoApi` | Productos, formulario y detalle | ✓ | ✓ | ✓ | ✓ |
| `AlmacenApi` | Almacenes | ✓ | ✓ | ✓ | ✓ |
| `ProveedorApi` | Proveedores | ✓ | ✓ | ✓ | ✓ |
| `InventarioApi` | Stock, unidades | ✓ | | | |
| `CompraApi` | Compras | ✓ | ✓ | ✓ | |
| `SalidaApi` / `DevolucionApi` | Salidas, devoluciones | ✓ | ✓ | ✓ | |
| `TrasladoApi` | Traslados | ✓ | ✓ | | |
| `KardexApi` | Kardex, ajustes, dashboard | ✓ | ✓ | | |

El interceptor `security/auth-interceptor.ts` envía el token JWT; `rolGuard` y el menú respetan los roles.

## Guion sugerido para la demostración (5 minutos)

1. **Login** como admin (BCrypt + JWT) y mostrar el dashboard.
2. **Catálogo:** crear una marca, editar un producto (ficha técnica), eliminar la marca.
3. **Compra** de 2 unidades con número de serie → aparecen en Stock y Unidades.
4. **Salida** de 1 unidad → **devolución** con reingreso → **traslado** a otra tienda.
5. **Kardex** del producto: entradas, salidas y saldo igual al stock.
6. Entrar como **auditor**: solo consulta (menú reducido; en Swagger, un POST da 403).
7. Mostrar `./mvnw test` en verde y la colección de Postman.
