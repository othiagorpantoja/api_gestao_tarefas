package com.gestao.tarefas.infrastructure.controller;

import com.gestao.tarefas.application.command.AtualizarTarefaCommand;
import com.gestao.tarefas.application.command.CriarTarefaCommand;
import com.gestao.tarefas.application.dto.TarefaDto;
import com.gestao.tarefas.application.service.TarefaService;
import com.gestao.tarefas.domain.entity.Tarefa;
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
@RequestMapping("/api/tarefas")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Tarefas", description = "API para gestão de tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    @PostMapping
    @Operation(summary = "Criar nova tarefa", description = "Cria uma nova tarefa no sistema")
    public ResponseEntity<TarefaDto> criarTarefa(@Valid @RequestBody CriarTarefaCommand command) {
        log.info("Recebida requisição para criar tarefa: {}", command.titulo());
        TarefaDto tarefa = tarefaService.criarTarefa(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefa);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarefa por ID", description = "Retorna uma tarefa específica pelo ID")
    public ResponseEntity<TarefaDto> buscarPorId(@PathVariable Long id) {
        log.info("Recebida requisição para buscar tarefa: {}", id);
        return tarefaService.buscarPorId(id)
            .map(tarefa -> ResponseEntity.ok(tarefa))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar tarefas", description = "Lista todas as tarefas com filtros opcionais")
    public ResponseEntity<Page<TarefaDto>> listarTarefas(
            @Parameter(description = "Filtrar por título") @RequestParam(required = false) String titulo,
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) Tarefa.StatusTarefa status,
            @Parameter(description = "Filtrar por prioridade") @RequestParam(required = false) Tarefa.PrioridadeTarefa prioridade,
            @Parameter(description = "Filtrar por responsável") @RequestParam(required = false) Long responsavelId,
            @Parameter(description = "Filtrar por projeto") @RequestParam(required = false) Long projetoId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.info("Recebida requisição para listar tarefas com filtros");
        Page<TarefaDto> tarefas = tarefaService.buscarComFiltros(
            titulo, status, prioridade, responsavelId, projetoId, pageable);
        return ResponseEntity.ok(tarefas);
    }

    @GetMapping("/avancado")
    @Operation(summary = "Busca avançada de tarefas", description = "Busca tarefas usando specifications")
    public ResponseEntity<List<TarefaDto>> buscaAvancada(
            @Parameter(description = "Filtrar por título") @RequestParam(required = false) String titulo,
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) Tarefa.StatusTarefa status,
            @Parameter(description = "Filtrar por prioridade") @RequestParam(required = false) Tarefa.PrioridadeTarefa prioridade,
            @Parameter(description = "Filtrar por responsável") @RequestParam(required = false) Long responsavelId,
            @Parameter(description = "Filtrar por projeto") @RequestParam(required = false) Long projetoId,
            @Parameter(description = "Data limite início") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataLimiteInicio,
            @Parameter(description = "Data limite fim") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataLimiteFim,
            @Parameter(description = "Apenas atrasadas") @RequestParam(required = false) Boolean atrasada,
            @Parameter(description = "Próximos N dias") @RequestParam(required = false) Integer proximosDias) {
        
        log.info("Recebida requisição para busca avançada de tarefas");
        List<TarefaDto> tarefas = tarefaService.buscarComSpecifications(
            titulo, status, prioridade, responsavelId, projetoId, 
            dataLimiteInicio, dataLimiteFim, atrasada, proximosDias);
        return ResponseEntity.ok(tarefas);
    }

    @GetMapping("/atrasadas")
    @Operation(summary = "Listar tarefas atrasadas", description = "Retorna todas as tarefas atrasadas")
    public ResponseEntity<List<TarefaDto>> listarTarefasAtrasadas() {
        log.info("Recebida requisição para listar tarefas atrasadas");
        List<TarefaDto> tarefas = tarefaService.buscarTarefasAtrasadas();
        return ResponseEntity.ok(tarefas);
    }

    @GetMapping("/proximas-vencimento")
    @Operation(summary = "Listar tarefas próximas do vencimento", description = "Retorna tarefas que vencem nos próximos N dias")
    public ResponseEntity<List<TarefaDto>> listarTarefasProximasVencimento(
            @Parameter(description = "Número de dias") @RequestParam(defaultValue = "7") int dias) {
        log.info("Recebida requisição para listar tarefas próximas do vencimento em {} dias", dias);
        List<TarefaDto> tarefas = tarefaService.buscarTarefasProximasVencimento(dias);
        return ResponseEntity.ok(tarefas);
    }

    @GetMapping("/responsavel/{responsavelId}")
    @Operation(summary = "Listar tarefas por responsável", description = "Retorna todas as tarefas de um responsável")
    public ResponseEntity<List<TarefaDto>> listarPorResponsavel(@PathVariable Long responsavelId) {
        log.info("Recebida requisição para listar tarefas do responsável: {}", responsavelId);
        List<TarefaDto> tarefas = tarefaService.buscarPorResponsavel(responsavelId);
        return ResponseEntity.ok(tarefas);
    }

    @GetMapping("/projeto/{projetoId}")
    @Operation(summary = "Listar tarefas por projeto", description = "Retorna todas as tarefas de um projeto")
    public ResponseEntity<List<TarefaDto>> listarPorProjeto(@PathVariable Long projetoId) {
        log.info("Recebida requisição para listar tarefas do projeto: {}", projetoId);
        List<TarefaDto> tarefas = tarefaService.buscarPorProjeto(projetoId);
        return ResponseEntity.ok(tarefas);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarefa", description = "Atualiza uma tarefa existente")
    public ResponseEntity<TarefaDto> atualizarTarefa(
            @PathVariable Long id, 
            @Valid @RequestBody AtualizarTarefaCommand command) {
        log.info("Recebida requisição para atualizar tarefa: {}", id);
        AtualizarTarefaCommand commandComId = AtualizarTarefaCommand.builder()
            .id(id)
            .titulo(command.titulo())
            .descricao(command.descricao())
            .prioridade(command.prioridade())
            .status(command.status())
            .dataLimite(command.dataLimite())
            .dataConclusao(command.dataConclusao())
            .tempoEstimado(command.tempoEstimado())
            .tempoGasto(command.tempoGasto())
            .projetoId(command.projetoId())
            .responsavelId(command.responsavelId())
            .tarefaPaiId(command.tarefaPaiId())
            .build();
        
        TarefaDto tarefa = tarefaService.atualizarTarefa(commandComId);
        return ResponseEntity.ok(tarefa);
    }

    @PutMapping("/{id}/concluir")
    @Operation(summary = "Marcar tarefa como concluída", description = "Marca uma tarefa como concluída")
    public ResponseEntity<TarefaDto> marcarComoConcluida(@PathVariable Long id) {
        log.info("Recebida requisição para marcar tarefa como concluída: {}", id);
        TarefaDto tarefa = tarefaService.marcarComoConcluida(id);
        return ResponseEntity.ok(tarefa);
    }

    @PutMapping("/{id}/tempo-gasto")
    @Operation(summary = "Adicionar tempo gasto", description = "Adiciona tempo gasto a uma tarefa")
    public ResponseEntity<TarefaDto> adicionarTempoGasto(
            @PathVariable Long id,
            @Parameter(description = "Horas gastas") @RequestParam int horas) {
        log.info("Recebida requisição para adicionar {} horas na tarefa: {}", horas, id);
        TarefaDto tarefa = tarefaService.adicionarTempoGasto(id, horas);
        return ResponseEntity.ok(tarefa);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir tarefa", description = "Exclui uma tarefa do sistema")
    public ResponseEntity<Void> excluirTarefa(@PathVariable Long id) {
        log.info("Recebida requisição para excluir tarefa: {}", id);
        tarefaService.excluirTarefa(id);
        return ResponseEntity.noContent().build();
    }
}
