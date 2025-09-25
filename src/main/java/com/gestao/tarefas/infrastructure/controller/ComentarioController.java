package com.gestao.tarefas.infrastructure.controller;

import com.gestao.tarefas.application.command.AdicionarComentarioCommand;
import com.gestao.tarefas.application.dto.ComentarioDto;
import com.gestao.tarefas.application.service.ComentarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comentarios")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Comentários", description = "API para gestão de comentários")
public class ComentarioController {

    private final ComentarioService comentarioService;

    @PostMapping
    @Operation(summary = "Adicionar comentário", description = "Adiciona um novo comentário a uma tarefa")
    public ResponseEntity<ComentarioDto> adicionarComentario(@Valid @RequestBody AdicionarComentarioCommand command) {
        log.info("Recebida requisição para adicionar comentário na tarefa: {}", command.tarefaId());
        ComentarioDto comentario = comentarioService.adicionarComentario(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(comentario);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar comentário por ID", description = "Retorna um comentário específico pelo ID")
    public ResponseEntity<ComentarioDto> buscarPorId(@PathVariable Long id) {
        log.info("Recebida requisição para buscar comentário: {}", id);
        return comentarioService.buscarPorId(id)
            .map(comentario -> ResponseEntity.ok(comentario))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tarefa/{tarefaId}")
    @Operation(summary = "Listar comentários por tarefa", description = "Retorna todos os comentários de uma tarefa")
    public ResponseEntity<List<ComentarioDto>> listarPorTarefa(@PathVariable Long tarefaId) {
        log.info("Recebida requisição para listar comentários da tarefa: {}", tarefaId);
        List<ComentarioDto> comentarios = comentarioService.buscarPorTarefa(tarefaId);
        return ResponseEntity.ok(comentarios);
    }

    @GetMapping("/autor/{autorId}")
    @Operation(summary = "Listar comentários por autor", description = "Retorna todos os comentários de um autor")
    public ResponseEntity<List<ComentarioDto>> listarPorAutor(@PathVariable Long autorId) {
        log.info("Recebida requisição para listar comentários do autor: {}", autorId);
        List<ComentarioDto> comentarios = comentarioService.buscarPorAutor(autorId);
        return ResponseEntity.ok(comentarios);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar comentário", description = "Atualiza o conteúdo de um comentário")
    public ResponseEntity<ComentarioDto> atualizarComentario(
            @PathVariable Long id,
            @Parameter(description = "Novo conteúdo") @RequestParam String conteudo) {
        log.info("Recebida requisição para atualizar comentário: {}", id);
        ComentarioDto comentario = comentarioService.atualizarComentario(id, conteudo);
        return ResponseEntity.ok(comentario);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir comentário", description = "Exclui um comentário do sistema")
    public ResponseEntity<Void> excluirComentario(@PathVariable Long id) {
        log.info("Recebida requisição para excluir comentário: {}", id);
        comentarioService.excluirComentario(id);
        return ResponseEntity.noContent().build();
    }
}
