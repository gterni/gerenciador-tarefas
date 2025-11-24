package br.com.desafio.gerenciador_tarefas.adapters.out.repository;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.ITaskRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepositoryImpl extends JpaRepository<Task, Long>, ITaskRepository {
}