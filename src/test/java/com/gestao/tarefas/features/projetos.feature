Feature: Gestão de Projetos
  Como um gerente de projeto
  Eu quero gerenciar projetos
  Para organizar e acompanhar o progresso dos trabalhos

  Background:
    Given que existe um usuário proprietário com email "gerente@test.com"

  Scenario: Criar um novo projeto
    When eu criar um projeto com nome "Sistema de Vendas"
    And descrição "Desenvolvimento de sistema completo de vendas"
    And status "PLANEJAMENTO"
    And proprietário "gerente@test.com"
    Then o projeto deve ser criado com sucesso
    And o status deve ser "PLANEJAMENTO"
    And o nome deve ser "Sistema de Vendas"

  Scenario: Buscar projetos por proprietário
    Given que existem projetos para o proprietário "gerente@test.com"
    When eu buscar projetos por proprietário "gerente@test.com"
    Then deve retornar os projetos do proprietário

  Scenario: Listar projetos ativos
    Given que existem projetos com status "EM_ANDAMENTO"
    When eu buscar projetos ativos
    Then deve retornar apenas projetos ativos

  Scenario: Buscar projetos atrasados
    Given que existem projetos com data limite passada
    When eu buscar projetos atrasados
    Then deve retornar apenas projetos atrasados

  Scenario: Alterar status do projeto
    Given que existe um projeto "Sistema de Vendas" com status "PLANEJAMENTO"
    When eu alterar o status para "EM_ANDAMENTO"
    Then o status deve ser "EM_ANDAMENTO"

  Scenario: Buscar projeto com estatísticas
    Given que existe um projeto "Sistema de Vendas" com tarefas
    When eu buscar projeto com estatísticas
    Then deve retornar o projeto com quantidade de tarefas
    And quantidade de tarefas concluídas
    And percentual de conclusão
