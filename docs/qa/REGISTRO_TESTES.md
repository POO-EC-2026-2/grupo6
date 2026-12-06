# Testes do Theoria — Etapa 1

**Responsável pela execução:** Marcos Paulo Luiz de Queiroz  
**Ambiente:** BlueJ / JavaFX no Windows  
**Versão de referência do código:** [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18), integrado no commit [f144bc9](https://github.com/POO-EC-2026-2/grupo6/commit/f144bc99b7af69f7b4bd331a71433c8ce5111617).

## 1. Inicialização e cadastro

Primeiro tentei abrir o programa pelo método `main`, mas o BlueJ apresentou um erro de inicialização da thread JavaFX. Executei a classe `Main` pela opção **Run JavaFX Application** e consegui abrir a interface. O acervo começou vazio.

![Tela inicial](evidencias/01-visao-geral-vazia.png)

Cadastrei Dom Casmurro (ID 1), Watchmen (ID 2) e One Piece (ID 3), usando uma obra de cada categoria. Os três apareceram na tabela e os indicadores mostraram um livro e dois mangás/HQs.

![Materiais cadastrados](evidencias/07-acervo-cadastrado.png)

![Indicadores](evidencias/08-indicadores.png)

## 2. Pesquisa, filtro e validação

Pesquisei por One Piece e a tabela mostrou somente esse mangá. Depois selecionei o filtro Livro e apareceu apenas Dom Casmurro. Ao tentar cadastrar outro material com ID 1, o sistema mostrou uma mensagem de erro informando que o ID já existia.

![Pesquisa](evidencias/09-pesquisa-titulo.png)

![Filtro](evidencias/10-filtro-livro.png)

![ID duplicado](evidencias/11-id-duplicado.png)

## 3. Edição, prazo e remoção

Abri a edição de Dom Casmurro e alterei o campo de páginas para 300. A captura registra o valor no formulário; o salvamento deve ser confirmado reabrindo o registro. Consultei os prazos: 14 dias para o livro e 7 dias para o mangá.

![Edição](evidencias/12-edicao-livro.png)

![Prazo do livro](evidencias/13-prazo-livro.png)

![Prazo do mangá](evidencias/14-prazo-manga.png)

Na remoção, a confirmação solicitou a exclusão do ID 2 (Watchmen). Depois da exclusão, a tabela mostrou Dom Casmurro e One Piece. A visão geral passou a indicar dois materiais: um livro e um mangá/HQ.

![Confirmação](evidencias/15-confirmacao-remocao.png)

![Acervo após remoção](evidencias/16-acervo-apos-remocao.png)

![Indicadores atualizados](evidencias/17-indicadores-apos-remocao.png)

## 4. Reinicialização e testes automatizados

A captura final da visão geral mostra o acervo novamente vazio, comportamento esperado ao reiniciar o sistema, já que os dados são armazenados em memória.

![Acervo vazio](evidencias/18-acervo-reiniciado.png)

Executei `TesteIntegracao.main(String[] args)` no BlueJ. O terminal mostrou **13 testes aprovados**, incluindo cadastro, IDs duplicados, páginas negativas, categoria inválida, pesquisa por título, prazos, atualização, remoção e proteção da lista do acervo.

![Resultado do terminal](evidencias/19-testes-backend.png)

## 5. Observações

Os testes automatizados passaram e as capturas mostram as principais operações da interface. A busca por ID e o cancelamento da remoção não estão comprovados separadamente nas imagens. O salvamento da edição também precisa de confirmação manual. Os prazos são fixos nesta etapa, e os dados não permanecem após fechar o programa.

[PDF original com todas as evidências](evidencias/testes.pdf).

Registro organizado com assistência de IA a partir das capturas reais da execução no BlueJ; conferir as observações antes da publicação.
