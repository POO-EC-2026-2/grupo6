# Theoria — Relatório individual da Etapa 1

**Marcos Paulo Luiz de Queiroz**  
Engenharia de Computação — UFG | POO — Prof. Marcelo Akira Inuzuka  
**Grupo 6 | Cargo:** Líder e Frontend | **GitHub:** [marcoss-hash](https://github.com/marcoss-hash)  
**Repositório:** https://github.com/POO-EC-2026-2/grupo6  
**Etapa:** 1

## 1. Minha função e as tarefas previstas

No Theoria, fiquei responsável pela liderança do grupo e pela interface. No início, a ideia era organizar o projeto no GitHub, dividir as tarefas entre os três integrantes e fazer a parte visual em JavaFX. O Uriel ficou com o backend e os testes, e o Rychard com a arquitetura e a documentação. Também fiquei responsável por juntar as partes na `main`.

| Issue | Minha responsabilidade |
|---|---|
| [#2](https://github.com/POO-EC-2026-2/grupo6/issues/2) | Configurar o projeto no BlueJ. |
| [#3](https://github.com/POO-EC-2026-2/grupo6/issues/3) | Definir a identidade visual. |
| [#4](https://github.com/POO-EC-2026-2/grupo6/issues/4) | Fazer a janela principal e a navegação. |
| [#5](https://github.com/POO-EC-2026-2/grupo6/issues/5) | Desenvolver o formulário e a tabela. |
| [#13](https://github.com/POO-EC-2026-2/grupo6/issues/13) | Integrar e revisar o sistema. |

## 2. Minhas entregas

### Organização e liderança

Comecei pelo planejamento no README e pela divisão das tarefas. Trabalhei na `feat/frontend` e usei Pull Requests para integrar as mudanças à `main`. Durante o desenvolvimento, precisei alternar entre o notebook e o PC. Isso me fez prestar mais atenção em fazer Fetch, Pull e Push na branch correta antes de continuar uma alteração em outro computador.

Um problema que tivemos foi abrir o repositório inteiro no BlueJ em vez da pasta `BibliotecaCultural`. Os pacotes ficaram incorretos. Corrigi a estrutura e o `.gitignore` para evitar que o arquivo de configuração da raiz voltasse a interferir no projeto. [Commit 8bd5f21](https://github.com/POO-EC-2026-2/grupo6/commit/8bd5f21b5f29dff83f50113367a36d074af03401).

### Interface e cadastro

Na `BibliotecaView`, organizei as telas de visão geral, acervo, cadastro e sobre. No `FormularioMaterial`, o tipo selecionado determina quais campos aparecem. Um livro exige ISBN e páginas, enquanto um mangá ou HQ exige editora e volume. A validação impede que o formulário seja salvo com campos obrigatórios vazios ou números inválidos. Os erros de cadastro passaram a ser apresentados no próprio formulário na integração.

### Tabela do acervo

A `TabelaAcervo` foi feita antes de o backend estar integrado. Usei uma lista de materiais temporários para conferir se as linhas apareciam na tela e se a pesquisa e os filtros funcionavam. Nessa versão, editar e remover ainda estavam desativados. A tabela usa `ObservableList` para exibir os registros, `FilteredList` para filtrar e `SortedList` para ordenar. Depois da integração, os dados de teste deram lugar aos materiais retornados pelo Controller. [PR #16](https://github.com/POO-EC-2026-2/grupo6/pull/16) e [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18).

### Forest Acrylic

Escolhi manter o tema verde do projeto e acrescentar detalhes em dourado. A classe `EstiloVisual` reúne a paleta, a marca de quatro lombadas, os fundos com círculos translúcidos e os estilos utilizados pelos componentes. Para dar mais fluidez, foram usadas `FadeTransition` na troca de páginas e `ScaleTransition` nos botões. A ideia era que o sistema tivesse uma identidade própria, sem precisar trocar de linguagem ou IDE. [Commit 62b2a1c](https://github.com/POO-EC-2026-2/grupo6/commit/62b2a1cc981b19f9b1eb3b318c55152da072a4eb).

### Os três commits que considero mais relevantes

| Commit | O que foi entregue | PR |
|---|---|---|
| [8bbfa7e](https://github.com/POO-EC-2026-2/grupo6/commit/8bbfa7ecdc338cf363c2b9ee51846204c6332287) | Formulário dinâmico e validação dos campos. | [#15](https://github.com/POO-EC-2026-2/grupo6/pull/15) |
| [7d02ed6](https://github.com/POO-EC-2026-2/grupo6/commit/7d02ed6b1b2e2e17b4c989d1bbaf1d91f3eb1f62) | Tabela, pesquisa, filtros e ordenação. | [#16](https://github.com/POO-EC-2026-2/grupo6/pull/16) |
| [85df746](https://github.com/POO-EC-2026-2/grupo6/commit/85df746f1ed34471e251f080c97d9cb926df97d6) | Integração do frontend com o backend de referência e os testes. | [#18](https://github.com/POO-EC-2026-2/grupo6/pull/18) |

Escolhi esses três porque representam a passagem da interface inicial para um sistema que consegue trabalhar com os dados do acervo.

## 3. Contribuições além do que foi atribuído

Perto da entrega, ainda não tínhamos os arquivos Java originais do backend no repositório. O Uriel havia publicado um PDF com sua implementação. Para não deixar a interface dependente desses arquivos, preparei, com auxílio de IA, uma implementação provisória e trabalhei na branch `test/integracao-mvc`.

A `Main` passou a criar um `BibliotecaController` e entregá-lo à `BibliotecaView`. A tela de cadastro chama o Controller e a tabela é atualizada a partir dos objetos do acervo. Os botões de edição, remoção e consulta de prazo passaram a depender da seleção de um registro. Também incorporei a classe `TesteIntegracao` para verificar operações do backend. A integração e o tema entraram na main pelo [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18). A versão original do Uriel continua pendente de comparação; o PDF dele foi preservado.

### Revisão da documentação e testes finais

Depois da integração do código, revisei o PR #17 junto com Rychard. Como ele estava usando o celular, deixei com ele as correções do relatório, do manual e do diagrama de classes, enquanto organizei os arquivos pelo computador. Mantive os documentos originais em `docs/uml/original/` e acrescentei a revisão dos três diagramas, com seus fontes e imagens. Também reorganizei os requisitos, a arquitetura e os relatórios individuais. Essa parte está no [commit d4c2284](https://github.com/POO-EC-2026-2/grupo6/commit/d4c22840895c975301425bbe8e02cd10b9a9979f).

Na execução final, encontrei um erro ao chamar `Main.main()` diretamente no BlueJ: `Application launch must not be called on the JavaFX Application Thread`. Consegui abrir o programa usando a opção **Run JavaFX Application**, sem modificar o código da classe Main. Corrigi essa orientação no README e no manual ([commit 3c3b4af](https://github.com/POO-EC-2026-2/grupo6/commit/3c3b4af706acfb7960407d3d689d299b63394738)).

Para testar o sistema, cadastrei Dom Casmurro (ID 1), Watchmen (ID 2) e One Piece (ID 3). A tabela mostrou os três materiais, e os indicadores ficaram em três registros, um livro e dois mangás/HQs. Pesquisei One Piece, filtrei a categoria Livro e tentei cadastrar outro material com ID 1. O formulário rejeitou o ID repetido. Consultei os prazos de 14 e 7 dias, respectivamente, para o livro e o mangá. Depois removi Watchmen e conferi que os indicadores passaram a mostrar dois materiais. Ao reiniciar, o acervo voltou a ficar vazio, como esperado nesta versão sem persistência.

Também executei `TesteIntegracao.main(String[] args)` e obtive 13 testes aprovados no terminal. A captura da edição mostra o campo de páginas alterado para 300, mas não comprova sozinha o salvamento. A busca por ID e o cancelamento da remoção não ficaram registrados separadamente nas capturas. Deixei essas ressalvas no registro de QA, em vez de considerar toda a interface completamente testada.

| Evidência | Registro |
|---|---|
| Organização da documentação e UML | [d4c2284](https://github.com/POO-EC-2026-2/grupo6/commit/d4c22840895c975301425bbe8e02cd10b9a9979f) |
| README e manual | [2313063](https://github.com/POO-EC-2026-2/grupo6/commit/2313063440083730b5a4a1ee564031d3baeedfbd) e [3c3b4af](https://github.com/POO-EC-2026-2/grupo6/commit/3c3b4af706acfb7960407d3d689d299b63394738) |
| Testes e evidências | [ff32129](https://github.com/POO-EC-2026-2/grupo6/commit/ff32129dff7dc3b0784e004b79a8b56c88f70d20) e [registro de testes](../docs/qa/REGISTRO_TESTES.md) |

![Acervo durante os testes](../docs/qa/evidencias/07-acervo-cadastrado.png)

![Resultado dos testes automatizados](../docs/qa/evidencias/19-testes-backend.png)

## 4. Considerações gerais

Uma das dificuldades foi entender como conectar as telas ao restante do código. A tabela já existia, mas sem o Controller ela só mostrava os dados que eu colocava para testar. Com a integração, ficou mais claro por que separamos a interface, o controle e o modelo. Também tive que aprender a lidar com branches e merges para que as alterações não se perdessem.

Usei IA como apoio para a elaboração e revisão dos códigos, documentação e resolução de erros, e acompanhei a aplicação das alterações no BlueJ e no GitHub. Os resultados dos testes locais estão no [registro de testes](../docs/qa/REGISTRO_TESTES.md), acompanhado das capturas que fiz no BlueJ e do [PDF original](../docs/qa/evidencias/testes.pdf).

Para a próxima etapa, quero melhorar o cálculo de prazo, que hoje é fixo em 14 dias para livros e 7 para mangás e HQs. Também ficaram como propostas a gestão efetiva de empréstimos, a estante com capas, outros temas, animações de fundo, persistência e revisão do backend original. A prioridade desta primeira entrega foi deixar o CRUD integrado e uma interface utilizável.
