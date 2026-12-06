# Theoria — Relatório individual da Etapa 1

**Uriel Fernandes dos Santos**  
Engenharia de Computação — UFG | POO — Prof. Marcelo Akira Inuzuka  
**Grupo 6 | Cargo:** Backend, Controller e QA | **GitHub:** [Uriel239274](https://github.com/Uriel239274)  
**Repositório:** https://github.com/POO-EC-2026-2/grupo6  
**Etapa:** 1

## 1. Minha função e as tarefas previstas

No Theoria, fiquei responsável pela parte do sistema que trabalha com os dados dos materiais e pelas operações do acervo. Minha atribuição também envolvia o controlador e os testes. O Marcos ficou responsável pela liderança e pelo frontend, enquanto o Rychard trabalhou com a arquitetura e a documentação.

| Issue | Responsabilidade prevista |
|---|---|
| [#6](https://github.com/POO-EC-2026-2/grupo6/issues/6) | Implementação das classes do modelo. |
| [#7](https://github.com/POO-EC-2026-2/grupo6/issues/7) | Gerenciamento do acervo e operações CRUD. |
| [#8](https://github.com/POO-EC-2026-2/grupo6/issues/8) | Implementação do controlador. |
| [#9](https://github.com/POO-EC-2026-2/grupo6/issues/9) | Testes e validações do sistema. |

A branch prevista para essas atividades foi `Controller-e-QA/testes-da-Biblioteca-Cultural`. Nesta etapa, o registro da minha implementação ficou principalmente no PDF publicado no repositório, pois não consegui disponibilizar os arquivos Java originais a tempo da integração.

## 2. Minhas entregas

### Classes do modelo

Na minha implementação inicial, usei `ItemAcervo` como classe abstrata para reunir as informações comuns aos materiais: ID, título, autor, ano de publicação e disponibilidade. Os atributos privados e os métodos de acesso permitem separar os dados internos das operações realizadas pelas outras classes.

As classes `Livro` e `MangaHQs` herdam de `ItemAcervo`. Em `Livro`, acrescentei ISBN e número de páginas. Em `MangaHQs`, acrescentei volume, editora e tipo de material. Os construtores das subclasses utilizam `super` para inicializar os atributos comuns. A captura de `Livro` também mostra o início da implementação do método `calcularPrazoDevolucao()`, sobrescrito para tratar a regra de cada tipo de material.

Essas classes estão registradas nas páginas 3 e 4 do [PDF com o código e as capturas](../Biblioteca_Cultural_Resumo_e_Imagens.pdf#page=3).

### Acervo e armazenamento dos materiais

Na classe `Acervo`, utilizei um `ArrayList<ItemAcervo>` para guardar os materiais em memória. Assim, livros, mangás e HQs podem ser armazenados na mesma coleção.

O método `adicionar()` verifica se o ID já existe antes de inserir um novo material. Se encontrar outro registro com o mesmo identificador, retorna `false`. Caso contrário, adiciona o objeto e retorna `true`. Também implementei a listagem dos materiais e a busca pelo identificador. O método `listarTodos()` retorna uma nova lista contendo os itens, em vez de devolver diretamente a coleção interna.

A implementação inicial dessas operações pode ser conferida na página 4 do [PDF](../Biblioteca_Cultural_Resumo_e_Imagens.pdf#page=4). As capturas não mostram integralmente todos os métodos do CRUD, por isso o documento não comprova a conclusão de todas as operações previstas na issue #7.

### BibliotecaController

O `BibliotecaController` foi elaborado para intermediar a comunicação entre a interface e o acervo. Ele possui uma instância de `Acervo` e métodos de cadastro como `cadastrarLivro()` e `cadastrarMangaHQ()`.

No cadastro de livro, o controlador cria o objeto com os dados recebidos e chama `acervo.adicionar(livro)`. O retorno informa se o cadastro foi realizado ou se já existe um material com aquele ID. As capturas da página 5 mostram esse método e o início do cadastro de mangás e HQs.

[Registro do controlador no PDF](../Biblioteca_Cultural_Resumo_e_Imagens.pdf#page=5).

### Demonstração inicial no BlueJ

Para demonstrar a comunicação das classes, preparei uma versão inicial da interface com `BibliotecaView` e `Main`. A View utiliza `BorderPane`, campos de texto, seletores e uma `ListView` para mostrar os materiais. A classe `Main` cria o controlador, instancia a View e abre a janela JavaFX.

Na captura da página 2 do PDF, aparece o livro Dom Casmurro, de Machado de Assis, cadastrado com ID 1, ano 1899, ISBN de exemplo 123456789 e 256 páginas. Esse é um registro visual do cadastro e da apresentação do material na minha versão inicial.

A imagem também mostra a estrutura das classes no BlueJ. Os botões de atualizar, remover, calcular prazo e listar todos aparecem na interface, mas a captura não comprova isoladamente a execução de cada uma dessas operações.

[Captura da aplicação e da estrutura no BlueJ](../Biblioteca_Cultural_Resumo_e_Imagens.pdf#page=2).

### Commits e evidências da minha contribuição

| Commit | Contribuição registrada |
|---|---|
| [780d229](https://github.com/POO-EC-2026-2/grupo6/commit/780d2291c1c21cfe33220f76759e246083642397) | Upload do arquivo `package.bluej` na configuração inicial do projeto. |
| [66f7eb5](https://github.com/POO-EC-2026-2/grupo6/commit/66f7eb5054ab68144e05dc139fa6c0097a9d984c) | Upload do PDF com o resumo técnico, capturas das sete classes e demonstração da aplicação. |

O histórico consultado para este relatório contém dois commits de minha autoria. O segundo reúne as evidências de várias partes do desenvolvimento em um único documento, em vez de separar as classes em commits individuais.

**Documento principal da contribuição:** [Biblioteca_Cultural_Resumo_e_Imagens.pdf](../Biblioteca_Cultural_Resumo_e_Imagens.pdf).

## 3. Contribuições além da atribuição inicial

Além do trabalho com o modelo e o controlador, desenvolvi a interface inicial de demonstração que aparece no PDF. Essa interface serviu para apresentar a estrutura das classes e demonstrar o cadastro de um material, sem substituir o frontend desenvolvido pelo Marcos para a versão integrada do Theoria.

Também reuni as capturas do código e da aplicação em um único PDF, acompanhado de um resumo técnico das classes e de suas responsabilidades. Essa foi a forma que utilizei para disponibilizar o registro do meu trabalho no GitHub nesta etapa.

## 4. Considerações gerais

Minha contribuição nesta etapa se concentrou na estrutura inicial das entidades, na coleção de materiais e na comunicação entre o controlador e a interface de demonstração. O uso de uma classe abstrata e de subclasses permitiu representar diferentes categorias de obras sem repetir todos os atributos em cada classe.

A principal pendência da minha entrega foi a publicação dos arquivos Java originais. Eu estava temporariamente sem acesso ao meu computador no período de finalização do projeto, por isso disponibilizei o resumo e as capturas do código no PDF. Ainda será necessário publicar os fontes e comparar a minha implementação com a versão integrada.

Para viabilizar a entrega coletiva, o Marcos preparou uma implementação provisória do backend com assistência de IA, integrada à interface pelo [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18). Os 13 testes automatizados registrados no [relatório de QA](../docs/qa/REGISTRO_TESTES.md) correspondem a essa versão integrada e foram executados por Marcos. Eles não são apresentados aqui como testes executados por mim.

Na próxima etapa, ficam como propostas para minha participação a publicação e comparação dos arquivos originais, a revisão das validações e dos testes, a melhoria das regras de prazo e a implementação das operações efetivas de empréstimo e devolução em conjunto com os demais integrantes.
