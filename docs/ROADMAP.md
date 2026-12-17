# Roadmap — Inventech

Sistema web de gestión de inventario para pymes de cómputo y tecnología.
Proyecto final de **Desarrollo de Aplicaciones Web I (Cibertec)** — entrega y sustentación: **18/12/2026**.

| Proyecto | Carpeta | IDE | Puerto |
|---|---|---|---|
| Backend (API REST) | `inventech-backend` | IntelliJ IDEA | 8080 |
| Frontend | `inventech-frontend` | Visual Studio Code | 4200 |
| Base de datos | SQL Server `InventechDB` (scripts 01 y 02) | SSMS | 1433 |

Regla de trabajo: una fase a la vez. Al cerrar cada fase se compila, se prueba, se marca `[x]` y recién se pasa a la siguiente.

---

## Rúbrica — dónde se cumple cada criterio

| Criterio | Puntos | Fase |
|---|---|---|
| Servicio REST de **login** con usuario y contraseña en BD y **BCryptPasswordEncoder** | 6 | Fase 2 |
| **Pruebas de la capa de acceso a datos**: insertar, actualizar, eliminar y listar | 6 | Fases 2 y 3 |
| Servicios REST con **GET, POST, PUT y DELETE** persistiendo en BD | 6 | Fases 3 a 5 |
| **Angular consume todos los servicios** REST | 6 | Fases 6 a 8 |
| Sustentación: el equipo explica el código | — | Todas |

---

## Fase 0 — Preparación del entorno ✅
- [x] Base de datos `InventechDB` creada con los scripts 01 (estructura) y 02 (datos).
- [x] SQL Server con autenticación mixta y puerto 1433 (conexión con `sa`).
- [x] Proyecto `inventech-backend` creado en IntelliJ (Spring Boot 4.1.2, Java 25, Maven, paquete `pe.edu.inventech`).
- [ ] JDK del proyecto en **25** (hoy ejecuta con 26: *File → Project Structure → SDK*).
- [ ] Node actualizado a la última LTS 24 y proyecto `inventech-frontend` creado con Angular CLI 22.

## Fase 1 — Backend base (09/12)
- [x] `pom.xml`: webmvc, data-jpa, validation, security, oauth2-resource-server, mssql-jdbc, lombok, devtools, springdoc 3.1.1 y starters de test.
- [x] `application.properties`: conexión a `InventechDB`, `ddl-auto=none`, `open-in-view=false`, `use_nationalized_character_data`, Swagger, CORS y JWT.
- [x] La aplicación arranca y conecta (`contextLoads` en verde).
- [x] `exception/`: `GlobalExceptionHandler` (ProblemDetail para 400, 404, 409 y 500), `RecursoNoEncontradoException`, `ReglaNegocioException`.
- [x] `config/OpenApiConfig` con esquema `bearerAuth` (botón *Authorize* en Swagger).
- [x] Contraseña de `sa` y clave JWT fuera de `application.properties`: van en `secretos.properties` (ignorado por Git; plantilla `secretos.properties.example`).

## Fase 2 — Seguridad, usuarios y auditoría (09/12 – 10/12) · login + BCrypt
- [x] Entidades `Rol`, `Usuario`, `Auditoria` y sus repositorios.
- [x] `security/`: `SecurityConfig` (stateless, CORS, rutas públicas, `@EnableMethodSecurity`), `JwtService` (HS256 con `JwtEncoder`),
      `JwtDecoder` con el claim `rol` → `ROLE_*`, `UsuarioDetailsService`, respuestas 401/403 en ProblemDetail.
- [x] `AuthController`: `POST /api/auth/login` y `GET /api/auth/perfil`; `AuditoriaService` registra `LOGIN_EXITOSO` / `LOGIN_FALLIDO`.
- [x] `UsuarioController` (CRUD; DELETE = desactivar), `RolController` (GET), `AuditoriaController` (GET paginado).
- [x] Probado en Swagger con los 4 usuarios demo (contraseña `Inventech2026*`): admin, gerente, almacen y auditor `@inventech.pe`.
- [x] Pruebas: `UsuarioRepositoryTest` (insertar, actualizar, eliminar, listar) y `AuthControllerTest` (200 / 400 / 401 / 403): 12 pruebas en verde.

## Fase 3 — Catálogo (10/12 – 11/12) · CRUD + pruebas
- [x] Entidades `Categoria`, `Subcategoria` (plantilla con `@ManyToMany`), `Marca`, `Caracteristica`, `Producto`, `ProductoCaracteristica`.
- [x] CRUD completos (DTO record, mapper, service, controller) de categorías, subcategorías, marcas, características y productos.
- [x] `GET /api/productos` paginado con filtros y búsqueda; detalle con ficha técnica (el stock por almacén se consulta en `GET /api/inventario?idProducto=`).
- [x] Unicidad y "en uso" → 409 con mensajes claros.
- [x] Pruebas `@DataJpaTest`: `ProductoRepositoryTest`, `MarcaRepositoryTest`, `CategoriaRepositoryTest`.

