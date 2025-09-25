package com.gestao.tarefas.application.service;

import com.gestao.tarefas.application.command.CriarProjetoCommand;
import com.gestao.tarefas.application.dto.ProjetoDto;
import com.gestao.tarefas.application.mapper.ProjetoMapper;
import com.gestao.tarefas.domain.entity.Projeto;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.ProjetoRepository;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProjetoMapper projetoMapper;

    @CacheEvict(value = "projetos", allEntries = true)
    public ProjetoDto criarProjeto(CriarProjetoCommand command) {
        log.info("Criando novo projeto: {}", command.nome());
        
        // Validar proprietário
        Usuario proprietario = usuarioRepository.findById(command.proprietarioId())
            .orElseThrow(() -> new RuntimeException("Usuário proprietário não encontrado"));
        
        var projeto = projetoMapper.toEntity(command);
        projeto.setProprietario(proprietario);
        
        Projeto projetoSalvo = projetoRepository.save(projeto);
        log.info("Projeto criado com sucesso: ID {}", projetoSalvo.getId());
        
        return projetoMapper.toDto(projetoSalvo);
    }

    @Cacheable(value = "projetos", key = "#id")
    @Transactional(readOnly = true)
    public Optional<ProjetoDto> buscarPorId(Long id) {
        log.info("Buscando projeto por ID: {}", id);
        return projetoRepository.findById(id)
            .map(projetoMapper::toDto);
    }

    @Cacheable(value = "projetos", key = "'all'")
    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarTodos() {
        log.info("Buscando todos os projetos");
        return projetoMapper.toDtoList(projetoRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarPorProprietario(Long proprietarioId) {
        log.info("Buscando projetos por proprietário: {}", proprietarioId);
        Usuario proprietario = usuarioRepository.findById(proprietarioId)
            .orElseThrow(() -> new RuntimeException("Usuário proprietário não encontrado"));
        return projetoMapper.toDtoList(projetoRepository.findByProprietario(proprietario));
    }

    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarPorStatus(Projeto.StatusProjeto status) {
        log.info("Buscando projetos por status: {}", status);
        return projetoMapper.toDtoList(projetoRepository.findByStatus(status));
    }

    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarProjetosAtivos() {
        log.info("Buscando projetos ativos");
        return projetoMapper.toDtoList(projetoRepository.findProjetosAtivosOrdenadosPorDataLimite());
    }

    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarProjetosAtrasados() {
        log.info("Buscando projetos atrasados");
        LocalDate hoje = LocalDate.now();
        return projetoMapper.toDtoList(projetoRepository.findProjetosAtrasados(hoje));
    }

    @Transactional(readOnly = true)
    public Page<ProjetoDto> buscarComPaginacao(Pageable pageable) {
        log.info("Buscando projetos com paginação");
        return projetoRepository.findAll(pageable)
            .map(projetoMapper::toDto);
    }

    @CacheEvict(value = "projetos", allEntries = true)
    public ProjetoDto atualizarProjeto(Long id, CriarProjetoCommand command) {
        log.info("Atualizando projeto: {}", id);
        
        Projeto projeto = projetoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        
        // Validar novo proprietário se informado
        if (command.proprietarioId() != null) {
            Usuario proprietario = usuarioRepository.findById(command.proprietarioId())
                .orElseThrow(() -> new RuntimeException("Usuário proprietário não encontrado"));
            projeto.setProprietario(proprietario);
        }
        
        projetoMapper.updateEntity(command, projeto);
        Projeto projetoAtualizado = projetoRepository.save(projeto);
        
        log.info("Projeto atualizado com sucesso: ID {}", projetoAtualizado.getId());
        return projetoMapper.toDto(projetoAtualizado);
    }

    @CacheEvict(value = "projetos", allEntries = true)
    public void excluirProjeto(Long id) {
        log.info("Excluindo projeto: {}", id);
        
        Projeto projeto = projetoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        
        // Verificar se projeto tem tarefas
        if (!projeto.getTarefas().isEmpty()) {
            throw new RuntimeException("Não é possível excluir projeto com tarefas associadas");
        }
        
        projetoRepository.delete(projeto);
        log.info("Projeto excluído com sucesso: ID {}", id);
    }

    @CacheEvict(value = "projetos", allEntries = true)
    public ProjetoDto alterarStatus(Long id, Projeto.StatusProjeto novoStatus) {
        log.info("Alterando status do projeto {} para {}", id, novoStatus);
        
        Projeto projeto = projetoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        
        projeto.setStatus(novoStatus);
        
        // Se marcando como concluído, definir data de fim
        if (novoStatus == Projeto.StatusProjeto.CONCLUIDO && projeto.getDataFim() == null) {
            projeto.setDataFim(LocalDate.now());
        }
        
        Projeto projetoAtualizado = projetoRepository.save(projeto);
        
        log.info("Status do projeto alterado com sucesso: ID {}", id);
        return projetoMapper.toDto(projetoAtualizado);
    }

    @Transactional(readOnly = true)
    public ProjetoDto buscarComEstatisticas(Long id) {
        log.info("Buscando projeto com estatísticas: {}", id);
        
        Projeto projeto = projetoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        
        ProjetoDto dto = projetoMapper.toDto(projeto);
        
        // Adicionar estatísticas
        Long totalTarefas = projetoRepository.countTarefasByProjeto(projeto);
        Long tarefasConcluidas = projetoRepository.countTarefasConcluidasByProjeto(projeto);
        
        dto.setQuantidadeTarefas(totalTarefas);
        dto.setQuantidadeTarefasConcluidas(tarefasConcluidas);
        
        // Calcular percentual de conclusão
        if (totalTarefas > 0) {
            double percentual = (tarefasConcluidas.doubleValue() / totalTarefas.doubleValue()) * 100;
            dto.setPercentualConclusao(Math.round(percentual * 100.0) / 100.0);
        } else {
            dto.setPercentualConclusao(0.0);
        }
        
        return dto;
    }

    @Transactional(readOnly = true)
    public List<ProjetoDto> buscarProjetosPorPeriodo(LocalDate inicio, LocalDate fim) {
        log.info("Buscando projetos por período: {} a {}", inicio, fim);
        return projetoMapper.toDtoList(projetoRepository.findByDataLimiteBetween(inicio, fim));
    }
}
