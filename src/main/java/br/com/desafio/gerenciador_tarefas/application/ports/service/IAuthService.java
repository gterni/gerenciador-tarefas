package br.com.desafio.gerenciador_tarefas.application.ports.service;

import br.com.desafio.gerenciador_tarefas.domain.model.User;

public interface IAuthService {
    public User registerUser(String name, String email, String password);
}
