package com.gestao.tarefas.domain.repository;

import com.gestao.tarefas.domain.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {

    Optional<Usuario> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    List<Usuario> findByTipo(Usuario.TipoUsuario tipo);
    
    List<Usuario> findByStatus(Usuario.StatusUsuario status);
    
    Page<Usuario> findByStatus(Usuario.StatusUsuario status, Pageable pageable);
    
    @Query("SELECT u FROM Usuario u WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Usuario> findByNomeContaining(@Param("nome") String nome);
    
    @Query("SELECT u FROM Usuario u WHERE u.tipo = :tipo AND u.status = 'ATIVO'")
    List<Usuario> findAtivosByTipo(@Param("tipo") Usuario.TipoUsuario tipo);
    
    @Query("SELECT u FROM Usuario u WHERE u.status = 'ATIVO'")
    List<Usuario> findUsuariosAtivos();
    
    @Query("SELECT COUNT(t) FROM Tarefa t WHERE t.responsavel = :usuario AND t.status NOT IN ('CONCLUIDA', 'CANCELADA')")
    Long countTarefasAtivasByUsuario(@Param("usuario") Usuario usuario);
    
    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.tarefasResponsavel WHERE u.id = :id")
    Optional<Usuario> findByIdWithTarefas(@Param("id") Long id);
}