## Fase 4 — Almacenes, proveedores, inventario y compras (11/12 – 12/12)
- [x] Entidades `Almacen`, `Inventario` (`@Version`), `Proveedor`, `TipoComprobante`, `Compra`, `DetalleCompra`, `UnidadSerie`, `Movimiento` (`@Immutable`).
- [x] CRUD de almacenes y proveedores + pruebas `ProveedorRepositoryTest` y `AlmacenRepositoryTest`.
- [x] `GET /api/inventario`, `/api/inventario/alertas`, `/api/unidades`.
- [x] `CompraService.registrar` y `anular`, cada uno en un solo `@Transactional` (series, stock y movimiento `ENTRADA_COMPRA`).
- [x] Prueba: una compra con serie repetida revierte todo (rollback).
- [x] `Proveedor.ruc` y `Compra.moneda` (columnas `CHAR`) mapeadas con `@JdbcTypeCode(SqlTypes.VARCHAR)`. 37 pruebas en verde.

## Fase 5 — Salidas, devoluciones, traslados, ajustes, kardex y dashboard (12/12 – 13/12)
- [x] Entidades `Salida`, `DetalleSalida`, `Devolucion`, `Traslado`, `DetalleTraslado`.
- [x] Servicios transaccionales con movimientos y 409 ante stock insuficiente o conflicto de versión.
- [x] `GET /api/kardex` con filtros y `GET /api/dashboard`.
- [x] Recorrido en Swagger: compra → salida → devolución → traslado → ajuste → el kardex cuadra con el stock.
- [x] Backend completo: 44 pruebas en verde (`OperacionesServiceTest` recorre compra → salida → devolución → traslado → ajuste y verifica que el kardex cuadre con el stock).

## Fase 6 — Frontend base (13/12 – 14/12) · `inventech-frontend`
- [x] Bootstrap 5.3.3 por CDN en `index.html`; `api.config.ts` con `http://localhost:8080/api`.
- [x] `app.config.ts` con `provideHttpClient(withFetch(), withInterceptors([authInterceptor]))`.
- [x] `models/auth.ts`, `services/auth-api.ts` (`AuthApi`), `security/auth-interceptor.ts`, `security/rol-guard.ts`.
- [x] Página `Login` y layout con navbar por rol, nombre del usuario y *Cerrar sesión*.
- [ ] Probado contra el backend real: login de los 4 usuarios, menú distinto por rol, un 401 redirige al login.

## Fase 7 — Frontend: administración y catálogo (14/12 – 15/12)
- [x] Usuarios (lista, formulario, desactivar) y auditoría.
- [x] Categorías y subcategorías, marcas, características.
- [x] Productos: lista paginada con búsqueda (`debounceTime`), formulario con ficha técnica dinámica y detalle.
- [x] Almacenes y proveedores (CRUD completo).
- [x] Cada servicio `XxxApi` consume GET, POST, PUT y DELETE de su recurso.

## Fase 8 — Frontend: operaciones y consultas (15/12 – 16/12)
- [x] `CompraForm` con líneas de productos y captura de series; lista, detalle y anulación.
- [x] Salidas (selección de unidades por serie), devoluciones, traslados y ajustes.
- [x] Stock por almacén, alertas, kardex con filtros y dashboard.
- [x] `ng build` sin errores y rutas con carga diferida (`loadComponent`).
- [ ] Recorrido completo desde el navegador con cada rol contra el backend real.

## Fase 9 — Cierre (16/12 – 17/12)
- [x] Colección de Postman (`docs/Inventech.postman_collection.json`).
- [x] `README.md` de cada proyecto como guía de instalación (requisitos, scripts SQL, configuración, arranque, usuarios demo).
- [x] Revisión contra la rúbrica: criterio → evidencia (`docs/RUBRICA.md`, con guion de la demostración).
- [ ] Capturas para el manual de usuario y guion del video de 3 a 5 minutos.
- [ ] Informe final actualizado, presentación y video listos.

**18/12 — Sustentación.**

---

## Ramas sugeridas (si usan Git)

`master` (entregas) ← `develop` (integración) ← una rama por fase:
`feature/fase-1-backend-base`, `feature/fase-2-seguridad`, `feature/fase-3-catalogo`, `feature/fase-4-compras`,
`feature/fase-5-operaciones`, `feature/fase-6-frontend-base`, `feature/fase-7-frontend-catalogo`,
`feature/fase-8-frontend-operaciones`, `docs/fase-9-cierre`.
Commits en español con Conventional Commits: `feat(compras): registrar compra con números de serie`.
