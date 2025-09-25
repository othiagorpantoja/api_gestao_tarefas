package com.gestao.tarefas.infrastructure.controller;

import com.gestao.tarefas.application.command.CriarProjetoCommand;
import com.gestao.tarefas.application.dto.ProjetoDto;
import com.gestao.tarefas.application.service.ProjetoService;
import com.gestao.tarefas.domain.entity.Projeto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Projetos", description = "API para gestão de projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    @PostMapping
    @Operation(summary = "Criar novo projeto", description = "Cria um novo projeto no sistema")
    public ResponseEntity<ProjetoDto> criarProjeto(@Valid @RequestBody CriarProjetoCommand command) {
        log.info("Recebida requisição para criar projeto: {}", command.nome());
        ProjetoDto projeto = projetoService.criarProjeto(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(projeto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID", description = "Retorna um projeto específico pelo ID")
    public ResponseEntity<ProjetoDto> buscarPorId(@PathVariable Long id) {
        log.info("Recebida requisição para buscar projeto: {}", id);
        return projetoService.buscarPorId(id)
            .map(projeto -> ResponseEntity.ok(projeto))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar projetos", description = "Lista todos os projetos com paginação")
    public ResponseEntity<Page<ProjetoDto>> listarProjetos(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("Recebida requisição para listar projetos");
        Page<ProjetoDto> projetos = projetoService.buscarComPaginacao(pageable);
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/todos")
    @Operation(summary = "Listar todos os projetos", description = "Lista todos os projetos sem paginação")
    public ResponseEntity<List<ProjetoDto>> listarTodosProjetos() {
        log.info("Recebida requisição para listar todos os projetos");
        List<ProjetoDto> projetos = projetoService.buscarTodos();
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/proprietario/{proprietarioId}")
    @Operation(summary = "Listar projetos por proprietário", description = "Retorna todos os projetos de um proprietário")
    public ResponseEntity<List<ProjetoDto>> listarPorProprietario(@PathVariable Long proprietarioId) {
        log.info("Recebida requisição para listar projetos do proprietário: {}", proprietarioId);
        List<ProjetoDto> projetos = projetoService.buscarPorProprietario(proprietarioId);
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Listar projetos por status", description = "Retorna projetos de um status específico")
    public ResponseEntity<List<ProjetoDto>> listarPorStatus(@PathVariable Projeto.StatusProjeto status) {
        log.info("Recebida requisição para listar projetos do status: {}", status);
        List<ProjetoDto> projetos = projetoService.buscarPorStatus(status);
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/ativos")
    @Operation(summary = "Listar projetos ativos", description = "Retorna todos os projetos ativos")
    public ResponseEntity<List<ProjetoDto>> listarProjetosAtivos() {
        log.info("Recebida requisição para listar projetos ativos");
        List<ProjetoDto> projetos = projetoService.buscarProjetosAtivos();
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/atrasados")
    @Operation(summary = "Listar projetos atrasados", description = "Retorna todos os projetos atrasados")
    public ResponseEntity<List<ProjetoDto>> listarProjetosAtrasados() {
        log.info("Recebida requisição para listar projetos atrasados");
        List<ProjetoDto> projetos = projetoService.buscarProjetosAtrasados();
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/periodo")
    @Operation(summary = "Listar projetos por período", description = "Retorna projetos por período de data limite")
    public ResponseEntity<List<ProjetoDto>> listarPorPeriodo(
            @Parameter(description = "Data início") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data fim") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        log.info("Recebida requisição para listar projetos do período: {} a {}", inicio, fim);
        List<ProjetoDto> projetos = projetoService.buscarProjetosPorPeriodo(inicio, fim);
        return ResponseEntity.ok(projetos);
    }

    @GetMapping("/{id}/estatisticas")
    @Operation(summary = "Buscar projeto com estatísticas", description = "Retorna projeto com estatísticas de tarefas")
    public ResponseEntity<ProjetoDto> buscarComEstatisticas(@PathVariable Long id) {
        log.info("Recebida requisição para buscar projeto com estatísticas: {}", id);
        ProjetoDto projeto = projetoService.buscarComEstatisticas(id);
        return ResponseEntity.ok(projeto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar projeto", description = "Atualiza um projeto existente")
    public ResponseEntity<ProjetoDto> atualizarProjeto(
            @PathVariable Long id, 
            @Valid @RequestBody CriarProjetoCommand command) {
        log.info("Recebida requisição para atualizar projeto: {}", id);
        ProjetoDto projeto = projetoService.atualizarProjeto(id, command);
        return ResponseEntity.ok(projeto);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Alterar status do projeto", description = "Altera o status de um projeto")
    public ResponseEntity<ProjetoDto> alterarStatus(
            @PathVariable Long id,
            @Parameter(description = "Novo status") @RequestParam Projeto.StatusProjeto status) {
        log.info("Recebida requisição para alterar status do projeto {} para {}", id, status);
        ProjetoDto projeto = projetoService.alterarStatus(id, status);
        return ResponseEntity.ok(projeto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir projeto", description = "Exclui um projeto do sistema")
    public ResponseEntity<Void> excluirProjeto(@PathVariable Long id) {
        log.info("Recebida requisição para excluir projeto: {}", id);
        projetoService.excluirProjeto(id);
        return ResponseEntity.noContent().build();
    }
}
