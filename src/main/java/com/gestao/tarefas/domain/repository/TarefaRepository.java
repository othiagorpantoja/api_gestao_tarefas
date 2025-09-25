package com.gestao.tarefas.domain.repository;

import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.entity.Projeto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long>, JpaSpecificationExecutor<Tarefa> {

    // Buscas por usuário
    List<Tarefa> findByResponsavel(Usuario responsavel);
    
    List<Tarefa> findByCriador(Usuario criador);
    
    Page<Tarefa> findByResponsavel(Usuario responsavel, Pageable pageable);
    
    // Buscas por projeto
    List<Tarefa> findByProjeto(Projeto projeto);
    
    Page<Tarefa> findByProjeto(Projeto projeto, Pageable pageable);
    
    // Buscas por status
    List<Tarefa> findByStatus(Tarefa.StatusTarefa status);
    
    // Buscas por prioridade
    List<Tarefa> findByPrioridade(Tarefa.PrioridadeTarefa prioridade);
    
    // Buscas por data
    List<Tarefa> findByDataLimiteBetween(LocalDate inicio, LocalDate fim);
    
    List<Tarefa> findByDataLimiteBefore(LocalDate data);
    
    // Buscas combinadas
    List<Tarefa> findByResponsavelAndStatus(Usuario responsavel, Tarefa.StatusTarefa status);
    
    List<Tarefa> findByProjetoAndStatus(Projeto projeto, Tarefa.StatusTarefa status);
    
    // Busca de tarefas atrasadas
    @Query("SELECT t FROM Tarefa t WHERE t.dataLimite < :hoje AND t.status NOT IN ('CONCLUIDA', 'CANCELADA')")
    List<Tarefa> findTarefasAtrasadas(@Param("hoje") LocalDate hoje);
    
    // Busca de tarefas por período
    @Query("SELECT t FROM Tarefa t WHERE t.dataCriacao BETWEEN :inicio AND :fim")
    List<Tarefa> findTarefasCriadasNoPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
    
    // Busca de tarefas com subtarefas
    @Query("SELECT t FROM Tarefa t WHERE t.tarefaPai IS NULL")
    List<Tarefa> findTarefasPrincipais();
    
    // Contagem de tarefas por status
    @Query("SELECT t.status, COUNT(t) FROM Tarefa t GROUP BY t.status")
    List<Object[]> countTarefasPorStatus();
    
    // Busca de tarefas com filtros complexos
    @Query("SELECT t FROM Tarefa t WHERE " +
           "(:titulo IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:prioridade IS NULL OR t.prioridade = :prioridade) AND " +
           "(:responsavelId IS NULL OR t.responsavel.id = :responsavelId) AND " +
           "(:projetoId IS NULL OR t.projeto.id = :projetoId)")
    Page<Tarefa> findTarefasComFiltros(
            @Param("titulo") String titulo,
            @Param("status") Tarefa.StatusTarefa status,
            @Param("prioridade") Tarefa.PrioridadeTarefa prioridade,
            @Param("responsavelId") Long responsavelId,
            @Param("projetoId") Long projetoId,
            Pageable pageable);
    
    // Busca de tarefas próximas do vencimento
    @Query("SELECT t FROM Tarefa t WHERE t.dataLimite BETWEEN :hoje AND :proximosDias AND t.status NOT IN ('CONCLUIDA', 'CANCELADA')")
    List<Tarefa> findTarefasProximasVencimento(@Param("hoje") LocalDate hoje, @Param("proximosDias") LocalDate proximosDias);
    
    // Busca de tarefas por tempo estimado
    @Query("SELECT t FROM Tarefa t WHERE t.tempoEstimado BETWEEN :minTempo AND :maxTempo")
    List<Tarefa> findTarefasPorTempoEstimado(@Param("minTempo") Integer minTempo, @Param("maxTempo") Integer maxTempo);
    
    // Busca de tarefas com comentários
    @Query("SELECT t FROM Tarefa t LEFT JOIN FETCH t.comentarios WHERE t.id = :id")
    Optional<Tarefa> findByIdWithComentarios(@Param("id") Long id);
    
    // Busca de tarefas com subtarefas
    @Query("SELECT t FROM Tarefa t LEFT JOIN FETCH t.subtarefas WHERE t.id = :id")
    Optional<Tarefa> findByIdWithSubtarefas(@Param("id") Long id);
}
