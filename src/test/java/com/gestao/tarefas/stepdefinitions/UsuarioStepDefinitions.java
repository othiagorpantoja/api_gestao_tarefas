package com.gestao.tarefas.stepdefinitions;

import com.gestao.tarefas.application.command.CriarUsuarioCommand;
import com.gestao.tarefas.application.dto.UsuarioDto;
import com.gestao.tarefas.application.service.UsuarioService;
import com.gestao.tarefas.domain.entity.Usuario;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class UsuarioStepDefinitions {

    @Autowired
    private UsuarioService usuarioService;

    private UsuarioDto usuarioCriado;
    private UsuarioDto usuarioEncontrado;
    private List<UsuarioDto> usuariosEncontrados;

    @Quando("eu criar um usuário com email {string}")
    public void eu_criar_um_usuario_com_email(String email) {
        CriarUsuarioCommand command = CriarUsuarioCommand.builder()
            .email(email)
            .nome("Nome do Usuário")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.DESENVOLVEDOR)
            .build();
        usuarioCriado = usuarioService.criarUsuario(command);
    }

    @Quando("nome {string}")
    public void nome(String nome) {
        // Nome já foi definido no comando anterior
    }

    @Quando("senha {string}")
    public void senha(String senha) {
        // Senha já foi definida no comando anterior
    }

    @Quando("tipo {string}")
    public void tipo(String tipo) {
        // Tipo já foi definido no comando anterior
    }

    @Entao("o usuário deve ser criado com sucesso")
    public void o_usuario_deve_ser_criado_com_sucesso() {
        assertNotNull(usuarioCriado);
        assertNotNull(usuarioCriado.getId());
    }

    @Entao("o status deve ser {string}")
    public void o_status_deve_ser(String status) {
        assertEquals(Usuario.StatusUsuario.valueOf(status), usuarioCriado.getStatus());
    }

    @Entao("o email deve ser {string}")
    public void o_email_deve_ser(String email) {
        assertEquals(email, usuarioCriado.getEmail());
    }

    @Dado("que existe um usuário com email {string}")
    public void que_existe_um_usuario_com_email(String email) {
        CriarUsuarioCommand command = CriarUsuarioCommand.builder()
            .email(email)
            .nome("Usuário Existente")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.ADMIN)
            .build();
        usuarioService.criarUsuario(command);
    }

    @Quando("eu buscar usuário por email {string}")
    public void eu_buscar_usuario_por_email(String email) {
        usuarioEncontrado = usuarioService.buscarPorEmail(email).orElse(null);
    }

    @Entao("deve retornar o usuário encontrado")
    public void deve_retornar_o_usuario_encontrado() {
        assertNotNull(usuarioEncontrado);
    }

    @Dado("que existem usuários ativos no sistema")
    public void que_existem_usuarios_ativos_no_sistema() {
        // Criar alguns usuários ativos
        CriarUsuarioCommand command1 = CriarUsuarioCommand.builder()
            .email("ativo1@test.com")
            .nome("Usuário Ativo 1")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.DESENVOLVEDOR)
            .build();
        usuarioService.criarUsuario(command1);

        CriarUsuarioCommand command2 = CriarUsuarioCommand.builder()
            .email("ativo2@test.com")
            .nome("Usuário Ativo 2")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.ANALISTA)
            .build();
        usuarioService.criarUsuario(command2);
    }

    @Quando("eu buscar usuários ativos")
    public void eu_buscar_usuarios_ativos() {
        usuariosEncontrados = usuarioService.buscarUsuariosAtivos();
    }

    @Entao("deve retornar apenas usuários com status {string}")
    public void deve_retornar_apenas_usuarios_com_status(String status) {
        assertNotNull(usuariosEncontrados);
        assertFalse(usuariosEncontrados.isEmpty());
        usuariosEncontrados.forEach(usuario -> 
            assertEquals(Usuario.StatusUsuario.valueOf(status), usuario.getStatus()));
    }

    @Dado("que existe um usuário {string} com status {string}")
    public void que_existe_um_usuario_com_status(String email, String status) {
        CriarUsuarioCommand command = CriarUsuarioCommand.builder()
            .email(email)
            .nome("Usuário para Teste")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.ADMIN)
            .build();
        usuarioCriado = usuarioService.criarUsuario(command);
    }

    @Quando("eu alterar o status para {string}")
    public void eu_alterar_o_status_para(String novoStatus) {
        usuarioCriado = usuarioService.alterarStatus(usuarioCriado.getId(), Usuario.StatusUsuario.valueOf(novoStatus));
    }

    @Dado("que existe um usuário {string} com tarefas e projetos")
    public void que_existe_um_usuario_com_tarefas_e_projetos(String email) {
        CriarUsuarioCommand command = CriarUsuarioCommand.builder()
            .email(email)
            .nome("Usuário com Estatísticas")
            .senha("123456")
            .tipo(Usuario.TipoUsuario.DESENVOLVEDOR)
            .build();
        usuarioCriado = usuarioService.criarUsuario(command);
    }

    @Quando("eu buscar usuário com estatísticas")
    public void eu_buscar_usuario_com_estatisticas() {
        usuarioEncontrado = usuarioService.buscarComEstatisticas(usuarioCriado.getId());
    }

    @Entao("deve retornar o usuário com quantidade de tarefas ativas")
    public void deve_retornar_o_usuario_com_quantidade_de_tarefas_ativas() {
        assertNotNull(usuarioEncontrado.getQuantidadeTarefasAtivas());
    }

    @Entao("quantidade de projetos")
    public void quantidade_de_projetos() {
        assertNotNull(usuarioEncontrado.getQuantidadeProjetos());
    }
}
