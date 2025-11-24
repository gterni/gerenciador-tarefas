package br.com.desafio.gerenciador_tarefas.application.service;

import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.IUserRepository;
import br.com.desafio.gerenciador_tarefas.application.ports.service.ITaskService;
import br.com.desafio.gerenciador_tarefas.domain.model.Task;
import br.com.desafio.gerenciador_tarefas.application.ports.out.repository.ITaskRepository;
import br.com.desafio.gerenciador_tarefas.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements ITaskService {

    private final ITaskRepository repository;
    private final IUserRepository userRepository;

    @Override
    public Task createTask(Task task) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        task.setUser(user);
        task.setCreatedAt(LocalDateTime.now());
        task.setStatus("PENDENTE");

        return repository.save(task);
    }

    @Override
    public Optional<Task> getTaskById(Long taskId) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return repository.findById(taskId)
                .filter(task -> task.getUser().getEmail().equals(userEmail));
    }

    @Override
    public List<Task> getAllTasksByUserId(Long userId) {
        return repository.findAllByUserId(userId);
    }

    @Override
    public Optional<Task> updateTask(Long taskId, Task taskDetails) {

        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return repository.findById(taskId)
                .filter(task -> task.getUser().getEmail().equals(userEmail))
                .map(existingTask -> {
                    existingTask.setDescription(taskDetails.getDescription());
                    return repository.save(existingTask);
                });
    }

    @Override
    public boolean deleteTask(Long taskId) {

        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return repository.findById(taskId)
                .filter(task -> task.getUser().getEmail().equals(userEmail))
                .map(task -> {
                    repository.deleteById(taskId);
                    return true;
                }).orElse(false);
    }
}
