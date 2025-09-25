package com.gestao.tarefas.application.command;

import com.gestao.tarefas.domain.entity.Projeto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record CriarProjetoCommand(
    @NotBlank(message = "Nome é obrigatório")
    String nome,
    
    String descricao,
    
    @NotNull(message = "Status é obrigatório")
    Projeto.StatusProjeto status,
    
    LocalDate dataInicio,
    
    LocalDate dataFim,
    
    LocalDate dataLimite,
    
    @NotNull(message = "ID do proprietário é obrigatório")
    Long proprietarioId
) {}
