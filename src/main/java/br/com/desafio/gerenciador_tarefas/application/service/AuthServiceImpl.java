package br.com.desafio.gerenciador_tarefas.application.service;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IRoleRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.service.IAuthService;
import br.com.desafio.gerenciador_tarefas.domain.model.Role;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(String name, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Erro: Email já está em uso!");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        Role usersRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Erro: Role não encontrada."));
        user.getRoles().add(usersRole);

        return userRepository.save(user);
    }
}
