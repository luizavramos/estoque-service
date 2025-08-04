package com.pedidos.estoque.gateway.database.jpa.repository;

import com.pedidos.estoque.gateway.database.jpa.entity.MovimentacaoEstoqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoqueEntity, Long> {

    List<MovimentacaoEstoqueEntity> findByProdutoSkuOrderByCreatedAtDesc(String produtoSku);

    List<MovimentacaoEstoqueEntity> findByPedidoIdOrderByCreatedAtDesc(String pedidoId);
}
