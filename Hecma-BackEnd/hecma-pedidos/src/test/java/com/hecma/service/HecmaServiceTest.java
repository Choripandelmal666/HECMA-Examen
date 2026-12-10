package com.hecma.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.hecma.dto.Requests.LoginRequest;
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

class HecmaServiceTest {

	private UsuarioRepository usuarios;
	private PerfilVendedorRepository perfiles;
	private HecmaService servicio;
	private Usuario admin;

	@BeforeEach
	void preparar() {
		usuarios = org.mockito.Mockito.mock(UsuarioRepository.class);
		perfiles = org.mockito.Mockito.mock(PerfilVendedorRepository.class);
		servicio = new HecmaService(
				usuarios,
				perfiles,
				org.mockito.Mockito.mock(ProductoRepository.class),
				org.mockito.Mockito.mock(OfertaRepository.class),
				org.mockito.Mockito.mock(CarritoRepository.class),
				org.mockito.Mockito.mock(CarritoItemRepository.class),
				org.mockito.Mockito.mock(PedidoRepository.class),
				org.mockito.Mockito.mock(MensajeContactoRepository.class),
				org.mockito.Mockito.mock(PublicacionBlogRepository.class));
		admin = new Usuario();
		admin.setId(1L);
		admin.setCorreo("admin@hecma.com");
		admin.setNombre("Admin");
		admin.setRol("admin");
		admin.setPassword(new BCryptPasswordEncoder().encode("ChangeMe-Local-1234"));
		when(usuarios.findByCorreoIgnoreCase("admin@hecma.com")).thenReturn(Optional.of(admin));
		when(perfiles.findByUsuario_Id(1L)).thenReturn(Optional.empty());
	}

	@Test
	void loginCorrectoDevuelveElCorreo() {
		LoginRequest datos = new LoginRequest();
		datos.correo = "admin@hecma.com";
		datos.password = "ChangeMe-Local-1234";
		assertEquals("admin@hecma.com", servicio.login(datos).correo);
	}

	@Test
	void loginConClaveMalaFalla() {
		LoginRequest datos = new LoginRequest();
		datos.correo = "admin@hecma.com";
		datos.password = "clave-mala";
		ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.login(datos));
		assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
	}
}