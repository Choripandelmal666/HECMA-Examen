package com.hecma.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.dto.Requests.LoginRequest;
import com.hecma.dto.Requests.PerfilRequest;
import com.hecma.dto.Requests.RegistroRequest;
import com.hecma.dto.Requests.VendedorRequest;
import com.hecma.dto.Responses.UsuarioResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api")
public class UsuarioController {

	private final HecmaService hecmaService;

	public UsuarioController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@PostMapping("/usuarios/registro")
	public UsuarioResponse registro(@RequestBody RegistroRequest datos) {
		return hecmaService.registrar(datos);
	}

	@PostMapping("/usuarios/login")
	public UsuarioResponse login(@RequestBody LoginRequest datos) {
		return hecmaService.login(datos);
	}

	@GetMapping("/usuarios")
	@PreAuthorize("hasRole('ADMIN')")
	public List<UsuarioResponse> listar() {
		return hecmaService.listarUsuarios();
	}

	@PutMapping("/usuarios/{id}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public UsuarioResponse actualizar(@PathVariable Long id, @RequestBody PerfilRequest datos) {
		return hecmaService.actualizarPerfil(id, datos);
	}

	@DeleteMapping("/usuarios/{id}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		hecmaService.eliminarUsuario(id);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/vendedores/{usuarioId}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public UsuarioResponse guardarVendedor(@PathVariable Long usuarioId, @RequestBody VendedorRequest datos) {
		return hecmaService.guardarVendedor(usuarioId, datos);
	}
}
