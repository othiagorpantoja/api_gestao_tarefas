package com.gestao.tarefas.application.service;

import com.gestao.tarefas.application.command.AdicionarComentarioCommand;
import com.gestao.tarefas.application.dto.ComentarioDto;
import com.gestao.tarefas.application.mapper.ComentarioMapper;
import com.gestao.tarefas.domain.entity.Comentario;
import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.ComentarioRepository;
import com.gestao.tarefas.domain.repository.TarefaRepository;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ComentarioMapper comentarioMapper;

    @CacheEvict(value = "comentarios", allEntries = true)
    public ComentarioDto adicionarComentario(AdicionarComentarioCommand command) {
        log.info("Adicionando comentário na tarefa: {}", command.tarefaId());
        
        // Validar tarefa
        Tarefa tarefa = tarefaRepository.findById(command.tarefaId())
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        // Validar autor
        Usuario autor = usuarioRepository.findById(command.autorId())
            .orElseThrow(() -> new RuntimeException("Usuário autor não encontrado"));
        
        var comentario = comentarioMapper.toEntity(command);
        comentario.setTarefa(tarefa);
        comentario.setAutor(autor);
        
        Comentario comentarioSalvo = comentarioRepository.save(comentario);
        log.info("Comentário adicionado com sucesso: ID {}", comentarioSalvo.getId());
        
        return comentarioMapper.toDto(comentarioSalvo);
    }

    @Cacheable(value = "comentarios", key = "#id")
    @Transactional(readOnly = true)
    public Optional<ComentarioDto> buscarPorId(Long id) {
        log.info("Buscando comentário por ID: {}", id);
        return comentarioRepository.findById(id)
            .map(comentarioMapper::toDto);
    }

    @Cacheable(value = "comentarios", key = "'tarefa-' + #tarefaId")
    @Transactional(readOnly = true)
    public List<ComentarioDto> buscarPorTarefa(Long tarefaId) {
        log.info("Buscando comentários da tarefa: {}", tarefaId);
        
        Tarefa tarefa = tarefaRepository.findById(tarefaId)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        return comentarioMapper.toDtoList(comentarioRepository.findByTarefaOrderByDataCriacaoAsc(tarefa));
    }

    @Cacheable(value = "comentarios", key = "'autor-' + #autorId")
    @Transactional(readOnly = true)
    public List<ComentarioDto> buscarPorAutor(Long autorId) {
        log.info("Buscando comentários do autor: {}", autorId);
        
        Usuario autor = usuarioRepository.findById(autorId)
            .orElseThrow(() -> new RuntimeException("Usuário autor não encontrado"));
        
        return comentarioMapper.toDtoList(comentarioRepository.findByAutorOrderByDataCriacaoDesc(autor));
    }

    @CacheEvict(value = "comentarios", allEntries = true)
    public void excluirComentario(Long id) {
        log.info("Excluindo comentário: {}", id);
        
        Comentario comentario = comentarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));
        
        comentarioRepository.delete(comentario);
        log.info("Comentário excluído com sucesso: ID {}", id);
    }

    @CacheEvict(value = "comentarios", allEntries = true)
    public ComentarioDto atualizarComentario(Long id, String novoConteudo) {
        log.info("Atualizando comentário: {}", id);
        
        Comentario comentario = comentarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comentário não encontrado"));
        
        comentario.setConteudo(novoConteudo);
        Comentario comentarioAtualizado = comentarioRepository.save(comentario);
        
        log.info("Comentário atualizado com sucesso: ID {}", id);
        return comentarioMapper.toDto(comentarioAtualizado);
    }
}
