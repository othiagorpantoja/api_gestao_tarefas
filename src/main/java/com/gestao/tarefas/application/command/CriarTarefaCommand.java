package com.gestao.tarefas.application.command;

import com.gestao.tarefas.domain.entity.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record CriarTarefaCommand(
    @NotBlank(message = "Título é obrigatório")
    String titulo,
    
    String descricao,
    
    @NotNull(message = "Prioridade é obrigatória")
    Tarefa.PrioridadeTarefa prioridade,
    
    LocalDate dataLimite,
    
    @PositiveOrZero(message = "Tempo estimado deve ser positivo ou zero")
    Integer tempoEstimado,
    
    Long projetoId,
    
    Long responsavelId,
    
    @NotNull(message = "ID do criador é obrigatório")
    Long criadorId,
    
    Long tarefaPaiId
) {}
