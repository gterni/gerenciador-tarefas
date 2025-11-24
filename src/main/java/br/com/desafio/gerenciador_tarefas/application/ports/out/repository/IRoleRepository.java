package br.com.desafio.gerenciador_tarefas.application.ports.out.repository;

import br.com.desafio.gerenciador_tarefas.domain.model.Role;

import java.util.Optional;

public interface IRoleRepository {
    Optional<Role> findByName(String nome);

    Role save(Role role);

    void deleteAll();
}