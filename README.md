# Theoria — Sistema de Gerenciamento de Acervo e Biblioteca Cultural (Grupo 6)

**Universidade Federal de Goiás (UFG) — Engenharia de Computação**  
**Disciplina:** Programação Orientada a Objetos (POO)  
**Docente:** Prof. Marcelo Akira Inuzuka  
**Etapa 1 — 05/12/2026** · Java · JavaFX · BlueJ · MVC · ArrayList

O Theoria é uma aplicação desktop para organizar livros, mangás e histórias em quadrinhos. A versão integrada da Etapa 1 reúne o CRUD do acervo, pesquisa, filtros, cálculo de prazos por categoria e a identidade visual Forest Acrylic.

> Estado da versão: integração funcional e visual incorporada à `main` pelo [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18). O backend integrado é uma implementação de referência desenvolvida com assistência de IA por Marcos para viabilizar a entrega diante da indisponibilidade temporária dos arquivos originais de Uriel. A compatibilização com o código original fica pendente. A modelagem inicial e a documentação de Rychard foram integradas à `main` pelo [PR #17](https://github.com/POO-EC-2026-2/grupo6/pull/17). Os diagramas revisados abaixo representam o código integrado no PR #18.

## Índice

- [Introdução](#seção-1--introdução)
- [Plano do projeto](#seção-2--plano-do-projeto)
- [Divisão de tarefas](#seção-3--divisão-de-tarefas-e-responsabilidades)
- [Modelagem UML](#seção-4--modelagem-inicial-e-atualização-uml)
- [Manual de execução](docs/manual.md)
- [Registro de testes](docs/qa/REGISTRO_TESTES.md)
- [Relatórios individuais](relatorios/)

## Seção 1 — Introdução

### 1.1. Contextualização e descrição do problema

O gerenciamento manual de acervos por fichas ou planilhas pode dificultar a atualização de informações, a localização de obras e a consulta às regras de prazo de devolução. O Theoria propõe centralizar essas operações em uma interface gráfica local, simples e organizada.

### 1.2. Justificativa e motivação

O sistema é voltado a atendentes e bibliotecários. Seu desenvolvimento permite aplicar os conceitos de abstração, encapsulamento, herança, polimorfismo, coleções e separação de responsabilidades por meio da arquitetura MVC.

### 1.3. Referências técnicas

- [Tutoriais do professor](https://github.com/poo-ee-2025-1/tutorials)
- [JavaFX](https://openjfx.io/)
- [BlueJ](https://www.bluej.org/)
- [PlantUML](https://plantuml.com/)

## Seção 2 — Plano do Projeto

### 2.1. Objetivo geral

Desenvolver uma aplicação desktop em Java e JavaFX para gerenciar livros, mangás e HQs, com armazenamento em memória utilizando `ArrayList` e arquitetura MVC.

### 2.2. Objetivos específicos e funcionalidades da versão integrada

| Requisito | Funcionalidade implementada no código | Como utilizar |
|---|---|---|
| RF01 | Cadastro das três categorias; campos comuns e específicos, validação e prevenção de IDs duplicados | Cadastrar ou + Novo material |
| RF02 | Listagem de materiais em TableView, com contador e status | Meu acervo |
| RF03 | Pesquisa por título ou ID, filtro por categoria e ordenação | Barra de pesquisa e cabeçalhos da tabela |
| RF04 | Edição de título, autor, ano e campos específicos, preservando ID, categoria e disponibilidade | Selecionar um item e clicar em Editar |
| RF05 | Remoção com confirmação | Selecionar um item e clicar em Remover |
| RF06 | Cálculo polimórfico de prazo por categoria | Selecionar um item e clicar em Prazo de devolução |

A tela Visão geral apresenta indicadores calculados com os dados do acervo (total, livros e mangás/HQs). A interface também possui formulário dinâmico, feedback de operações e navegação entre páginas.

### 2.3. Decisões técnicas e arquitetura

| Camada | Classes | Responsabilidade |
|---|---|---|
| Model | `ItemAcervo`, `Livro`, `MangaHQs`, `Acervo` | Entidades, validações, coleção em memória e regras de prazo |
| Controller | `BibliotecaController` | Cadastro, consulta, pesquisa, atualização, remoção e cálculo de prazo |
| View | `BibliotecaView`, `FormularioMaterial`, `TabelaAcervo`, `EstiloVisual` | Interface JavaFX, formulários, filtros, feedback e identidade visual |
| Inicialização | `Main` | Instanciar o Controller e iniciar a View |
| Testes | `TesteIntegracao` | Verificar 13 cenários do backend de referência |

A interface é construída em JavaFX puro, sem FXML. `ItemAcervo` é uma classe abstrata; `Livro` e `MangaHQs` implementam o cálculo de prazo. O `Acervo` armazena objetos de ambos os tipos em `ArrayList<ItemAcervo>`. A tabela utiliza `ObservableList`, `FilteredList` e `SortedList` para apresentação e filtragem.

A identidade Forest Acrylic utiliza a paleta `#0C130F`, `#141C18`, `#202C24`, `#B9CAA7`, `#E8E9DC`, `#A3B3A0` e `#B18A59`, marca vetorial de quatro lombadas, tipografia Georgia nos títulos, superfícies translúcidas, gradientes, círculos decorativos estáticos, transições de página e microinterações nos botões. A cor `#563C3B` é reservada a erros.

### 2.4. Limitações e melhorias futuras

- Os registros são armazenados em RAM e são perdidos ao encerrar a aplicação. Não há banco de dados nem autenticação.
- O sistema consulta um prazo previsto, não registra empréstimos, leitores, renovações ou devoluções efetivas.
- Os prazos provisórios são 14 dias para livros e 7 dias para mangás/HQs, sem cálculo por extensão ou demanda.
- O status de disponibilidade existe no modelo, mas não há fluxo completo de gestão de empréstimos.
- A estante com capas, a movimentação contínua dos círculos e o seletor de temas não fazem parte da versão atual.
- O backend original de Uriel ainda deverá ser comparado com a implementação integrada.

**Etapa 2 (propostas sujeitas ao feedback do professor):** estante digital e detalhes de obras; temas alternativos; animações de fundo e opção de redução de movimento; gráficos e filtros avançados; empréstimos com `LocalDate`, leitores e renovação; política variável de prazos por extensão, categoria e demanda; avaliação de persistência em SQLite; ampliação dos testes e atualização da documentação.

### 2.5. Como executar e testar

1. Instalar o BlueJ com ambiente Java/JavaFX compatível e clonar ou baixar o repositório.
2. Abrir **a pasta `BibliotecaCultural`**, não a raiz `grupo6`, pelo BlueJ.
3. Compilar o projeto. Clicar com o botão direito sobre `Main` e selecionar **Run JavaFX Application** para abrir a interface. No BlueJ, não executar `Main.main(String[] args)` diretamente, pois o ambiente pode já estar utilizando a thread do JavaFX.
4. Cadastrar exemplos das três categorias, navegar até Meu acervo e verificar busca, filtro, edição, remoção e prazo.
5. Para testar o backend, abrir o pacote `tests` e executar `TesteIntegracao.main(String[] args)`. A classe contém 13 verificações e encerra com uma contagem de testes aprovados quando todas passam.

O resultado da execução local deve ser registrado com capturas reais e identificação da versão testada. O código dos testes está em [TesteIntegracao.java](BibliotecaCultural/tests/TesteIntegracao.java).

## Seção 3 — Divisão de Tarefas e Responsabilidades

| Integrante | GitHub | Cargo | Responsabilidades | Issues |
|---|---|---|---|---|
| Marcos Paulo Luiz de Queiroz | [@marcoss-hash](https://github.com/marcoss-hash) | Líder e Frontend | Planejamento, GitHub, estrutura BlueJ, identidade visual, interface, formulários, tabela e integração | [#2](https://github.com/POO-EC-2026-2/grupo6/issues/2), [#3](https://github.com/POO-EC-2026-2/grupo6/issues/3), [#4](https://github.com/POO-EC-2026-2/grupo6/issues/4), [#5](https://github.com/POO-EC-2026-2/grupo6/issues/5), [#13](https://github.com/POO-EC-2026-2/grupo6/issues/13) |
| Uriel Fernandes dos Santos | [@Uriel239274](https://github.com/Uriel239274) | Backend, Controller e QA | Modelagem das entidades, CRUD, controlador e testes | [#6](https://github.com/POO-EC-2026-2/grupo6/issues/6), [#7](https://github.com/POO-EC-2026-2/grupo6/issues/7), [#8](https://github.com/POO-EC-2026-2/grupo6/issues/8), [#9](https://github.com/POO-EC-2026-2/grupo6/issues/9) |
| Rychard Gomes Coelho | [@rychardgc](https://github.com/rychardgc) | Arquiteto e documentação | Requisitos, arquitetura, diagramas UML e manual | [#10](https://github.com/POO-EC-2026-2/grupo6/issues/10), [#11](https://github.com/POO-EC-2026-2/grupo6/issues/11), [#12](https://github.com/POO-EC-2026-2/grupo6/issues/12) |

A atribuição inicial é distinta da autoria efetiva. O backend integrado na Etapa 1 foi publicado por Marcos, com assistência de IA, como contingência. Uriel apresentou sua versão inicial em [PDF](Biblioteca_Cultural_Resumo_e_Imagens.pdf), mas os arquivos Java originais não estavam disponíveis na integração. Rychard publicou a documentação e os diagramas em sua branch, integrados à `main` pelo PR #17. A organização dos arquivos e a revisão complementar dos diagramas ficaram a cargo de Marcos.

### 3.1. Planejamento e entregas registradas

| Entrega | Responsável previsto | Prazo planejado | Evidência / situação |
|---|---|---|---|
| Planejamento e estrutura BlueJ | Marcos | 04/12 | [PR #1](https://github.com/POO-EC-2026-2/grupo6/pull/1), [PR #14](https://github.com/POO-EC-2026-2/grupo6/pull/14) |
| Identidade visual, navegação e formulário | Marcos | 05/12 | [PR #15](https://github.com/POO-EC-2026-2/grupo6/pull/15) |
| Tabela e filtros | Marcos | 05/12 | [PR #16](https://github.com/POO-EC-2026-2/grupo6/pull/16) |
| Model, CRUD, Controller e testes | Uriel | 05/12 | PDF de Uriel; implementação de contingência publicada por Marcos no [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18) |
| Integração e acabamento Forest Acrylic | Marcos / equipe | 05/12 | [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18) |
| Documentação, UML e manual | Rychard | 05/12 | [PR #17](https://github.com/POO-EC-2026-2/grupo6/pull/17); integrado à `main` |
| Revisão, relatórios e entrega | Todos | 05/12 | Conferir arquivos e resultados antes da submissão |

## Seção 4 — Modelagem Inicial e atualização UML

A modelagem inicial foi elaborada por Rychard Gomes Coelho. A revisão abaixo acompanha a implementação integrada no [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18), incluindo as classes de interface e os retornos atuais do Controller. Os fontes PlantUML e as imagens estão em [`docs/uml/`](docs/uml/). A revisão foi preparada com assistência de IA; os membros da equipe devem conferi-la antes da entrega.

| Diagrama | Fonte |
|---|---|
| Classes | [01 — Classes](docs/uml/01_classes.puml) |
| Casos de uso | [02 — Casos de uso](docs/uml/02_casos_de_uso.puml) |
| Sequência | [03 — Cadastro de livro](docs/uml/03_sequencia_cadastro.puml) |

### 4.1. Diagrama de classes geral

![Diagrama de classes](docs/uml/imagens/01_classes.png)

### 4.2. Diagrama de casos de uso

![Diagrama de casos de uso](docs/uml/imagens/02_casos_de_uso.png)

### 4.3. Diagrama de sequência — cadastro de livro

![Diagrama de sequência](docs/uml/imagens/03_sequencia_cadastro.png)

Os diagramas são resumidos: não listam todos os métodos auxiliares de interface. O cadastro usa o Controller e o Acervo; a edição cria uma entidade atualizada na View e a encaminha ao Controller. O cálculo de prazo não registra um empréstimo.

### 4.4. Modelagem original e documentos de referência

- [Requisitos](docs/requisitos.md)
- [Arquitetura](docs/arquitetura.md)
- [Diagrama de classes original](docs/uml/original/startuml.txt)
- [Casos de uso original](docs/uml/original/casos%20de%20uso.puml)
- [Sequência original](docs/uml/original/sequencia.puml)

## Estrutura do projeto

```text
grupo6/
├── BibliotecaCultural/     # projeto BlueJ
│   ├── Main.java
│   ├── model/
│   ├── controller/
│   ├── view/
│   └── tests/
├── docs/
│   ├── arquitetura.md
│   ├── requisitos.md
│   ├── manual.md
│   ├── uml/
│   │   ├── original/
│   │   └── imagens/
│   └── qa/
├── relatorios/
└── README.md
```

## Fluxo de branches e entrega

A versão de entrega é a `main`. O frontend foi desenvolvido na `feat/frontend`; a integração de contingência e o Forest Acrylic, na `test/integracao-mvc`; a documentação, na `arquitetura-de-software-e-documentaçao`; a reorganização final, na `docs/finalizacao-etapa1`; e a branch prevista para Uriel é `Controller-e-QA/testes-da-Biblioteca-Cultural`.

Os [relatórios individuais](relatorios/) devem descrever contribuições reais e incluir links para os commits disponíveis. A entrega coletiva será feita com o ZIP da versão final da `main`, após a revisão dos documentos e a conferência da execução.
