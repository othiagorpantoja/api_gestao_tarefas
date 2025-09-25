package com.gestao.tarefas.application.mapper;

import com.gestao.tarefas.application.dto.UsuarioDto;
import com.gestao.tarefas.domain.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UsuarioMapper {

    @Mapping(target = "quantidadeTarefasAtivas", ignore = true)
    @Mapping(target = "quantidadeProjetos", ignore = true)
    UsuarioDto toDto(Usuario usuario);

    List<UsuarioDto> toDtoList(List<Usuario> usuarios);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "status", constant = "ATIVO")
    @Mapping(target = "tarefasResponsavel", ignore = true)
    @Mapping(target = "tarefasCriadas", ignore = true)
    @Mapping(target = "projetos", ignore = true)
    Usuario toEntity(com.gestao.tarefas.application.command.CriarUsuarioCommand command);

    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "tarefasResponsavel", ignore = true)
    @Mapping(target = "tarefasCriadas", ignore = true)
    @Mapping(target = "projetos", ignore = true)
    void updateEntity(com.gestao.tarefas.application.command.CriarUsuarioCommand command, @MappingTarget Usuario usuario);
}
