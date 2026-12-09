# Inventech · Backend

Sistema web de gestión de inventario para pymes que venden productos de tecnología
(laptops, componentes, monitores, periféricos). Controla el stock por almacén, cada equipo por su
**número de serie** y deja todos los cambios de stock en un **kardex inalterable**.

Proyecto del curso **Desarrollo de Aplicaciones Web I** (Cibertec). Este repositorio contiene la
**API REST**; el frontend en Angular está en el repositorio `inventech-frontend`.

## Funcionalidades

- **Seguridad:** inicio de sesión con contraseña cifrada (BCrypt) y token **JWT**; permisos por rol; auditoría de accesos y operaciones.
- **Catálogo:** categorías, subcategorías con plantilla de ficha técnica, marcas, características y productos con búsqueda paginada.
- **Almacenes y proveedores:** mantenimiento completo.
- **Compras:** ingreso de mercadería con número de serie por unidad, en soles o dólares (con tipo de cambio). Se anulan, no se borran.
- **Salidas, devoluciones y traslados:** venta, despacho o armado; devoluciones que vuelven al stock o se dan de baja; traslados entre almacenes.
- **Ajustes de inventario:** positivos o negativos, siempre con motivo.
- **Kardex:** historial de movimientos con stock anterior y resultante. La base de datos impide modificarlo o eliminarlo.
- **Dashboard:** valor del inventario, alertas de stock bajo, compras y salidas del mes, últimos movimientos.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 25 |
| Spring Boot | 4.1.2 (Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server) |
| Hibernate | 7.4 |
| Base de datos | SQL Server 2022 (driver mssql-jdbc 13.4) |
| Documentación de la API | springdoc-openapi 3.1 (Swagger UI) |
| Pruebas | JUnit 6, Spring Boot Test, MockMvc, AssertJ |
| Otros | Lombok, Maven Wrapper |

## Instalación

### Requisitos
- JDK 25 e IntelliJ IDEA (o Maven).
- SQL Server 2022 con **autenticación mixta** y **TCP/IP en el puerto 1433**.
- SQL Server Management Studio (SSMS).

### Pasos
1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/alonso-manuel/inventech-backend.git
   ```
2. **Crear la base de datos:** en SSMS ejecutar `database/01_inventech_estructura.sql` y luego
   `database/02_inventech_datos.sql`. Ver [database/README.md](database/README.md).
3. **Configurar las credenciales:** copiar `src/main/resources/secretos.properties.example` como
   `secretos.properties` (misma carpeta) y completar:
   ```properties
   spring.datasource.username=sa
   spring.datasource.password=TU_CONTRASENA_DE_SQL_SERVER
   app.jwt.secret=una-clave-de-al-menos-32-caracteres
   ```
   `secretos.properties` está en `.gitignore`: **nunca se sube a GitHub**.
4. **Ejecutar** `InventechBackendApplication` desde IntelliJ, o en la terminal:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Abrir **Swagger UI:** http://localhost:8080/swagger-ui.html

### Probar la API en Swagger
1. Ejecutar `POST /api/auth/login` con un usuario de prueba y copiar el `token` de la respuesta.
2. Pulsar **Authorize**, pegar el token (sin escribir "Bearer") y aceptar.
3. Probar cualquier endpoint. Sin token se recibe **401**; con un rol sin permiso, **403**.

## Usuarios de prueba

Contraseña de todos: `Inventech2026*`

| Correo | Rol | Puede |
|---|---|---|
| admin@inventech.pe | ADMIN | Todo, incluida la gestión de usuarios |
| gerente@inventech.pe | GERENTE | Catálogo, almacenes, proveedores, operaciones, anulaciones y ajustes |
| almacen@inventech.pe | ALMACENERO | Registrar compras, salidas, devoluciones y traslados; consultar |
| auditor@inventech.pe | AUDITOR | Solo consultas, kardex y auditoría |

## API REST

URL base: `http://localhost:8080`. Todos los endpoints requieren el header
`Authorization: Bearer <token>`, excepto el login y Swagger.

