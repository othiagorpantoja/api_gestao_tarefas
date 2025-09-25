package com.gestao.tarefas.infrastructure.controller;

import com.gestao.tarefas.application.command.CriarUsuarioCommand;
import com.gestao.tarefas.application.dto.UsuarioDto;
import com.gestao.tarefas.application.service.UsuarioService;
import com.gestao.tarefas.domain.entity.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Usuários", description = "API para gestão de usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @Operation(summary = "Criar novo usuário", description = "Cria um novo usuário no sistema")
    public ResponseEntity<UsuarioDto> criarUsuario(@Valid @RequestBody CriarUsuarioCommand command) {
        log.info("Recebida requisição para criar usuário: {}", command.email());
        UsuarioDto usuario = usuarioService.criarUsuario(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Retorna um usuário específico pelo ID")
    public ResponseEntity<UsuarioDto> buscarPorId(@PathVariable Long id) {
        log.info("Recebida requisição para buscar usuário: {}", id);
        return usuarioService.buscarPorId(id)
            .map(usuario -> ResponseEntity.ok(usuario))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Buscar usuário por email", description = "Retorna um usuário específico pelo email")
    public ResponseEntity<UsuarioDto> buscarPorEmail(@PathVariable String email) {
        log.info("Recebida requisição para buscar usuário por email: {}", email);
        return usuarioService.buscarPorEmail(email)
            .map(usuario -> ResponseEntity.ok(usuario))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Lista todos os usuários com paginação")
    public ResponseEntity<Page<UsuarioDto>> listarUsuarios(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("Recebida requisição para listar usuários");
        Page<UsuarioDto> usuarios = usuarioService.buscarComPaginacao(pageable);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/todos")
    @Operation(summary = "Listar todos os usuários", description = "Lista todos os usuários sem paginação")
    public ResponseEntity<List<UsuarioDto>> listarTodosUsuarios() {
        log.info("Recebida requisição para listar todos os usuários");
        List<UsuarioDto> usuarios = usuarioService.buscarTodos();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Listar usuários por tipo", description = "Retorna usuários de um tipo específico")
    public ResponseEntity<List<UsuarioDto>> listarPorTipo(@PathVariable Usuario.TipoUsuario tipo) {
        log.info("Recebida requisição para listar usuários do tipo: {}", tipo);
        List<UsuarioDto> usuarios = usuarioService.buscarPorTipo(tipo);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Listar usuários por status", description = "Retorna usuários de um status específico")
    public ResponseEntity<List<UsuarioDto>> listarPorStatus(@PathVariable Usuario.StatusUsuario status) {
        log.info("Recebida requisição para listar usuários do status: {}", status);
        List<UsuarioDto> usuarios = usuarioService.buscarPorStatus(status);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/ativos")
    @Operation(summary = "Listar usuários ativos", description = "Retorna todos os usuários ativos")
    public ResponseEntity<List<UsuarioDto>> listarUsuariosAtivos() {
        log.info("Recebida requisição para listar usuários ativos");
        List<UsuarioDto> usuarios = usuarioService.buscarUsuariosAtivos();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}/estatisticas")
    @Operation(summary = "Buscar usuário com estatísticas", description = "Retorna usuário com estatísticas de tarefas e projetos")
    public ResponseEntity<UsuarioDto> buscarComEstatisticas(@PathVariable Long id) {
        log.info("Recebida requisição para buscar usuário com estatísticas: {}", id);
        UsuarioDto usuario = usuarioService.buscarComEstatisticas(id);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza um usuário existente")
    public ResponseEntity<UsuarioDto> atualizarUsuario(
            @PathVariable Long id, 
            @Valid @RequestBody CriarUsuarioCommand command) {
        log.info("Recebida requisição para atualizar usuário: {}", id);
        UsuarioDto usuario = usuarioService.atualizarUsuario(id, command);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Alterar status do usuário", description = "Altera o status de um usuário")
    public ResponseEntity<UsuarioDto> alterarStatus(
            @PathVariable Long id,
            @Parameter(description = "Novo status") @RequestParam Usuario.StatusUsuario status) {
        log.info("Recebida requisição para alterar status do usuário {} para {}", id, status);
        UsuarioDto usuario = usuarioService.alterarStatus(id, status);
        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Exclui um usuário do sistema")
    public ResponseEntity<Void> excluirUsuario(@PathVariable Long id) {
        log.info("Recebida requisição para excluir usuário: {}", id);
        usuarioService.excluirUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
