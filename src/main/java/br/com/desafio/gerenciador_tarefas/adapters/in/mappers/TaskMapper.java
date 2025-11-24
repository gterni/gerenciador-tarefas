package br.com.desafio.gerenciador_tarefas.adapters.in.mappers;

import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.TaskRequest;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.response.TaskResponse;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import br.com.desafio.gerenciador_tarefas.domain.model.User;

public class TaskMapper {
    public static Task toDomain(TaskRequest dto) {
        User userReference = User.builder().id(dto.userId()).build();

        return Task.builder()
                .description(dto.description())
                .user(userReference)
                .build();
    }

    public static TaskResponse toResponse(Task task) {
        return new TaskResponse(task.getId(), task.getDescription(), task.getStatus(), task.getCreatedAt());
    }
}
