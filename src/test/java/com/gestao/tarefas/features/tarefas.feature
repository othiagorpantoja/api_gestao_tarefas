Feature: Gestão de Tarefas
  Como um usuário do sistema
  Eu quero gerenciar tarefas
  Para organizar e acompanhar meu trabalho

  Background:
    Given que existe um usuário criador com email "admin@test.com"
    And que existe um usuário responsável com email "dev@test.com"
    And que existe um projeto "Projeto Teste"

  Scenario: Criar uma nova tarefa
    When eu criar uma tarefa com título "Implementar API"
    And descrição "Desenvolver API REST para gestão de tarefas"
    And prioridade "ALTA"
    And responsável "dev@test.com"
    And projeto "Projeto Teste"
    Then a tarefa deve ser criada com sucesso
    And o status deve ser "PENDENTE"
    And o título deve ser "Implementar API"

  Scenario: Buscar tarefas por responsável
    Given que existem tarefas para o responsável "dev@test.com"
    When eu buscar tarefas por responsável "dev@test.com"
    Then deve retornar as tarefas do responsável

  Scenario: Marcar tarefa como concluída
    Given que existe uma tarefa "Implementar API" com status "EM_ANDAMENTO"
    When eu marcar a tarefa como concluída
    Then o status deve ser "CONCLUIDA"
    And a data de conclusão deve ser definida

  Scenario: Buscar tarefas atrasadas
    Given que existem tarefas com data limite passada
    When eu buscar tarefas atrasadas
    Then deve retornar apenas tarefas atrasadas

  Scenario: Adicionar tempo gasto a uma tarefa
    Given que existe uma tarefa "Implementar API"
    When eu adicionar 8 horas gastas na tarefa
    Then o tempo gasto deve ser 8 horas

  Scenario: Buscar tarefas próximas do vencimento
    Given que existem tarefas que vencem nos próximos 7 dias
    When eu buscar tarefas próximas do vencimento em 7 dias
    Then deve retornar tarefas próximas do vencimento
