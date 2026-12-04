# Relatório de validação: rodada 1, testes internos com persona

| Campo | Registro |
|---|---|
| Período | Setembro de 2026 |
| Participantes | Integrantes da equipe, simulando uma pessoa idosa |
| Persona | Pessoa de 60 anos ou mais que usa aplicativo de mensagens para falar com a família, tem dificuldade com cadastros, senhas e aplicativos novos e pode ter limitação visual ou motora (relatório final, item 1.2) |
| Canal | Bot do Telegram; backend, MySQL e Ollama na máquina de um integrante, expostos pelo ngrok |
| Método | Testes exploratórios, sem roteiro escrito, com medição do tempo de resposta |

## Objetivo

Verificar se o fluxo principal funcionava de ponta a ponta antes de levar o bot a idosos: cadastro pela conversa, resposta da IA, memória do que já foi dito e tempo de resposta.

## Versão de referência

Durante setembro, a `main` estava no commit `10c6013` (27/08/2026). Nessa versão:

- o cadastro já era feito pela conversa, em duas perguntas (nome e telefone);
- o Ollama, com o modelo `mistral`, extraía a mensagem em JSON, e o Gemini gerava a resposta a partir desse JSON. O modelo do Gemini não era fixado no código e valia o padrão do Spring AI;
- o webhook só devolvia `200 OK` ao Telegram depois que o Gemini respondia.

A memória de contexto atual, com listas de intenções, informações do usuário e últimas mensagens, entrou na `main` em 02/11/2026, no commit `787d464`.

## Resultados

### Tempo de resposta

| Medição | Resultado |
|---|---|
| Meta ([documento de arquitetura](../arquitetura-de-software_2026-08-20.pdf), risco 2) | Até 7 s |
| Menor tempo registrado | Cerca de 20 s |
| Maior tempo registrado | 1 min 13 s |

Print da requisição com o maior tempo registrado:

![Requisição concluída com 200 OK em 1 min 13,56 s](evidencias/tempo-resposta_1min13s.png)

O tempo inclui as duas etapas de IA: a extração no Ollama, que roda na mesma máquina do backend, e a geração no Gemini. Os registros não separam quanto tempo cada etapa levou.

### Mensagens duplicadas

Com respostas de mais de 1 minuto, o Telegram reenviava a mesma mensagem durante a espera. Como o webhook ainda não tinha respondido, o Telegram tratava a entrega como falha e tentava de novo, e cada reenvio disparava um novo processamento. O relatório final classifica o problema com gravidade alta (item 7.2).

### Cadastro, conversa e memória

O relatório final lista esses itens entre os cobertos pela rodada, mas não registra um resultado específico dela para eles. Os resultados com usuários de fora da equipe estão na [rodada 2](relatorio-validacao_rodada-2_2026-10.md).

## Decisões

| Problema | Decisão | Onde está no código |
|---|---|---|
| Reenvio de mensagens pelo Telegram | Devolver `200 OK` assim que a mensagem chega e processar em segundo plano | `@EnableAsync` e `@Async`, commit `db88560` (04/12/2026) |
| Tempo de resposta acima da meta | Usar o modelo mais leve do Gemini (relatório final, item 3.5) | Gemini 2.5 Flash fixado no commit `e165a5a` (27/10/2026). O tempo continuou acima de 7 s e a redução ficou para o próximo ciclo. |

## Para a próxima rodada

- Medir o tempo de cada etapa separadamente (Ollama e Gemini), com o horário registrado no log.
- Comparar modelos mais leves e respostas mais curtas com a meta de 7 s.
