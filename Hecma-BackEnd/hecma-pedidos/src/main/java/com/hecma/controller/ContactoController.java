package com.hecma.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.dto.Requests.ContactoRequest;
import com.hecma.dto.Responses.MensajeResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/contacto")
public class ContactoController {

	private final HecmaService hecmaService;

	public ContactoController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping
	public List<MensajeResponse> listar() {
		return hecmaService.listarMensajes();
	}

	@PostMapping
	public MensajeResponse crear(@RequestBody ContactoRequest datos) {
		return hecmaService.crearMensaje(datos);
	}
}
