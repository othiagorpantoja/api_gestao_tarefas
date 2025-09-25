Feature: Gestão de Usuários
  Como um administrador do sistema
  Eu quero gerenciar usuários
  Para controlar o acesso ao sistema

  Scenario: Criar um novo usuário
    When eu criar um usuário com email "novo@test.com"
    And nome "Novo Usuário"
    And senha "123456"
    And tipo "DESENVOLVEDOR"
    Then o usuário deve ser criado com sucesso
    And o status deve ser "ATIVO"
    And o email deve ser "novo@test.com"

  Scenario: Buscar usuário por email
    Given que existe um usuário com email "admin@test.com"
    When eu buscar usuário por email "admin@test.com"
    Then deve retornar o usuário encontrado
    And o email deve ser "admin@test.com"

  Scenario: Listar usuários ativos
    Given que existem usuários ativos no sistema
    When eu buscar usuários ativos
    Then deve retornar apenas usuários com status "ATIVO"

  Scenario: Alterar status do usuário
    Given que existe um usuário "admin@test.com" com status "ATIVO"
    When eu alterar o status para "INATIVO"
    Then o status deve ser "INATIVO"

  Scenario: Buscar usuário com estatísticas
    Given que existe um usuário "dev@test.com" com tarefas e projetos
    When eu buscar usuário com estatísticas
    Then deve retornar o usuário com quantidade de tarefas ativas
    And quantidade de projetos
