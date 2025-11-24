package br.com.desafio.gerenciador_tarefas.adapters.out.repository;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepositoryImpl extends JpaRepository<User, Long>, IUserRepository {
}