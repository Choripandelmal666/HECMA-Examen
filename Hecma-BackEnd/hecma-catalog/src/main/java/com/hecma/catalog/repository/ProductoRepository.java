package com.hecma.catalog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hecma.catalog.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, String> {

	List<Producto> findAllByOrderByNombreAsc();
}