Las consultas (GET) están disponibles para **cualquier usuario autenticado**, salvo usuarios, roles y
auditoría. La columna **Roles** indica quién puede ejecutar cada operación.

### Autenticación
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión: devuelve el token JWT (8 horas) | Público |
| GET | `/api/auth/perfil` | Datos del usuario del token | Autenticado |

### Usuarios, roles y auditoría
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/usuarios` | Listar usuarios | ADMIN |
| GET | `/api/usuarios/{id}` | Obtener usuario | ADMIN |
| POST | `/api/usuarios` | Crear usuario | ADMIN |
| PUT | `/api/usuarios/{id}` | Actualizar (la contraseña es opcional) | ADMIN |
| DELETE | `/api/usuarios/{id}` | Desactivar usuario (no se borra) | ADMIN |
| GET | `/api/roles` | Listar roles | ADMIN |
| GET | `/api/auditoria` | Auditoría paginada · `accion`, `desde`, `hasta` | ADMIN, AUDITOR |

### Catálogo
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/categorias` | Listar categorías | Autenticado |
| GET | `/api/categorias/{id}` | Obtener categoría | Autenticado |
| POST | `/api/categorias` | Crear categoría | ADMIN, GERENTE |
| PUT | `/api/categorias/{id}` | Actualizar categoría | ADMIN, GERENTE |
| DELETE | `/api/categorias/{id}` | Eliminar (409 si tiene subcategorías) | ADMIN, GERENTE |
| GET | `/api/subcategorias` | Listar · `idCategoria` | Autenticado |
| GET | `/api/subcategorias/{id}` | Detalle con su plantilla de características | Autenticado |
| POST | `/api/subcategorias` | Crear con plantilla (`idsCaracteristicas`) | ADMIN, GERENTE |
| PUT | `/api/subcategorias/{id}` | Actualizar | ADMIN, GERENTE |
| DELETE | `/api/subcategorias/{id}` | Eliminar (409 si tiene productos) | ADMIN, GERENTE |
| GET | `/api/marcas` | Listar marcas | Autenticado |
| GET | `/api/marcas/{id}` | Obtener marca | Autenticado |
| POST | `/api/marcas` | Crear marca | ADMIN, GERENTE |
| PUT | `/api/marcas/{id}` | Actualizar marca | ADMIN, GERENTE |
| DELETE | `/api/marcas/{id}` | Eliminar (409 si tiene productos) | ADMIN, GERENTE |
| GET | `/api/caracteristicas` | Listar características | Autenticado |
| GET | `/api/caracteristicas/{id}` | Obtener característica | Autenticado |
| POST | `/api/caracteristicas` | Crear característica | ADMIN, GERENTE |
| PUT | `/api/caracteristicas/{id}` | Actualizar característica | ADMIN, GERENTE |
| DELETE | `/api/caracteristicas/{id}` | Eliminar (409 si está en uso) | ADMIN, GERENTE |
| GET | `/api/productos` | Búsqueda paginada · `texto`, `idCategoria`, `idSubcategoria`, `idMarca`, `activo` | Autenticado |
| GET | `/api/productos/{id}` | Detalle con ficha técnica | Autenticado |
| POST | `/api/productos` | Crear producto con ficha técnica | ADMIN, GERENTE |
| PUT | `/api/productos/{id}` | Actualizar producto y ficha técnica | ADMIN, GERENTE |
| DELETE | `/api/productos/{id}` | Eliminar (409 si tiene stock o movimientos) | ADMIN, GERENTE |

