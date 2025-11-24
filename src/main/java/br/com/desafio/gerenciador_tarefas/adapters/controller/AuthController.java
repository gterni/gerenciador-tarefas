package br.com.desafio.gerenciador_tarefas.adapters.controller;

import br.com.desafio.gerenciador_tarefas.adapters.out.dto.response.JwtResponse;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.LoginRequest;
import br.com.desafio.gerenciador_tarefas.adapters.out.dto.request.RegisterRequest;
import br.com.desafio.gerenciador_tarefas.application.ports.service.IAuthService;
import br.com.desafio.gerenciador_tarefas.infra.config.JwtProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para registro e login de usuários")
public class AuthController {
    private final IAuthService autenticacaoService;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    @Operation(summary = "Registra um novo usuário")
    @ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Usuário registrado com sucesso") })
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        try {
            autenticacaoService.registerUser(registerRequest.name(), registerRequest.email(), registerRequest.password());
            return ResponseEntity.status(HttpStatus.CREATED).body("Usuário registrado com sucesso!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Autentica um usuário e retorna um token JWT")
    @ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Login bem-sucedido, token retornado") })
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateToken(authentication);

        return ResponseEntity.ok(new JwtResponse(jwt));
    }
}
