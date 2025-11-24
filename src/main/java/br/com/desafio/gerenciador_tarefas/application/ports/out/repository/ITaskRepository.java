package br.com.desafio.gerenciador_tarefas.application.ports.out.repository;

import br.com.desafio.gerenciador_tarefas.domain.model.Task;

import java.util.List;
import java.util.Optional;

public interface ITaskRepository {

    Task save(Task task);

    Optional<Task> findById(Long id);

    List<Task> findAllByUserId(Long userId);

    List<Task> findAll();

    void deleteById(Long id);

    void deleteAll();

}
