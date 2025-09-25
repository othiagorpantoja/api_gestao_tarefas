package com.gestao.tarefas.application.dto;

import com.gestao.tarefas.domain.entity.Tarefa;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class TarefaDto {
    
    private Long id;
    private String titulo;
    private String descricao;
    private Tarefa.PrioridadeTarefa prioridade;
    private Tarefa.StatusTarefa status;
    private LocalDate dataLimite;
    private LocalDate dataConclusao;
    private Integer tempoEstimado;
    private Integer tempoGasto;
    private Long projetoId;
    private String projetoNome;
    private Long responsavelId;
    private String responsavelNome;
    private Long criadorId;
    private String criadorNome;
    private Long tarefaPaiId;
    private String tarefaPaiTitulo;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private boolean atrasada;
    private int quantidadeSubtarefas;
    private int quantidadeComentarios;
}
