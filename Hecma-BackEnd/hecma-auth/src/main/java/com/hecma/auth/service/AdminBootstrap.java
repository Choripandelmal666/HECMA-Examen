package com.hecma.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hecma.auth.model.Usuario;
import com.hecma.auth.repository.UsuarioRepository;

@Component
public class AdminBootstrap implements CommandLineRunner {

	private final UsuarioRepository usuarios;
	private final PasswordEncoder passwordEncoder;
	private final String correo;
	private final String password;
	private final String run;

	public AdminBootstrap(
			UsuarioRepository usuarios,
			PasswordEncoder passwordEncoder,
			@Value("${hecma.auth.admin.email:}") String correo,
			@Value("${hecma.auth.admin.password:}") String password,
			@Value("${hecma.auth.admin.run:ADMIN0001}") String run) {
		this.usuarios = usuarios;
		this.passwordEncoder = passwordEncoder;
		this.correo = correo;
		this.password = password;
		this.run = run;
	}

	@Override
	public void run(String... args) {
		if (!correo.isBlank() && password.length() >= 12) {
			java.util.Optional<Usuario> existente = usuarios.findByCorreoIgnoreCase(correo);
			if (existente.isPresent()) {
				Usuario admin = existente.get();
				if (!"admin".equalsIgnoreCase(admin.rol)) {
					admin.rol = "admin";
				}
				if (!claveCoincide(password, admin.password)) {
					admin.password = passwordEncoder.encode(password);
				}
				admin.nombreUsuario = "admin";
				usuarios.save(admin);
			} else {
				Usuario admin = new Usuario();
				admin.run = run;
				admin.correo = correo;
				admin.nombre = "Administrador";
				admin.apellidos = "HECMA";
				admin.password = passwordEncoder.encode(password);
				admin.rol = "admin";
				admin.nombreUsuario = "admin";
				usuarios.save(admin);
			}
		}
		asegurarVendedor();
	}

	private void asegurarVendedor() {
		String correo = "vendedor@hecma.com";
		String clave = "vende1234";
		Usuario vendedor = usuarios.findByCorreoIgnoreCase(correo).orElseGet(Usuario::new);
		if (vendedor.id == null) {
			vendedor.run = "20111222K";
			vendedor.correo = correo;
			vendedor.nombre = "Camila";
			vendedor.apellidos = "Soto";
			vendedor.nombreUsuario = "camila";
		}
		vendedor.rol = "vendedor";
		vendedor.nombreTienda = "HECMA Comercializadora";
		vendedor.descripcionTienda = "Distribuidora de productos de aseo para el hogar y el local.";
		vendedor.ciudad = "Santiago";
		if (!claveCoincide(clave, vendedor.password)) {
			vendedor.password = passwordEncoder.encode(clave);
		}
		usuarios.save(vendedor);
	}

	private boolean claveCoincide(String clave, String guardada) {
		if (guardada == null || !guardada.startsWith("$2")) {
			return false;
		}
		return passwordEncoder.matches(clave, guardada);
	}
}