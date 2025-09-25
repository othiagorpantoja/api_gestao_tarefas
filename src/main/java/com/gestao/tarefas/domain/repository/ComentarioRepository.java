package com.gestao.tarefas.domain.repository;

import com.gestao.tarefas.domain.entity.Comentario;
import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long>, JpaSpecificationExecutor<Comentario> {

    List<Comentario> findByTarefaOrderByDataCriacaoAsc(Tarefa tarefa);
    
    List<Comentario> findByAutorOrderByDataCriacaoDesc(Usuario autor);
    
    List<Comentario> findByTarefa(Tarefa tarefa);
    
    List<Comentario> findByAutor(Usuario autor);
    
    long countByTarefa(Tarefa tarefa);
    
    long countByAutor(Usuario autor);
}
