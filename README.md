# DESAFIO-TECNICO-BACKEND

Criação de uma API REST com Java e Spring Boot, utilizando Gradle para tratamento de dependências,
para um banco, criando sistemas de usuário e transações, com a integração de Mocks de autorização e notificação.

O projeto foi dividido em uma arquitetura de camadas com integrações, separado em controller, entity, bussiness, infraestructure,
componentes de integração e persistência.

A aplicação é documentada utilizando Swagger/OpenAPI e recebe utiliza o Sonarqube e Jacoco para controle de qualidade do código.

## Tecnologias utilizadas:
- Java 17
- Spring Boot: Framework principal.
- Gradle: Gerenciamento de depedências.
- Docker/Docker-compose: Conteinerização do projeto e suas dependências.
- Swagger/OpenAPI: Documentação do projeto.
- Sonarqube: Qualidade e a manutenibilidade do código.
- JUnit/Mockito: Realização de testes unitários.
- MapStruct: Conversão entre objetos.
- Lombok: Redução de verbosidade.
- PostgreSQL: Banco de dados relacional.
- /bin/bash: Automação de conteinerização.
- Spring Data JPA: persistência de dados.

## ARQUITETURA E ORGANIZAÇÃO
* Controller: recebe e controla requisições HTTP, encaminha os dados para a camada de negócios (business) e define os retornos.
* Service: concentra as regras de negócio e coordena as operações da API.
* Converter: realiza a conversão entre DTO e entity, utilizando MapStruct para otimização do código.
* Infrastructure: reúne configurações de segurança, componentes técnicos, exceções e seus tratamentos.

## ENDPOINTS
A API apresenta os seguintes endpoints para criação de usuários, localização de usuários por ID, criação de transações e localizar transações por período 
de data e hora
URL Base: http://localhost:8080

### POST /users
**Responsabilidade:**
Realiza a criação de um novo usuário, utilizando o nome, sobrenome, email, documento de identificação (CPF), senha, tipo de usuário e quantia atual
de dinheiro do cliente. O tipo de usuário é dividido entre comum(COMMON) e lojista(MERCHANT). Lojistas não podem enviar transações, apenas recebê-las.
**Request Body:**
```json
{
  "firstName": "Nome",
  "lastName": "Sobrenome",
  "email": "email@gmail.com",
  "documentation": "11111111111",
  "password": "senha",
  "balance": 111.11,
  "userTypes": "COMMON"
}
```

**Possíveis respostas:**
```http
200 OK: Usuário criado com sucesso.
403 FORBIDDEN: Falha ao criar usuário.
401 UNAUTHORIZED: Credenciais inválidas.
500: Erro interno no servidor.
```

### GET /users 
**Responsabilidade:**
Consulta todos os usuários da aplicação, retornando seu ID de verificação.

**Resposta de sucesso:**
200 Usuários encontrados com sucesso
```json
{
  "id": 0,
  "firstName": "string",
  "lastName": "string",
  "email": "string",
  "documentation": "string",
  "password": "string",
  "balance": 0,
  "userTypes": "COMMON"
}
```

**Possíveis respostas:**
```http
200 OK: Usuários encontrados com sucesso
404 NOT FOUND: Nenhum usuário localizado
401 UNAUTHORIZED: Credenciais inválidas
500: Erro interno no servidor
```
### GET /users/find
**Responsabilidade:**
Localiza o usuário da aplicação através de seu ID específico.

**Params:**
id, Long, Obrigatório.
Id único do usuário utilizado para localizá-lo na aplicação.

```http
GET /users/find?id=1
```

**Resposta de sucesso:**
200 Usuário encontrado com sucesso
```json
{
  "id": 0,
  "firstName": "string",
  "lastName": "string",
  "email": "string",
  "documentation": "string",
  "password": "string",
  "balance": 0,
  "userTypes": "COMMON"
}
```
**Possíveis respostas:**
```http
200 OK: Usuário encontrado com sucesso
404 NOT FOUND: Nenhum usuário localizado
500: Erro interno no servidor
```

### POST /transactions
**Responsabilidade:**
Realiza a criação de uma nova transação, utilizando a quantia enviada/recebida, o ID do receptor e do realizador(receiverID e senderID) e o horário
da transação.
**Request Body:**
```json
{
  "amount": 0.00,
  "receiverId": 2,
  "senderId": 1,
  "timestamp": "yyyy-MM-dd HH:mm:ss"
}
```

**Possíveis respostas:**
```http
200 OK: Transação criada com sucesso
403 FORBIDDEN: Falha ao criar transação
401 UNAUTHORIZED: Credenciais inválidas
500: Erro interno no servidor
```

### GET /transactions/findTransactions
**Responsabilidade:**
Encontra transações realizadas dentro de um período de tempo, retornando seus dados.

**Params:**
initialDate, LocalDateTime, Obrigatório.
Data e horário por onde a busca iniciará.
finishDate, LocalDateTime, Obrigatório.
Data e horário por onde a busca deve finalizar.

```http
GET /transactions/findTransactions?initialDate=0000-00-00T00:00:00&finishDate=0000-00-00T00:00:00
```

