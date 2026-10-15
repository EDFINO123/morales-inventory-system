-- ============================================================================
--  CALZADOS MORALES - DATOS SEMILLA (SEED)
-- ============================================================================
--  Bases: auth_db, catalog_db, sales_db
--  Uso (Windows PowerShell):
--     & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p < backend\seed\datos_semilla.sql
--  Uso (Linux/Mac):
--     mysql -uroot -p < backend/seed/datos_semilla.sql
--
--  NOTAS:
--   * Es IDEMPOTENTE: crea las BD/tablas solo si no existen e inserta con
--     INSERT IGNORE, por lo que puede importarse varias veces sin duplicar.
--   * Se puede importar ANTES de arrancar los microservicios (crea el esquema)
--     o DESPUES (Hibernate ya habra creado las tablas; el seed solo agrega datos).
--   * Las ventas usan fechas relativas a NOW()/CURDATE() para que aparezcan en
--     el dashboard ("ingresos de hoy" y "ventas de la semana") sin importar
--     el dia en que se importe.
--
--  CREDENCIALES:
--     Admin    -> usuario: admin    / clave: admin123
--     Vendedor -> usuario: vendedor / clave: vendedor123
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
--  auth_db
-- ============================================================================
CREATE DATABASE IF NOT EXISTS `auth_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `auth_db`;

CREATE TABLE IF NOT EXISTS `roles` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `UKldv0v52e0udsh2h1rs0r0gw1n` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `usuarios` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `clave` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` bit(1) NOT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `usuario` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_rol` int NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `UK3m5n1w5trapxlbo2s42ugwdmd` (`usuario`),
  KEY `FK3kl77pehgupicftwfreqnjkll` (`id_rol`),
  CONSTRAINT `FK3kl77pehgupicftwfreqnjkll` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO `roles` (`id_rol`, `nombre`) VALUES (1,'Administrador');
INSERT IGNORE INTO `roles` (`id_rol`, `nombre`) VALUES (2,'Vendedor');

INSERT IGNORE INTO `usuarios` (`id_usuario`, `clave`, `estado`, `nombre`, `usuario`, `id_rol`) VALUES
  (1,'$2a$10$QAeInSaq14OSinp06GR0euZBsKnj2gIwSj/AgL3NKGY8zz8nwWMwm',1,'Admin','admin',1);
INSERT IGNORE INTO `usuarios` (`id_usuario`, `clave`, `estado`, `nombre`, `usuario`, `id_rol`) VALUES
  (2,'$2a$10$jbUOa5bd6A6UGApzPr87feJvLLHyfqWAlWUyIAAaSDDmPIa1byTYa',1,'Vendedor','vendedor',2);

-- ============================================================================
--  catalog_db
-- ============================================================================
CREATE DATABASE IF NOT EXISTS `catalog_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `catalog_db`;

