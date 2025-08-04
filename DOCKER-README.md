# Docker Deployment Guide

Este projeto inclui configurações completas para execução com Docker e Docker Compose.

## Arquivos Docker

- `Dockerfile` - Configuração para build da aplicação
- `docker-compose.yml` - Configuração completa com todos os serviços
- `docker-compose.dev.yml` - Configuração para desenvolvimento (apenas dependências)
- `docker-compose.prod.yml` - Configuração para produção com otimizações
- `.dockerignore` - Arquivos ignorados no build
- `.env.example` - Exemplo de variáveis de ambiente

## Serviços Incluídos

### Serviços Principais
- **estoque-service** - Aplicação Spring Boot (porta 8082)
- **postgres** - Banco de dados PostgreSQL (porta 5433)
- **redis** - Cache Redis (porta 6380)
- **kafka** - Message broker (portas 9092/29092)
- **zookeeper** - Coordenador do Kafka

### Serviços de Monitoramento
- **kafka-ui** - Interface web para Kafka (porta 8080)
- **pgadmin** - Interface web para PostgreSQL (porta 8081)

## Comandos de Execução

### Desenvolvimento (apenas dependências)
```bash
# Iniciar apenas as dependências (BD, Redis, Kafka)
docker-compose -f docker-compose.dev.yml up -d

# Parar os serviços
docker-compose -f docker-compose.dev.yml down
```

### Completo (aplicação + dependências)
```bash
# Iniciar todos os serviços
docker-compose up -d

# Ver logs da aplicação
docker-compose logs -f estoque-service

# Parar todos os serviços
docker-compose down

# Parar e remover volumes
docker-compose down -v
```

### Produção
```bash
# Copiar e configurar variáveis de ambiente
cp .env.example .env
# Edite o arquivo .env com valores seguros

# Iniciar em produção
docker-compose -f docker-compose.prod.yml up -d

# Monitorar logs
docker-compose -f docker-compose.prod.yml logs -f
```

## Build Manual

```bash
# Build da imagem
docker build -t estoque-service:latest .

# Executar apenas a aplicação
docker run -p 8080:8080 estoque-service:latest
```

## Acessos

### Aplicação
- **API**: http://localhost:8082
- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **Health Check**: http://localhost:8082/actuator/health

### Monitoramento
- **Kafka UI**: http://localhost:8080
- **pgAdmin**: http://localhost:8081
  - Email: admin@estoque.com
  - Senha: admin

### Conexões Diretas
- **PostgreSQL**: localhost:5433
  - Database: estoque_db
  - User: estoque_user
  - Password: estoque_pass

- **Redis**: localhost:6380
- **Kafka**: localhost:9092

## Health Checks

Todos os serviços incluem health checks configurados:
- **PostgreSQL**: Verifica conectividade
- **Redis**: Testa comandos
- **Kafka**: Lista tópicos
- **Aplicação**: Endpoint /actuator/health

## Recursos e Limites

### Produção
- **estoque-service**: 1-2 CPUs, 1-2GB RAM
- **postgres**: 0.5-1 CPU, 512MB-1GB RAM  
- **redis**: 0.25-0.5 CPU, 256-512MB RAM
- **kafka**: 0.5-1 CPU, 512MB-1GB RAM

## Troubleshooting

### Verificar status dos serviços
```bash
docker-compose ps
```

### Ver logs de um serviço específico
```bash
docker-compose logs -f [service-name]
```

### Reiniciar um serviço
```bash
docker-compose restart [service-name]
```

### Limpar tudo
```bash
docker-compose down -v --rmi all
docker system prune -f
```

### Verificar conectividade
```bash
# Teste de conectividade com PostgreSQL
docker-compose exec postgres pg_isready -U estoque_user -d estoque_db

# Teste de conectividade com Redis
docker-compose exec redis redis-cli ping

# Teste de conectividade com Kafka
docker-compose exec kafka kafka-topics --bootstrap-server kafka:29092 --list
```

## Configurações de Produção

Para produção, considere:

1. **Segurança**:
   - Use senhas fortes no arquivo .env
   - Configure SSL/TLS
   - Use secrets do Docker Swarm/Kubernetes

2. **Performance**:
   - Ajuste os recursos (CPU/Memory)
   - Configure pool de conexões
   - Monitore métricas

3. **Backup**:
   - Configure backup dos volumes
   - Implemente rotação de logs

4. **Monitoramento**:
   - Integre com Prometheus/Grafana
   - Configure alertas
   - Use distributed tracing