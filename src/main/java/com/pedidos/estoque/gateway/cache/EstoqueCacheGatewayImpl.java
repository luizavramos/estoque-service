package com.pedidos.estoque.gateway.cache;

import com.pedidos.estoque.gateway.EstoqueCacheGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class EstoqueCacheGatewayImpl implements EstoqueCacheGateway {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "estoque:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    @Override
    public void atualizarEstoque(String produtoSku, Integer quantidade) {
        try {
            String key = CACHE_PREFIX + produtoSku;
            redisTemplate.opsForValue().set(key, quantidade, CACHE_TTL);
            log.debug("Cache atualizado para SKU: {} com quantidade: {}", produtoSku, quantidade);
        } catch (Exception e) {
            log.error("Erro ao atualizar cache para SKU: {}", produtoSku, e);
        }
    }

    @Override
    public Integer buscarQuantidade(String produtoSku) {
        try {
            String key = CACHE_PREFIX + produtoSku;
            Object valor = redisTemplate.opsForValue().get(key);
            if (valor instanceof Integer) {
                log.debug("Quantidade encontrada no cache para SKU: {}", produtoSku);
                return (Integer) valor;
            }
            return null;
        } catch (Exception e) {
            log.error("Erro ao buscar no cache para SKU: {}", produtoSku, e);
            return null;
        }
    }

    @Override
    public void removerEstoque(String produtoSku) {
        try {
            String key = CACHE_PREFIX + produtoSku;
            redisTemplate.delete(key);
            log.debug("Cache removido para SKU: {}", produtoSku);
        } catch (Exception e) {
            log.error("Erro ao remover cache para SKU: {}", produtoSku, e);
        }
    }

    @Override
    public boolean existeNoCache(String produtoSku) {
        try {
            String key = CACHE_PREFIX + produtoSku;
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Erro ao verificar existência no cache para SKU: {}", produtoSku, e);
            return false;
        }
    }
}