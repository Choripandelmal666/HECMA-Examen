package com.hecma.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hecma.dto.Requests.BlogRequest;
import com.hecma.dto.Requests.ContactoRequest;
import com.hecma.dto.Requests.ItemRequest;
import com.hecma.dto.Requests.LoginRequest;
import com.hecma.dto.Requests.OfertaRequest;
import com.hecma.dto.Requests.PerfilRequest;
import com.hecma.dto.Requests.PedidoRequest;
import com.hecma.dto.Requests.ProductoRequest;
import com.hecma.dto.Requests.RegistroRequest;
import com.hecma.dto.Requests.VendedorRequest;
import com.hecma.dto.Responses.BlogResponse;
import com.hecma.dto.Responses.CarritoItemResponse;
import com.hecma.dto.Responses.MensajeResponse;
import com.hecma.dto.Responses.OfertaResponse;
import com.hecma.dto.Responses.PedidoItemResponse;
import com.hecma.dto.Responses.PedidoResponse;
import com.hecma.dto.Responses.ProductoResponse;
import com.hecma.dto.Responses.UsuarioResponse;
import com.hecma.model.Carrito;
import com.hecma.model.CarritoItem;
import com.hecma.model.MensajeContacto;
import com.hecma.model.Oferta;
import com.hecma.model.Pedido;
import com.hecma.model.PedidoItem;
import com.hecma.model.PerfilVendedor;
import com.hecma.model.Producto;
import com.hecma.model.PublicacionBlog;
import com.hecma.model.Usuario;
import com.hecma.repository.CarritoItemRepository;
import com.hecma.repository.CarritoRepository;
import com.hecma.repository.MensajeContactoRepository;
import com.hecma.repository.OfertaRepository;
import com.hecma.repository.PedidoRepository;
import com.hecma.repository.PerfilVendedorRepository;
import com.hecma.repository.ProductoRepository;
import com.hecma.repository.PublicacionBlogRepository;
import com.hecma.repository.UsuarioRepository;

@Service
@Transactional
public class HecmaService {
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	private final UsuarioRepository usuarioRepository;
	private final PerfilVendedorRepository perfilRepository;
	private final ProductoRepository productoRepository;
	private final OfertaRepository ofertaRepository;
	private final CarritoRepository carritoRepository;
	private final CarritoItemRepository carritoItemRepository;
	private final PedidoRepository pedidoRepository;
	private final MensajeContactoRepository mensajeRepository;
	private final PublicacionBlogRepository blogRepository;

	public HecmaService(
			UsuarioRepository usuarioRepository,
			PerfilVendedorRepository perfilRepository,
			ProductoRepository productoRepository,
			OfertaRepository ofertaRepository,
			CarritoRepository carritoRepository,
			CarritoItemRepository carritoItemRepository,
			PedidoRepository pedidoRepository,
			MensajeContactoRepository mensajeRepository,
			PublicacionBlogRepository blogRepository) {
		this.usuarioRepository = usuarioRepository;
		this.perfilRepository = perfilRepository;
		this.productoRepository = productoRepository;
		this.ofertaRepository = ofertaRepository;
		this.carritoRepository = carritoRepository;
		this.carritoItemRepository = carritoItemRepository;
		this.pedidoRepository = pedidoRepository;
		this.mensajeRepository = mensajeRepository;
		this.blogRepository = blogRepository;
	}

	public List<ProductoResponse> listarProductos() {
		return productoRepository.findAllByOrderByNombreAsc().stream().map(this::aProducto).toList();
	}

	public ProductoResponse buscarProducto(String id) {
		return aProducto(productoObligatorio(id));
	}

	public ProductoResponse crearProducto(ProductoRequest datos) {
		String id = datos.id == null || datos.id.isBlank()
				? slug(datos.nombre) + "-" + System.currentTimeMillis()
				: datos.id;
		if (productoRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese producto ya existe.");
		}
		Producto producto = new Producto();
		producto.setId(id);
		copiarProducto(producto, datos);
		productoRepository.save(producto);
		guardarOferta(producto, Boolean.TRUE.equals(datos.oferta), datos.precio);
		return aProducto(producto);
	}

	public ProductoResponse editarProducto(String id, ProductoRequest datos) {
		Producto producto = productoObligatorio(id);
		copiarProducto(producto, datos);
		productoRepository.save(producto);
		guardarOferta(producto, Boolean.TRUE.equals(datos.oferta), datos.precio);
		return aProducto(producto);
	}

