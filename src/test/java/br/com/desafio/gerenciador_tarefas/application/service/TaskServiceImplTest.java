package br.com.desafio.gerenciador_tarefas.application.service;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.ITaskRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import br.com.desafio.gerenciador_tarefas.infra.config.UserDetailsImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private ITaskRepository taskRepository;

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "Test User", "test@user.com", "password", Collections.emptySet());
        UserDetailsImpl userDetails = UserDetailsImpl.build(testUser);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Deve criar uma nova tarefa com sucesso para o usuário autenticado")
    void createTask_deveCriarTarefaComSucesso() {
        // Arrange
        Task taskToCreate = Task.builder().description("Minha nova tarefa").build();
        Task savedTask = new Task(100L, "Minha nova tarefa", "PENDING", LocalDateTime.now(), testUser);

        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        // Act
        Task result = taskService.createTask(taskToCreate);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getUser()).isEqualTo(testUser);
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Deve buscar e retornar uma tarefa pelo ID se pertencer ao usuário")
    void getTaskById_deveRetornarTarefa_sePertencerAoUsuario() {
        // Arrange
        Task task = new Task(101L, "Tarefa do usuário", "PENDING", LocalDateTime.now(), testUser);
        when(taskRepository.findById(101L)).thenReturn(Optional.of(task));

        // Act
        Optional<Task> result = taskService.getTaskById(101L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(101L);
        assertThat(result.get().getUser()).isEqualTo(testUser);
    }

    @Test
    @DisplayName("Não deve retornar tarefa pelo ID se não pertencer ao usuário")
    void getTaskById_naoDeveRetornarTarefa_seNaoPertencerAoUsuario() {
        // Arrange
        User anotherUser = new User(2L, "Outro User", "outro@user.com", "password", Collections.emptySet());
        Task taskOfAnotherUser = new Task(102L, "Tarefa de outro", "PENDING", LocalDateTime.now(), anotherUser);
        when(taskRepository.findById(102L)).thenReturn(Optional.of(taskOfAnotherUser));

        // Act
        Optional<Task> result = taskService.getTaskById(102L);

        // Assert
        assertThat(result).isNotPresent();
    }

    @Test
    @DisplayName("Deve retornar uma lista de tarefas apenas do usuário autenticado")
    void getAllTasksByUserId_deveRetornarApenasTarefasDoUsuario() {
        // Arrange
        when(taskRepository.findAllByUserId(testUser.getId())).thenReturn(List.of(
                new Task(1L, "Tarefa 1", "PENDING", null, testUser),
                new Task(2L, "Tarefa 2", "DONE", null, testUser)
        ));

        // Act
        List<Task> result = taskService.getAllTasksByUserId(testUser.getId());

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(task -> task.getUser().equals(testUser));
        verify(taskRepository, times(1)).findAllByUserId(testUser.getId());
    }

    @Test
    @DisplayName("Deve atualizar a tarefa com sucesso se pertencer ao usuário")
    void updateTask_deveAtualizarTarefa_sePertencerAoUsuario() {
        // Arrange
        Long taskId = 105L;
        Task existingTask = new Task(taskId, "Descrição antiga", "PENDING", LocalDateTime.now(), testUser);
        Task taskDetails = Task.builder().description("Descrição atualizada").build();
        Task updatedTask = new Task(taskId, "Descrição atualizada", "PENDING", LocalDateTime.now(), testUser);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

        // Act
        Optional<Task> result = taskService.updateTask(taskId, taskDetails);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getDescription()).isEqualTo("Descrição atualizada");
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Não deve atualizar a tarefa se não pertencer ao usuário")
    void updateTask_naoDeveAtualizar_seNaoPertencerAoUsuario() {
        // Arrange
        Long taskId = 106L;
        User anotherUser = new User(2L, "Outro User", "outro@user.com", "password", Collections.emptySet());
        Task taskOfAnotherUser = new Task(taskId, "Tarefa de outro", "PENDING", LocalDateTime.now(), anotherUser);
        Task taskDetails = Task.builder().description("Tentativa de atualização").build();

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(taskOfAnotherUser));

        // Act
        Optional<Task> result = taskService.updateTask(taskId, taskDetails);

        // Assert
        assertThat(result).isNotPresent();
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    @DisplayName("Não deve atualizar e retornar vazio se a tarefa não existir")
    void updateTask_naoDeveAtualizar_seTarefaNaoExistir() {
        // Arrange
        Long nonExistentTaskId = 999L;
        Task taskDetails = Task.builder().description("Qualquer descrição").build();
        when(taskRepository.findById(nonExistentTaskId)).thenReturn(Optional.empty());

        // Act
        Optional<Task> result = taskService.updateTask(nonExistentTaskId, taskDetails);

        // Assert
        assertThat(result).isNotPresent();
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    @DisplayName("Deve deletar a tarefa se pertencer ao usuário")
    void deleteTask_deveDeletar_sePertencerAoUsuario() {
        // Arrange
        Task task = new Task(103L, "Tarefa para deletar", "PENDING", LocalDateTime.now(), testUser);
        when(taskRepository.findById(103L)).thenReturn(Optional.of(task));
        doNothing().when(taskRepository).deleteById(103L);

        // Act
        boolean result = taskService.deleteTask(103L);

        // Assert
        assertThat(result).isTrue();
        verify(taskRepository, times(1)).deleteById(103L);
    }

    @Test
    @DisplayName("Não deve deletar a tarefa se não pertencer ao usuário")
    void deleteTask_naoDeveDeletar_seNaoPertencerAoUsuario() {
        // Arrange
        User anotherUser = new User(2L, "Outro User", "outro@user.com", "password", Collections.emptySet());
        Task taskOfAnotherUser = new Task(104L, "Tarefa de outro para deletar", "PENDING", LocalDateTime.now(), anotherUser);
        when(taskRepository.findById(104L)).thenReturn(Optional.of(taskOfAnotherUser));

        // Act
        boolean result = taskService.deleteTask(104L);

        // Assert
        assertThat(result).isFalse();
        verify(taskRepository, never()).deleteById(104L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar tarefa se o usuário não for encontrado")
    void createTask_deveLancarExcecao_seUsuarioNaoEncontrado() {
        // Arrange
        Task taskToCreate = Task.builder().description("Tarefa que vai falhar").build();
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(taskToCreate))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");

        verify(taskRepository, never()).save(any(Task.class));
    }
}