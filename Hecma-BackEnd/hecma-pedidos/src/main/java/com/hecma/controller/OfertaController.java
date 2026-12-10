package com.hecma.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.dto.Requests.OfertaRequest;
import com.hecma.dto.Responses.OfertaResponse;
import com.hecma.dto.Responses.ProductoResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

	private final HecmaService hecmaService;

	public OfertaController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping
	public List<ProductoResponse> activas() {
		return hecmaService.listarOfertas();
	}

	@PostMapping
	public OfertaResponse create(@RequestBody OfertaRequest datos) {
		return hecmaService.crearOferta(datos);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		hecmaService.eliminarOferta(id);
		return ResponseEntity.noContent().build();
	}
}
