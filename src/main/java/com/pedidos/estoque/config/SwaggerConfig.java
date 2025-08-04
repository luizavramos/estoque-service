package com.pedidos.estoque.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Estoque Service API")
                        .description("API para gerenciamento de estoque de produtos")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe de Desenvolvimento")
                                .email("dev@pedidos.com")
                                .url("https://pedidos.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8082")
                                .description("Ambiente de Desenvolvimento"),
                        new Server()
                                .url("https://api.pedidos.com")
                                .description("Ambiente de Produção")))
                .components(new Components()
                        .addSchemas("ErrorResponse", createErrorResponseSchema())
                        .addSchemas("SuccessResponse", createSuccessResponseSchema())
                        .addSchemas("QuantidadeResponse", createQuantidadeResponseSchema())
                        .addResponses("BadRequest", createBadRequestResponse())
                        .addResponses("NotFound", createNotFoundResponse())
                        .addResponses("InternalServerError", createInternalServerErrorResponse()));
    }

    private Schema<?> createErrorResponseSchema() {
        return new Schema<>()
                .type("object")
                .addProperty("message", new Schema<>().type("string").description("Mensagem de erro"))
                .addProperty("timestamp", new Schema<>().type("integer").format("int64").description("Timestamp do erro"));
    }

    private Schema<?> createSuccessResponseSchema() {
        return new Schema<>()
                .type("object")
                .addProperty("message", new Schema<>().type("string").description("Mensagem de sucesso"))
                .addProperty("timestamp", new Schema<>().type("integer").format("int64").description("Timestamp da resposta"));
    }

    private Schema<?> createQuantidadeResponseSchema() {
        return new Schema<>()
                .type("object")
                .addProperty("produtoSku", new Schema<>().type("string").description("SKU do produto"))
                .addProperty("quantidade", new Schema<>().type("integer").description("Quantidade disponível"))
                .addProperty("timestamp", new Schema<>().type("integer").format("int64").description("Timestamp da consulta"));
    }

    private ApiResponse createBadRequestResponse() {
        return new ApiResponse()
                .description("Requisição inválida")
                .content(new Content()
                        .addMediaType("application/json",
                                new MediaType()
                                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))));
    }

    private ApiResponse createNotFoundResponse() {
        return new ApiResponse()
                .description("Recurso não encontrado")
                .content(new Content()
                        .addMediaType("application/json",
                                new MediaType()
                                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))));
    }

    private ApiResponse createInternalServerErrorResponse() {
        return new ApiResponse()
                .description("Erro interno do servidor")
                .content(new Content()
                        .addMediaType("application/json",
                                new MediaType()
                                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))));
    }
}