-- Base de HECMA Comercializadora.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS hecma
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;

USE hecma;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  run VARCHAR(12) NOT NULL UNIQUE,
  correo VARCHAR(100) NOT NULL UNIQUE,
  nombre VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100),
  password VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  nombre_usuario VARCHAR(40) NULL UNIQUE,
  foto_perfil LONGTEXT NULL
);

ALTER TABLE usuarios MODIFY password VARCHAR(100) NOT NULL;

CREATE TABLE IF NOT EXISTS perfiles_vendedor (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL UNIQUE,
  nombre_tienda VARCHAR(150) NOT NULL,
  descripcion TEXT,
  ciudad VARCHAR(80),
  CONSTRAINT fk_perfil_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS productos (
  id VARCHAR(120) PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  marca VARCHAR(150) NOT NULL,
  precio DECIMAL(10,2) NOT NULL DEFAULT 0,
  anio VARCHAR(10) DEFAULT '2024',
  categoria VARCHAR(60) NOT NULL DEFAULT 'Limpiadores multipropósito',
  imagen LONGTEXT NOT NULL,
  descripcion TEXT,
  vendedor_id BIGINT NULL,
  CONSTRAINT fk_producto_vendedor FOREIGN KEY (vendedor_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS ofertas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  producto_id VARCHAR(120) NOT NULL UNIQUE,
  precio_oferta DECIMAL(10,2) NOT NULL,
  porcentaje INT NOT NULL,
  activa TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_oferta_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
);

CREATE TABLE IF NOT EXISTS carritos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL UNIQUE,
  CONSTRAINT fk_carrito_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS carrito_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  carrito_id BIGINT NOT NULL,
  producto_id VARCHAR(120) NOT NULL,
  cantidad INT NOT NULL,
  UNIQUE (carrito_id, producto_id),
  CONSTRAINT fk_item_carrito FOREIGN KEY (carrito_id) REFERENCES carritos(id),
  CONSTRAINT fk_item_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
);

CREATE TABLE IF NOT EXISTS pedidos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario_id BIGINT NULL,
  nombre_entrega VARCHAR(150) NOT NULL,
  direccion VARCHAR(255) NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  estado VARCHAR(30) NOT NULL,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS pedido_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  pedido_id BIGINT NOT NULL,
  producto_id VARCHAR(120),
  nombre VARCHAR(150) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  cantidad INT NOT NULL,
  CONSTRAINT fk_pedido_item FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
);

CREATE TABLE IF NOT EXISTS mensajes_contacto (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(100),
  comentario VARCHAR(500) NOT NULL,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS publicaciones_blog (
  id VARCHAR(120) PRIMARY KEY,
  categoria VARCHAR(60) NOT NULL,
  titulo VARCHAR(200) NOT NULL,
  extracto TEXT,
  contenido_completo TEXT,
  imagen LONGTEXT,
  enlace_producto VARCHAR(255),
  fecha VARCHAR(80)
);

INSERT INTO usuarios (run, correo, nombre, apellidos, password, rol, nombre_usuario)
SELECT '19011022K', 'admin@hecma.com', 'Admin', 'HECMA', 'admin1234', 'admin', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo = 'admin@hecma.com');

INSERT INTO usuarios (run, correo, nombre, apellidos, password, rol, nombre_usuario)
SELECT '20111222K', 'vendedor@hecma.com', 'Camila', 'Soto', 'vende1234', 'vendedor', 'camila'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo = 'vendedor@hecma.com');

