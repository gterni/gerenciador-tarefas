package br.com.desafio.gerenciador_tarefas.application.ports.out.repository;

import br.com.desafio.gerenciador_tarefas.domain.model.User;

import java.util.Optional;

public interface IUserRepository {
    Optional<User> findByEmail(String email);

    User save(User User);

    void deleteAll();
}
