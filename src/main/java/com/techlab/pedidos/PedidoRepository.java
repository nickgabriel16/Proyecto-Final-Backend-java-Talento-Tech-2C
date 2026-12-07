package com.techlab.pedidos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(Integer usuarioId);
    List<Pedido> findAllByOrderByFechaCreacionDesc();
}