INSERT INTO perfiles_vendedor (usuario_id, nombre_tienda, descripcion, ciudad)
SELECT u.id, 'HECMA Comercializadora', 'Distribuidora de productos de aseo para el hogar y el local.', 'Santiago'
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM perfiles_vendedor p WHERE p.usuario_id = u.id);

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'mantenedor-pisos-900', 'Mantenedor de pisos 900 ml', 'J&P Químicos', 1000, '2026', 'Limpiadores multipropósito', '/imagenes/mantenedor-pisos-900.jpg',
       'Elimina polvo y manchas en cerámica, baldosas, flexit y mármol.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'mantenedor-pisos-900');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'mantenedor-pisos-5l', 'Mantenedor de pisos 5 lts', 'J&P Químicos', 3500, '2026', 'Limpiadores multipropósito', '/imagenes/mantenedor-pisos-5l.jpg',
       'Formato de bidón para locales y pasillos.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'mantenedor-pisos-5l');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'cloro-gel', 'Cloro gel 900 ml', 'J&P Químicos', 1600, '2026', 'Limpiadores multipropósito', '/imagenes/cloro-gel.jpg',
       'Limpiador desinfectante espeso.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'cloro-gel');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'limpia-vidrios', 'Limpia vidrios gatillo 500 ml', 'J&P Químicos', 1700, '2026', 'Limpiadores multipropósito', '/imagenes/limpia-vidrios.jpg',
       'Limpia vidrios sin dejar manchas.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'limpia-vidrios');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'multiproposito-pino', 'Multipropósito Poder 4X pino 600 ml', 'AILEDA', 2500, '2026', 'Limpiadores multipropósito', '/imagenes/multiproposito-pino.jpg',
       'Limpiador antibacteriano aroma pino fresco.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'multiproposito-pino');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'desengrasante-cocina', 'Desengrasante cocina y baño 500 ml', 'J&P Químicos', 1900, '2026', 'Lavalozas y desengrasantes', '/imagenes/desengrasante-cocina.jpg',
       'Remueve grasa en cocina y baño.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'desengrasante-cocina');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'lavaloza-limon', 'Lavaloza aroma limón 1 lt', 'AILEDA', 2800, '2026', 'Lavalozas y desengrasantes', '/imagenes/lavaloza-limon.jpg',
       'Fórmula antigrasa. Protege las manos.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'lavaloza-limon');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'lavaloza-citricos', 'Lavaloza cítricos frescos 2 lts', 'AILEDA', 5000, '2026', 'Lavalozas y desengrasantes', '/imagenes/lavaloza-citricos.jpg',
       'Formato de 2 litros para cocina de alto uso.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'lavaloza-citricos');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'detergente-rosa', 'Detergente líquido rosa y jazmín 2 lts', 'AILEDA', 7000, '2026', 'Detergentes y suavizantes', '/imagenes/detergente-rosa.jpg',
       'Detergente biodegradable con microcápsulas de aroma.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'detergente-rosa');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'detergente-polvo', 'Detergente en polvo 1 kg', 'AILEDA', 2400, '2026', 'Detergentes y suavizantes', '/imagenes/detergente-polvo.jpg',
       'Evita que la suciedad vuelva a la tela. Formato 1 kg.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'detergente-polvo');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'papelero', 'Papelero multiuso 18x30 cm', 'Importado', 3100, '2026', 'Complementos de limpieza', '/imagenes/papelero.jpg',
       'Papelero de plástico resistente con patrón tipo madera.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'papelero');

INSERT INTO productos (id, nombre, marca, precio, anio, categoria, imagen, descripcion, vendedor_id)
SELECT 'trapero', 'Trapero con ojal blanco 52x68 cm', 'Importado', 700, '2026', 'Complementos de limpieza', '/imagenes/trapero.jpg',
       'Buen poder de secado. No se contrae ni se deforma.', u.id
FROM usuarios u
WHERE u.correo = 'vendedor@hecma.com'
  AND NOT EXISTS (SELECT 1 FROM productos WHERE id = 'trapero');

INSERT INTO ofertas (producto_id, precio_oferta, porcentaje, activa)
SELECT 'mantenedor-pisos-900', 900, 10, 1
WHERE NOT EXISTS (SELECT 1 FROM ofertas WHERE producto_id = 'mantenedor-pisos-900');

