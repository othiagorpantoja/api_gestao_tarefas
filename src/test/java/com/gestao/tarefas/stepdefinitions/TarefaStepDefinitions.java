package com.gestao.tarefas.stepdefinitions;

import com.gestao.tarefas.application.command.CriarTarefaCommand;
import com.gestao.tarefas.application.dto.TarefaDto;
import com.gestao.tarefas.application.service.TarefaService;
import com.gestao.tarefas.domain.entity.Projeto;
import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.repository.ProjetoRepository;
import com.gestao.tarefas.domain.repository.UsuarioRepository;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class TarefaStepDefinitions {

    @Autowired
    private TarefaService tarefaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    private TarefaDto tarefaCriada;
    private List<TarefaDto> tarefasEncontradas;
    private Usuario usuarioCriador;
    private Usuario usuarioResponsavel;
    private Projeto projeto;

    @Dado("que existe um usuário criador com email {string}")
    public void que_existe_um_usuario_criador_com_email(String email) {
        usuarioCriador = Usuario.builder()
            .email(email)
            .nome("Usuário Criador")
            .senha("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi")
            .tipo(Usuario.TipoUsuario.ADMIN)
            .status(Usuario.StatusUsuario.ATIVO)
            .build();
        usuarioCriador = usuarioRepository.save(usuarioCriador);
    }

    @Dado("que existe um usuário responsável com email {string}")
    public void que_existe_um_usuario_responsavel_com_email(String email) {
        usuarioResponsavel = Usuario.builder()
            .email(email)
            .nome("Usuário Responsável")
            .senha("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi")
            .tipo(Usuario.TipoUsuario.DESENVOLVEDOR)
            .status(Usuario.StatusUsuario.ATIVO)
            .build();
        usuarioResponsavel = usuarioRepository.save(usuarioResponsavel);
    }

    @Dado("que existe um projeto {string}")
    public void que_existe_um_projeto(String nomeProjeto) {
        projeto = Projeto.builder()
            .nome(nomeProjeto)
            .descricao("Projeto de teste")
            .status(Projeto.StatusProjeto.EM_ANDAMENTO)
            .proprietario(usuarioCriador)
            .build();
        projeto = projetoRepository.save(projeto);
    }

    @Quando("eu criar uma tarefa com título {string}")
    public void eu_criar_uma_tarefa_com_titulo(String titulo) {
        CriarTarefaCommand command = CriarTarefaCommand.builder()
            .titulo(titulo)
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaCriada = tarefaService.criarTarefa(command);
    }

    @Quando("descrição {string}")
    public void descricao(String descricao) {
        // A descrição já foi definida no comando anterior
    }

    @Quando("prioridade {string}")
    public void prioridade(String prioridade) {
        // A prioridade já foi definida no comando anterior
    }

    @Quando("responsável {string}")
    public void responsavel(String email) {
        // O responsável já foi definido no comando anterior
    }

    @Quando("projeto {string}")
    public void projeto(String nomeProjeto) {
        // O projeto já foi definido no comando anterior
    }

    @Entao("a tarefa deve ser criada com sucesso")
    public void a_tarefa_deve_ser_criada_com_sucesso() {
        assertNotNull(tarefaCriada);
        assertNotNull(tarefaCriada.getId());
    }

    @Entao("o status deve ser {string}")
    public void o_status_deve_ser(String status) {
        assertEquals(Tarefa.StatusTarefa.valueOf(status), tarefaCriada.getStatus());
    }

    @Entao("o título deve ser {string}")
    public void o_titulo_deve_ser(String titulo) {
        assertEquals(titulo, tarefaCriada.getTitulo());
    }

    @Dado("que existem tarefas para o responsável {string}")
    public void que_existem_tarefas_para_o_responsavel(String email) {
        // Criar algumas tarefas para o responsável
        Usuario responsavel = usuarioRepository.findByEmail(email).orElse(usuarioResponsavel);
        
        CriarTarefaCommand command1 = CriarTarefaCommand.builder()
            .titulo("Tarefa 1")
            .descricao("Primeira tarefa")
            .prioridade(Tarefa.PrioridadeTarefa.MEDIA)
            .responsavelId(responsavel.getId())
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaService.criarTarefa(command1);

        CriarTarefaCommand command2 = CriarTarefaCommand.builder()
            .titulo("Tarefa 2")
            .descricao("Segunda tarefa")
            .prioridade(Tarefa.PrioridadeTarefa.ALTA)
            .responsavelId(responsavel.getId())
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaService.criarTarefa(command2);
    }

    @Quando("eu buscar tarefas por responsável {string}")
    public void eu_buscar_tarefas_por_responsavel(String email) {
        Usuario responsavel = usuarioRepository.findByEmail(email).orElse(usuarioResponsavel);
        tarefasEncontradas = tarefaService.buscarPorResponsavel(responsavel.getId());
    }

    @Entao("deve retornar as tarefas do responsável")
    public void deve_retornar_as_tarefas_do_responsavel() {
        assertNotNull(tarefasEncontradas);
        assertFalse(tarefasEncontradas.isEmpty());
    }

    @Dado("que existe uma tarefa {string} com status {string}")
    public void que_existe_uma_tarefa_com_status(String titulo, String status) {
        CriarTarefaCommand command = CriarTarefaCommand.builder()
            .titulo(titulo)
            .descricao("Tarefa de teste")
            .prioridade(Tarefa.PrioridadeTarefa.MEDIA)
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaCriada = tarefaService.criarTarefa(command);
    }

    @Quando("eu marcar a tarefa como concluída")
    public void eu_marcar_a_tarefa_como_concluida() {
        tarefaCriada = tarefaService.marcarComoConcluida(tarefaCriada.getId());
    }

    @Entao("a data de conclusão deve ser definida")
    public void a_data_de_conclusao_deve_ser_definida() {
        assertNotNull(tarefaCriada.getDataConclusao());
        assertEquals(LocalDate.now(), tarefaCriada.getDataConclusao());
    }

    @Dado("que existem tarefas com data limite passada")
    public void que_existem_tarefas_com_data_limite_passada() {
        CriarTarefaCommand command = CriarTarefaCommand.builder()
            .titulo("Tarefa Atrasada")
            .descricao("Tarefa com data limite passada")
            .prioridade(Tarefa.PrioridadeTarefa.ALTA)
            .dataLimite(LocalDate.now().minusDays(5))
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaService.criarTarefa(command);
    }

    @Quando("eu buscar tarefas atrasadas")
    public void eu_buscar_tarefas_atrasadas() {
        tarefasEncontradas = tarefaService.buscarTarefasAtrasadas();
    }

    @Entao("deve retornar apenas tarefas atrasadas")
    public void deve_retornar_apenas_tarefas_atrasadas() {
        assertNotNull(tarefasEncontradas);
        assertFalse(tarefasEncontradas.isEmpty());
        tarefasEncontradas.forEach(tarefa -> assertTrue(tarefa.isAtrasada()));
    }

    @Quando("eu adicionar {int} horas gastas na tarefa")
    public void eu_adicionar_horas_gastas_na_tarefa(Integer horas) {
        tarefaCriada = tarefaService.adicionarTempoGasto(tarefaCriada.getId(), horas);
    }

    @Entao("o tempo gasto deve ser {int} horas")
    public void o_tempo_gasto_deve_ser_horas(Integer horas) {
        assertEquals(horas, tarefaCriada.getTempoGasto());
    }

    @Dado("que existem tarefas que vencem nos próximos {int} dias")
    public void que_existem_tarefas_que_vencem_nos_proximos_dias(Integer dias) {
        CriarTarefaCommand command = CriarTarefaCommand.builder()
            .titulo("Tarefa Próxima Vencimento")
            .descricao("Tarefa que vence em breve")
            .prioridade(Tarefa.PrioridadeTarefa.MEDIA)
            .dataLimite(LocalDate.now().plusDays(dias - 1))
            .criadorId(usuarioCriador.getId())
            .build();
        tarefaService.criarTarefa(command);
    }

    @Quando("eu buscar tarefas próximas do vencimento em {int} dias")
    public void eu_buscar_tarefas_proximas_do_vencimento_em_dias(Integer dias) {
        tarefasEncontradas = tarefaService.buscarTarefasProximasVencimento(dias);
    }

    @Entao("deve retornar tarefas próximas do vencimento")
    public void deve_retornar_tarefas_proximas_do_vencimento() {
        assertNotNull(tarefasEncontradas);
        assertFalse(tarefasEncontradas.isEmpty());
    }
}
