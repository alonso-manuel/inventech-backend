/* =====================================================================
   INVENTECH - Sistema web de gestión de inventario
   Script 01: creación de la base de datos y su estructura
   Motor: Microsoft SQL Server 2022 (Express)
   Ejecutar completo en SQL Server Management Studio (F5).
   ===================================================================== */

IF DB_ID(N'InventechDB') IS NULL
    CREATE DATABASE InventechDB COLLATE Modern_Spanish_CI_AS;
GO

USE InventechDB;
GO

/* ---------------------------------------------------------------------
   Limpieza (permite volver a ejecutar el script). Orden inverso a las FK.
   --------------------------------------------------------------------- */
DROP VIEW  IF EXISTS dbo.vw_stock_bajo;
DROP VIEW  IF EXISTS dbo.vw_valorizacion_inventario;
DROP TABLE IF EXISTS dbo.movimiento;
DROP TABLE IF EXISTS dbo.detalle_traslado;
DROP TABLE IF EXISTS dbo.traslado;
DROP TABLE IF EXISTS dbo.devolucion;
DROP TABLE IF EXISTS dbo.detalle_salida;
DROP TABLE IF EXISTS dbo.salida;
DROP TABLE IF EXISTS dbo.unidad_serie;
DROP TABLE IF EXISTS dbo.detalle_compra;
DROP TABLE IF EXISTS dbo.compra;
DROP TABLE IF EXISTS dbo.tipo_comprobante;
DROP TABLE IF EXISTS dbo.proveedor;
DROP TABLE IF EXISTS dbo.inventario;
DROP TABLE IF EXISTS dbo.almacen;
DROP TABLE IF EXISTS dbo.producto_caracteristica;
DROP TABLE IF EXISTS dbo.producto;
DROP TABLE IF EXISTS dbo.subcategoria_caracteristica;
DROP TABLE IF EXISTS dbo.caracteristica;
DROP TABLE IF EXISTS dbo.marca;
DROP TABLE IF EXISTS dbo.subcategoria;
DROP TABLE IF EXISTS dbo.categoria;
DROP TABLE IF EXISTS dbo.auditoria;
DROP TABLE IF EXISTS dbo.usuario;
DROP TABLE IF EXISTS dbo.rol;
GO

/* =====================================================================
   1. SEGURIDAD
   ===================================================================== */
CREATE TABLE dbo.rol (
    id_rol          INT IDENTITY(1,1) NOT NULL,
    nombre          NVARCHAR(30)      NOT NULL,
    descripcion     NVARCHAR(150)     NULL,
    CONSTRAINT pk_rol        PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre),
    CONSTRAINT ck_rol_nombre CHECK (nombre IN (N'ADMIN', N'GERENTE', N'ALMACENERO', N'AUDITOR'))
);

CREATE TABLE dbo.usuario (
    id_usuario      INT IDENTITY(1,1) NOT NULL,
    nombres         NVARCHAR(100)     NOT NULL,
    apellidos       NVARCHAR(100)     NOT NULL,
    email           NVARCHAR(150)     NOT NULL,
    password_hash   NVARCHAR(100)     NOT NULL,          -- hash BCrypt (60 caracteres)
    id_rol          INT               NOT NULL,
    activo          BIT               NOT NULL CONSTRAINT df_usuario_activo DEFAULT (1),
    fecha_creacion  DATETIME2(0)      NOT NULL CONSTRAINT df_usuario_fecha  DEFAULT (SYSDATETIME()),
    ultimo_acceso   DATETIME2(0)      NULL,
    CONSTRAINT pk_usuario       PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_rol   FOREIGN KEY (id_rol) REFERENCES dbo.rol (id_rol)
);

