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

import com.hecma.dto.Requests.BlogRequest;
import com.hecma.dto.Responses.BlogResponse;
import com.hecma.service.HecmaService;

@RestController
@RequestMapping("/api/blog")
public class BlogController {

	private final HecmaService hecmaService;

	public BlogController(HecmaService hecmaService) {
		this.hecmaService = hecmaService;
	}

	@GetMapping
	public List<BlogResponse> listar() {
		return hecmaService.listarBlog();
	}

	@PostMapping
	public BlogResponse crear(@RequestBody BlogRequest datos) {
		return hecmaService.crearBlog(datos);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable String id) {
		hecmaService.eliminarBlog(id);
		return ResponseEntity.noContent().build();
	}
}
