package com.gestao.tarefas.application.service;

import com.gestao.tarefas.application.command.AtualizarTarefaCommand;
import com.gestao.tarefas.application.command.CriarTarefaCommand;
import com.gestao.tarefas.application.dto.TarefaDto;
import com.gestao.tarefas.application.mapper.TarefaMapper;
import com.gestao.tarefas.domain.entity.Projeto;
import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.ProjetoRepository;
import com.gestao.tarefas.domain.repository.TarefaRepository;
import com.gestao.tarefas.domain.repository.TarefaSpecification;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProjetoRepository projetoRepository;
    private final TarefaMapper tarefaMapper;

    @CacheEvict(value = "tarefas", allEntries = true)
    public TarefaDto criarTarefa(CriarTarefaCommand command) {
        log.info("Criando nova tarefa: {}", command.titulo());
        
        // Validar criador
        Usuario criador = usuarioRepository.findById(command.criadorId())
            .orElseThrow(() -> new RuntimeException("Usuário criador não encontrado"));
        
        // Validar responsável se informado
        Usuario responsavel = null;
        if (command.responsavelId() != null) {
            responsavel = usuarioRepository.findById(command.responsavelId())
                .orElseThrow(() -> new RuntimeException("Usuário responsável não encontrado"));
        }
        
        // Validar projeto se informado
        Projeto projeto = null;
        if (command.projetoId() != null) {
            projeto = projetoRepository.findById(command.projetoId())
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        }
        
        // Validar tarefa pai se informada
        Tarefa tarefaPai = null;
        if (command.tarefaPaiId() != null) {
            tarefaPai = tarefaRepository.findById(command.tarefaPaiId())
                .orElseThrow(() -> new RuntimeException("Tarefa pai não encontrada"));
        }
        
        var tarefa = tarefaMapper.toEntity(command);
        tarefa.setCriador(criador);
        tarefa.setResponsavel(responsavel);
        tarefa.setProjeto(projeto);
        tarefa.setTarefaPai(tarefaPai);
        
        Tarefa tarefaSalva = tarefaRepository.save(tarefa);
        log.info("Tarefa criada com sucesso: ID {}", tarefaSalva.getId());
        
        return tarefaMapper.toDto(tarefaSalva);
    }

    @Cacheable(value = "tarefas", key = "#id")
    @Transactional(readOnly = true)
    public Optional<TarefaDto> buscarPorId(Long id) {
        log.info("Buscando tarefa por ID: {}", id);
        return tarefaRepository.findById(id)
            .map(tarefaMapper::toDto);
    }

    @Cacheable(value = "tarefas", key = "'all'")
    @Transactional(readOnly = true)
    public List<TarefaDto> buscarTodas() {
        log.info("Buscando todas as tarefas");
        return tarefaMapper.toDtoList(tarefaRepository.findAll());
    }

    @Transactional(readOnly = true)
    public Page<TarefaDto> buscarComFiltros(
            String titulo,
            Tarefa.StatusTarefa status,
            Tarefa.PrioridadeTarefa prioridade,
            Long responsavelId,
            Long projetoId,
            Pageable pageable) {
        
        log.info("Buscando tarefas com filtros - Título: {}, Status: {}, Prioridade: {}", 
                titulo, status, prioridade);
        
        return tarefaRepository.findTarefasComFiltros(
                titulo, status, prioridade, responsavelId, projetoId, pageable)
            .map(tarefaMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<TarefaDto> buscarTarefasAtrasadas() {
        log.info("Buscando tarefas atrasadas");
        LocalDate hoje = LocalDate.now();
        return tarefaMapper.toDtoList(tarefaRepository.findTarefasAtrasadas(hoje));
    }

    @Transactional(readOnly = true)
    public List<TarefaDto> buscarTarefasProximasVencimento(int dias) {
        log.info("Buscando tarefas próximas do vencimento em {} dias", dias);
        LocalDate hoje = LocalDate.now();
        LocalDate proximosDias = hoje.plusDays(dias);
        return tarefaMapper.toDtoList(tarefaRepository.findTarefasProximasVencimento(hoje, proximosDias));
    }

    @Transactional(readOnly = true)
    public List<TarefaDto> buscarPorResponsavel(Long responsavelId) {
        log.info("Buscando tarefas por responsável: {}", responsavelId);
        Usuario responsavel = usuarioRepository.findById(responsavelId)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return tarefaMapper.toDtoList(tarefaRepository.findByResponsavel(responsavel));
    }

    @Transactional(readOnly = true)
    public List<TarefaDto> buscarPorProjeto(Long projetoId) {
        log.info("Buscando tarefas por projeto: {}", projetoId);
        Projeto projeto = projetoRepository.findById(projetoId)
            .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
        return tarefaMapper.toDtoList(tarefaRepository.findByProjeto(projeto));
    }

    @CacheEvict(value = "tarefas", allEntries = true)
    public TarefaDto atualizarTarefa(AtualizarTarefaCommand command) {
        log.info("Atualizando tarefa: {}", command.id());
        
        Tarefa tarefa = tarefaRepository.findById(command.id())
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        // Validar responsável se informado
        if (command.responsavelId() != null) {
            Usuario responsavel = usuarioRepository.findById(command.responsavelId())
                .orElseThrow(() -> new RuntimeException("Usuário responsável não encontrado"));
            tarefa.setResponsavel(responsavel);
        }
        
        // Validar projeto se informado
        if (command.projetoId() != null) {
            Projeto projeto = projetoRepository.findById(command.projetoId())
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
            tarefa.setProjeto(projeto);
        }
        
        // Validar tarefa pai se informada
        if (command.tarefaPaiId() != null) {
            Tarefa tarefaPai = tarefaRepository.findById(command.tarefaPaiId())
                .orElseThrow(() -> new RuntimeException("Tarefa pai não encontrada"));
            tarefa.setTarefaPai(tarefaPai);
        }
        
        tarefaMapper.updateEntity(command, tarefa);
        
        // Se marcando como concluída, atualizar data de conclusão
        if (command.status() == Tarefa.StatusTarefa.CONCLUIDA && tarefa.getDataConclusao() == null) {
            tarefa.marcarComoConcluida();
        }
        
        Tarefa tarefaAtualizada = tarefaRepository.save(tarefa);
        log.info("Tarefa atualizada com sucesso: ID {}", tarefaAtualizada.getId());
        
        return tarefaMapper.toDto(tarefaAtualizada);
    }

    @CacheEvict(value = "tarefas", allEntries = true)
    public void excluirTarefa(Long id) {
        log.info("Excluindo tarefa: {}", id);
        
        Tarefa tarefa = tarefaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        // Verificar se tem subtarefas
        if (!tarefa.getSubtarefas().isEmpty()) {
            throw new RuntimeException("Não é possível excluir tarefa com subtarefas");
        }
        
        tarefaRepository.delete(tarefa);
        log.info("Tarefa excluída com sucesso: ID {}", id);
    }

    public TarefaDto marcarComoConcluida(Long id) {
        log.info("Marcando tarefa como concluída: {}", id);
        
        Tarefa tarefa = tarefaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        tarefa.marcarComoConcluida();
        Tarefa tarefaAtualizada = tarefaRepository.save(tarefa);
        
        log.info("Tarefa marcada como concluída: ID {}", id);
        return tarefaMapper.toDto(tarefaAtualizada);
    }

    public TarefaDto adicionarTempoGasto(Long id, int horas) {
        log.info("Adicionando {} horas gastas na tarefa: {}", horas, id);
        
        Tarefa tarefa = tarefaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
        
        tarefa.adicionarTempoGasto(horas);
        Tarefa tarefaAtualizada = tarefaRepository.save(tarefa);
        
        log.info("Tempo gasto adicionado com sucesso na tarefa: ID {}", id);
        return tarefaMapper.toDto(tarefaAtualizada);
    }

    @Transactional(readOnly = true)
    public List<TarefaDto> buscarComSpecifications(
            String titulo,
            Tarefa.StatusTarefa status,
            Tarefa.PrioridadeTarefa prioridade,
            Long responsavelId,
            Long projetoId,
            LocalDate dataLimiteInicio,
            LocalDate dataLimiteFim,
            Boolean atrasada,
            Integer proximosDias) {
        
        log.info("Buscando tarefas com specifications");
        
        List<Specification<Tarefa>> specifications = new ArrayList<>();
        
        if (titulo != null && !titulo.trim().isEmpty()) {
            specifications.add(TarefaSpecification.hasTitulo(titulo));
        }
        if (status != null) {
            specifications.add(TarefaSpecification.hasStatus(status));
        }
        if (prioridade != null) {
            specifications.add(TarefaSpecification.hasPrioridade(prioridade));
        }
        if (responsavelId != null) {
            Usuario responsavel = usuarioRepository.findById(responsavelId).orElse(null);
            if (responsavel != null) {
                specifications.add(TarefaSpecification.hasResponsavel(responsavel));
            }
        }
        if (projetoId != null) {
            Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
            if (projeto != null) {
                specifications.add(TarefaSpecification.hasProjeto(projeto));
            }
        }
        if (dataLimiteInicio != null || dataLimiteFim != null) {
            specifications.add(TarefaSpecification.hasDataLimiteBetween(dataLimiteInicio, dataLimiteFim));
        }
        if (Boolean.TRUE.equals(atrasada)) {
            specifications.add(TarefaSpecification.isAtrasada());
        }
        if (proximosDias != null && proximosDias > 0) {
            specifications.add(TarefaSpecification.isProximaVencimento(proximosDias));
        }
        
        Specification<Tarefa> combinedSpec = TarefaSpecification.combine(specifications);
        List<Tarefa> tarefas = tarefaRepository.findAll(combinedSpec);
        
        return tarefaMapper.toDtoList(tarefas);
    }
}
