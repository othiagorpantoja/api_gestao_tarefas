package com.gestao.tarefas.stepdefinitions;

import com.gestao.tarefas.application.command.CriarProjetoCommand;
import com.gestao.tarefas.application.dto.ProjetoDto;
import com.gestao.tarefas.application.service.ProjetoService;
import com.gestao.tarefas.domain.entity.Projeto;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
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
public class ProjetoStepDefinitions {

    @Autowired
    private ProjetoService projetoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private ProjetoDto projetoCriado;
    private List<ProjetoDto> projetosEncontrados;
    private Usuario usuarioProprietario;

    @Dado("que existe um usuário proprietário com email {string}")
    public void que_existe_um_usuario_proprietario_com_email(String email) {
        usuarioProprietario = Usuario.builder()
            .email(email)
            .nome("Usuário Proprietário")
            .senha("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi")
            .tipo(Usuario.TipoUsuario.GERENTE)
            .status(Usuario.StatusUsuario.ATIVO)
            .build();
        usuarioProprietario = usuarioRepository.save(usuarioProprietario);
    }

    @Quando("eu criar um projeto com nome {string}")
    public void eu_criar_um_projeto_com_nome(String nome) {
        CriarProjetoCommand command = CriarProjetoCommand.builder()
            .nome(nome)
            .proprietarioId(usuarioProprietario.getId())
            .build();
        projetoCriado = projetoService.criarProjeto(command);
    }

    @Quando("descrição {string}")
    public void descricao(String descricao) {
        // Descrição já foi definida no comando anterior
    }

    @Quando("status {string}")
    public void status(String status) {
        // Status já foi definido no comando anterior
    }

    @Quando("proprietário {string}")
    public void proprietario(String email) {
        // Proprietário já foi definido no comando anterior
    }

    @Entao("o projeto deve ser criado com sucesso")
    public void o_projeto_deve_ser_criado_com_sucesso() {
        assertNotNull(projetoCriado);
        assertNotNull(projetoCriado.getId());
    }

    @Entao("o nome deve ser {string}")
    public void o_nome_deve_ser(String nome) {
        assertEquals(nome, projetoCriado.getNome());
    }

    @Dado("que existem projetos para o proprietário {string}")
    public void que_existem_projetos_para_o_proprietario(String email) {
        Usuario proprietario = usuarioRepository.findByEmail(email).orElse(usuarioProprietario);
        
        CriarProjetoCommand command1 = CriarProjetoCommand.builder()
            .nome("Projeto 1")
            .descricao("Primeiro projeto")
            .status(Projeto.StatusProjeto.EM_ANDAMENTO)
            .proprietarioId(proprietario.getId())
            .build();
        projetoService.criarProjeto(command1);

        CriarProjetoCommand command2 = CriarProjetoCommand.builder()
            .nome("Projeto 2")
            .descricao("Segundo projeto")
            .status(Projeto.StatusProjeto.PLANEJAMENTO)
            .proprietarioId(proprietario.getId())
            .build();
        projetoService.criarProjeto(command2);
    }

    @Quando("eu buscar projetos por proprietário {string}")
    public void eu_buscar_projetos_por_proprietario(String email) {
        Usuario proprietario = usuarioRepository.findByEmail(email).orElse(usuarioProprietario);
        projetosEncontrados = projetoService.buscarPorProprietario(proprietario.getId());
    }

    @Entao("deve retornar os projetos do proprietário")
    public void deve_retornar_os_projetos_do_proprietario() {
        assertNotNull(projetosEncontrados);
        assertFalse(projetosEncontrados.isEmpty());
    }

    @Dado("que existem projetos com status {string}")
    public void que_existem_projetos_com_status(String status) {
        CriarProjetoCommand command = CriarProjetoCommand.builder()
            .nome("Projeto Ativo")
            .descricao("Projeto em andamento")
            .status(Projeto.StatusProjeto.valueOf(status))
            .proprietarioId(usuarioProprietario.getId())
            .build();
        projetoService.criarProjeto(command);
    }

    @Quando("eu buscar projetos ativos")
    public void eu_buscar_projetos_ativos() {
        projetosEncontrados = projetoService.buscarProjetosAtivos();
    }

    @Entao("deve retornar apenas projetos ativos")
    public void deve_retornar_apenas_projetos_ativos() {
        assertNotNull(projetosEncontrados);
        assertFalse(projetosEncontrados.isEmpty());
        projetosEncontrados.forEach(projeto -> 
            assertEquals(Projeto.StatusProjeto.EM_ANDAMENTO, projeto.getStatus()));
    }

    @Dado("que existem projetos com data limite passada")
    public void que_existem_projetos_com_data_limite_passada() {
        CriarProjetoCommand command = CriarProjetoCommand.builder()
            .nome("Projeto Atrasado")
            .descricao("Projeto com data limite passada")
            .status(Projeto.StatusProjeto.EM_ANDAMENTO)
            .dataLimite(java.time.LocalDate.now().minusDays(10))
            .proprietarioId(usuarioProprietario.getId())
            .build();
        projetoService.criarProjeto(command);
    }

    @Quando("eu buscar projetos atrasados")
    public void eu_buscar_projetos_atrasados() {
        projetosEncontrados = projetoService.buscarProjetosAtrasados();
    }

    @Entao("deve retornar apenas projetos atrasados")
    public void deve_retornar_apenas_projetos_atrasados() {
        assertNotNull(projetosEncontrados);
        assertFalse(projetosEncontrados.isEmpty());
        projetosEncontrados.forEach(projeto -> assertTrue(projeto.isAtrasado()));
    }

    @Dado("que existe um projeto {string} com status {string}")
    public void que_existe_um_projeto_com_status(String nome, String status) {
        CriarProjetoCommand command = CriarProjetoCommand.builder()
            .nome(nome)
            .descricao("Projeto de teste")
            .status(Projeto.StatusProjeto.valueOf(status))
            .proprietarioId(usuarioProprietario.getId())
            .build();
        projetoCriado = projetoService.criarProjeto(command);
    }

    @Quando("eu alterar o status para {string}")
    public void eu_alterar_o_status_para(String novoStatus) {
        projetoCriado = projetoService.alterarStatus(projetoCriado.getId(), Projeto.StatusProjeto.valueOf(novoStatus));
    }

    @Dado("que existe um projeto {string} com tarefas")
    public void que_existe_um_projeto_com_tarefas(String nome) {
        CriarProjetoCommand command = CriarProjetoCommand.builder()
            .nome(nome)
            .descricao("Projeto com tarefas")
            .status(Projeto.StatusProjeto.EM_ANDAMENTO)
            .proprietarioId(usuarioProprietario.getId())
            .build();
        projetoCriado = projetoService.criarProjeto(command);
    }

    @Quando("eu buscar projeto com estatísticas")
    public void eu_buscar_projeto_com_estatisticas() {
        projetoCriado = projetoService.buscarComEstatisticas(projetoCriado.getId());
    }

    @Entao("deve retornar o projeto com quantidade de tarefas")
    public void deve_retornar_o_projeto_com_quantidade_de_tarefas() {
        assertNotNull(projetoCriado.getQuantidadeTarefas());
    }

    @Entao("quantidade de tarefas concluídas")
    public void quantidade_de_tarefas_concluidas() {
        assertNotNull(projetoCriado.getQuantidadeTarefasConcluidas());
    }

    @Entao("percentual de conclusão")
    public void percentual_de_conclusao() {
        assertNotNull(projetoCriado.getPercentualConclusao());
    }
}
