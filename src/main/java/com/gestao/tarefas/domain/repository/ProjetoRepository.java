package com.gestao.tarefas.domain.repository;

import com.gestao.tarefas.domain.entity.Projeto;
import com.gestao.tarefas.domain.entity.Usuario;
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
public interface ProjetoRepository extends JpaRepository<Projeto, Long>, JpaSpecificationExecutor<Projeto> {

    List<Projeto> findByProprietario(Usuario proprietario);
    
    List<Projeto> findByStatus(Projeto.StatusProjeto status);
    
    Page<Projeto> findByStatus(Projeto.StatusProjeto status, Pageable pageable);
    
    @Query("SELECT p FROM Projeto p WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Projeto> findByNomeContaining(@Param("nome") String nome);
    
    @Query("SELECT p FROM Projeto p WHERE p.proprietario = :proprietario AND p.status = 'EM_ANDAMENTO'")
    List<Projeto> findProjetosAtivosByProprietario(@Param("proprietario") Usuario proprietario);
    
    @Query("SELECT p FROM Projeto p WHERE p.dataLimite BETWEEN :inicio AND :fim")
    List<Projeto> findByDataLimiteBetween(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
    
    @Query("SELECT p FROM Projeto p WHERE p.dataLimite < :hoje AND p.status NOT IN ('CONCLUIDO', 'CANCELADO')")
    List<Projeto> findProjetosAtrasados(@Param("hoje") LocalDate hoje);
    
    @Query("SELECT COUNT(t) FROM Tarefa t WHERE t.projeto = :projeto")
    Long countTarefasByProjeto(@Param("projeto") Projeto projeto);
    
    @Query("SELECT COUNT(t) FROM Tarefa t WHERE t.projeto = :projeto AND t.status = 'CONCLUIDA'")
    Long countTarefasConcluidasByProjeto(@Param("projeto") Projeto projeto);
    
    @Query("SELECT p FROM Projeto p LEFT JOIN FETCH p.tarefas WHERE p.id = :id")
    Optional<Projeto> findByIdWithTarefas(@Param("id") Long id);
    
    @Query("SELECT p FROM Projeto p WHERE p.status = 'EM_ANDAMENTO' ORDER BY p.dataLimite ASC")
    List<Projeto> findProjetosAtivosOrdenadosPorDataLimite();
}
