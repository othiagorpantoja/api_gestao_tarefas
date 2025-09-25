# API de Gestão de Tarefas Avançada

Uma API REST completa para gestão de tarefas corporativas, desenvolvida com Spring Boot e seguindo as melhores práticas de arquitetura limpa.

## 🚀 Características

- **Arquitetura Limpa**: Separação clara entre camadas (Domain, Application, Infrastructure)
- **Entidades JPA**: Relacionamentos complexos entre Tarefas, Usuários, Projetos e Comentários
- **Specifications**: Buscas avançadas e flexíveis usando JPA Specifications
- **Cache Redis**: Performance otimizada com cache distribuído
- **Testes BDD**: Testes comportamentais com Cucumber
- **Documentação API**: Swagger/OpenAPI integrado
- **Validação**: Validação robusta de dados de entrada
- **Mapeamento**: MapStruct para conversão automática de objetos

## 🏗️ Arquitetura

```
src/main/java/com/gestao/tarefas/
├── domain/                    # Camada de Domínio
│   ├── entity/               # Entidades JPA
│   └── repository/           # Repositories e Specifications
├── application/              # Camada de Aplicação
│   ├── command/             # Commands (CQRS)
│   ├── dto/                 # Data Transfer Objects
│   ├── mapper/              # Mappers (MapStruct)
│   └── service/             # Services de Negócio
└── infrastructure/          # Camada de Infraestrutura
    ├── config/              # Configurações
    └── controller/          # Controllers REST
```

## 📋 Funcionalidades

### Tarefas
- ✅ Criar, atualizar, excluir tarefas
- ✅ Busca avançada com filtros múltiplos
- ✅ Tarefas atrasadas e próximas do vencimento
- ✅ Gestão de tempo (estimado vs gasto)
- ✅ Subtarefas e hierarquia
- ✅ Comentários e colaboração

### Usuários
- ✅ CRUD completo de usuários
- ✅ Tipos de usuário (Admin, Gerente, Desenvolvedor, Analista)
- ✅ Status de usuário (Ativo, Inativo, Bloqueado)
- ✅ Estatísticas de produtividade

### Projetos
- ✅ Gestão de projetos com proprietários
- ✅ Status de projeto (Planejamento, Em Andamento, Concluído, etc.)
- ✅ Métricas de progresso e conclusão
- ✅ Projetos atrasados

### Comentários
- ✅ Sistema de comentários em tarefas
- ✅ Histórico de colaboração
- ✅ Busca por autor e tarefa

## 🛠️ Tecnologias

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Data Redis**
- **MapStruct**
- **H2 Database** (desenvolvimento)
- **PostgreSQL** (produção)
- **Redis** (cache)
- **Cucumber** (testes BDD)
- **Swagger/OpenAPI** (documentação)

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.6+
- Redis (opcional para desenvolvimento)

### Executar a Aplicação

```bash
# Clonar o repositório
git clone <repository-url>
cd api-gestao-tarefas

# Executar com Maven
mvn spring-boot:run

# Ou compilar e executar
mvn clean package
java -jar target/api-gestao-tarefas-1.0.0.jar
```

### Executar Testes

```bash
# Testes unitários
mvn test

# Testes BDD com Cucumber
mvn test -Dtest=CucumberTestRunner
```

## 📚 Documentação da API

Após iniciar a aplicação, acesse:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **H2 Console**: http://localhost:8080/h2-console

## 🔧 Configuração

### Banco de Dados

A aplicação está configurada para usar H2 em memória para desenvolvimento. Para produção, configure PostgreSQL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/gestao_tarefas
    username: seu_usuario
    password: sua_senha
  jpa:
    hibernate:
      ddl-auto: validate
```

### Redis

Para usar cache Redis:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

## 📊 Exemplos de Uso

### Criar uma Tarefa

```bash
curl -X POST http://localhost:8080/api/tarefas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Implementar API REST",
    "descricao": "Desenvolver endpoints para gestão de tarefas",
    "prioridade": "ALTA",
    "tempoEstimado": 40,
    "criadorId": 1,
    "responsavelId": 2,
    "projetoId": 1
  }'
```

### Busca Avançada de Tarefas

```bash
curl "http://localhost:8080/api/tarefas/avancado?titulo=API&status=EM_ANDAMENTO&prioridade=ALTA&atrasada=false&proximosDias=7"
```

### Buscar Tarefas Atrasadas

```bash
curl http://localhost:8080/api/tarefas/atrasadas
```

## 🧪 Testes BDD

Os testes BDD estão organizados por funcionalidade:

- `tarefas.feature` - Cenários de gestão de tarefas
- `usuarios.feature` - Cenários de gestão de usuários  
- `projetos.feature` - Cenários de gestão de projetos

Execute os testes com:

```bash
mvn test -Dtest=CucumberTestRunner
```

## 🏆 Padrões Implementados

- **CQRS**: Separação entre Commands e Queries
- **Repository Pattern**: Abstração de acesso a dados
- **Specification Pattern**: Buscas flexíveis e reutilizáveis
- **DTO Pattern**: Transferência segura de dados
- **Mapper Pattern**: Conversão automática de objetos
- **Service Layer**: Lógica de negócio centralizada
- **Cache-Aside**: Cache com invalidação inteligente

## 📈 Performance

- **Cache Redis**: Reduz consultas ao banco de dados
- **Lazy Loading**: Carregamento otimizado de relacionamentos
- **Pagination**: Listagens paginadas para grandes volumes
- **Indexes**: Índices otimizados para buscas frequentes

## 🔒 Segurança

- **Validação de Entrada**: Validação robusta com Bean Validation
- **Criptografia de Senhas**: BCrypt para senhas seguras
- **CORS Configurado**: Controle de acesso cross-origin
- **SQL Injection Protection**: JPA previne SQL injection

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo LICENSE para mais detalhes.

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📞 Suporte

Para dúvidas ou suporte, entre em contato através dos issues do GitHub.