package com.hecma.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hecma.model.PerfilVendedor;

public interface PerfilVendedorRepository extends JpaRepository<PerfilVendedor, Long> {
	Optional<PerfilVendedor> findByUsuario_Id(Long usuarioId);
}
