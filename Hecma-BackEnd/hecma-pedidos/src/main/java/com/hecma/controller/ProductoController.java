package com.hecma.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.dto.Requests.ProductoRequest;
import com.hecma.dto.Responses.ProductoResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final HecmaService hecmaService;

	public ProductoController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping
	public List<ProductoResponse> findAll() {
		return hecmaService.listarProductos();
	}

	@GetMapping("/{id}")
	public ProductoResponse findById(@PathVariable String id) {
		return hecmaService.buscarProducto(id);
	}

	@PostMapping
	public ResponseEntity<ProductoResponse> create(@RequestBody ProductoRequest datos) {
		ProductoResponse creado = hecmaService.crearProducto(datos);
		return ResponseEntity.created(URI.create("/api/productos/" + creado.id)).body(creado);
	}

	@PutMapping("/{id}")
	public ProductoResponse update(@PathVariable String id, @RequestBody ProductoRequest datos) {
		return hecmaService.editarProducto(id, datos);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable String id) {
		hecmaService.eliminarProducto(id);
		return ResponseEntity.noContent().build();
	}
}
