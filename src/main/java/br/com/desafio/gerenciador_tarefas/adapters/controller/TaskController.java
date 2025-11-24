package br.com.desafio.gerenciador_tarefas.adapters.controller;

import br.com.desafio.gerenciador_tarefas.adapters.in.mappers.TaskMapper;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.TaskRequest;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.response.TaskResponse;
import br.com.desafio.gerenciador_tarefas.application.ports.service.ITaskService;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tarefas", description = "Endpoints para gerenciamento de tarefas")
public class TaskController {

    private final ITaskService taskService;

    @Operation(summary = "Cria uma nova tarefa", description = "Cria uma nova tarefa para o usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tarefa criada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@RequestBody TaskRequest request) {
        Task taskDomain = TaskMapper.toDomain(request);
        Task createTask = taskService.createTask(taskDomain);

        return new ResponseEntity<>(TaskMapper.toResponse(createTask), HttpStatus.CREATED);
    }

    @Operation(summary = "Busca uma tarefa por ID", description = "Retorna uma tarefa específica, se pertencer ao usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarefa encontrada"),
            @ApiResponse(responseCode = "404", description = "Tarefa não encontrada ou não pertence ao usuário"),
            @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id)
                .map(task -> ResponseEntity.ok(TaskMapper.toResponse(task)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponse>> getAllTasksByUserId(@PathVariable Long userId) {
        List<TaskResponse> tasks = taskService.getAllTasksByUserId(userId).stream()
                .map(TaskMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @RequestBody TaskRequest request) {
        Task taskDomain = TaskMapper.toDomain(request);
        return taskService.updateTask(id, taskDomain)
                .map(updatedTask -> ResponseEntity.ok(TaskMapper.toResponse(updatedTask)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        boolean deletar = taskService.deleteTask(id);
        return deletar ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
