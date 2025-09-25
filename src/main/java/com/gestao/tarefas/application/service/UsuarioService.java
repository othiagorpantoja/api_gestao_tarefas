package com.gestao.tarefas.application.service;

import com.gestao.tarefas.application.command.CriarUsuarioCommand;
import com.gestao.tarefas.application.dto.UsuarioDto;
import com.gestao.tarefas.application.mapper.UsuarioMapper;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @CacheEvict(value = "usuarios", allEntries = true)
    public UsuarioDto criarUsuario(CriarUsuarioCommand command) {
        log.info("Criando novo usuário: {}", command.email());
        
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(command.email())) {
            throw new RuntimeException("Email já está em uso");
        }
        
        var usuario = usuarioMapper.toEntity(command);
        usuario.setSenha(passwordEncoder.encode(command.senha()));
        
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        log.info("Usuário criado com sucesso: ID {}", usuarioSalvo.getId());
        
        return usuarioMapper.toDto(usuarioSalvo);
    }

    @Cacheable(value = "usuarios", key = "#id")
    @Transactional(readOnly = true)
    public Optional<UsuarioDto> buscarPorId(Long id) {
        log.info("Buscando usuário por ID: {}", id);
        return usuarioRepository.findById(id)
            .map(usuarioMapper::toDto);
    }

    @Cacheable(value = "usuarios", key = "#email")
    @Transactional(readOnly = true)
    public Optional<UsuarioDto> buscarPorEmail(String email) {
        log.info("Buscando usuário por email: {}", email);
        return usuarioRepository.findByEmail(email)
            .map(usuarioMapper::toDto);
    }

    @Cacheable(value = "usuarios", key = "'all'")
    @Transactional(readOnly = true)
    public List<UsuarioDto> buscarTodos() {
        log.info("Buscando todos os usuários");
        return usuarioMapper.toDtoList(usuarioRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> buscarPorTipo(Usuario.TipoUsuario tipo) {
        log.info("Buscando usuários por tipo: {}", tipo);
        return usuarioMapper.toDtoList(usuarioRepository.findByTipo(tipo));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> buscarPorStatus(Usuario.StatusUsuario status) {
        log.info("Buscando usuários por status: {}", status);
        return usuarioMapper.toDtoList(usuarioRepository.findByStatus(status));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> buscarUsuariosAtivos() {
        log.info("Buscando usuários ativos");
        return usuarioMapper.toDtoList(usuarioRepository.findUsuariosAtivos());
    }

    @Transactional(readOnly = true)
    public Page<UsuarioDto> buscarComPaginacao(Pageable pageable) {
        log.info("Buscando usuários com paginação");
        return usuarioRepository.findAll(pageable)
            .map(usuarioMapper::toDto);
    }

    @CacheEvict(value = "usuarios", allEntries = true)
    public UsuarioDto atualizarUsuario(Long id, CriarUsuarioCommand command) {
        log.info("Atualizando usuário: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        // Verificar se email já existe em outro usuário
        if (!usuario.getEmail().equals(command.email()) && 
            usuarioRepository.existsByEmail(command.email())) {
            throw new RuntimeException("Email já está em uso");
        }
        
        usuarioMapper.updateEntity(command, usuario);
        if (command.senha() != null && !command.senha().trim().isEmpty()) {
            usuario.setSenha(passwordEncoder.encode(command.senha()));
        }
        
        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        log.info("Usuário atualizado com sucesso: ID {}", usuarioAtualizado.getId());
        
        return usuarioMapper.toDto(usuarioAtualizado);
    }

    @CacheEvict(value = "usuarios", allEntries = true)
    public void excluirUsuario(Long id) {
        log.info("Excluindo usuário: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        // Verificar se usuário tem tarefas ou projetos
        if (!usuario.getTarefasResponsavel().isEmpty() || 
            !usuario.getTarefasCriadas().isEmpty() || 
            !usuario.getProjetos().isEmpty()) {
            throw new RuntimeException("Não é possível excluir usuário com tarefas ou projetos associados");
        }
        
        usuarioRepository.delete(usuario);
        log.info("Usuário excluído com sucesso: ID {}", id);
    }

    @CacheEvict(value = "usuarios", allEntries = true)
    public UsuarioDto alterarStatus(Long id, Usuario.StatusUsuario novoStatus) {
        log.info("Alterando status do usuário {} para {}", id, novoStatus);
        
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        usuario.setStatus(novoStatus);
        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        
        log.info("Status do usuário alterado com sucesso: ID {}", id);
        return usuarioMapper.toDto(usuarioAtualizado);
    }

    @Transactional(readOnly = true)
    public UsuarioDto buscarComEstatisticas(Long id) {
        log.info("Buscando usuário com estatísticas: {}", id);
        
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        UsuarioDto dto = usuarioMapper.toDto(usuario);
        
        // Adicionar estatísticas
        Long tarefasAtivas = usuarioRepository.countTarefasAtivasByUsuario(usuario);
        Long projetos = (long) usuario.getProjetos().size();
        
        dto.setQuantidadeTarefasAtivas(tarefasAtivas);
        dto.setQuantidadeProjetos(projetos);
        
        return dto;
    }
}