	public void eliminarProducto(String id) {
		if (!productoRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado para eliminar.");
		}
		ofertaRepository.deleteByProducto_Id(id);
		carritoItemRepository.deleteByProducto_Id(id);
		productoRepository.deleteById(id);
	}

	public List<ProductoResponse> listarOfertas() {
		return productoRepository.findAllByOrderByNombreAsc().stream()
				.map(this::aProducto)
				.filter(producto -> producto.oferta)
				.toList();
	}

	public OfertaResponse crearOferta(OfertaRequest datos) {
		Producto producto = productoObligatorio(datos.productoId);
		int porcentaje = datos.porcentaje == null ? 10 : datos.porcentaje;
		Oferta oferta = ofertaRepository.findByProducto_Id(producto.getId()).orElseGet(Oferta::new);
		oferta.setProducto(producto);
		oferta.setPorcentaje(porcentaje);
		oferta.setPrecioOferta(datos.precioOferta != null ? datos.precioOferta : descontar(producto.getPrecio(), porcentaje));
		oferta.setActiva(true);
		ofertaRepository.save(oferta);
		return aOferta(oferta);
	}

	public void eliminarOferta(Long id) {
		Oferta oferta = ofertaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oferta no encontrada."));
		oferta.setActiva(false);
		ofertaRepository.save(oferta);
	}

	public UsuarioResponse registrar(RegistroRequest datos) {
		if (datos.correo == null || datos.password == null || datos.nombre == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos del registro.");
		}
		if (usuarioRepository.existsByCorreoIgnoreCase(datos.correo)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
		}
		String rol = datos.rol == null || datos.rol.isBlank() ? "cliente" : datos.rol.toLowerCase();
		if (!rol.equals("cliente") && !rol.equals("vendedor")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol debe ser cliente o vendedor.");
		}
		Usuario usuario = new Usuario();
		usuario.setRun(datos.run);
		usuario.setCorreo(datos.correo.trim());
		usuario.setNombre(datos.nombre.trim());
		usuario.setApellidos(datos.apellidos == null ? "" : datos.apellidos.trim());
		usuario.setPassword(passwordEncoder.encode(datos.password));
		usuario.setRol(rol);
		usuario.setNombreUsuario(nombreUsuarioLibre(datos.nombreUsuario, datos.nombre));
		usuarioRepository.save(usuario);
		if ("vendedor".equals(rol)) {
			guardarPerfil(usuario, datos.nombreTienda, datos.descripcion, datos.ciudad);
		}
		UsuarioResponse respuesta = aUsuario(usuario);
		return respuesta;
	}

