package com.gestao.tarefas.application.command;

import com.gestao.tarefas.domain.entity.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CriarUsuarioCommand(
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    String email,
    
    @NotBlank(message = "Nome é obrigatório")
    String nome,
    
    @NotBlank(message = "Senha é obrigatória")
    String senha,
    
    @NotNull(message = "Tipo de usuário é obrigatório")
    Usuario.TipoUsuario tipo
) {}
