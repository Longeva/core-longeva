# Longeva

Assistente virtual com inteligência artificial para apoiar pessoas idosas. O idoso conversa com o Longeva por um aplicativo de mensagens que já conhece (hoje, o Telegram), sem instalar nada novo, sem menus e sem senhas. O assistente faz o cadastro pela própria conversa, lembra dos gostos e do histórico de cada pessoa e responde de forma simples e acolhedora.

Projeto de Extensão IV do curso de Análise e Desenvolvimento de Sistemas do IFSP (2026/2).

## Como funciona

1. O usuário manda uma mensagem para o bot no Telegram. O Telegram encaminha a mensagem para o webhook do backend (`POST /api/v1/webhook/telegram`), exposto na internet pelo ngrok.
2. O `TelegramController` extrai o chat, o nome e o texto e devolve `200 OK` imediatamente. O processamento segue em segundo plano (`@Async` no `TelegramService`), para que o Telegram não reenvie a mesma mensagem por demora na resposta.
3. Se o usuário ainda não tem cadastro, o bot pergunta o nome e depois o telefone (`/start` reinicia o cadastro).
4. Com o cadastro concluído, o modelo local (Ollama com `mistral`) extrai da mensagem a intenção e as informações sobre o usuário em JSON. Esses dados ficam no MySQL em listas FIFO: até 10 intenções, 10 informações do usuário e as 5 últimas mensagens da conversa.
5. O Gemini 2.5 Flash gera a resposta usando esse contexto, e o bot a envia de volta no chat.

## Estrutura do código

```
src/main/java/com/example/projeto_longeva/
├── ai/          beans de configuração do Gemini e do Ollama e os services que chamam cada modelo
├── channel/     mensagem recebida, interface de envio e o pacote telegram/ (controller do webhook,
│                service com o fluxo da conversa e adapter que envia as respostas)
└── domain/
    ├── usuario/   entidade, repositório e service do cadastro em etapas
    └── contexto/  entidade com as listas em colunas JSON, repositório e service do contexto
docs/            diários de bordo; docs/atas: atas de review; docs/validacao: registros de validação
```

## Pré-requisitos

- **JDK 25** (versão definida no `pom.xml`)
- **Maven 3.9+**, ou o wrapper incluso no repositório (`mvnw` / `mvnw.cmd`), que dispensa instalar o Maven
- **MySQL 8** rodando em `localhost:3306`, com usuário `root` e o banco `longeva_db` criado
- **Ollama** rodando em `localhost:11434`, com o modelo `mistral` baixado
- **ngrok**, para expor o backend local ao Telegram por HTTPS
- **Token de um bot do Telegram**, criado com o [@BotFather](https://t.me/BotFather)
- **Chave da API do Google AI** (Gemini), gerada no [Google AI Studio](https://aistudio.google.com/)

## Variáveis de ambiente

| Variável | Para que serve |
|---|---|
| `GOOGLE_GENAI_KEY` | Chave da API do Google AI (Gemini) |
| `TELEGRAM_KEY` | Token do bot do Telegram |
| `MYSQL_AUTHENTICATION` | Senha do usuário `root` do MySQL |

Nunca coloque os valores no código nem no Git. Arquivos `.env` e `*.env` já estão no `.gitignore`. O Spring Boot **não** lê arquivos `.env` sozinho: defina as variáveis no terminal antes de rodar ou na configuração de execução da IDE (no IntelliJ: *Run/Debug Configurations → Environment variables*).

## Como rodar

1. Crie o banco (as tabelas são criadas pelo Hibernate na primeira execução):

   ```sql
   CREATE DATABASE longeva_db;
   ```

2. Baixe o modelo do Ollama e deixe o Ollama rodando:

   ```bash
   ollama pull mistral
   ollama serve
   ```

3. Defina as variáveis de ambiente e suba a aplicação, que escuta na porta **8080**.

   Windows (PowerShell):

   ```powershell
   $env:GOOGLE_GENAI_KEY = "<sua chave do Google AI>"
   $env:TELEGRAM_KEY = "<token do bot>"
   $env:MYSQL_AUTHENTICATION = "<senha do MySQL>"
   .\mvnw.cmd spring-boot:run
   ```

   Linux/macOS:

   ```bash
   export GOOGLE_GENAI_KEY="<sua chave do Google AI>"
   export TELEGRAM_KEY="<token do bot>"
   export MYSQL_AUTHENTICATION="<senha do MySQL>"
   ./mvnw spring-boot:run
   ```

## Como configurar o webhook do Telegram

1. Com a aplicação rodando, abra um túnel HTTPS para a porta 8080:

   ```bash
   ngrok http 8080
   ```

   O ngrok mostra uma URL pública, por exemplo `https://<subdominio>.ngrok-free.app`.

2. Registre essa URL como webhook do bot, apontando para o endpoint do Longeva:

   Windows (PowerShell):

   ```powershell
   curl.exe "https://api.telegram.org/bot$env:TELEGRAM_KEY/setWebhook?url=https://<subdominio>.ngrok-free.app/api/v1/webhook/telegram"
   ```

   Linux/macOS:

   ```bash
   curl "https://api.telegram.org/bot$TELEGRAM_KEY/setWebhook?url=https://<subdominio>.ngrok-free.app/api/v1/webhook/telegram"
   ```

3. Confira se o webhook ficou registrado e se há erros de entrega:

   ```bash
   curl "https://api.telegram.org/bot$TELEGRAM_KEY/getWebhookInfo"
   ```

No plano gratuito, a URL do ngrok muda toda vez que ele é reiniciado. Quando isso acontecer, repita o passo 2 com a nova URL. Para desligar o webhook, use o método `deleteWebhook` da mesma forma.

## Uso

1. Abra o bot no Telegram e envie `/start`.
2. Responda com o seu nome e, em seguida, com o seu telefone.
3. Pronto: converse normalmente. O assistente usa o que já foi dito para personalizar as respostas.

## Testes

O projeto tem apenas o teste padrão de inicialização (`contextLoads`), que precisa do MySQL e das variáveis de ambiente configurados:

```bash
./mvnw test
```

## Limitações conhecidas

- O backend roda na máquina de um integrante e depende do ngrok; o bot só responde enquanto esse computador e o túnel estão ligados.
- As respostas são só em texto (sem áudio).
- As notificações ativas ainda não fazem parte desta versão.
- Não há testes automatizados das regras de negócio.

## Documentação

- `docs/`: arquitetura de software e diários de bordo
- `docs/atas/`: atas de review das sprints
- `docs/validacao/`: registros das rodadas de validação com usuários
