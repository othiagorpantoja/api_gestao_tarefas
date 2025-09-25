package com.gestao.tarefas.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record AdicionarComentarioCommand(
    @NotNull(message = "ID da tarefa é obrigatório")
    Long tarefaId,
    
    @NotBlank(message = "Conteúdo do comentário é obrigatório")
    String conteudo,
    
    @NotNull(message = "ID do autor é obrigatório")
    Long autorId
) {}
