package com.gestao.tarefas.application.mapper;

import com.gestao.tarefas.application.dto.ProjetoDto;
import com.gestao.tarefas.domain.entity.Projeto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProjetoMapper {

    @Mapping(target = "proprietarioId", source = "proprietario.id")
    @Mapping(target = "proprietarioNome", source = "proprietario.nome")
    @Mapping(target = "quantidadeTarefas", ignore = true)
    @Mapping(target = "quantidadeTarefasConcluidas", ignore = true)
    @Mapping(target = "percentualConclusao", ignore = true)
    @Mapping(target = "atrasado", expression = "java(projeto.getDataLimite() != null && projeto.getDataLimite().isBefore(java.time.LocalDate.now()) && !projeto.getStatus().equals(com.gestao.tarefas.domain.entity.Projeto.StatusProjeto.CONCLUIDO))")
    ProjetoDto toDto(Projeto projeto);

    List<ProjetoDto> toDtoList(List<Projeto> projetos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "proprietario", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    Projeto toEntity(com.gestao.tarefas.application.command.CriarProjetoCommand command);

    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "proprietario", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    void updateEntity(com.gestao.tarefas.application.command.CriarProjetoCommand command, @MappingTarget Projeto projeto);
}
