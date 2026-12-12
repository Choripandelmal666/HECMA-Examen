package com.hecma.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hecma.dto.Requests.PedidoRequest;
import com.hecma.dto.Responses.PedidoResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

	private final HecmaService hecmaService;

	public PedidoController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping
	public List<PedidoResponse> listar() {
		return hecmaService.listarPedidos();
	}

	@GetMapping("/usuario/{usuarioId}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public List<PedidoResponse> deUsuario(@PathVariable Long usuarioId) {
		return hecmaService.pedidosDe(usuarioId);
	}

	@PostMapping
	public PedidoResponse crear(@RequestBody PedidoRequest datos) {
		throw new ResponseStatusException(HttpStatus.GONE, "Inicia el pago mediante Transbank desde el checkout.");
	}
}
