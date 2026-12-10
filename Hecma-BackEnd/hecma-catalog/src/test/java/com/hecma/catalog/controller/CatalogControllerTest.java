package com.hecma.catalog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.hecma.catalog.model.Producto;
import com.hecma.catalog.repository.OfertaRepository;
import com.hecma.catalog.repository.ProductoRepository;

class CatalogControllerTest {

	private ProductoRepository productos;
	private OfertaRepository ofertas;
	private CatalogController controller;

	@BeforeEach
	void preparar() {
		productos = org.mockito.Mockito.mock(ProductoRepository.class);
		ofertas = org.mockito.Mockito.mock(OfertaRepository.class);
		controller = new CatalogController(productos, ofertas);
	}

	@Test
	void listaUnProducto() {
		Producto producto = new Producto();
		producto.id = "cloro-gel";
		producto.nombre = "Cloro gel 900 ml";
		producto.marca = "J&P Quimicos";
		producto.precio = new BigDecimal("1600");
		producto.categoria = "Limpiadores multiproposito";
		producto.imagen = "/imagenes/cloro-gel.jpg";
		when(productos.findAllByOrderByNombreAsc()).thenReturn(List.of(producto));
		when(ofertas.findByProducto_Id("cloro-gel")).thenReturn(Optional.empty());

		var lista = controller.listarProductos();

		assertEquals(1, lista.size());
		assertEquals("Cloro gel 900 ml", lista.get(0).nombre());
	}

	@Test
	void productoInexistenteFalla() {
		when(productos.findById("no-existe")).thenReturn(Optional.empty());
		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> controller.buscarProducto("no-existe"));
		assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
	}
}