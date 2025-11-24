package br.com.desafio.gerenciador_tarefas.adapters.controller;

import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.TaskRequest;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.ITaskRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@Transactional
class TaskControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private ITaskRepository taskRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        testUser = User.builder().name("Test User").email("test@user.com").password("hashed_password").build();
        userRepository.save(testUser);

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("Deve criar uma tarefa e salvá-la no banco de dados")
    @WithMockUser(username = "test@user.com", roles = {"USER"})
    void createTask_deveSalvarNoBanco() throws Exception {
        // Arrange
        TaskRequest request = new TaskRequest("Tarefa de integração", testUser.getId());

        // Act
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description", is("Tarefa de integração")));

        // Assert
        List<Task> tasks = taskRepository.findAll();
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getDescription()).isEqualTo("Tarefa de integração");
        assertThat(tasks.get(0).getUser().getId()).isEqualTo(testUser.getId());
    }

    @Test
    @DisplayName("Deve buscar uma tarefa existente no banco de dados por ID")
    @WithMockUser(username = "test@user.com", roles = {"USER"})
    void getTaskById_deveRetornarTarefaExistente() throws Exception {
        Task savedTask = taskRepository.save(Task.builder().description("Tarefa para buscar").user(testUser).build());
        Long taskId = savedTask.getId();

        // Act & Assert
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(taskId.intValue())))
                .andExpect(jsonPath("$.description", is("Tarefa para buscar")));
    }

    @Test
    @DisplayName("Não deve permitir que um usuário acesse a tarefa de outro usuário")
    @WithMockUser(username = "user1@test.com", roles = {"USER"})
    void getTaskById_naoDevePermitirAcesso_aTarefaDeOutroUsuario() throws Exception {
        // Arrange
        User user1 = userRepository.save(User.builder().name("User One").email("user1@test.com").password("p").build());
        User user2 = userRepository.save(User.builder().name("User Two").email("user2@test.com").password("p").build());

        // Tarefa pertence ao user2
        Task taskOfUser2 = taskRepository.save(Task.builder().description("Tarefa secreta").user(user2).build());
        Long secretTaskId = taskOfUser2.getId();

        // Act & Assert
        mockMvc.perform(get("/api/tasks/" + secretTaskId))
                .andExpect(status().isNotFound()); // O serviço deve retornar "não encontrado" como se a tarefa não existisse para este usuário
    }

    @Test
    @DisplayName("Deve deletar uma tarefa existente no banco de dados")
    @WithMockUser(username = "test@user.com", roles = {"USER"})
    void deleteTask_deveRemoverDoBanco() throws Exception {
        // Arrange
        Task savedTask = taskRepository.save(Task.builder().description("Tarefa para deletar").user(testUser).build());
        Long taskId = savedTask.getId();
        assertThat(taskRepository.findById(taskId)).isPresent(); // Confirma que a tarefa existe antes

        // Act
        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());

        // Assert - Verificação no banco de dados real
        assertThat(taskRepository.findById(taskId)).isNotPresent();
    }
}