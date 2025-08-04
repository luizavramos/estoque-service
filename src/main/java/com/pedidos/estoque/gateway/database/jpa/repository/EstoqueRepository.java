package com.pedidos.estoque.gateway.database.jpa.repository;

import com.pedidos.estoque.gateway.database.jpa.entity.EstoqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstoqueRepository extends JpaRepository<EstoqueEntity, Long> {

    Optional<EstoqueEntity> findByProdutoSku(String produtoSku);

    boolean existsByProdutoSku(String produtoSku);

    @Query("SELECT e FROM EstoqueEntity e WHERE (e.quantidadeDisponivel + e.quantidadeReservada) < e.quantidadeMinima")
    List<EstoqueEntity> findEstoquesAbaixoDoMinimo();
}
