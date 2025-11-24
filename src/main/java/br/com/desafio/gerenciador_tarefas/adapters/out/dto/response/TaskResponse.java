package br.com.desafio.gerenciador_tarefas.adapters.out.dto.response;


import java.time.LocalDateTime;

public record TaskResponse(Long id, String description, String status, LocalDateTime createdAt) {
}