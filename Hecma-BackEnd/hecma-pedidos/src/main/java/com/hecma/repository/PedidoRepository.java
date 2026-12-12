package com.hecma.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hecma.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
	List<Pedido> findByUsuario_IdOrderByIdDesc(Long usuarioId);
	Optional<Pedido> findByTransbankToken(String transbankToken);
	Optional<Pedido> findByTransbankBuyOrder(String transbankBuyOrder);
}