	public UsuarioResponse login(LoginRequest datos) {
		if (datos == null || datos.password == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
		}
		Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(datos.correo == null ? "" : datos.correo)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
		String passwordAlmacenada = usuario.getPassword();
		boolean passwordValida = passwordAlmacenada.startsWith("$2")
				? passwordEncoder.matches(datos.password, passwordAlmacenada)
				: passwordAlmacenada.equals(datos.password);
		if (!passwordValida) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
		}
		if (!passwordAlmacenada.startsWith("$2")) {
			usuario.setPassword(passwordEncoder.encode(datos.password));
			usuarioRepository.save(usuario);
		}
		return aUsuario(usuario);
	}

	public List<UsuarioResponse> listarUsuarios() {
		return usuarioRepository.findAll().stream().map(this::aUsuario).toList();
	}

	public UsuarioResponse actualizarPerfil(Long id, PerfilRequest datos) {
		Usuario usuario = usuarioObligatorio(id);
		if (datos.nombreUsuario != null && !datos.nombreUsuario.isBlank()) {
			String limpio = datos.nombreUsuario.trim();
			boolean ocupado = usuarioRepository.existsByNombreUsuarioIgnoreCase(limpio)
					&& (usuario.getNombreUsuario() == null || !usuario.getNombreUsuario().equalsIgnoreCase(limpio));
			if (ocupado) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario ya está ocupado.");
			}
			usuario.setNombreUsuario(limpio);
		}
		if (datos.fotoPerfil != null && !datos.fotoPerfil.isBlank()) {
			usuario.setFotoPerfil(datos.fotoPerfil);
		}
		usuarioRepository.save(usuario);
		return aUsuario(usuario);
	}

	public void eliminarUsuario(Long id) {
		Usuario usuario = usuarioObligatorio(id);
		if ("admin@hecma.com".equalsIgnoreCase(usuario.getCorreo())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede borrar la cuenta admin principal.");
		}
		perfilRepository.findByUsuario_Id(id).ifPresent(perfilRepository::delete);
		carritoRepository.findByUsuario_Id(id).ifPresent(carrito -> {
			carrito.getItems().clear();
			carritoRepository.saveAndFlush(carrito);
			carritoRepository.delete(carrito);
		});
		for (Producto producto : productoRepository.findAll()) {
			if (producto.getVendedor() != null && id.equals(producto.getVendedor().getId())) {
				producto.setVendedor(null);
			}
		}
		for (Pedido pedido : pedidoRepository.findByUsuario_IdOrderByIdDesc(id)) {
			pedido.setUsuario(null);
		}
		usuarioRepository.delete(usuario);
	}

	public UsuarioResponse guardarVendedor(Long usuarioId, VendedorRequest datos) {
		Usuario usuario = usuarioObligatorio(usuarioId);
		usuario.setRol("vendedor");
		usuarioRepository.save(usuario);
		guardarPerfil(usuario, datos.nombreTienda, datos.descripcion, datos.ciudad);
		return aUsuario(usuario);
	}

	public List<CarritoItemResponse> verCarrito(Long usuarioId) {
		return itemsDe(carritoDe(usuarioObligatorio(usuarioId)));
	}

	public List<CarritoItemResponse> reemplazarCarrito(Long usuarioId, List<ItemRequest> items) {
		Usuario usuario = usuarioObligatorio(usuarioId);
		Carrito carrito = carritoDe(usuario);
		carrito.getItems().clear();
		carritoRepository.saveAndFlush(carrito);
		if (items != null) {
			for (ItemRequest item : items) {
				if (item.cantidad == null || item.cantidad < 1) {
					continue;
				}
				Producto producto = productoObligatorio(idDeItem(item));
				CarritoItem fila = new CarritoItem();
				fila.setCarrito(carrito);
				fila.setProducto(producto);
				fila.setCantidad(item.cantidad);
				carrito.getItems().add(fila);
			}
		}
		carritoRepository.save(carrito);
		return itemsDe(carrito);
	}

	public PedidoResponse crearPedidoPendiente(PedidoRequest datos) {
		if (datos.nombre == null || datos.nombre.isBlank() || datos.direccion == null || datos.direccion.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa nombre y dirección de entrega.");
		}
		String correo = datos.correo == null ? "" : datos.correo.trim();
		if (correo.isBlank() && datos.usuarioId != null) {
			correo = usuarioObligatorio(datos.usuarioId).getCorreo();
		}
		if (!correoValido(correo)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un correo válido para enviar la confirmación.");
		}
		List<ItemRequest> items = datos.items == null ? new ArrayList<>() : datos.items;
		if (items.isEmpty() && datos.usuarioId != null) {
			items = verCarrito(datos.usuarioId).stream().map(fila -> {
				ItemRequest item = new ItemRequest();
				item.productoId = fila.id;
				item.nombre = fila.nombre;
				item.precio = fila.precio;
				item.cantidad = fila.cantidad;
				return item;
			}).toList();
		}
		if (items.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El carrito está vacío.");
		}

		Pedido pedido = new Pedido();
		if (datos.usuarioId != null) {
			pedido.setUsuario(asegurarComprador(datos.usuarioId, datos.nombre));
		}
		pedido.setNombreEntrega(datos.nombre.trim());
		pedido.setDireccion(datos.direccion.trim());
		pedido.setCorreoPago(correo);
		pedido.setEstado("pendiente");
		BigDecimal total = BigDecimal.ZERO;
		for (ItemRequest item : items) {
			int cantidad = item.cantidad == null ? 1 : item.cantidad;
			if (cantidad < 1 || idDeItem(item) == null || idDeItem(item).isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El carrito contiene un producto inválido.");
			}
			Producto producto = productoObligatorio(idDeItem(item));
			BigDecimal precio = precioCobrado(producto).setScale(0, RoundingMode.HALF_UP);
			PedidoItem fila = new PedidoItem();
			fila.setPedido(pedido);
			fila.setProductoId(producto.getId());
			fila.setNombre(producto.getNombre());
			fila.setPrecio(precio);
			fila.setCantidad(cantidad);
			pedido.getItems().add(fila);
			total = total.add(precio.multiply(BigDecimal.valueOf(cantidad)));
		}
		pedido.setTotal(total);
		pedidoRepository.saveAndFlush(pedido);
		return aPedido(pedido);
	}

	public DatosConfirmacionPedido datosConfirmacionPedido(String token) {
		Pedido pedido = pedidoRepository.findByTransbankToken(token)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado."));
		return new DatosConfirmacionPedido(pedido.getCorreoPago(), aPedido(pedido));
	}

	public PedidoResponse buscarPedidoPorToken(String token) {
		return pedidoRepository.findByTransbankToken(token).map(this::aPedido).orElse(null);
	}

	public void registrarTransbank(Long pedidoId, String token, String buyOrder) {
		Pedido pedido = pedidoRepository.findById(pedidoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado."));
		pedido.setTransbankToken(token);
		pedido.setTransbankBuyOrder(buyOrder);
		pedidoRepository.save(pedido);
	}

	public boolean confirmarTransbank(String token, String buyOrder, BigDecimal amount, int responseCode, String status) {
		Pedido pedido = pedidoRepository.findByTransbankToken(token).orElse(null);
		if (pedido == null || !buyOrder.equals(pedido.getTransbankBuyOrder())) {
			return false;
		}
		if ("pagado".equals(pedido.getEstado())) {
			return true;
		}
		if (!"pendiente".equals(pedido.getEstado())) {
			return false;
		}
		if (responseCode != 0 || !"AUTHORIZED".equals(status)
				|| amount == null || amount.compareTo(pedido.getTotal()) != 0) {
			pedido.setEstado("rechazado");
			return false;
		}
		pedido.setEstado("pagado");
		if (pedido.getUsuario() != null) {
			reemplazarCarrito(pedido.getUsuario().getId(), List.of());
		}
		return true;
	}

	public void cancelarTransbankPorToken(String token) {
		pedidoRepository.findByTransbankToken(token).ifPresent(pedido -> {
			if ("pendiente".equals(pedido.getEstado())) {
				pedido.setEstado("cancelado");
			}
		});
	}

	public void cancelarTransbank(String buyOrder) {
		pedidoRepository.findByTransbankBuyOrder(buyOrder).ifPresent(pedido -> {
			if ("pendiente".equals(pedido.getEstado())) {
				pedido.setEstado("cancelado");
			}
		});
	}

	public List<PedidoResponse> listarPedidos() {
		return pedidoRepository.findAll().stream().map(this::aPedido).toList();
	}

	public List<PedidoResponse> pedidosDe(Long usuarioId) {
		if (usuarioRepository.findById(usuarioId).isEmpty()) {
			return List.of();
		}
		return pedidoRepository.findByUsuario_IdOrderByIdDesc(usuarioId).stream().map(this::aPedido).toList();
	}

	public MensajeResponse crearMensaje(ContactoRequest datos) {
		if (datos.nombre == null || datos.nombre.isBlank() || datos.comentario == null || datos.comentario.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre y comentario son obligatorios.");
		}
		if (datos.correo != null && !datos.correo.isBlank() && !correoValido(datos.correo.trim())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un correo válido.");
		}
		MensajeContacto mensaje = new MensajeContacto();
		mensaje.setNombre(datos.nombre.trim());
		mensaje.setCorreo(datos.correo == null ? "" : datos.correo.trim());
		mensaje.setComentario(datos.comentario.trim());
		mensajeRepository.save(mensaje);
		return aMensaje(mensaje);
	}

	public List<MensajeResponse> listarMensajes() {
		return mensajeRepository.findAllByOrderByIdDesc().stream().map(this::aMensaje).toList();
	}

	public List<BlogResponse> listarBlog() {
		return blogRepository.findAll().stream().map(this::aBlog).toList();
	}

	public BlogResponse crearBlog(BlogRequest datos) {
		if (datos.titulo == null || datos.titulo.isBlank() || datos.contenidoCompleto == null || datos.contenidoCompleto.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El post necesita título y contenido.");
		}
		if (datos.imagen == null || datos.imagen.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El post necesita una imagen.");
		}
		PublicacionBlog post = new PublicacionBlog();
		post.setId(datos.id == null || datos.id.isBlank() ? slug(datos.titulo) + "-" + System.currentTimeMillis() : datos.id);
		post.setCategoria(texto(datos.categoria, "General"));
		post.setTitulo(datos.titulo.trim());
		post.setExtracto(texto(datos.extracto, datos.titulo.trim()));
		post.setContenidoCompleto(datos.contenidoCompleto.trim());
		post.setImagen(datos.imagen);
		post.setEnlaceProducto(datos.enlaceProducto);
		post.setFecha(texto(datos.fecha, "Hoy"));
		blogRepository.save(post);
		return aBlog(post);
	}

	public void eliminarBlog(String id) {
		if (!blogRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post no encontrado.");
		}
		blogRepository.deleteById(id);
	}

	public void sembrarSiFalta() {
		Usuario admin = usuarioRepository.findByCorreoIgnoreCase("admin@hecma.com").orElseGet(() -> {
			Usuario nuevo = new Usuario();
			nuevo.setRun("19011022K");
			nuevo.setCorreo("admin@hecma.com");
			nuevo.setNombre("Admin");
			nuevo.setApellidos("HECMA");
			nuevo.setPassword(passwordEncoder.encode("admin1234"));
			nuevo.setRol("admin");
			nuevo.setNombreUsuario("admin");
			return usuarioRepository.save(nuevo);
		});
		Usuario vendedor = usuarioRepository.findByCorreoIgnoreCase("vendedor@hecma.com").orElseGet(() -> {
			Usuario nuevo = new Usuario();
			nuevo.setRun("20111222K");
			nuevo.setCorreo("vendedor@hecma.com");
			nuevo.setNombre("Camila");
			nuevo.setApellidos("Soto");
			nuevo.setPassword(passwordEncoder.encode("vende1234"));
			nuevo.setRol("vendedor");
			nuevo.setNombreUsuario("camila");
			Usuario guardado = usuarioRepository.save(nuevo);
			guardarPerfil(guardado, "HECMA Comercializadora", "Distribuidora de productos de aseo para el hogar y el local.", "Santiago");
			return guardado;
		});
		if (perfilRepository.findByUsuario_Id(vendedor.getId()).isEmpty()) {
			guardarPerfil(vendedor, "HECMA Comercializadora", "Distribuidora de productos de aseo para el hogar y el local.", "Santiago");
		}

		crearSiFalta("mantenedor-pisos-900", "Mantenedor de pisos 900 ml", "J&P Químicos", 1000, "2026", "Limpiadores multipropósito", "/imagenes/mantenedor-pisos-900.jpg",
				"Elimina polvo y manchas en cerámica, baldosas, flexit y mármol.", vendedor, 10);
		crearSiFalta("mantenedor-pisos-5l", "Mantenedor de pisos 5 lts", "J&P Químicos", 3500, "2026", "Limpiadores multipropósito", "/imagenes/mantenedor-pisos-5l.jpg",
				"Formato de bidón para locales y pasillos.", vendedor, null);
		crearSiFalta("cloro-gel", "Cloro gel 900 ml", "J&P Químicos", 1600, "2026", "Limpiadores multipropósito", "/imagenes/cloro-gel.jpg",
				"Limpiador desinfectante espeso.", vendedor, null);
		crearSiFalta("limpia-vidrios", "Limpia vidrios gatillo 500 ml", "J&P Químicos", 1700, "2026", "Limpiadores multipropósito", "/imagenes/limpia-vidrios.jpg",
				"Limpia vidrios sin dejar manchas.", vendedor, null);
		crearSiFalta("multiproposito-pino", "Multipropósito Poder 4X pino 600 ml", "AILEDA", 2500, "2026", "Limpiadores multipropósito", "/imagenes/multiproposito-pino.jpg",
				"Limpiador antibacteriano aroma pino fresco.", vendedor, null);
		crearSiFalta("desengrasante-cocina", "Desengrasante cocina y baño 500 ml", "J&P Químicos", 1900, "2026", "Lavalozas y desengrasantes", "/imagenes/desengrasante-cocina.jpg",
				"Remueve grasa en cocina y baño.", vendedor, null);
		crearSiFalta("lavaloza-limon", "Lavaloza aroma limón 1 lt", "AILEDA", 2800, "2026", "Lavalozas y desengrasantes", "/imagenes/lavaloza-limon.jpg",
				"Fórmula antigrasa. Protege las manos.", vendedor, 11);
		crearSiFalta("lavaloza-citricos", "Lavaloza cítricos frescos 2 lts", "AILEDA", 5000, "2026", "Lavalozas y desengrasantes", "/imagenes/lavaloza-citricos.jpg",
				"Formato de 2 litros para cocina de alto uso.", vendedor, null);
		crearSiFalta("detergente-rosa", "Detergente líquido rosa y jazmín 2 lts", "AILEDA", 7000, "2026", "Detergentes y suavizantes", "/imagenes/detergente-rosa.jpg",
				"Detergente biodegradable con microcápsulas de aroma.", vendedor, 14);
		crearSiFalta("detergente-polvo", "Detergente en polvo 1 kg", "AILEDA", 2400, "2026", "Detergentes y suavizantes", "/imagenes/detergente-polvo.jpg",
				"Evita que la suciedad vuelva a la tela. Formato 1 kg.", vendedor, null);
		crearSiFalta("papelero", "Papelero multiuso 18x30 cm", "Importado", 3100, "2026", "Complementos de limpieza", "/imagenes/papelero.jpg",
				"Papelero de plástico resistente con patrón tipo madera.", vendedor, null);
		crearSiFalta("trapero", "Trapero con ojal blanco 52x68 cm", "Importado", 700, "2026", "Complementos de limpieza", "/imagenes/trapero.jpg",
				"Buen poder de secado. No se contrae ni se deforma.", vendedor, 14);

		blogSiFalta("pisos-brillantes", "Consejos", "Cómo mantener el brillo de los pisos",
				"El mantenedor de pisos J&P alarga la limpieza en cerámica, baldosas y mármol.",
				"El formato de 900 ml alcanza para la casa. El bidón de 5 litros rinde en locales.",
				"/imagenes/mantenedor-pisos-900.jpg", "/productos/mantenedor-pisos-900", "10 de diciembre, 2026");
		blogSiFalta("lavaloza-cocina", "Recomendación", "Lavalozas para la cocina de cada día",
				"Limón de 1 litro o cítricos de 2 litros: los dos cortan la grasa.",
				"HECMA las trae al detalle y con precio menor al llevar 3 unidades.",
				"/imagenes/lavaloza-limon.jpg", "/productos/lavaloza-limon", "2 de diciembre, 2026");
		blogSiFalta("elegir-detergente", "Reseña", "Líquido o polvo: cómo elegir el detergente",
				"Rosa y jazmín para ropa de uso frecuente. Polvo de 1 kg cuando se lava por carga.",
				"Los dos están en el catálogo de HECMA, con precio de distribuidora.",
				"/imagenes/detergente-rosa.jpg", "/productos/detergente-rosa", "25 de noviembre, 2026");
		admin.getId();
	}

	private void crearSiFalta(String id, String nombre, String marca, int precio, String anio, String categoria,
			String imagen, String descripcion, Usuario vendedor, Integer porcentaje) {
		Producto producto = productoRepository.findById(id).orElseGet(() -> {
			Producto nuevo = new Producto();
			nuevo.setId(id);
			nuevo.setNombre(nombre);
			nuevo.setMarca(marca);
			nuevo.setPrecio(BigDecimal.valueOf(precio));
			nuevo.setAnio(anio);
			nuevo.setCategoria(categoria);
			nuevo.setImagen(imagen);
			nuevo.setDescripcion(descripcion);
			nuevo.setVendedor(vendedor);
			return productoRepository.save(nuevo);
		});
		if (porcentaje != null && ofertaRepository.findByProducto_Id(id).isEmpty()) {
			Oferta oferta = new Oferta();
			oferta.setProducto(producto);
			oferta.setPorcentaje(porcentaje);
			oferta.setPrecioOferta(descontar(producto.getPrecio(), porcentaje));
			oferta.setActiva(true);
			ofertaRepository.save(oferta);
		}
	}

	private void blogSiFalta(String id, String categoria, String titulo, String extracto, String contenido,
			String imagen, String enlace, String fecha) {
		if (blogRepository.existsById(id)) {
			return;
		}
		PublicacionBlog post = new PublicacionBlog();
		post.setId(id);
		post.setCategoria(categoria);
		post.setTitulo(titulo);
		post.setExtracto(extracto);
		post.setContenidoCompleto(contenido);
		post.setImagen(imagen);
		post.setEnlaceProducto(enlace);
		post.setFecha(fecha);
		blogRepository.save(post);
	}

	private void copiarProducto(Producto producto, ProductoRequest datos) {
		producto.setNombre(texto(datos.nombre, "Sin nombre"));
		producto.setMarca(texto(datos.marca, "Sin marca"));
		producto.setPrecio(datos.precio == null ? BigDecimal.ZERO : datos.precio);
		producto.setAnio(texto(datos.anio, "2024"));
		producto.setCategoria(texto(datos.categoria, "Limpiadores multipropósito"));
		producto.setImagen(texto(datos.imagen, "/imagenes/default.jpg"));
		producto.setDescripcion(texto(datos.descripcion, "Producto agregado desde la API."));
		if (datos.vendedorId != null) {
			producto.setVendedor(usuarioObligatorio(datos.vendedorId));
		}
	}

	private void guardarOferta(Producto producto, boolean activa, BigDecimal precioPedido) {
		Oferta oferta = ofertaRepository.findByProducto_Id(producto.getId()).orElse(null);
		if (!activa) {
			if (oferta != null) {
				oferta.setActiva(false);
				ofertaRepository.save(oferta);
			}
			return;
		}
		if (oferta == null) {
			oferta = new Oferta();
			oferta.setProducto(producto);
			oferta.setPorcentaje(15);
		}
		BigDecimal base = precioPedido == null ? producto.getPrecio() : precioPedido;
		oferta.setPrecioOferta(descontar(base, oferta.getPorcentaje() == null ? 15 : oferta.getPorcentaje()));
		oferta.setActiva(true);
		ofertaRepository.save(oferta);
	}

	private void guardarPerfil(Usuario usuario, String nombreTienda, String descripcion, String ciudad) {
		PerfilVendedor perfil = perfilRepository.findByUsuario_Id(usuario.getId()).orElseGet(PerfilVendedor::new);
		perfil.setUsuario(usuario);
		perfil.setNombreTienda(texto(nombreTienda, "Tienda de " + usuario.getNombre()));
		perfil.setDescripcion(texto(descripcion, "Perfil de vendedor en HECMA."));
		perfil.setCiudad(texto(ciudad, "Santiago"));
		perfilRepository.save(perfil);
	}

	private Carrito carritoDe(Usuario usuario) {
		return carritoRepository.findByUsuario_Id(usuario.getId()).orElseGet(() -> {
			Carrito carrito = new Carrito();
			carrito.setUsuario(usuario);
			return carritoRepository.save(carrito);
		});
	}

	private List<CarritoItemResponse> itemsDe(Carrito carrito) {
		List<CarritoItemResponse> lista = new ArrayList<>();
		for (CarritoItem item : carrito.getItems()) {
			CarritoItemResponse fila = new CarritoItemResponse();
			fila.id = item.getProducto().getId();
			fila.nombre = item.getProducto().getNombre();
			fila.marca = item.getProducto().getMarca();
			fila.precio = precioCobrado(item.getProducto());
			fila.cantidad = item.getCantidad();
			fila.imagen = item.getProducto().getImagen();
			lista.add(fila);
		}
		return lista;
	}

	private ProductoResponse aProducto(Producto producto) {
		Oferta oferta = ofertaRepository.findByProducto_Id(producto.getId()).orElse(null);
		ProductoResponse respuesta = new ProductoResponse();
		respuesta.id = producto.getId();
		respuesta.nombre = producto.getNombre();
		respuesta.marca = producto.getMarca();
		respuesta.precio = producto.getPrecio();
		respuesta.anio = producto.getAnio();
		respuesta.categoria = producto.getCategoria();
		respuesta.imagen = producto.getImagen();
		respuesta.descripcion = producto.getDescripcion();
		respuesta.oferta = oferta != null && oferta.isActiva();
		respuesta.precioOferta = respuesta.oferta ? oferta.getPrecioOferta() : null;
		respuesta.porcentaje = respuesta.oferta ? oferta.getPorcentaje() : null;
		if (producto.getVendedor() != null) {
			respuesta.vendedorId = producto.getVendedor().getId();
			respuesta.tienda = perfilRepository.findByUsuario_Id(producto.getVendedor().getId())
					.map(PerfilVendedor::getNombreTienda)
					.orElse(null);
		}
		return respuesta;
	}

	private OfertaResponse aOferta(Oferta oferta) {
		OfertaResponse respuesta = new OfertaResponse();
		respuesta.id = oferta.getId();
		respuesta.productoId = oferta.getProducto().getId();
		respuesta.nombre = oferta.getProducto().getNombre();
		respuesta.precio = oferta.getProducto().getPrecio();
		respuesta.precioOferta = oferta.getPrecioOferta();
		respuesta.porcentaje = oferta.getPorcentaje();
		respuesta.activa = oferta.isActiva();
		return respuesta;
	}

	private UsuarioResponse aUsuario(Usuario usuario) {
		UsuarioResponse respuesta = new UsuarioResponse();
		respuesta.id = usuario.getId();
		respuesta.run = usuario.getRun();
		respuesta.correo = usuario.getCorreo();
		respuesta.nombre = usuario.getNombre();
		respuesta.apellidos = usuario.getApellidos();
		respuesta.rol = usuario.getRol();
		respuesta.nombreUsuario = usuario.getNombreUsuario();
		respuesta.fotoPerfil = usuario.getFotoPerfil();
		perfilRepository.findByUsuario_Id(usuario.getId()).ifPresent(perfil -> {
			respuesta.nombreTienda = perfil.getNombreTienda();
			respuesta.descripcionTienda = perfil.getDescripcion();
			respuesta.ciudad = perfil.getCiudad();
		});
		return respuesta;
	}

	private PedidoResponse aPedido(Pedido pedido) {
		PedidoResponse respuesta = new PedidoResponse();
		respuesta.id = pedido.getId();
		respuesta.usuarioId = pedido.getUsuario() == null ? null : pedido.getUsuario().getId();
		respuesta.nombre = pedido.getNombreEntrega();
		respuesta.direccion = pedido.getDireccion();
		respuesta.total = pedido.getTotal();
		respuesta.estado = pedido.getEstado();
		respuesta.creadoEn = pedido.getCreadoEn();
		for (PedidoItem item : pedido.getItems()) {
			PedidoItemResponse fila = new PedidoItemResponse();
			fila.productoId = item.getProductoId();
			fila.nombre = item.getNombre();
			fila.precio = item.getPrecio();
			fila.cantidad = item.getCantidad();
			respuesta.items.add(fila);
		}
		return respuesta;
	}

	private MensajeResponse aMensaje(MensajeContacto mensaje) {
		MensajeResponse respuesta = new MensajeResponse();
		respuesta.id = mensaje.getId();
		respuesta.nombre = mensaje.getNombre();
		respuesta.correo = mensaje.getCorreo();
		respuesta.comentario = mensaje.getComentario();
		respuesta.creadoEn = mensaje.getCreadoEn();
		return respuesta;
	}

	private BlogResponse aBlog(PublicacionBlog post) {
		BlogResponse respuesta = new BlogResponse();
		respuesta.id = post.getId();
		respuesta.categoria = post.getCategoria();
		respuesta.titulo = post.getTitulo();
		respuesta.extracto = post.getExtracto();
		respuesta.contenidoCompleto = post.getContenidoCompleto();
		respuesta.imagen = post.getImagen();
		respuesta.enlaceProducto = post.getEnlaceProducto();
		respuesta.fecha = post.getFecha();
		return respuesta;
	}

	private BigDecimal precioCobrado(Producto producto) {
		return ofertaRepository.findByProducto_Id(producto.getId())
				.filter(Oferta::isActiva)
				.map(Oferta::getPrecioOferta)
				.orElse(producto.getPrecio());
	}

	private BigDecimal descontar(BigDecimal precio, int porcentaje) {
		BigDecimal base = precio == null ? BigDecimal.ZERO : precio;
		return base.multiply(BigDecimal.valueOf(100 - porcentaje))
				.divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
	}

	private Producto productoObligatorio(String id) {
		return productoRepository.findById(id == null ? "" : id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
	}

	private Usuario usuarioObligatorio(Long id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
	}

	private Usuario asegurarComprador(Long id, String nombre) {
		return usuarioRepository.findById(id).orElseGet(() -> {
			String visible = nombre == null || nombre.isBlank() ? "Cliente" : nombre.trim();
			if (visible.length() > 100) {
				visible = visible.substring(0, 100);
			}
			usuarioRepository.insertarComprador(id, "C" + id, "cliente" + id + "@hecma.local", visible, "cliente" + id);
			return usuarioRepository.findById(id)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
		});
	}

	private String idDeItem(ItemRequest item) {
		if (item.productoId != null && !item.productoId.isBlank()) {
			return item.productoId;
		}
		return item.id;
	}

	private boolean correoValido(String correo) {
		return correo != null && correo.length() <= 254
				&& correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	}

	public record DatosConfirmacionPedido(String correo, PedidoResponse pedido) {}

	private String texto(String valor, String porDefecto) {
		return valor == null || valor.isBlank() ? porDefecto : valor;
	}

	private String nombreUsuarioLibre(String pedido, String nombre) {
		String base = pedido == null || pedido.isBlank() ? slug(nombre) : pedido.trim();
		if (usuarioRepository.existsByNombreUsuarioIgnoreCase(base)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario ya está ocupado.");
		}
		return base;
	}

	private String slug(String texto) {
		String base = texto == null ? "producto" : texto;
		String normal = Normalizer.normalize(base, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		String limpio = normal.toLowerCase().trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
		return limpio.isBlank() ? "producto" : limpio;
	}
}
