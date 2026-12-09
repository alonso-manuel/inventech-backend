# Base de datos InventechDB (SQL Server)

Scripts para crear la base de datos de Inventech en **SQL Server 2022** o superior.

| Script | Contenido |
|---|---|
| `01_inventech_estructura.sql` | Crea `InventechDB` con sus 23 tablas, el trigger `tr_movimiento_inalterable` (el kardex no se modifica ni se elimina) y las vistas `vw_valorizacion_inventario` y `vw_stock_bajo`. |
| `02_inventech_datos.sql` | Datos iniciales: roles, 4 usuarios de prueba, catálogo de productos (categorías, subcategorías, marcas, características y fichas técnicas), almacenes, proveedores y tipos de comprobante. No incluye datos personales. |

## Cómo ejecutarlos

1. Abrir **SQL Server Management Studio (SSMS)** y conectarse a `localhost` (puerto 1433).
2. Abrir y ejecutar **`01_inventech_estructura.sql`** (F5). Crea la base si no existe y vuelve a crear todas sus tablas.
   **Cuidado:** si `InventechDB` ya existe, se borran sus tablas y todos sus datos (compras, salidas, kardex).
3. Abrir y ejecutar **`02_inventech_datos.sql`** (F5).

> El servidor debe tener **autenticación mixta** (Windows y SQL Server) y el protocolo **TCP/IP habilitado en el puerto 1433**
> (SQL Server Configuration Manager → Protocolos de MSSQLSERVER → TCP/IP).

## Usuarios de prueba

Contraseña de todos: `Inventech2026*` (guardada con BCrypt).

| Correo | Rol |
|---|---|
| admin@inventech.pe | ADMIN |
| gerente@inventech.pe | GERENTE |
| almacen@inventech.pe | ALMACENERO |
| auditor@inventech.pe | AUDITOR |

## Conexión desde el backend

Copiar `src/main/resources/secretos.properties.example` como `secretos.properties` (misma carpeta)
y escribir el usuario y la contraseña de **tu** SQL Server. Ese archivo no se sube a GitHub.
