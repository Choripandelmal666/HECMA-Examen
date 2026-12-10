package com.hecma.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hecma.model.Carrito;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
	Optional<Carrito> findByUsuario_Id(Long usuarioId);
}
