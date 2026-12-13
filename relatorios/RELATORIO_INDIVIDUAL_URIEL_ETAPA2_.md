# Relatório individual — Etapa 2 | Theoria

**Aluno:** Uriel Fernandes dos Santos  
**GitHub:** [@Uriel239274](https://github.com/Uriel239274)  
**Função no grupo:** Backend, Controller e QA  
**Disciplina:** Programação Orientada a Objetos — Prof. Marcelo Akira Inuzuka  
**Instituição:** UFG — Engenharia de Computação · Grupo 6  
**Projeto:** [Theoria — repositório do Grupo 6](https://github.com/POO-EC-2026-2/grupo6)

## 1. Contexto da minha participação

Durante o período de desenvolvimento, precisei me ausentar por conta de uma viagem à comunidade Kalunga, comunidade de minha família. A comunidade é rural e de difícil acesso. Durante minha permanência lá, fiquei sem conexão com a internet, o que me impediu de acompanhar as conversas do grupo, participar das decisões em tempo real e verificar continuamente as alterações feitas pelos colegas no repositório.

Reconheço que essa situação prejudicou minha comunicação, meu acompanhamento das tarefas e minha participação na integração do trabalho. Não consegui manter o mesmo ritmo de colaboração dos demais integrantes durante esse período. Registro esse contexto para explicar a redução da minha presença nas atividades coletivas, sem transferir ao grupo a responsabilidade pela minha ausência.

Minha contribuição técnica esteve concentrada no backend do Theoria, área pela qual fui designado no planejamento do grupo.

## 2. Minha função e responsabilidades

No planejamento do projeto, fiquei responsável pela frente de **Backend, Controller e QA**. Essa divisão está registrada no README do repositório e nas issues atribuídas ao meu usuário no GitHub.

| Referência | Responsabilidade registrada | Escopo técnico |
|---|---|---|
| [Issue #6 — Implementação das classes do modelo](https://github.com/POO-EC-2026-2/grupo6/issues/6) | Modelagem das entidades | Estrutura de `ItemAcervo`, `Livro` e `MangaHQs`, aplicando abstração, encapsulamento, herança e polimorfismo. |
| [Issue #7 — Implementação do Acervo e operações CRUD](https://github.com/POO-EC-2026-2/grupo6/issues/7) | Lógica de dados do acervo | Armazenamento em `ArrayList`, cadastro, consulta, pesquisa, atualização e remoção de materiais. |
| [Issue #8 — Implementação do BibliotecaController](https://github.com/POO-EC-2026-2/grupo6/issues/8) | Controller | Métodos de controle definidos na modelagem, disponibilizando as operações do backend para integração com a View. |
| [Issue #9 — Testes e validações do sistema](https://github.com/POO-EC-2026-2/grupo6/issues/9) | QA do backend | Verificações de operações CRUD, cálculo de prazos, IDs duplicados, campos vazios e entradas inválidas. |

Essas referências registram as responsabilidades que me foram atribuídas e o escopo técnico da minha frente de trabalho. Elas também ajudam a identificar concretamente quais partes do backend estavam sob minha responsabilidade.

## 3. Atuação no backend

Minha atuação nesta etapa esteve voltada à parte interna do sistema, que dá suporte às operações da biblioteca e à comunicação entre a lógica do programa e a interface.

A frente de backend envolveu a estruturação das entidades do acervo (`ItemAcervo`, `Livro` e `MangaHQs`), a organização dos materiais em uma coleção baseada em `ArrayList` e as operações necessárias para cadastrar, consultar, pesquisar, atualizar e remover registros. Também fazia parte dessa frente o `BibliotecaController`, responsável por concentrar as operações do sistema e disponibilizá-las à interface.

Outro ponto previsto na minha responsabilidade foi a validação do comportamento do backend. O escopo dos testes incluía as operações CRUD, o cálculo de prazos por categoria, a prevenção de IDs duplicados e o tratamento de campos vazios ou entradas inválidas.

Minha participação foi direcionada a esse conjunto de funcionalidades do backend. A dificuldade de acesso à internet durante a viagem, porém, impediu que eu acompanhasse de forma contínua as atualizações dos colegas e concluísse a comunicação e a integração das minhas atividades no mesmo ritmo do restante da equipe.

## 4. Registro da integração e distinção de autoria

É importante diferenciar as responsabilidades que me foram atribuídas do código que aparece na versão integrada do repositório. O README do projeto registra que apresentei uma versão inicial documentada no arquivo [Biblioteca_Cultural_Resumo_e_Imagens.pdf](https://github.com/POO-EC-2026-2/grupo6/blob/main/Biblioteca_Cultural_Resumo_e_Imagens.pdf). O mesmo README informa que os arquivos Java originais dessa versão não estavam disponíveis no momento da integração e que o backend incorporado à `main` foi uma implementação de referência publicada por Marcos, com assistência de IA, para viabilizar a entrega.

Por esse motivo, não atribuo a mim a autoria dos arquivos da implementação de referência que foi incorporada à `main`. Minha contribuição deve ser entendida a partir da minha atuação na frente de backend e das responsabilidades que me foram atribuídas, enquanto a implementação que ficou efetivamente integrada na versão publicada precisa manter a autoria registrada no repositório.

Essa distinção é importante para que o relatório seja fiel ao histórico do grupo e não apresente como meus commits ou alterações que foram publicados por outro integrante.

## 5. Commits e evidências no repositório

As issues #6, #7, #8 e #9 registram minha atribuição para as atividades de Model, CRUD, Controller e QA. O README também aponta o PDF de resumo e imagens como documentação da minha versão inicial.

Na atividade pública das issues, aparecem os seguintes commits relacionados ao registro e à organização dessas tarefas:

| Commit | Registro | Observação de autoria |
|---|---|---|
| [`5d33359`](https://github.com/POO-EC-2026-2/grupo6/commit/5d33359) | Incorporação do relatório individual de Uriel | O histórico da issue registra esse commit na atividade de Marcos; ele não é apresentado aqui como commit meu. |
| [`ff32129`](https://github.com/POO-EC-2026-2/grupo6/commit/ff32129) | Registro de testes e evidências da Etapa 1 | Commit de documentação associado à issue de QA; não o atribuo à minha autoria. |
| [`50d3ac3`](https://github.com/POO-EC-2026-2/grupo6/commit/50d3ac3) | Merge do PR #19 | Registro de integração feito por outro integrante. |

Até a revisão deste relatório, não consegui confirmar no histórico público da branch `main` um commit de código publicado diretamente pelo usuário `Uriel239274` para as atividades de backend. Por isso, preferi não inventar hashes nem atribuir a mim commits de outros integrantes. As issues e o PDF documentam minha atribuição e a existência da versão inicial, enquanto os commits acima são mencionados somente como registros do histórico do repositório.

## 6. Dificuldades enfrentadas e impacto na colaboração

A principal dificuldade foi a falta de internet durante minha permanência na comunidade Kalunga. Por se tratar de uma comunidade rural e de difícil acesso, não consegui acompanhar o grupo continuamente, responder às mensagens com regularidade ou acompanhar as alterações feitas no código e nas tarefas.

Isso afetou minha contribuição em aspectos de comunicação, acompanhamento e integração. Reconheço que minha presença nas atividades coletivas ficou abaixo do esperado e que a equipe precisou avançar sem que eu pudesse acompanhar todas as decisões em tempo real.

Mesmo assim, minha participação no projeto esteve ligada a uma frente técnica essencial: o backend. Trabalhei nessa área e fiquei responsável por atividades de modelagem, lógica de dados, controle das operações e validação, conforme a divisão de tarefas publicada pelo grupo.

## 7. Autoavaliação

Avalio minha participação considerando tanto a contribuição técnica quanto a colaboração com a equipe.

Na parte técnica, minha atuação foi no backend, com responsabilidades relacionadas às entidades do acervo, às operações CRUD, ao Controller e aos testes e validações. Esse trabalho integra a base lógica necessária para o funcionamento do Theoria.

Na parte de colaboração, reconheço que a viagem e a falta de internet prejudicaram minha comunicação e meu acompanhamento do grupo. Eu poderia ter participado de forma mais contínua da integração e do registro das atividades, mas as condições de acesso durante o período limitaram essa possibilidade.

Assim, reconheço que houve uma limitação na minha contribuição coletiva e na demonstração das competências de comunicação e acompanhamento. Ao mesmo tempo, considero importante registrar minha atuação no backend e as responsabilidades técnicas que assumi, sem confundir meu trabalho com a implementação de contingência publicada por outro integrante.

## 8. Considerações finais

A Etapa 2 foi desafiadora por causa da viagem à comunidade Kalunga e da dificuldade de acesso à internet. Essa situação me afastou temporariamente da comunicação diária e do acompanhamento das atividades do grupo.

Apesar disso, minha participação esteve concentrada no backend, especialmente nas responsabilidades de modelagem, operações do acervo, Controller e QA que foram atribuídas a mim. Reconheço que minha ausência prejudicou a colaboração e a integração, mas considero importante que a avaliação também leve em conta a frente técnica em que trabalhei.

Este relatório procura registrar de maneira transparente minha participação, as dificuldades enfrentadas e as evidências disponíveis no repositório, distinguindo minhas responsabilidades dos commits e da implementação integrada que foram publicados por outros integrantes.