INSERT INTO ofertas (producto_id, precio_oferta, porcentaje, activa)
SELECT 'lavaloza-limon', 2500, 11, 1
WHERE NOT EXISTS (SELECT 1 FROM ofertas WHERE producto_id = 'lavaloza-limon');

INSERT INTO ofertas (producto_id, precio_oferta, porcentaje, activa)
SELECT 'detergente-rosa', 6000, 14, 1
WHERE NOT EXISTS (SELECT 1 FROM ofertas WHERE producto_id = 'detergente-rosa');

INSERT INTO ofertas (producto_id, precio_oferta, porcentaje, activa)
SELECT 'trapero', 600, 14, 1
WHERE NOT EXISTS (SELECT 1 FROM ofertas WHERE producto_id = 'trapero');

INSERT INTO publicaciones_blog (id, categoria, titulo, extracto, contenido_completo, imagen, enlace_producto, fecha)
SELECT 'pisos-brillantes', 'Consejos', 'Cómo mantener el brillo de los pisos',
       'El mantenedor de pisos J&P alarga la limpieza en cerámica, baldosas y mármol.',
       'El formato de 900 ml alcanza para la casa. El bidón de 5 litros rinde en locales.',
       '/imagenes/mantenedor-pisos-900.jpg', '/productos/mantenedor-pisos-900', '10 de diciembre, 2026'
WHERE NOT EXISTS (SELECT 1 FROM publicaciones_blog WHERE id = 'pisos-brillantes');

INSERT INTO publicaciones_blog (id, categoria, titulo, extracto, contenido_completo, imagen, enlace_producto, fecha)
SELECT 'lavaloza-cocina', 'Recomendación', 'Lavalozas para la cocina de cada día',
       'Limón de 1 litro o cítricos de 2 litros: los dos cortan la grasa.',
       'HECMA las trae al detalle y con precio menor al llevar 3 unidades.',
       '/imagenes/lavaloza-limon.jpg', '/productos/lavaloza-limon', '2 de diciembre, 2026'
WHERE NOT EXISTS (SELECT 1 FROM publicaciones_blog WHERE id = 'lavaloza-cocina');

INSERT INTO publicaciones_blog (id, categoria, titulo, extracto, contenido_completo, imagen, enlace_producto, fecha)
SELECT 'elegir-detergente', 'Reseña', 'Líquido o polvo: cómo elegir el detergente',
       'Rosa y jazmín para ropa de uso frecuente. Polvo de 1 kg cuando se lava por carga.',
       'Los dos están en el catálogo de HECMA, con precio de distribuidora.',
       '/imagenes/detergente-rosa.jpg', '/productos/detergente-rosa', '25 de noviembre, 2026'
WHERE NOT EXISTS (SELECT 1 FROM publicaciones_blog WHERE id = 'elegir-detergente');

CREATE TABLE IF NOT EXISTS categorias (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(60) NOT NULL UNIQUE
);

INSERT INTO categorias (nombre)
SELECT 'Limpiadores multipropósito' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Limpiadores multipropósito');

INSERT INTO categorias (nombre)
SELECT 'Lavalozas y desengrasantes' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Lavalozas y desengrasantes');

INSERT INTO categorias (nombre)
SELECT 'Detergentes y suavizantes' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Detergentes y suavizantes');

INSERT INTO categorias (nombre)
SELECT 'Complementos de limpieza' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Complementos de limpieza');

-- El login de hoy guarda la contraseña corta. Este cambio deja espacio para el hash
-- cuando Spring pase a JWT, sin tocar las cuentas que ya existen.
SET @largo_password = (
  SELECT CHARACTER_MAXIMUM_LENGTH
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'usuarios'
    AND COLUMN_NAME = 'password'
);
SET @sql_password = IF(
  @largo_password IS NULL OR @largo_password >= 255,
  'SELECT 1',
  'ALTER TABLE usuarios MODIFY password VARCHAR(255) NOT NULL'
);
PREPARE stmt_password FROM @sql_password;
EXECUTE stmt_password;
DEALLOCATE PREPARE stmt_password;
