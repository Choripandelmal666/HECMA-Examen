package com.hecma.auth.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hecma.auth.AuthDtos.GoogleRequest;
import com.hecma.auth.AuthDtos.LoginRequest;
import com.hecma.auth.AuthDtos.PerfilRequest;
import com.hecma.auth.AuthDtos.RegistroRequest;
import com.hecma.auth.AuthDtos.UsuarioResponse;
import com.hecma.auth.AuthDtos.VendedorRequest;
import com.hecma.auth.service.AuthService;

@RestController
@RequestMapping("/api")
public class UsuarioController {

	private final AuthService auth;

	public UsuarioController(AuthService auth) {
		this.auth = auth;
	}

	@PostMapping("/usuarios/registro")
	public UsuarioResponse registro(@RequestBody RegistroRequest datos) {
		return auth.registrar(datos);
	}

	@PostMapping("/usuarios/login")
	public UsuarioResponse login(@RequestBody LoginRequest datos) {
		return auth.login(datos);
	}

	@PostMapping("/usuarios/google")
	public UsuarioResponse google(@RequestBody GoogleRequest datos) {
		return auth.loginConGoogle(datos);
	}

	@PostMapping("/usuarios/refresh")
	@PreAuthorize("isAuthenticated()")
	public UsuarioResponse renovar(Authentication autenticacion) {
		return auth.renovar(Long.valueOf(autenticacion.getName()));
	}

	@GetMapping("/usuarios")
	@PreAuthorize("hasRole('ADMIN')")
	public List<UsuarioResponse> listar() {
		return auth.listar();
	}

	@PutMapping("/usuarios/{id}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public UsuarioResponse actualizar(@PathVariable Long id, @RequestBody PerfilRequest datos) {
		return auth.actualizarPerfil(id, datos);
	}

	@DeleteMapping("/usuarios/{id}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		auth.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/vendedores/{usuarioId}")
	@PreAuthorize("#p0.toString() == authentication.name or hasRole('ADMIN')")
	public UsuarioResponse guardarVendedor(@PathVariable Long usuarioId, @RequestBody VendedorRequest datos) {
		return auth.guardarVendedor(usuarioId, datos);
	}
}