CREATE TABLE IF NOT EXISTS `categorias` (
  `id_categoria` int NOT NULL AUTO_INCREMENT,
  `estado` bit(1) DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_categoria`),
  UNIQUE KEY `UKqcog8b7hps1hioi9onqwjdt6y` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `colores` (
  `id_color` int NOT NULL AUTO_INCREMENT,
  `codigo_hex` varchar(7) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` bit(1) NOT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_color`),
  UNIQUE KEY `UKfpxy8ua2mpn2smjt30ust88r4` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `materiales` (
  `id_material` int NOT NULL AUTO_INCREMENT,
  `estado` bit(1) NOT NULL,
  `tipo` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_material`),
  UNIQUE KEY `UK7w3kgyna91vr11sady9xwgq4b` (`tipo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `tallas` (
  `id_talla` int NOT NULL AUTO_INCREMENT,
  `estado` bit(1) NOT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_talla`),
  UNIQUE KEY `UKjgsbl1jyxbdogsu5o8xa51vn` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `productos` (
  `id_producto` int NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` bit(1) NOT NULL,
  `nombre` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `precio` decimal(38,2) NOT NULL,
  `id_categoria` int NOT NULL,
  `id_color` int DEFAULT NULL,
  `id_material` int DEFAULT NULL,
  PRIMARY KEY (`id_producto`),
  KEY `FKdtoa37luoxhhvbicrfiu5ygbj` (`id_categoria`),
  KEY `FKktn6dkuejfda6sy8i5l16dpf1` (`id_color`),
  KEY `FKgvlqa8rmwgr8k16ko1y9rxk4f` (`id_material`),
  CONSTRAINT `FKdtoa37luoxhhvbicrfiu5ygbj` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`),
  CONSTRAINT `FKgvlqa8rmwgr8k16ko1y9rxk4f` FOREIGN KEY (`id_material`) REFERENCES `materiales` (`id_material`),
  CONSTRAINT `FKktn6dkuejfda6sy8i5l16dpf1` FOREIGN KEY (`id_color`) REFERENCES `colores` (`id_color`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `producto_talla` (
  `stock` int NOT NULL,
  `id_producto` int NOT NULL,
  `id_talla` int NOT NULL,
  PRIMARY KEY (`id_producto`,`id_talla`),
  KEY `FKrfgodsfo5tg8rydugwxedfprq` (`id_talla`),
  CONSTRAINT `FK99wo1oathv3enbynnlvlkbcg3` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `FKrfgodsfo5tg8rydugwxedfprq` FOREIGN KEY (`id_talla`) REFERENCES `tallas` (`id_talla`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `producto_imagen` (
  `id_imagen` int NOT NULL AUTO_INCREMENT,
  `imagen_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_producto` int NOT NULL,
  PRIMARY KEY (`id_imagen`),
  KEY `FKaxmrhbbd6e4mf0tcy6fp0hap9` (`id_producto`),
  CONSTRAINT `FKaxmrhbbd6e4mf0tcy6fp0hap9` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Catalogos base ------------------------------------------------------------
INSERT IGNORE INTO `categorias` (`id_categoria`, `estado`, `nombre`) VALUES (1,1,'Deportivo');
INSERT IGNORE INTO `colores` (`id_color`, `codigo_hex`, `estado`, `nombre`) VALUES (1,'#2563eb',1,'Negro');
INSERT IGNORE INTO `materiales` (`id_material`, `estado`, `tipo`) VALUES (1,1,'Cuero');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (1,1,'42');

-- Catalogos ampliados -------------------------------------------------------
INSERT IGNORE INTO `categorias` (`id_categoria`, `estado`, `nombre`) VALUES (2,1,'Casual');
INSERT IGNORE INTO `categorias` (`id_categoria`, `estado`, `nombre`) VALUES (3,1,'Formal');
INSERT IGNORE INTO `categorias` (`id_categoria`, `estado`, `nombre`) VALUES (4,1,'Urbano');

INSERT IGNORE INTO `colores` (`id_color`, `codigo_hex`, `estado`, `nombre`) VALUES (2,'#ffffff',1,'Blanco');
INSERT IGNORE INTO `colores` (`id_color`, `codigo_hex`, `estado`, `nombre`) VALUES (3,'#8b4513',1,'Marron');
INSERT IGNORE INTO `colores` (`id_color`, `codigo_hex`, `estado`, `nombre`) VALUES (4,'#e11d48',1,'Rojo');

INSERT IGNORE INTO `materiales` (`id_material`, `estado`, `tipo`) VALUES (2,1,'Sintetico');
INSERT IGNORE INTO `materiales` (`id_material`, `estado`, `tipo`) VALUES (3,1,'Gamuza');
INSERT IGNORE INTO `materiales` (`id_material`, `estado`, `tipo`) VALUES (4,1,'Lona');

INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (2,1,'38');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (3,1,'39');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (4,1,'40');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (5,1,'41');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (6,1,'43');
INSERT IGNORE INTO `tallas` (`id_talla`, `estado`, `nombre`) VALUES (7,1,'44');

-- Productos -----------------------------------------------------------------
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (1,'Deportivo test',1,'Zapato Runner',99.90,1,1,1);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (2,'Segundo producto de prueba',1,'Zapato Deportivo 2',199.90,1,1,1);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (3,'Zapato casual de uso diario',1,'Zapato Casual Blanco',149.90,2,2,2);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (4,'Bota formal de cuero',1,'Bota Formal Negra',259.90,3,1,1);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (5,'Zapatilla urbana ligera',1,'Zapatilla Urbana Roja',179.90,4,4,4);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (6,'Mocasin de cuero marron',1,'Mocasin Cuero Marron',219.90,3,3,1);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (7,'Sandalia casual de verano',1,'Sandalia Casual',89.90,2,2,2);
INSERT IGNORE INTO `productos` (`id_producto`, `descripcion`, `estado`, `nombre`, `precio`, `id_categoria`, `id_color`, `id_material`) VALUES
  (8,'Zapato formal color guinda',1,'Zapato Formal Guinda',289.90,3,3,1);

-- Stock por talla (0 = AGOTADO, 1-3 = CRITICO, >=4 = DISPONIBLE) -------------
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (5,1,1), (0,1,3), (3,1,4), (30,1,6);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (1,2,1), (2,2,4), (20,2,5);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (0,3,4), (2,3,5), (15,3,7);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (1,4,6), (8,4,2), (10,4,7);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (4,5,5), (2,5,6);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (0,6,2), (6,6,3), (12,6,4);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (20,7,3), (25,7,5), (3,7,6);
INSERT IGNORE INTO `producto_talla` (`stock`, `id_producto`, `id_talla`) VALUES
  (5,8,7), (1,8,6);

-- ============================================================================
--  sales_db
-- ============================================================================
CREATE DATABASE IF NOT EXISTS `sales_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sales_db`;

CREATE TABLE IF NOT EXISTS `cliente` (
  `id_cliente` int NOT NULL AUTO_INCREMENT,
  `direccion` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` bit(1) DEFAULT NULL,
  `fecha_registro` date DEFAULT NULL,
  `telefono` varchar(9) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `UKcmxo70m08n43599l3h0h07cc6` (`email`),
  UNIQUE KEY `UKtk9b57e4h18v9aaf5poja1owu` (`telefono`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `persona_natural` (
  `apellido` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dni` varchar(8) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `genero` int NOT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_cliente` int NOT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `UK8f3gxaq5rt5j5ya8rxvm6xmp7` (`dni`),
  CONSTRAINT `FKi4plj7x0exxlprw25oetxx7eq` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `persona_juridica` (
  `razon_social` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `repre_legal` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ruc` varchar(11) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_cliente` int NOT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `UKndqbghurf46ekh7vcl9wkow5a` (`razon_social`),
  UNIQUE KEY `UKhevx0n36enxe4xopajgiknq0b` (`ruc`),
  CONSTRAINT `FK5trrr9l9i4e7uypmj7187ekmi` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `venta` (
  `id_venta` int NOT NULL AUTO_INCREMENT,
  `codigo_sincronizacion` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha` datetime(6) NOT NULL,
  `id_usuario` int NOT NULL,
  `metodo_pago` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre_vendedor` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `numero` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `origen` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `serie` varchar(5) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo_comprobante` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `total` decimal(38,2) NOT NULL,
  `id_cliente` int NOT NULL,
  PRIMARY KEY (`id_venta`),
  UNIQUE KEY `UKomk4wrmhsjnaoq4sgchdl3lns` (`codigo_sincronizacion`),
  KEY `FKsor2qmi3thao7a8or49vlohp9` (`id_cliente`),
  CONSTRAINT `FKsor2qmi3thao7a8or49vlohp9` FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_venta` (
  `id_detalle` int NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `id_producto` int NOT NULL,
  `id_talla` int DEFAULT NULL,
  `nombre_producto` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `precio` decimal(38,2) NOT NULL,
  `subtotal` decimal(38,2) NOT NULL,
  `talla` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_venta` int NOT NULL,
  PRIMARY KEY (`id_detalle`),
  KEY `FKoknpg31rxsqnjxrsu7iy47p1o` (`id_venta`),
  CONSTRAINT `FKoknpg31rxsqnjxrsu7iy47p1o` FOREIGN KEY (`id_venta`) REFERENCES `venta` (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Clientes base -------------------------------------------------------------
INSERT IGNORE INTO `cliente` (`id_cliente`, `direccion`, `email`, `estado`, `fecha_registro`, `telefono`) VALUES
  (1,'Av. Lima 123','cliente@correo.com',1,'2026-09-23','987654321');
INSERT IGNORE INTO `persona_natural` (`apellido`, `dni`, `genero`, `nombre`, `id_cliente`) VALUES
  ('Perez','12345678',1,'Juan',1);

-- Clientes ampliados --------------------------------------------------------
INSERT IGNORE INTO `cliente` (`id_cliente`, `direccion`, `email`, `estado`, `fecha_registro`, `telefono`) VALUES
  (2,'Jr. Puno 456','ana.gomez@correo.com',1,DATE_SUB(CURDATE(), INTERVAL 9 DAY),'911222333');
INSERT IGNORE INTO `cliente` (`id_cliente`, `direccion`, `email`, `estado`, `fecha_registro`, `telefono`) VALUES
  (3,'Av. Arequipa 789','luis.torres@correo.com',1,DATE_SUB(CURDATE(), INTERVAL 8 DAY),'922333444');
INSERT IGNORE INTO `cliente` (`id_cliente`, `direccion`, `email`, `estado`, `fecha_registro`, `telefono`) VALUES
  (4,'Calle Comercio 10','contacto@modasnorte.com',1,DATE_SUB(CURDATE(), INTERVAL 7 DAY),'933444555');
INSERT IGNORE INTO `cliente` (`id_cliente`, `direccion`, `email`, `estado`, `fecha_registro`, `telefono`) VALUES
  (5,'Av. Grau 321','ventas@boutiqueelsol.com',1,DATE_SUB(CURDATE(), INTERVAL 6 DAY),'944555666');

INSERT IGNORE INTO `persona_natural` (`apellido`, `dni`, `genero`, `nombre`, `id_cliente`) VALUES
  ('Gomez','23456789',2,'Ana',2);
INSERT IGNORE INTO `persona_natural` (`apellido`, `dni`, `genero`, `nombre`, `id_cliente`) VALUES
  ('Torres','34567890',1,'Luis',3);
INSERT IGNORE INTO `persona_juridica` (`razon_social`, `repre_legal`, `ruc`, `id_cliente`) VALUES
  ('Modas del Norte SAC','Carlos Diaz','20123456789',4);
INSERT IGNORE INTO `persona_juridica` (`razon_social`, `repre_legal`, `ruc`, `id_cliente`) VALUES
  ('Boutique El Sol EIRL','Maria Ruiz','20987654321',5);

-- Ventas base (historicas) --------------------------------------------------
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (1,NULL,'REGISTRADA','2026-09-23 11:27:12.376235',1,'Efectivo','Admin','000001','WEB','B001','Boleta',199.80,1);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (2,NULL,'REGISTRADA','2026-09-23 11:47:54.462414',1,'Efectivo','Admin','000002','WEB','B001','Boleta',199.80,1);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (3,NULL,'REGISTRADA','2026-09-24 03:25:14.728591',1,'Efectivo','Admin','000003','WEB','B001','Boleta',299.80,1);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (4,NULL,'REGISTRADA','2026-09-25 20:16:50.699273',1,'Efectivo','Admin','000004','WEB','B001','Boleta',299.80,1);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (5,NULL,'REGISTRADA','2026-09-30 02:00:26.859223',2,'Efectivo','Vendedor','000005','WEB','B001','Boleta',499.70,1);

INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (1,2,1,1,'Zapato Runner',99.90,199.80,'42',1);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (2,2,1,1,'Zapato Runner',99.90,199.80,'42',2);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (3,1,1,1,'Zapato Runner',99.90,99.90,'42',3);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (4,1,2,1,'Zapato Deportivo 2',199.90,199.90,'42',3);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (5,1,1,1,'Zapato Runner',99.90,99.90,'42',4);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (6,1,2,1,'Zapato Deportivo 2',199.90,199.90,'42',4);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (7,1,1,1,'Zapato Runner',99.90,99.90,'42',5);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (8,2,2,1,'Zapato Deportivo 2',199.90,399.80,'42',5);

-- Ventas recientes (fechas relativas: hoy y ultimos dias) -------------------
-- Para que el dashboard muestre "ingresos de hoy" y "ventas de la semana".
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (6,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 6 DAY),2,'Tarjeta','Vendedor','000006','WEB','B001','Boleta',239.80,2);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (7,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 5 DAY),1,'Efectivo','Admin','000007','WEB','B001','Boleta',519.80,3);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (8,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 4 DAY),2,'Tarjeta','Vendedor','000008','WEB','B001','Factura',509.80,4);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (9,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 3 DAY),1,'Efectivo','Admin','000009','WEB','B001','Boleta',179.90,1);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (10,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 2 DAY),2,'Yape','Vendedor','000010','WEB','B001','Boleta',269.70,5);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (11,NULL,'REGISTRADA',DATE_SUB(NOW(), INTERVAL 1 DAY),1,'Tarjeta','Admin','000011','WEB','B001','Factura',329.80,2);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (12,NULL,'REGISTRADA',NOW(),2,'Efectivo','Vendedor','000012','WEB','B001','Boleta',439.80,3);
INSERT IGNORE INTO `venta` (`id_venta`, `codigo_sincronizacion`, `estado`, `fecha`, `id_usuario`, `metodo_pago`, `nombre_vendedor`, `numero`, `origen`, `serie`, `tipo_comprobante`, `total`, `id_cliente`) VALUES
  (13,NULL,'REGISTRADA',NOW(),1,'Yape','Admin','000013','WEB','B001','Boleta',149.90,4);

INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (9,1,3,4,'Zapato Casual Blanco',149.90,149.90,'40',6);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (10,1,7,3,'Sandalia Casual',89.90,89.90,'39',6);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (11,2,4,6,'Bota Formal Negra',259.90,519.80,'43',7);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (12,1,8,7,'Zapato Formal Guinda',289.90,289.90,'44',8);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (13,1,6,2,'Mocasin Cuero Marron',219.90,219.90,'38',8);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (14,1,5,5,'Zapatilla Urbana Roja',179.90,179.90,'41',9);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (15,3,7,3,'Sandalia Casual',89.90,269.70,'39',10);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (16,1,3,4,'Zapato Casual Blanco',149.90,149.90,'40',11);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (17,1,5,5,'Zapatilla Urbana Roja',179.90,179.90,'41',11);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (18,2,6,2,'Mocasin Cuero Marron',219.90,439.80,'38',12);
INSERT IGNORE INTO `detalle_venta` (`id_detalle`, `cantidad`, `id_producto`, `id_talla`, `nombre_producto`, `precio`, `subtotal`, `talla`, `id_venta`) VALUES
  (19,1,3,4,'Zapato Casual Blanco',149.90,149.90,'40',13);

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
--  FIN DEL SEED
-- ============================================================================
