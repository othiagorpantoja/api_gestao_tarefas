package com.gestao.tarefas.application.command;

import com.gestao.tarefas.domain.entity.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record AtualizarTarefaCommand(
    @NotNull(message = "ID é obrigatório")
    Long id,
    
    @NotBlank(message = "Título é obrigatório")
    String titulo,
    
    String descricao,
    
    @NotNull(message = "Prioridade é obrigatória")
    Tarefa.PrioridadeTarefa prioridade,
    
    @NotNull(message = "Status é obrigatório")
    Tarefa.StatusTarefa status,
    
    LocalDate dataLimite,
    
    LocalDate dataConclusao,
    
    @PositiveOrZero(message = "Tempo estimado deve ser positivo ou zero")
    Integer tempoEstimado,
    
    @PositiveOrZero(message = "Tempo gasto deve ser positivo ou zero")
    Integer tempoGasto,
    
    Long projetoId,
    
    Long responsavelId,
    
    Long tarefaPaiId
) {}
