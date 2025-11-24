package br.com.desafio.gerenciador_tarefas.application.ports.service;

import br.com.desafio.gerenciador_tarefas.domain.model.Task;

import java.util.List;
import java.util.Optional;

public interface ITaskService {
    public Task createTask(Task task);

    public Optional<Task> getTaskById(Long taskId);

    public List<Task> getAllTasksByUserId(Long userId);

    public Optional<Task> updateTask(Long taskId, Task task);

    public boolean deleteTask(Long taskId);
    }
