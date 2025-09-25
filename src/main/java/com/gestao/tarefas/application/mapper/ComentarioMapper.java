package com.gestao.tarefas.application.mapper;

import com.gestao.tarefas.application.dto.ComentarioDto;
import com.gestao.tarefas.domain.entity.Comentario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ComentarioMapper {

    @Mapping(target = "tarefaId", source = "tarefa.id")
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNome", source = "autor.nome")
    ComentarioDto toDto(Comentario comentario);

    List<ComentarioDto> toDtoList(List<Comentario> comentarios);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "tarefa", ignore = true)
    @Mapping(target = "autor", ignore = true)
    Comentario toEntity(com.gestao.tarefas.application.command.AdicionarComentarioCommand command);
}
