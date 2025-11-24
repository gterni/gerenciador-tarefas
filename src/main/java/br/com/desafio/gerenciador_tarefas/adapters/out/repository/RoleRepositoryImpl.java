package br.com.desafio.gerenciador_tarefas.adapters.out.repository;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IRoleRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepositoryImpl extends JpaRepository<Role, Long>, IRoleRepository {
}