### Almacenes y proveedores
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/almacenes` | Listar almacenes | Autenticado |
| GET | `/api/almacenes/{id}` | Obtener almacén | Autenticado |
| POST | `/api/almacenes` | Crear almacén | ADMIN, GERENTE |
| PUT | `/api/almacenes/{id}` | Actualizar almacén | ADMIN, GERENTE |
| DELETE | `/api/almacenes/{id}` | Eliminar (409 si tiene stock o compras) | ADMIN, GERENTE |
| GET | `/api/proveedores` | Listar · `texto` (RUC, razón social o nombre comercial) | Autenticado |
| GET | `/api/proveedores/{id}` | Obtener proveedor | Autenticado |
| POST | `/api/proveedores` | Crear proveedor (RUC de 11 dígitos) | ADMIN, GERENTE |
| PUT | `/api/proveedores/{id}` | Actualizar proveedor | ADMIN, GERENTE |
| DELETE | `/api/proveedores/{id}` | Eliminar (409 si tiene compras) | ADMIN, GERENTE |
| GET | `/api/tipos-comprobante` | Factura, boleta y guía de remisión | Autenticado |

### Inventario
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/inventario` | Stock por producto y almacén · `idAlmacen`, `idProducto`, `texto`, `soloConStock` | Autenticado |
| GET | `/api/inventario/alertas` | Productos con stock igual o menor al mínimo | Autenticado |
| GET | `/api/unidades` | Unidades por número de serie · `idProducto`, `idAlmacen`, `estado`, `serie` | Autenticado |

### Operaciones
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/compras` | Listar compras · `idProveedor`, `estado`, `desde`, `hasta` | Autenticado |
| GET | `/api/compras/{id}` | Detalle con números de serie | Autenticado |
| POST | `/api/compras` | Registrar compra: crea unidades, suma stock y escribe el kardex | ADMIN, GERENTE, ALMACENERO |
| PUT | `/api/compras/{id}/anular` | Anular compra (409 si alguna unidad ya salió) | ADMIN, GERENTE |
| GET | `/api/salidas` | Listar salidas · `tipo`, `estado`, `idAlmacen`, `desde`, `hasta` | Autenticado |
| GET | `/api/salidas/{id}` | Detalle con unidades y lo ya devuelto | Autenticado |
| POST | `/api/salidas` | Registrar salida (VENTA, DESPACHO o ARMADO) | ADMIN, GERENTE, ALMACENERO |
| PUT | `/api/salidas/{id}/anular` | Anular salida (409 si tiene devoluciones) | ADMIN, GERENTE |
| GET | `/api/devoluciones` | Listar devoluciones · `desde`, `hasta` | Autenticado |
| POST | `/api/devoluciones` | Registrar devolución (REINGRESO o BAJA) | ADMIN, GERENTE, ALMACENERO |
| GET | `/api/traslados` | Listar traslados · `idAlmacen`, `desde`, `hasta` | Autenticado |
| GET | `/api/traslados/{id}` | Detalle del traslado | Autenticado |
| POST | `/api/traslados` | Registrar traslado entre almacenes | ADMIN, GERENTE, ALMACENERO |
| POST | `/api/ajustes` | Ajuste POSITIVO o NEGATIVO con motivo | ADMIN, GERENTE |

### Kardex y dashboard
| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| GET | `/api/kardex` | Movimientos · `idProducto`, `idAlmacen`, `tipo`, `desde`, `hasta` | Autenticado |
| GET | `/api/dashboard` | Indicadores del panel principal | Autenticado |

**Listados paginados:** aceptan `page` (desde 0) y `size`, y responden
`{ contenido, pagina, tamanio, totalElementos, totalPaginas }`. Las fechas van en formato `yyyy-MM-dd`.

### Ejemplos

**Login**
```http
POST /api/auth/login
Content-Type: application/json

