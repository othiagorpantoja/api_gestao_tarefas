package com.gestao.tarefas.application.mapper;

import com.gestao.tarefas.application.dto.TarefaDto;
import com.gestao.tarefas.domain.entity.Tarefa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TarefaMapper {

    @Mapping(target = "projetoId", source = "projeto.id")
    @Mapping(target = "projetoNome", source = "projeto.nome")
    @Mapping(target = "responsavelId", source = "responsavel.id")
    @Mapping(target = "responsavelNome", source = "responsavel.nome")
    @Mapping(target = "criadorId", source = "criador.id")
    @Mapping(target = "criadorNome", source = "criador.nome")
    @Mapping(target = "tarefaPaiId", source = "tarefaPai.id")
    @Mapping(target = "tarefaPaiTitulo", source = "tarefaPai.titulo")
    @Mapping(target = "atrasada", expression = "java(tarefa.isAtrasada())")
    @Mapping(target = "quantidadeSubtarefas", expression = "java(tarefa.getSubtarefas() != null ? tarefa.getSubtarefas().size() : 0)")
    @Mapping(target = "quantidadeComentarios", expression = "java(tarefa.getComentarios() != null ? tarefa.getComentarios().size() : 0)")
    TarefaDto toDto(Tarefa tarefa);

    List<TarefaDto> toDtoList(List<Tarefa> tarefas);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "dataConclusao", ignore = true)
    @Mapping(target = "tempoGasto", ignore = true)
    @Mapping(target = "status", constant = "PENDENTE")
    @Mapping(target = "projeto", ignore = true)
    @Mapping(target = "responsavel", ignore = true)
    @Mapping(target = "criador", ignore = true)
    @Mapping(target = "tarefaPai", ignore = true)
    @Mapping(target = "subtarefas", ignore = true)
    @Mapping(target = "comentarios", ignore = true)
    Tarefa toEntity(com.gestao.tarefas.application.command.CriarTarefaCommand command);

    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "projeto", ignore = true)
    @Mapping(target = "responsavel", ignore = true)
    @Mapping(target = "criador", ignore = true)
    @Mapping(target = "tarefaPai", ignore = true)
    @Mapping(target = "subtarefas", ignore = true)
    @Mapping(target = "comentarios", ignore = true)
    void updateEntity(com.gestao.tarefas.application.command.AtualizarTarefaCommand command, @MappingTarget Tarefa tarefa);
}
