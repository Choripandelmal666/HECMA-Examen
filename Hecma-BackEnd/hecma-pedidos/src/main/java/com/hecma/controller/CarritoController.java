package com.hecma.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hecma.dto.Requests.ItemRequest;
import com.hecma.dto.Responses.CarritoItemResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

	private final HecmaService hecmaService;

	public CarritoController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping("/{usuarioId}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public List<CarritoItemResponse> ver(@PathVariable Long usuarioId) {
		return hecmaService.verCarrito(usuarioId);
	}

	@PutMapping("/{usuarioId}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public List<CarritoItemResponse> reemplazar(@PathVariable Long usuarioId, @RequestBody List<ItemRequest> items) {
		return hecmaService.reemplazarCarrito(usuarioId, items);
	}
}