{ "email": "admin@inventech.pe", "password": "Inventech2026*" }
```

**Registrar una compra** (producto con número de serie, en dólares)
```json
{
  "idProveedor": 1, "idTipoComprobante": 1, "numeroComprobante": "F001-000123",
  "fechaCompra": "2026-12-09", "moneda": "USD", "tipoCambio": 3.75, "idAlmacen": 1,
  "detalles": [
    { "idProducto": 1, "cantidad": 2, "costoUnitario": 450.00, "series": ["SN-0001", "SN-0002"] }
  ]
}
```

**Registrar una salida** (los ids de las unidades se obtienen de `GET /api/unidades`)
```json
{
  "tipo": "VENTA", "idAlmacen": 1, "documentoReferencia": "B001-000045", "destinatario": "Cliente",
  "detalles": [ { "idProducto": 1, "cantidad": 1, "idsUnidades": [15] } ]
}
```

### Respuestas de error

Todos los errores usan el formato estándar **ProblemDetail** (RFC 9457):

```json
{
  "type": "about:blank",
  "title": "Regla de negocio",
  "status": 409,
  "detail": "Stock insuficiente de LAP-0001 en Almacén Central: hay 1 y se requieren 2",
  "instance": "/api/salidas",
  "timestamp": "2026-12-09T07:30:00Z"
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos (los errores de validación vienen en el campo `errores`) |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | El rol no tiene permiso para la operación |
| 404 | El recurso no existe |
| 409 | Regla de negocio: duplicado, stock insuficiente, registro en uso o modificado por otro usuario |

## Reglas de negocio principales

- **El stock solo cambia por operaciones** (compra, salida, devolución, traslado o ajuste). Cada una se guarda
  en **una sola transacción**: si algo falla, no se guarda nada.
- **Cada cambio de stock escribe una fila en el kardex** con el stock anterior y el resultante.
  Un trigger en SQL Server impide modificar o eliminar el kardex; los errores se corrigen con un ajuste.
- **Bloqueo optimista** (`@Version`) en el inventario: si dos usuarios modifican el mismo stock a la vez,
  el segundo recibe 409 en lugar de sobrescribir el valor.
- **Números de serie únicos por producto.** Una unidad solo puede salir o trasladarse si está DISPONIBLE en el
  almacén de origen.
- **Las compras y salidas no se editan ni se borran:** se anulan, y la anulación queda en el kardex.
- **El usuario de cada operación se toma del token**, nunca del cuerpo de la petición.

## Estructura del proyecto

```
src/main/java/pe/edu/inventech
├── config/        Configuración de Swagger (OpenAPI con JWT)
├── controller/    Endpoints REST
├── dto/           Datos de entrada y salida (records con Bean Validation)
├── exception/     Manejo global de errores (ProblemDetail)
├── mapper/        Conversión de entidades a DTO
├── model/         Entidades JPA y enums
├── repository/    Repositorios Spring Data JPA
├── security/      Seguridad: JWT, BCrypt, CORS y roles
└── service/       Lógica de negocio y transacciones
database/          Scripts de SQL Server
docs/              Roadmap del proyecto
```

## Pruebas

```bash
./mvnw test
```

**44 pruebas** contra `InventechDB`. Cada prueba revierte sus cambios al terminar (rollback), así que la base
queda igual.

- **Capa de datos** (insertar, actualizar, eliminar y listar): `UsuarioRepositoryTest`, `CategoriaRepositoryTest`,
  `MarcaRepositoryTest`, `ProductoRepositoryTest`, `AlmacenRepositoryTest`, `ProveedorRepositoryTest`.
- **Login y seguridad:** `AuthControllerTest` (200, 400, 401 y 403).
- **Operaciones:** `CompraServiceTest` y `OperacionesServiceTest`, que recorren compra → salida → devolución →
  traslado → ajuste y comprueban que el kardex cuadre con el stock.

## Flujo de trabajo con Git

- `master`: versión entregable.
- `develop`: integración.
- `feature/...`: una rama por tarea. Se integra a `develop` mediante **Pull Request**.

Mensajes de commit en español, con el formato `tipo(ámbito): descripción`. Por ejemplo:
`feat(compras): registrar compra con números de serie`.
