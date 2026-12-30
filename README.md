# ProjetoSpringAI #
*Um projetinho de api com reconhecimento de fala, utilizando spring boot e spring ai.*



### O que o projeto faz;

O Budgeting é uma API REST de controle financeiro pessoal construída com Spring Boot e Spring AI, integrada aos modelos do Google Gemini.
A aplicação conta com um assistente financeiro por voz que executa um fluxo completo:
Recebe um arquivo de áudio do usuário (ex.: "Gastei 50 reais na farmácia");
Transcreve a fala para texto;
Interpreta a intenção com um modelo de linguagem equipado com Tool Calling, acionando automaticamente os casos de uso da aplicação para salvar ou consultar dados no MySQL;
Converte a resposta do assistente em áudio e retorna um arquivo .wav.
As transações são organizadas por categorias (GROCERIES, PHARMA e AUTO) e armazenadas em centavos para garantir precisão nos valores monetários.



### Como executar a aplicação;

Necessário:

Java 21+ (ou versão compatível configurada no projeto)
Docker e Docker Compose
Uma chave de API do Google Gemini (GEMINI_API_KEY)
Uma chave secreta criada por você (recomendado 32 caracteres aleatórios) "JWT_SECRET"

Passo a passo:

Clone o repositório e acesse a pasta do projeto:

git clone https://github.com/renzotav/ProjetoSpringAI.git
cd ProjetoSpringAI/budgeting

Configure a variável de ambiente com a sua chave do Gemini:

No Linux / macOS:

export GEMINI_API_KEY="sua-chave-aqui"


No Windows (PowerShell):

$env:GEMINI_API_KEY="sua-chave-aqui"


Configure a variável de ambiente JWT_SECRET (Recomenda-se utilizar uma sequência longa e aleatória de no mínimo 32 caracteres):

No Linux / macOS:

export JWT_SECRET="sua-chave-secreta-aqui"

No Windows (PowerShell):

$env:JWT_SECRET="sua-chave-secreta-aqui"

No IntelliJ:

Acesse "Run/Debug Configurations", clique em "Edit Configurations", vá em "Environment variables" e adicione a chave "JWT_SECRET" com o valor escolhido.


Suba o banco de dados MySQL via Docker Compose:

docker compose up -d
(Eu usei o IntelliJ, e la só basta abrir o docker desktop e dar run na aplicação pelo IntelliJ)

O banco ficará disponível na porta 3307 com o database transaction.

Execute a aplicação.



### Qual melhoria você implementou;

Vale antes dizer uma diferença do meu projeto, que é o modelo.
O professor usa OpenAI, eu usei GoogleGenAI . 
Então algumas linhas são um pouco diferentes. Por isso eu tive que importar algumas outras dependências, como por exemplo:
implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-transcription'
O do professor bastava importar a "Dependência raiz" que ja trazia algumas funcionalidades. No meu, precisei colocar dependências mais "específicas" para essas funcionalidades.


Primeiro eu arrumei um bug de conversão numérica. 
Exemplo: Se eu coloco de entrada 13555, esse numero era convertido para 13555.0 .
Fiz uma pequena alteração no TransactionOutput.from(...)
Coloquei um ", 2" logo após o "getAmount()" e apaguei toda parte de ".setScale"
Ficando:
BigDecimal.valueOf(transaction.getAmount(), 2).doubleValue());
Assim a "," ou o "." fica no numero certo, ficaria: 135.55 .


Implementei uma funcionalidade de resumo financeiro por período e categoria.
Eu deleguei a matemática ao banco de dados, para a IA focar apenas no pedido do usuário, acionar a ferramenta correta e formular a resposta em áudio.

O que foi desenvolvido:

- Registro de data nas transações (createdAt): Adicionado o campo createdAt (LocalDateTime) na entidade Transaction e na entidade TransactionEntity, preenchido automaticamente na criação da transação.

- Criada uma consulta customizada no TransactionEntityRepository utilizando COALESCE(SUM(t.amount), 0) para somar os gastos diretamente no MySQL, com suporte a filtro opcional por categoria e intervalo de datas.

- Nova ferramenta de IA (GetSpendingSummaryUseCase): Exposta ao ChatClient via @Tool(name = "get-spending-summary"). Caso o usuário não informe datas, o sistema considera automaticamente o mês atual (do dia 1º até hoje) e devolve o valor convertido de centavos para reais com BigDecimal.

- Ajuste no System Prompt (system.message.st): O prompt foi refinado para instruir o assistente a sempre utilizar a ferramenta de resumo financeiro ao responder perguntas sobre totais de gastos.

Testes: 

Após essas adições, eu testei com alguns novos áudios, e percebi que na hora do "cálculo", a IA só estava calculando os campos que tinham data, ou seja, as entradas que eu fiz após essa implementação.


Implementei Autenticação e Segurança Stateless

O que foi desenvolvido:

- Para proteger os endpoints da API sem manter sessões em memória no servidor, foi implementada uma camada completa de autenticação baseada em "JSON Web Token (JWT)", dividida nos seguintes componentes:

- Persistência de Usuários ("UserEntity" e "UserRepository")

- "UserEntity" ("infrastructure/persistence/entity"): Entidade JPA mapeada para a tabela "users" (com "id" do tipo "UUID", "username" único e "password"). Implementa diretamente a interface "UserDetails" do Spring Security, fornecendo a autoridade padrão "ROLE_USER" para integração nativa com o fluxo de autenticação.

- "UserRepository" ("infrastructure/persistence/repository"): Interface que estende "JpaRepository<UserEntity, UUID>", com os métodos "findByUsername" (usado na validação de login e do token) e "existsByUsername" (usado para impedir cadastros duplicados).