**Resposta de sucesso:**
200 Transações encontradas com sucesso
```json
[
  {
    "id": 0,
    "amount": 0,
    "sender": {
      "id": 0,
      "firstName": "string",
      "lastName": "string",
      "email": "string",
      "documentation": "string",
      "password": "string",
      "balance": 0,
      "userTypes": "COMMON"
    },
    "receiver": {
      "id": 0,
      "firstName": "string",
      "lastName": "string",
      "email": "string",
      "documentation": "string",
      "password": "string",
      "balance": 0,
      "userTypes": "COMMON"
    },
    "timestamp": "2026-12-07T14:17:04.876Z"
  }
]
```
**Possíveis respostas:**
```http
200 OK: Transação encontrada com sucesso
404 NOT FOUND: Falha ao localizar transações
500: Erro interno no servidor
```

## Tratamento de exceções
A aplicação utiliza um GlobalExceptionHandler para centralizar o tratamento de exceções e padronizar
as respostas a erros.

* IllegalArgumentException: representa argumentos indevidos passados na requisição.
* InvalidTransactionException: representa erros relacionados às regras para realizar um transação na aplicação.
* InsufficientBalanceException: representa quantia insuficiente no momento de realizar a transação, como valor 0 ou negativo.
* ResourceNotFoundException: representa recursos não encontrados.
* UnauthorizedException: representa falha na autorização ou autenticação na criação/requisição de usuários e transações. 

As respostas são disponibilizadas em formato JSON, contendo
informações relevantes sobre o erro.

**Resposta do ExceptionsDTO:**
200 OK
```json
{
  "timestamp": "yyyy-mm-ddThh:mm:ss",
  "statusCode": 409,
  "message": "Exemplo de conflito",
  "path": "/transactions",
  "error": "Conflict"
}
```
## Testes automatizados
A aplicação utiliza JUnit 5 e Mockito para a implementação de testes automatizados, com foco na validação das regras de negócio e no comportamento dos serviços.

Os testes unitários são desenvolvidos para verificar diferentes cenários de execução, incluindo operações bem-sucedidas, dados inválidos, recursos inexistentes 
e falhas de autorização.
**Estratégia de testes:**

Os testes unitários dos serviços verificam:
- Cadastro e consulta de usuários.
- Validação das regras de negócio de transações.
- Verificação de saldo e tipos de usuário.
- Tratamento de exceções em operações inválidas.
- Comportamento da aplicação diante de falhas de autorização.
- Persistência e publicação de eventos após a conclusão de transações.
O Mockito é utilizado para simular dependências, como repositórios, serviços externos e componentes de integração,
permitindo testar as regras de negócio de maneira isolada.

Os testes de contexto do Spring Boot são utilizados separadamente para verificar a inicialização e a configuração da aplicação.
Cobertura de testes
O JaCoCo é utilizado para gerar relatórios de cobertura, permitindo identificar quais partes do código são exercitadas pelos testes automatizados.

O SonarQube complementa essa análise por meio da avaliação de cobertura, duplicação, complexidade e possíveis problemas de qualidade do código.

### Executando os testes

**Para executar os testes automatizados:**

```bash
./gradlew test
```

Para executar os testes e gerar o relatório de cobertura JaCoCo:

```bash
./gradlew clean test jacocoTestReport
```

O relatório HTML pode ser consultado em:

```bash
build/reports/jacoco/test/html/index.html
```

Para executar a análise de qualidade com SonarQube:
```bash
./gradlew sonar
```

A execução da análise SonarQube depende da configuração do servidor e das propriedades necessárias no projeto.

### Executando a aplicação

**Clone o repositório:**
```bash
git clone https://github.com/Samuel-ab-dev/desafio-tecnico-backend.git
```

**Acesse o diretório do projeto:**
```bash
cd desafio-tecnico-backend
```

Configure as variáveis de ambiente necessárias, conforme as configurações da aplicação.

**Para executar a aplicação utilizando Docker Compose:**
```bash
docker compose up --build
```

**Para interromper os containers:**
```bash
docker compose down
```

## Requisitos

- Java 17.
- Gradle Wrapper.
- PostgreSQL.
- Docker.
- Docker Compose.

## Documentação da API

A documentação interativa dos endpoints está disponível
por meio do Swagger UI:

http://localhost:8080/swagger-ui/index.html.

## Decisões Técnicas

Durante a refatoração, foram adotadas práticas para melhorar
a organização, manutenção e legibilidade do código, tornando-o menos verboso
e adicionando novas funcionalidades.

**Principais decisões:**

- Separação das responsabilidades entre as camadas da aplicação.
- Centralização do tratamento de exceções.
- Utilização de DTOs para transferência de dados.
- Utilização do MapStruct para conversão de objetos.
- Utilizaçãodo Spring RestClient para comunicação com serviços externos.
- Organização das regras de negócio na camada de serviços.
- Padronização das respostas HTTP.
- Utilização de injeção de dependências.
- Utilização de Docker para conteinerização.
- Implementação de testes automatizados para validação das regras de negócio.
- Utilização de JaCoCo e SonarQube para análise de cobertura e qualidade do código.
