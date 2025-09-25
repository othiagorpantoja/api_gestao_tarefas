package com.gestao.tarefas.application.dto;

import com.gestao.tarefas.domain.entity.Usuario;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UsuarioDto {
    
    private Long id;
    private String email;
    private String nome;
    private Usuario.TipoUsuario tipo;
    private Usuario.StatusUsuario status;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private Long quantidadeTarefasAtivas;
    private Long quantidadeProjetos;
}
