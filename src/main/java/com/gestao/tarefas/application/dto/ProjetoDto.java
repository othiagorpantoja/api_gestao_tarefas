package com.gestao.tarefas.application.dto;

import com.gestao.tarefas.domain.entity.Projeto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ProjetoDto {
    
    private Long id;
    private String nome;
    private String descricao;
    private Projeto.StatusProjeto status;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalDate dataLimite;
    private Long proprietarioId;
    private String proprietarioNome;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private Long quantidadeTarefas;
    private Long quantidadeTarefasConcluidas;
    private double percentualConclusao;
    private boolean atrasado;
}