CREATE TABLE dbo.auditoria (
    id_auditoria    BIGINT IDENTITY(1,1) NOT NULL,
    id_usuario      INT               NULL,              -- NULL en intentos de login fallidos
    email_intento   NVARCHAR(150)     NULL,
    accion          NVARCHAR(20)      NOT NULL,
    entidad         NVARCHAR(50)      NULL,              -- tabla afectada
    id_entidad      INT               NULL,              -- id del registro afectado
    detalle         NVARCHAR(500)     NULL,
    ip              NVARCHAR(45)      NULL,
    fecha           DATETIME2(0)      NOT NULL CONSTRAINT df_auditoria_fecha DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_auditoria         PRIMARY KEY (id_auditoria),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (id_usuario) REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_auditoria_accion  CHECK (accion IN (N'LOGIN_EXITOSO', N'LOGIN_FALLIDO', N'CREAR', N'ACTUALIZAR', N'ELIMINAR', N'ANULAR'))
);

/* =====================================================================
   2. CATÁLOGO
   ===================================================================== */
CREATE TABLE dbo.categoria (
    id_categoria    INT IDENTITY(1,1) NOT NULL,
    nombre          NVARCHAR(50)      NOT NULL,
    activo          BIT               NOT NULL CONSTRAINT df_categoria_activo DEFAULT (1),
    CONSTRAINT pk_categoria        PRIMARY KEY (id_categoria),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE dbo.subcategoria (
    id_subcategoria INT IDENTITY(1,1) NOT NULL,
    id_categoria    INT               NOT NULL,
    nombre          NVARCHAR(60)      NOT NULL,
    activo          BIT               NOT NULL CONSTRAINT df_subcategoria_activo DEFAULT (1),
    CONSTRAINT pk_subcategoria           PRIMARY KEY (id_subcategoria),
    CONSTRAINT uq_subcategoria_nombre    UNIQUE (id_categoria, nombre),
    CONSTRAINT fk_subcategoria_categoria FOREIGN KEY (id_categoria) REFERENCES dbo.categoria (id_categoria)
);

CREATE TABLE dbo.marca (
    id_marca        INT IDENTITY(1,1) NOT NULL,
    nombre          NVARCHAR(50)      NOT NULL,
    activo          BIT               NOT NULL CONSTRAINT df_marca_activo DEFAULT (1),
    CONSTRAINT pk_marca        PRIMARY KEY (id_marca),
    CONSTRAINT uq_marca_nombre UNIQUE (nombre)
);

-- Atributos de la ficha técnica (Procesador, Memoria RAM, Pulgadas, ...)
CREATE TABLE dbo.caracteristica (
    id_caracteristica INT IDENTITY(1,1) NOT NULL,
    nombre            NVARCHAR(50)      NOT NULL,
    es_filtro         BIT               NOT NULL CONSTRAINT df_caracteristica_filtro DEFAULT (0),  -- se usa para filtrar el catálogo
    CONSTRAINT pk_caracteristica        PRIMARY KEY (id_caracteristica),
    CONSTRAINT uq_caracteristica_nombre UNIQUE (nombre)
);

-- Plantilla de ficha técnica: qué características aplican a cada subcategoría (relación N:M)
CREATE TABLE dbo.subcategoria_caracteristica (
    id_subcategoria   INT NOT NULL,
    id_caracteristica INT NOT NULL,
    CONSTRAINT pk_subcategoria_caracteristica PRIMARY KEY (id_subcategoria, id_caracteristica),
    CONSTRAINT fk_subcat_car_subcategoria     FOREIGN KEY (id_subcategoria)   REFERENCES dbo.subcategoria (id_subcategoria) ON DELETE CASCADE,
    CONSTRAINT fk_subcat_car_caracteristica   FOREIGN KEY (id_caracteristica) REFERENCES dbo.caracteristica (id_caracteristica)
);

CREATE TABLE dbo.producto (
    id_producto           INT IDENTITY(1,1) NOT NULL,
    sku                   NVARCHAR(20)      NOT NULL,
    nombre                NVARCHAR(200)     NOT NULL,
    descripcion           NVARCHAR(MAX)     NULL,
    id_subcategoria       INT               NOT NULL,
    id_marca              INT               NOT NULL,
    modelo                NVARCHAR(80)      NULL,
    numero_parte          NVARCHAR(50)      NULL,
    upc                   NVARCHAR(13)      NULL,
    garantia_meses        INT               NOT NULL CONSTRAINT df_producto_garantia DEFAULT (0),
    precio_referencia_usd DECIMAL(12,2)     NULL,
    stock_minimo          INT               NOT NULL CONSTRAINT df_producto_stockmin DEFAULT (0),
    controla_serie        BIT               NOT NULL CONSTRAINT df_producto_serie    DEFAULT (1),  -- 1: cada unidad se registra con su número de serie
    activo                BIT               NOT NULL CONSTRAINT df_producto_activo   DEFAULT (1),
    fecha_creacion        DATETIME2(0)      NOT NULL CONSTRAINT df_producto_fecha    DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_producto              PRIMARY KEY (id_producto),
    CONSTRAINT uq_producto_sku          UNIQUE (sku),
    CONSTRAINT fk_producto_subcategoria FOREIGN KEY (id_subcategoria) REFERENCES dbo.subcategoria (id_subcategoria),
    CONSTRAINT fk_producto_marca        FOREIGN KEY (id_marca)        REFERENCES dbo.marca (id_marca),
    CONSTRAINT ck_producto_garantia     CHECK (garantia_meses >= 0),
    CONSTRAINT ck_producto_precio       CHECK (precio_referencia_usd IS NULL OR precio_referencia_usd >= 0),
    CONSTRAINT ck_producto_stockmin     CHECK (stock_minimo >= 0)
);
CREATE INDEX ix_producto_subcategoria ON dbo.producto (id_subcategoria);
CREATE INDEX ix_producto_marca        ON dbo.producto (id_marca);

-- Valores de la ficha técnica de cada producto
CREATE TABLE dbo.producto_caracteristica (
    id_producto_caracteristica INT IDENTITY(1,1) NOT NULL,
    id_producto                INT               NOT NULL,
    id_caracteristica          INT               NOT NULL,
    valor                      NVARCHAR(150)     NOT NULL,
    CONSTRAINT pk_producto_caracteristica PRIMARY KEY (id_producto_caracteristica),
    CONSTRAINT uq_producto_caracteristica UNIQUE (id_producto, id_caracteristica),
    CONSTRAINT fk_prod_car_producto       FOREIGN KEY (id_producto)       REFERENCES dbo.producto (id_producto) ON DELETE CASCADE,
    CONSTRAINT fk_prod_car_caracteristica FOREIGN KEY (id_caracteristica) REFERENCES dbo.caracteristica (id_caracteristica)
);

/* =====================================================================
   3. ALMACENES Y STOCK
   ===================================================================== */
CREATE TABLE dbo.almacen (
    id_almacen      INT IDENTITY(1,1) NOT NULL,
    nombre          NVARCHAR(60)      NOT NULL,
    direccion       NVARCHAR(200)     NULL,
    activo          BIT               NOT NULL CONSTRAINT df_almacen_activo DEFAULT (1),
    CONSTRAINT pk_almacen        PRIMARY KEY (id_almacen),
    CONSTRAINT uq_almacen_nombre UNIQUE (nombre)
);

-- Stock actual por producto y almacén. "version" se mapea con @Version (bloqueo optimista).
CREATE TABLE dbo.inventario (
    id_inventario        INT IDENTITY(1,1) NOT NULL,
    id_producto          INT               NOT NULL,
    id_almacen           INT               NOT NULL,
    stock                INT               NOT NULL CONSTRAINT df_inventario_stock   DEFAULT (0),
    version              INT               NOT NULL CONSTRAINT df_inventario_version DEFAULT (0),
    fecha_actualizacion  DATETIME2(0)      NOT NULL CONSTRAINT df_inventario_fecha   DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_inventario          PRIMARY KEY (id_inventario),
    CONSTRAINT uq_inventario          UNIQUE (id_producto, id_almacen),
    CONSTRAINT fk_inventario_producto FOREIGN KEY (id_producto) REFERENCES dbo.producto (id_producto),
    CONSTRAINT fk_inventario_almacen  FOREIGN KEY (id_almacen)  REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT ck_inventario_stock    CHECK (stock >= 0)
);

/* =====================================================================
   4. PROVEEDORES Y COMPRAS (ENTRADAS)
   ===================================================================== */
CREATE TABLE dbo.proveedor (
    id_proveedor     INT IDENTITY(1,1) NOT NULL,
    ruc              CHAR(11)          NOT NULL,
    razon_social     NVARCHAR(150)     NOT NULL,
    nombre_comercial NVARCHAR(100)     NULL,
    telefono         NVARCHAR(20)      NULL,
    email            NVARCHAR(150)     NULL,
    direccion        NVARCHAR(200)     NULL,
    activo           BIT               NOT NULL CONSTRAINT df_proveedor_activo DEFAULT (1),
    CONSTRAINT pk_proveedor     PRIMARY KEY (id_proveedor),
    CONSTRAINT uq_proveedor_ruc UNIQUE (ruc),
    CONSTRAINT ck_proveedor_ruc CHECK (ruc NOT LIKE '%[^0-9]%' AND LEFT(ruc, 2) IN ('10', '15', '17', '20'))
);

CREATE TABLE dbo.tipo_comprobante (
    id_tipo_comprobante INT IDENTITY(1,1) NOT NULL,
    nombre              NVARCHAR(30)      NOT NULL,
    CONSTRAINT pk_tipo_comprobante        PRIMARY KEY (id_tipo_comprobante),
    CONSTRAINT uq_tipo_comprobante_nombre UNIQUE (nombre)
);

-- Cabecera de la compra. El total NO se almacena: se calcula desde detalle_compra.
CREATE TABLE dbo.compra (
    id_compra           INT IDENTITY(1,1) NOT NULL,
    id_proveedor        INT               NOT NULL,
    id_tipo_comprobante INT               NOT NULL,
    numero_comprobante  NVARCHAR(30)      NOT NULL,
    fecha_compra        DATE              NOT NULL,
    moneda              CHAR(3)           NOT NULL CONSTRAINT df_compra_moneda DEFAULT ('PEN'),
    tipo_cambio         DECIMAL(8,4)      NULL,              -- obligatorio si la compra es en USD
    id_almacen          INT               NOT NULL,          -- almacén donde ingresa la mercadería
    estado              NVARCHAR(15)      NOT NULL CONSTRAINT df_compra_estado DEFAULT (N'REGISTRADA'),
    observacion         NVARCHAR(300)     NULL,
    id_usuario          INT               NOT NULL,
    fecha_registro      DATETIME2(0)      NOT NULL CONSTRAINT df_compra_fecha DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_compra             PRIMARY KEY (id_compra),
    CONSTRAINT uq_compra_comprobante UNIQUE (id_proveedor, id_tipo_comprobante, numero_comprobante),
    CONSTRAINT fk_compra_proveedor   FOREIGN KEY (id_proveedor)        REFERENCES dbo.proveedor (id_proveedor),
    CONSTRAINT fk_compra_tipo        FOREIGN KEY (id_tipo_comprobante) REFERENCES dbo.tipo_comprobante (id_tipo_comprobante),
    CONSTRAINT fk_compra_almacen     FOREIGN KEY (id_almacen)          REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_compra_usuario     FOREIGN KEY (id_usuario)          REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_compra_moneda      CHECK (moneda IN ('PEN', 'USD')),
    CONSTRAINT ck_compra_tipo_cambio CHECK ((moneda = 'PEN' AND tipo_cambio IS NULL) OR (moneda = 'USD' AND tipo_cambio > 0)),
    CONSTRAINT ck_compra_estado      CHECK (estado IN (N'REGISTRADA', N'ANULADA'))
);
CREATE INDEX ix_compra_fecha ON dbo.compra (fecha_compra);

CREATE TABLE dbo.detalle_compra (
    id_detalle_compra INT IDENTITY(1,1) NOT NULL,
    id_compra         INT               NOT NULL,
    id_producto       INT               NOT NULL,
    cantidad          INT               NOT NULL,
    costo_unitario    DECIMAL(12,2)     NOT NULL,            -- en la moneda de la compra
    CONSTRAINT pk_detalle_compra          PRIMARY KEY (id_detalle_compra),
    CONSTRAINT uq_detalle_compra_producto UNIQUE (id_compra, id_producto),
    CONSTRAINT fk_detalle_compra_compra   FOREIGN KEY (id_compra)   REFERENCES dbo.compra (id_compra) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_compra_producto FOREIGN KEY (id_producto) REFERENCES dbo.producto (id_producto),
    CONSTRAINT ck_detalle_compra_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_compra_costo    CHECK (costo_unitario >= 0)
);

/* =====================================================================
   5. UNIDADES CON NÚMERO DE SERIE
   ===================================================================== */
-- Cada equipo físico. id_producto se guarda también porque una unidad puede ingresar
-- por ajuste (sin compra); id_detalle_compra es NULL en ese caso.
CREATE TABLE dbo.unidad_serie (
    id_unidad         INT IDENTITY(1,1) NOT NULL,
    id_producto       INT               NOT NULL,
    numero_serie      NVARCHAR(60)      NOT NULL,
    id_almacen        INT               NOT NULL,          -- ubicación actual
    id_detalle_compra INT               NULL,
    estado            NVARCHAR(15)      NOT NULL CONSTRAINT df_unidad_estado DEFAULT (N'DISPONIBLE'),
    fecha_ingreso     DATETIME2(0)      NOT NULL CONSTRAINT df_unidad_fecha  DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_unidad_serie         PRIMARY KEY (id_unidad),
    CONSTRAINT uq_unidad_serie         UNIQUE (id_producto, numero_serie),
    CONSTRAINT fk_unidad_producto      FOREIGN KEY (id_producto)       REFERENCES dbo.producto (id_producto),
    CONSTRAINT fk_unidad_almacen       FOREIGN KEY (id_almacen)        REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_unidad_detalle       FOREIGN KEY (id_detalle_compra) REFERENCES dbo.detalle_compra (id_detalle_compra),
    CONSTRAINT ck_unidad_estado        CHECK (estado IN (N'DISPONIBLE', N'VENDIDO', N'EN_GARANTIA', N'DEFECTUOSO', N'BAJA'))
);
CREATE INDEX ix_unidad_almacen_estado ON dbo.unidad_serie (id_almacen, estado);

/* =====================================================================
   6. SALIDAS Y DEVOLUCIONES
   ===================================================================== */
CREATE TABLE dbo.salida (
    id_salida            INT IDENTITY(1,1) NOT NULL,
    tipo                 NVARCHAR(15)      NOT NULL,
    id_almacen           INT               NOT NULL,       -- almacén de origen
    documento_referencia NVARCHAR(30)      NULL,           -- boleta, factura u orden del cliente
    destinatario         NVARCHAR(150)     NULL,
    fecha_salida         DATETIME2(0)      NOT NULL CONSTRAINT df_salida_fecha  DEFAULT (SYSDATETIME()),
    estado               NVARCHAR(15)      NOT NULL CONSTRAINT df_salida_estado DEFAULT (N'REGISTRADA'),
    observacion          NVARCHAR(300)     NULL,
    id_usuario           INT               NOT NULL,
    CONSTRAINT pk_salida         PRIMARY KEY (id_salida),
    CONSTRAINT fk_salida_almacen FOREIGN KEY (id_almacen) REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_salida_usuario FOREIGN KEY (id_usuario) REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_salida_tipo    CHECK (tipo IN (N'VENTA', N'DESPACHO', N'ARMADO')),
    CONSTRAINT ck_salida_estado  CHECK (estado IN (N'REGISTRADA', N'ANULADA'))
);
CREATE INDEX ix_salida_fecha ON dbo.salida (fecha_salida);

-- Productos con serie: una fila por unidad (cantidad = 1). Sin serie: id_unidad NULL.
CREATE TABLE dbo.detalle_salida (
    id_detalle_salida INT IDENTITY(1,1) NOT NULL,
    id_salida         INT               NOT NULL,
    id_producto       INT               NOT NULL,
    id_unidad         INT               NULL,
    cantidad          INT               NOT NULL,
    CONSTRAINT pk_detalle_salida          PRIMARY KEY (id_detalle_salida),
    CONSTRAINT fk_detalle_salida_salida   FOREIGN KEY (id_salida)   REFERENCES dbo.salida (id_salida) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_salida_producto FOREIGN KEY (id_producto) REFERENCES dbo.producto (id_producto),
    CONSTRAINT fk_detalle_salida_unidad   FOREIGN KEY (id_unidad)   REFERENCES dbo.unidad_serie (id_unidad),
    CONSTRAINT ck_detalle_salida_cantidad CHECK (cantidad > 0 AND (id_unidad IS NULL OR cantidad = 1))
);

-- La unidad devuelta se obtiene del detalle de salida (no se repite aquí).
CREATE TABLE dbo.devolucion (
    id_devolucion     INT IDENTITY(1,1) NOT NULL,
    id_detalle_salida INT               NOT NULL,
    cantidad          INT               NOT NULL CONSTRAINT df_devolucion_cantidad DEFAULT (1),
    motivo            NVARCHAR(300)     NOT NULL,
    destino           NVARCHAR(15)      NOT NULL,          -- REINGRESO: vuelve al stock | BAJA: se descarta
    id_almacen        INT               NOT NULL,          -- almacén que recibe la devolución
    fecha             DATETIME2(0)      NOT NULL CONSTRAINT df_devolucion_fecha DEFAULT (SYSDATETIME()),
    id_usuario        INT               NOT NULL,
    CONSTRAINT pk_devolucion          PRIMARY KEY (id_devolucion),
    CONSTRAINT fk_devolucion_detalle  FOREIGN KEY (id_detalle_salida) REFERENCES dbo.detalle_salida (id_detalle_salida),
    CONSTRAINT fk_devolucion_almacen  FOREIGN KEY (id_almacen)        REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_devolucion_usuario  FOREIGN KEY (id_usuario)        REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_devolucion_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_devolucion_destino  CHECK (destino IN (N'REINGRESO', N'BAJA'))
);

/* =====================================================================
   7. TRASLADOS ENTRE ALMACENES
   ===================================================================== */
CREATE TABLE dbo.traslado (
    id_traslado        INT IDENTITY(1,1) NOT NULL,
    id_almacen_origen  INT               NOT NULL,
    id_almacen_destino INT               NOT NULL,
    fecha              DATETIME2(0)      NOT NULL CONSTRAINT df_traslado_fecha DEFAULT (SYSDATETIME()),
    observacion        NVARCHAR(300)     NULL,
    id_usuario         INT               NOT NULL,
    CONSTRAINT pk_traslado          PRIMARY KEY (id_traslado),
    CONSTRAINT fk_traslado_origen   FOREIGN KEY (id_almacen_origen)  REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_traslado_destino  FOREIGN KEY (id_almacen_destino) REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_traslado_usuario  FOREIGN KEY (id_usuario)         REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_traslado_almacen  CHECK (id_almacen_origen <> id_almacen_destino)
);

CREATE TABLE dbo.detalle_traslado (
    id_detalle_traslado INT IDENTITY(1,1) NOT NULL,
    id_traslado         INT               NOT NULL,
    id_producto         INT               NOT NULL,
    id_unidad           INT               NULL,
    cantidad            INT               NOT NULL,
    CONSTRAINT pk_detalle_traslado          PRIMARY KEY (id_detalle_traslado),
    CONSTRAINT fk_detalle_traslado_traslado FOREIGN KEY (id_traslado) REFERENCES dbo.traslado (id_traslado) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_traslado_producto FOREIGN KEY (id_producto) REFERENCES dbo.producto (id_producto),
    CONSTRAINT fk_detalle_traslado_unidad   FOREIGN KEY (id_unidad)   REFERENCES dbo.unidad_serie (id_unidad),
    CONSTRAINT ck_detalle_traslado_cantidad CHECK (cantidad > 0 AND (id_unidad IS NULL OR cantidad = 1))
);

/* =====================================================================
   8. KARDEX (historial inalterable de movimientos)
   Cada cambio de stock genera una fila. Los ajustes se registran aquí
   directamente con su motivo. Un traslado genera dos filas (salida y entrada).
   ===================================================================== */
CREATE TABLE dbo.movimiento (
    id_movimiento    BIGINT IDENTITY(1,1) NOT NULL,
    id_producto      INT               NOT NULL,
    id_almacen       INT               NOT NULL,
    id_unidad        INT               NULL,
    tipo             NVARCHAR(20)      NOT NULL,
    cantidad         INT               NOT NULL,
    stock_anterior   INT               NOT NULL,
    stock_resultante INT               NOT NULL,
    costo_unitario   DECIMAL(12,2)     NULL,
    motivo           NVARCHAR(300)     NULL,
    id_compra        INT               NULL,               -- documento que originó el movimiento
    id_salida        INT               NULL,
    id_devolucion    INT               NULL,
    id_traslado      INT               NULL,
    id_usuario       INT               NOT NULL,
    fecha            DATETIME2(0)      NOT NULL CONSTRAINT df_movimiento_fecha DEFAULT (SYSDATETIME()),
    CONSTRAINT pk_movimiento            PRIMARY KEY (id_movimiento),
    CONSTRAINT fk_movimiento_producto   FOREIGN KEY (id_producto)   REFERENCES dbo.producto (id_producto),
    CONSTRAINT fk_movimiento_almacen    FOREIGN KEY (id_almacen)    REFERENCES dbo.almacen (id_almacen),
    CONSTRAINT fk_movimiento_unidad     FOREIGN KEY (id_unidad)     REFERENCES dbo.unidad_serie (id_unidad),
    CONSTRAINT fk_movimiento_compra     FOREIGN KEY (id_compra)     REFERENCES dbo.compra (id_compra),
    CONSTRAINT fk_movimiento_salida     FOREIGN KEY (id_salida)     REFERENCES dbo.salida (id_salida),
    CONSTRAINT fk_movimiento_devolucion FOREIGN KEY (id_devolucion) REFERENCES dbo.devolucion (id_devolucion),
    CONSTRAINT fk_movimiento_traslado   FOREIGN KEY (id_traslado)   REFERENCES dbo.traslado (id_traslado),
    CONSTRAINT fk_movimiento_usuario    FOREIGN KEY (id_usuario)    REFERENCES dbo.usuario (id_usuario),
    CONSTRAINT ck_movimiento_tipo       CHECK (tipo IN (N'ENTRADA_COMPRA', N'SALIDA', N'DEVOLUCION', N'TRASLADO_SALIDA',
                                                        N'TRASLADO_ENTRADA', N'AJUSTE_POSITIVO', N'AJUSTE_NEGATIVO')),
    CONSTRAINT ck_movimiento_cantidad   CHECK (cantidad > 0 AND stock_anterior >= 0 AND stock_resultante >= 0),
    -- El stock resultante debe cuadrar con el tipo de movimiento
    CONSTRAINT ck_movimiento_saldo      CHECK (
          (tipo IN (N'ENTRADA_COMPRA', N'DEVOLUCION', N'TRASLADO_ENTRADA', N'AJUSTE_POSITIVO') AND stock_resultante = stock_anterior + cantidad)
       OR (tipo IN (N'SALIDA', N'TRASLADO_SALIDA', N'AJUSTE_NEGATIVO')                         AND stock_resultante = stock_anterior - cantidad)),
    -- Los ajustes exigen motivo; los demás tipos exigen su documento de origen
    CONSTRAINT ck_movimiento_origen     CHECK (
          (tipo LIKE N'AJUSTE%'          AND motivo IS NOT NULL)
       OR (tipo = N'ENTRADA_COMPRA'      AND id_compra     IS NOT NULL)
       OR (tipo = N'SALIDA'              AND id_salida     IS NOT NULL)
       OR (tipo = N'DEVOLUCION'          AND id_devolucion IS NOT NULL)
       OR (tipo LIKE N'TRASLADO%'        AND id_traslado   IS NOT NULL))
);
CREATE INDEX ix_movimiento_kardex ON dbo.movimiento (id_producto, id_almacen, fecha);
GO

-- El kardex no se modifica ni se elimina: las correcciones se hacen con un nuevo ajuste.
CREATE OR ALTER TRIGGER dbo.tr_movimiento_inalterable
ON dbo.movimiento
INSTEAD OF UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    THROW 50001, N'El kardex es inalterable: registre un ajuste en lugar de modificar o eliminar movimientos.', 1;
END;
GO

/* =====================================================================
   9. VISTAS PARA EL DASHBOARD
   ===================================================================== */
-- Valorización: stock actual x costo promedio ponderado de las compras registradas (en soles)
CREATE OR ALTER VIEW dbo.vw_valorizacion_inventario AS
WITH costo AS (
    SELECT dc.id_producto,
           SUM(dc.cantidad * dc.costo_unitario * CASE c.moneda WHEN 'USD' THEN c.tipo_cambio ELSE 1 END)
             / NULLIF(SUM(dc.cantidad), 0) AS costo_promedio_pen
    FROM dbo.detalle_compra dc
    JOIN dbo.compra c ON c.id_compra = dc.id_compra AND c.estado = N'REGISTRADA'
    GROUP BY dc.id_producto
)
SELECT i.id_producto, p.sku, p.nombre AS producto, i.id_almacen, a.nombre AS almacen, i.stock,
       CAST(ISNULL(co.costo_promedio_pen, 0) AS DECIMAL(12,2))           AS costo_promedio_pen,
       CAST(i.stock * ISNULL(co.costo_promedio_pen, 0) AS DECIMAL(14,2)) AS valor_total_pen
FROM dbo.inventario i
JOIN dbo.producto p ON p.id_producto = i.id_producto
JOIN dbo.almacen  a ON a.id_almacen  = i.id_almacen
LEFT JOIN costo  co ON co.id_producto = i.id_producto;
GO

-- Productos activos cuyo stock total es igual o menor al stock mínimo
CREATE OR ALTER VIEW dbo.vw_stock_bajo AS
SELECT p.id_producto, p.sku, p.nombre AS producto, p.stock_minimo,
       ISNULL(SUM(i.stock), 0) AS stock_total
FROM dbo.producto p
LEFT JOIN dbo.inventario i ON i.id_producto = p.id_producto
WHERE p.activo = 1
GROUP BY p.id_producto, p.sku, p.nombre, p.stock_minimo
HAVING ISNULL(SUM(i.stock), 0) <= p.stock_minimo;
GO

PRINT N'Estructura de InventechDB creada correctamente.';
GO
