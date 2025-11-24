package br.com.desafio.gerenciador_tarefas.application.service;

import br.com.desafio.gerenciador_tarefas.domain.model.Role;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IRoleRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IRoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("Deve registrar um novo usuário com sucesso quando o email não existe")
    void registerUser_deveRegistrarComSucesso() {
        // Arrange
        String name = "New User";
        String email = "new@user.com";
        String password = "password123";

        Role userRole = new Role();
        userRole.setId(1L);
        userRole.setName("ROLE_USER");

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(password)).thenReturn("hashed_password_string");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        when(userRepository.save(userCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = authService.registerUser(name, email, password);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getPassword()).isEqualTo("hashed_password_string");
        assertThat(result.getRoles()).contains(userRole);

        verify(userRepository, times(1)).findByEmail(email);
        verify(roleRepository, times(1)).findByName("ROLE_USER");
        verify(passwordEncoder, times(1)).encode(password);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar uma exceção se o email já estiver em uso")
    void registerUser_deveLancarExcecao_seEmailJaExistir() {
        // Arrange
        String email = "existing@user.com";
        User existingUser = new User();
        existingUser.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThatThrownBy(() -> authService.registerUser("Any Name", email, "any_password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro: Email já está em uso!");

        verify(roleRepository, never()).findByName(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar uma exceção se a role 'ROLE_USER' não for encontrada no banco de dados")
    void registerUser_deveLancarExcecao_seRoleNaoEncontrada() {
        // Arrange
        String email = "another@user.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authService.registerUser("Another Name", email, "any_password"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Erro: Role não encontrada.");


        verify(userRepository, never()).save(any(User.class));
    }
}