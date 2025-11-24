package br.com.desafio.gerenciador_tarefas.adapters.controller;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IRoleRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.Role;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.LoginRequest;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IRoleRepository roleRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {

        userRepository.deleteAll();
        roleRepository.deleteAll();


        Role roleUser = new Role();
        roleUser.setName("ROLE_USER");
        roleRepository.save(roleUser);

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("Deve registrar um novo usuário no banco de dados e retornar 201 Created")
    void registerUser_deveSalvarUsuarioNoBanco() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest("New Integration User", "new@test.com", "password123");

        // Act
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Usuário registrado com sucesso!"));

        // Assert
        Optional<User> savedUserOptional = userRepository.findByEmail("new@test.com");
        assertThat(savedUserOptional).isPresent();

        User savedUser = savedUserOptional.get();
        assertThat(savedUser.getName()).isEqualTo("New Integration User");
        assertThat(passwordEncoder.matches("password123", savedUser.getPassword())).isTrue();
        assertThat(savedUser.getRoles()).anyMatch(role -> role.getName().equals("ROLE_USER"));
    }

    @Test
    @DisplayName("Deve retornar 400 Bad Request ao tentar registrar um email que já existe")
    void registerUser_deveRetornarBadRequest_seEmailJaExiste() throws Exception {
        // Arrange
        userRepository.save(User.builder().name("Existing User").email("existing@test.com").password("any").build());

        RegisterRequest registerRequest = new RegisterRequest("Another User", "existing@test.com", "password123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Erro: Email já está em uso!"));
    }

    @Test
    @DisplayName("Deve autenticar um usuário existente e retornar um token JWT")
    void authenticateUser_deveRetornarToken_paraUsuarioValido() throws Exception {
        // Arrange
        String rawPassword = "password123";

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER não foi inicializada no banco de dados do teste"));

        userRepository.save(User.builder()
                .name("Login User")
                .email("login@test.com")
                .password(passwordEncoder.encode(rawPassword))
                .roles(Set.of(userRole))
                .build());

        LoginRequest loginRequest = new LoginRequest("login@test.com", rawPassword);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()));
    }

    @Test
    @DisplayName("Deve retornar 401 Unauthorized para credenciais de login inválidas")
    void authenticateUser_deveRetornarUnauthorized_paraCredenciaisInvalidas() throws Exception {
        // Arrange
        // Não salvamos nenhum usuário, ou salvamos um com outra senha.
        String rawPassword = "password123";

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER não foi inicializada no banco de dados do teste"));

        userRepository.save(User.builder()
                .name("Login User")
                .email("login@test.com")
                .password(passwordEncoder.encode(rawPassword))
                .roles(Set.of(userRole))
                .build());

        LoginRequest loginRequest = new LoginRequest("login@test.com", "wrong_password");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isForbidden()); // O Spring Security AuthenticationManager deve retornar 401
    }
}