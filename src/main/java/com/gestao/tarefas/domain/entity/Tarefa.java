package com.gestao.tarefas.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tarefas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioridadeTarefa prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTarefa status;

    @Column(name = "data_limite")
    private LocalDate dataLimite;

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    @Column(name = "tempo_estimado")
    private Integer tempoEstimado; // em horas

    @Column(name = "tempo_gasto")
    private Integer tempoGasto; // em horas

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id")
    private Usuario responsavel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criador_id", nullable = false)
    private Usuario criador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_pai_id")
    private Tarefa tarefaPai;

    @OneToMany(mappedBy = "tarefaPai", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Tarefa> subtarefas = new ArrayList<>();

    @OneToMany(mappedBy = "tarefa", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Comentario> comentarios = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    public enum PrioridadeTarefa {
        BAIXA, MEDIA, ALTA, URGENTE
    }

    public enum StatusTarefa {
        PENDENTE, EM_ANDAMENTO, EM_REVISAO, CONCLUIDA, CANCELADA, BLOQUEADA
    }

    // Métodos de negócio
    public boolean isConcluida() {
        return StatusTarefa.CONCLUIDA.equals(this.status);
    }

    public boolean isAtrasada() {
        return dataLimite != null && 
               dataLimite.isBefore(LocalDate.now()) && 
               !isConcluida();
    }

    public void marcarComoConcluida() {
        this.status = StatusTarefa.CONCLUIDA;
        this.dataConclusao = LocalDate.now();
    }

    public void adicionarTempoGasto(int horas) {
        this.tempoGasto = (this.tempoGasto != null ? this.tempoGasto : 0) + horas;
    }
}