- Geração e Validação de Tokens ("JwtService")

- Serviço responsável por emitir e validar os tokens JWT utilizando o algoritmo "HMAC256" assinado com a chave secreta definida via variável de ambiente ("api.security.token.secret").

- "generateToken(username)": Cria o token contendo o emissor ("budgeting-api"), o dono do token ("subject" com o "username") e a data de expiração configurável ("api.security.token.expiration-hours", padrão de 2 horas).

- "validateTokenAndGetUsername(token)": Verifica a assinatura, o emissor e a validade do token, retornando o "username" extraído ou "null" caso o token seja inválido ou esteja expirado.

- Filtro de Interceptação ("JwtAuthenticationFilter")

- Estende "OncePerRequestFilter" para interceptar todas as requisições HTTP uma única vez antes que cheguem aos controllers.

- Extrai o token do cabeçalho "Authorization: Bearer ", valida o token através do "JwtService", busca o usuário correspondente no "UserRepository" e registra a autenticação no "SecurityContextHolder" do Spring Security.

- Configuração de Segurança ("SecurityConfig")

- "SecurityFilterChain": Desabilita o CSRF (desnecessário para APIs REST "stateless"), define a política de sessão como "SessionCreationPolicy.STATELESS", libera acesso público apenas para "/auth/**", exige autenticação para todas as demais rotas e posiciona o "JwtAuthenticationFilter" antes do "UsernamePasswordAuthenticationFilter".

- Beans de suporte: Configura o "UserDetailsService" (integrado ao "UserRepository"), o "PasswordEncoder" (utilizando "BCryptPasswordEncoder" para hash seguro de senhas) e o "AuthenticationManager".

- Endpoints de Autenticação ("AuthController")

- "POST /auth/register": Recebe "username" e "password", verifica se o usuário já existe (retornando "409 Conflict" em caso de duplicidade), criptografa a senha com BCrypt, persiste o usuário no banco e retorna "201 Created".

- "POST /auth/login": Valida as credenciais através do "AuthenticationManager" e, caso estejam corretas, gera e retorna o token JWT no formato JSON com status "200 OK".



### Quais tecnologias foram usadas;


Java & Spring Boot
Postman
Spring AI (integração com Google GenAI)
Spring Data JPA / Hibernate
Spring Security
Auth0 java-jwt
MySQL 9.6
Docker & Docker Compose
Gradle
Lombok

JUnit 5 & AssertJ (testes de integração)



### Como testar o fluxo principal;

Como eu implementei uma camada de security, primeiro precisamos passar por ela.
Eu uso o Postman para os testes.
Então, pelo Postman:

Fluxo de security:

Cadastrar um novo usuário:
Crie uma nova requisição no Postman com o método POST para http://localhost:8080/auth/register
Selecione raw > JSON
e mande no corpo, por exemplo:
	{
    "username": "renzo",
    "password": "123"
  	}
o resultado esperado é um 201 Created

Você pode testar cadastrar o mesmo usuário para ver se a aplicação permite, nesse caso, o resultado esperado é um 409 Conflict

Depois mude o endpoint para http://localhost:8080/auth/login
e mande o mesmo corpo:
	{
    "username": "renzo",
    "password": "123"
  	}
O resultado esperado é um 200 OK e um token(salve esse token)

ou mande um corpo diferente para testar se a aplicação barra. 

agora tente enviar qualquer requisição para /transactions
primeiro tente sem o token
depois tente com o token:

Siga os passos abaixo, e para testar com o token, na mesma requisição, abra a aba "Authorization", selecione o tipo "Bearer Token", cole o token obtido no login e clique em "Send". O resultado esperado é o acesso liberado normalmente ("200 OK").

 Registrar um gasto por voz (POST /transactions/ai):

 Crie uma nova requisição no Postman e selecione o método POST.
 Informe a URL: http://localhost:8080/transactions/ai
 Acesse a aba 'Body' e selecione a opção form-data.
 Na coluna 'Key', digite 'file', passe o mouse sobre o campo e altere o tipo de 'Text' para 'File'.
 Na coluna 'Value', clique em 'Select Files' e escolha um áudio gravado (ex: .m4a, .wav ou .mp3) dizendo algo como: "Gastei 50 reais na farmácia com remédio".
 Clique em 'Send'.
   
 O retorno será um arquivo de áudio (audio/wav) com a confirmação falada pelo assistente.

Conferir a transação salva (GET /transactions/{category}):

Para validar que a IA acionou a ferramenta e gravou o registro no MySQL:

 Crie uma requisição GET para http://localhost:8080/transactions/PHARMA (ou GROCERIES / AUTO, conforme a categoria do áudio enviado).
 Clique em Send e verifique o JSON retornado com a descrição, valor e data da transação.

Testar o resumo financeiro por voz (POST /transactions/ai):

Repita o passo 1 enviando um novo áudio perguntando, por exemplo: "Quanto eu gastei na farmácia esse mês?". O assistente irá consultar o total calculado no banco via Tool Calling e devolver a resposta em áudio.



### O que você aprendeu durante o desafio.

Aprendi sobre como usar o Spring AI do Springboot, e como integrar com modelos de IA(e como adaptar para GoogleGenAI).
Aprendi uma nova estrutura de pacotes, eu costumava usar uma estrutura simples(acho mais fácil de entender no começo) onde todos os services ficam dentro do pacote services, controllers no pacote controller, repositories no pacote repository, etc.
Acredito que a forma que o professor faz, deve ser mais comum no mercado profissional.
Dei uma relembrada em conceitos de segurança, requisições pelo postman.
Nunca tinha enviado requisições com arquivos.
No fim, eu saio com um aprendizado legal e um projeto bacana para ficar no meu github.






