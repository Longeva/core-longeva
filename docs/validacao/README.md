# Validação com usuários

Relatórios das três rodadas de validação do MVP do Longeva descritas na seção 5 do relatório técnico final, entregue em 04/12/2026. Este arquivo consolida os resultados. Cada rodada tem o seu próprio relatório.

Os relatórios foram escritos no fim do semestre, com base no relatório final, nos diários de bordo, no documento de arquitetura e no histórico do repositório. As rodadas não tiveram roteiro de tarefas, formulário nem gravação. Por isso, os resultados são qualitativos e não permitem conclusões estatísticas.

## Rodadas

| Rodada | Período | Participantes | Método | Relatório |
|---|---|---|---|---|
| 1 | 09/2026 | Integrantes da equipe, simulando uma pessoa idosa | Testes exploratórios do cadastro, da conversa, da memória de contexto e do tempo de resposta | [Rodada 1](relatorio-validacao_rodada-1_2026-09.md) |
| 2 | 10/2026 | 3 idosos da família dos integrantes (avós e tios, de 60 a 87 anos) | Uso livre no próprio celular, acompanhado de forma informal por um integrante | [Rodada 2](relatorio-validacao_rodada-2_2026-10.md) |
| 3 | 04/12/2026 | Banca e docentes da Semana de Informática | Apresentação e demonstração ao vivo | [Rodada 3](relatorio-validacao_rodada-3_2026-12-04.md) |

## O que se queria saber

As perguntas vêm do objetivo do MVP (item 1.3 do relatório final): fazer o cadastro pela própria conversa, conversar de forma acolhedora, guardar o contexto de cada usuário e manter contato por notificações.

| Pergunta | Resposta | Base |
|---|---|---|
| O idoso consegue se cadastrar pela própria conversa? | Em parte: 1 de 3 idosos concluiu o cadastro sem ajuda | Rodada 2 |
| O tom da conversa agrada? | Sim, com ressalva: um participante achou o bot "bem educado", mas as respostas eram longas para ler no celular | Rodada 2 |
| O assistente lembra o que já foi dito? | Sim, no caso observado: retomou as dores na coluna que a pessoa tinha mencionado | Rodada 2 |
| O tempo de resposta serve para uma conversa? | Não: de cerca de 20 s a 1 min 13 s, contra uma meta de 7 s | Rodadas 1 e 2 |
| As notificações ajudam a manter o contato? | Não validado: as notificações não estão na versão da `main` | — |

## Métricas

| Métrica | Meta | Resultado | Como foi medido |
|---|---|---|---|
| Tempo de resposta por mensagem | Até 7 s ([documento de arquitetura](../arquitetura-de-software_2026-08-20.pdf), risco 2) | De cerca de 20 s a 1 min 13 s | Testes da equipe na rodada 1 e print da requisição ([evidência](evidencias/tempo-resposta_1min13s.png)) |
| Cadastro concluído sem ajuda | Não definida | 1 de 3 idosos | Observação na rodada 2 |
| Retomada de uma informação dada antes | Não definida | Sim (dores na coluna) | Histórico salvo no banco e conversas da rodada 2 |
| Participantes de fora da equipe | Não definida | 3 idosos | Registro da rodada 2 |

Só o tempo de resposta tinha meta antes dos testes. As demais métricas foram levantadas depois, a partir das observações.

## Feedback, decisão e situação no código

Situação conferida na `main` em 04/12/2026 (commit `3737f39`).

| Feedback | Rodada | Decisão (relatório final, item 5.2) | Situação no código |
|---|---|---|---|
| Respostas longas e cansativas de ler no celular | 1 e 2 | Ajustar o prompt do Gemini para respostas breves e empáticas | **Pendente.** O prompt do `GoogleAiService` pede apenas "Responda de forma acolhedora". Nenhum commit incluiu limite de tamanho. |
| Respostas de mais de 1 minuto; durante a espera, o Telegram reenviava a mesma mensagem | 1 e 2 | Responder o webhook na hora e processar a mensagem em segundo plano (`@Async`) | Reenvio **corrigido** no commit `db88560` (04/12/2026). Latência **pendente**. |
| Dificuldade com o cadastro | 1 e 2 | Cadastro pela própria conversa, em duas perguntas (nome e telefone) | O cadastro em duas perguntas já estava no commit `10c6013` (27/08/2026), antes das rodadas. Mesmo assim, 2 de 3 idosos precisaram de ajuda. **Falta descobrir em que etapa eles travam.** |

## Limitações

- Três participantes, todos da família dos integrantes. Eles tendem a avaliar com boa vontade e não representam o público-alvo.
- Sem roteiro, formulário ou gravação: os resultados dependem das anotações de quem acompanhou.
- Uso curto, sem acompanhamento ao longo de semanas. Não dá para medir efeito sobre solidão ou bem-estar.
- Canal Telegram, enquanto a maior parte do público usa o WhatsApp no dia a dia.
- O bot só respondia com o computador de um integrante e o ngrok ligados.

## Proposta para a próxima rodada

Segue o item 8.3 do relatório final: definir roteiro de tarefas e métricas antes do teste.

| Item | Proposta |
|---|---|
| Participantes | Pelo menos 5 idosos, incluindo pessoas de fora da família dos integrantes |
| Consentimento | Explicar antes do teste que as mensagens são processadas pelo Gemini (Google) e guardadas no banco do projeto, e registrar a autorização de cada participante |
| Tarefas | T1: começar a conversa e concluir o cadastro. T2: pedir algo do dia a dia (receita, atividade). T3: contar um gosto ou um problema de saúde e, depois de pelo menos 5 mensagens, ver se o bot retoma o assunto. T4: voltar a conversar em outro dia e ver se o bot lembra. |
| Métricas | Cadastro sem ajuda e a etapa em que a pessoa travou; tempo de cada resposta, com o Ollama e o Gemini medidos separadamente; tamanho das respostas; retomada de contexto (sim ou não); desistências; nota de 1 a 5 em uma pergunta oral no final |
| Meta | Tempo de resposta de até 7 s, a meta do documento de arquitetura |

A tarefa T3 pede pelo menos 5 mensagens porque o histórico guarda as 5 últimas entradas da conversa. Depois disso, a retomada depende da memória persistente (intenções e informações do usuário), e é ela que precisa ser testada.

## Privacidade

Os participantes aparecem como P1, P2 e P3. Os prints de conversa não foram colocados neste repositório, que é público, porque mostram o nome dos participantes.

## Fontes

- Relatório técnico final (04/12/2026): itens 1.2, 1.3, 2.2, 2.4, 3.5, 5.1 a 5.3, 6.2 a 6.4, 7.1, 7.2 e 8.3.
- [Documento de arquitetura](../arquitetura-de-software_2026-08-20.pdf) (20/08/2026): meta de 7 s para o tempo de resposta.
- Diários de bordo de [04/09](../diario-de-bordo_2026-09-04.pdf), [11/09](../diario-de-bordo_2026-09-11.pdf) e [23/10/2026](../diario-de-bordo_2026-10-23.pdf).
- Histórico de commits da `main`.
