# Relatório de validação: rodada 2, uso por idosos da família

| Campo | Registro |
|---|---|
| Período | Outubro de 2026 |
| Participantes | 3 idosos da família dos integrantes (avós e tios), de 60 a 87 anos, identificados aqui como P1, P2 e P3 |
| Canal | Bot do Telegram, no celular de cada participante |
| Acompanhamento | Informal, por um integrante, que anotou as dificuldades e os comentários |
| Método | Uso livre, sem roteiro de tarefas e sem formulário |

## Objetivo

Ver como idosos se saem com o bot fora da equipe: se conseguem se cadastrar, sobre o que conversam, se o bot lembra o que foi dito e o que acham da conversa.

## Por que Telegram

A equipe tentou usar a API oficial do WhatsApp Cloud, mas esbarrou na verificação do número na Meta. Em 23/10/2026, decidiu seguir com o Telegram para testar com usuários reais ([diário de bordo de 23/10](../diario-de-bordo_2026-10-23.pdf)). A maior parte do público usa o WhatsApp no dia a dia, então o canal é uma limitação desta rodada.

## Versão de referência

- `e165a5a` (27/10/2026): o comando `/start` reinicia o cadastro, e o Gemini 2.5 Flash passa a ser fixado no código.
- `787d464` (02/11/2026): memória de contexto em listas FIFO, com até 10 intenções, 10 informações do usuário e as 5 últimas entradas da conversa.
- O processamento em segundo plano (`@Async`) só entrou em 04/12/2026 (`db88560`). Nesta rodada, respostas demoradas ainda podiam gerar mensagens repetidas.

## O que os participantes fizeram

Os três conversaram com o bot pelo Telegram, sem formulário e sem senha. Pediram coisas do dia a dia, como receitas e sugestões de atividades (relatório final, item 6.3).

## Resultados

| Aspecto | Resultado | Como foi observado |
|---|---|---|
| Cadastro sem ajuda | 1 de 3 | Observação do integrante |
| Uso sem formulário nem senha | Os 3 conversaram com o bot | Observação do integrante |
| Retomada do que foi dito | O bot chamou a pessoa pelo nome e lembrou que ela tinha falado de dores na coluna | Histórico salvo no banco e conversa |
| Tom da conversa | Considerado educado | Comentário de participante |
| Tempo de espera | A espera longa fez o participante usar menos o bot | Comentário de participante |
| Tamanho das respostas | A resposta a um pedido de receita ocupou mais de uma tela do celular | Print da conversa (relatório final, item 2.4) |

Comentário de um participante, anotado pelo integrante que acompanhou:

> "Ele é bem educado só que eu tenho que esperar muito para ele me responder e como não tenho muita paciência não aproveitei tanto"

## Análise

### Cadastro

O cadastro testado já era o de duas perguntas, nome e telefone, presente desde 27/08/2026. Mesmo assim, 2 dos 3 idosos precisaram de ajuda. As anotações não dizem em que etapa eles travaram. A leitura do código aponta três pontos que podem ter contribuído. São hipóteses, não observações, e a próxima rodada deve verificá-las:

- A primeira mensagem de quem ainda não tem cadastro é descartada. Se a pessoa começa com uma pergunta, o bot responde só "Olá! Eu sou o assistente Longeva. Qual é o seu nome?".
- O pedido do telefone ("Agora diga-me o seu telefone.") não dá exemplo do formato esperado e usa uma construção pouco comum no português do Brasil.
- Qualquer texto é aceito como nome ou telefone, sem confirmação. Uma resposta como "Oi, sou a Maria" fica gravada como nome.

### Memória

O nome vem do cadastro e entra em todos os prompts do Gemini. Por isso, a evidência de memória da conversa é a menção às dores na coluna.

Pelo código, essa informação fica disponível enquanto estiver entre as 5 últimas entradas guardadas da conversa (cerca de duas trocas de mensagens) ou se o Ollama a registrar como intenção. A lista de informações do usuário guarda só gostos e hobbies. As anotações não dizem quantas mensagens separaram a menção da retomada, então a rodada não mostra se a informação seria lembrada depois de muitas mensagens ou em outro dia.

### Tempo de resposta

O comentário do participante mostra o efeito da latência medida na [rodada 1](relatorio-validacao_rodada-1_2026-09.md): a pessoa achou o bot educado, mas aproveitou menos por causa da espera.

### Tamanho das respostas

O prompt do Gemini não limita o tamanho da resposta. Em pedidos como receitas, a resposta vem em listas longas que obrigam a rolar a tela, o que pesa para quem tem dificuldade de leitura em telas pequenas (relatório final, item 1.2).

## Decisões

| Problema | Decisão (relatório final, item 5.2) | Situação em 04/12/2026 |
|---|---|---|
| Respostas longas | Ajustar o prompt do Gemini para respostas breves e empáticas | Pendente: o prompt do `GoogleAiService` ainda pede apenas "Responda de forma acolhedora" |
| Espera longa | Processar a mensagem em segundo plano e reduzir a latência no próximo ciclo | Reenvio corrigido (`db88560`); latência pendente |
| Cadastro com ajuda | Cadastro pela própria conversa, em duas perguntas | O cadastro já era assim nesta rodada. Falta descobrir em que etapa os participantes travam. |

## Limitações

- Participantes da família dos integrantes, que tendem a avaliar com boa vontade.
- Sem roteiro, formulário ou gravação: o registro depende das anotações de quem acompanhou.
- Uso curto, sem acompanhamento ao longo de semanas.
- Os prints de conversa ficaram fora deste repositório, que é público, porque mostram o nome dos participantes.
