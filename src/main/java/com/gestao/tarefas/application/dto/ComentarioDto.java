package com.gestao.tarefas.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ComentarioDto {
    
    private Long id;
    private String conteudo;
    private Long tarefaId;
    private Long autorId;
    private String autorNome;
    private LocalDateTime dataCriacao;
}
