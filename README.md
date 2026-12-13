# THEORIA — Biblioteca Cultural

**Grupo 6 · Universidade Federal de Goiás (UFG) · Engenharia de Computação**  
Programação Orientada a Objetos (POO) — Prof. Marcelo Akira Inuzuka  
**Etapa 2 · Dezembro de 2026**

![Java](https://img.shields.io/badge/Java-21-2C68B6) ![JavaFX](https://img.shields.io/badge/Interface-JavaFX-31AB6A) ![SQLite](https://img.shields.io/badge/Persist%C3%AAncia-SQLite-BB421C) ![MVC](https://img.shields.io/badge/Arquitetura-MVC%20%2B%20Service%20%2B%20Repository-546B59)

> **Seu universo literário.** Um sistema desktop para organizar livros, mangás e histórias em quadrinhos e acompanhar a circulação de um acervo cultural.

Na Etapa 1, construímos um catálogo em memória. Na Etapa 2, integramos a persistência SQLite, o cadastro de leitores, a circulação do acervo, a estante visual, o catálogo online e a personalização da interface.

**Acesso rápido:** [Etapa 1 — README preservado](README_ETAPA1.md) ([versão histórica no GitHub](https://github.com/POO-EC-2026-2/grupo6/blob/74362292bb25cfd4607dc4c4ae86eaf5b5745bc8/README.md)) · [Manual](docs/manual.md) · [Relatórios](#seção-5--relatórios-individuais) · [Testes](#validação-e-entrega) · [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38)

## Índice

- [Seção 1 — Introdução](#seção-1--introdução)
- [Seção 2 — Plano do projeto](#seção-2--plano-do-projeto)
- [Seção 3 — Divisão de tarefas e responsabilidades](#seção-3--divisão-de-tarefas-e-responsabilidades)
- [Seção 4 — Modelagem UML](#seção-4--modelagem-uml)
- [Seção 5 — Relatórios individuais](#seção-5--relatórios-individuais)
- [Seção 6 — Apresentação](#seção-6--apresentação)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Validação e entrega](#validação-e-entrega)
- [Como executar](#26-como-executar)

---

## Seção 1 — Introdução

### 1.1 Contextualização e problema

Controlar um acervo por fichas ou planilhas dificulta a consulta de materiais, a atualização da disponibilidade e o acompanhamento de empréstimos. Livros, mangás e HQs também possuem informações bibliográficas e prazos diferentes. O Theoria reúne essas operações em uma interface local para atendentes e bibliotecários.

### 1.2 Justificativa e motivação

O projeto aplica conceitos de POO a um problema concreto. A abstração dos materiais, a especialização por categoria, o cálculo polimórfico de prazos e a separação entre interface, regras de negócio e persistência permitem evoluir o sistema sem concentrar todas as responsabilidades em uma classe.

### 1.3 Referências técnicas

[Tutoriais de POO](https://github.com/poo-ee-2025-1/tutorials) · [JavaFX](https://openjfx.io/) · [BlueJ](https://www.bluej.org/) · [SQLite](https://www.sqlite.org/) · [ORMLite](https://ormlite.com/) · [SQLite JDBC](https://github.com/xerial/sqlite-jdbc) · [Gson](https://github.com/google/gson) · [Open Library](https://openlibrary.org/developers/api) · [PlantUML](https://plantuml.com/)

## Seção 2 — Plano do projeto

### 2.1 Objetivo geral

Desenvolver um sistema desktop em Java para gerenciar materiais, leitores e operações de circulação, com interface JavaFX, persistência SQLite e arquitetura modular.

### 2.2 Objetivos específicos e funcionalidades

| Área | Recursos implementados |
|---|---|
| Visão geral | Indicadores de materiais, leitores, empréstimos, atrasos e reservas; gráfico por categoria. |
| Meu acervo | Cadastro, consulta, pesquisa, filtros, ordenação, edição e inativação. |
| Estante | Cartões de materiais, detalhes bibliográficos e capas. |
| Cadastrar | Formulários por categoria, IDs automáticos, busca de obras e edições, capas locais e online. |
| Leitores | Cadastro, consulta, edição e inativação. |
| Empréstimos | Retirada, devolução, renovação e consulta de atrasos. |
| Reservas | Registro, cancelamento, fila e registros encerrados. |
| Histórico | Consulta de circulação por leitor ou material. |
| Configurações | Temas, preferências persistentes e controle de animações. |
| Sistema | Página Sobre e encerramento pelo ciclo de vida JavaFX. |

A Open Library permite pesquisar obras, edições e capas, priorizando português ou restringindo os resultados conforme a opção de idioma. Os dados externos devem ser conferidos antes de salvar.

### 2.3 Regras de negócio

As decisões aprovadas estão em [Contratos da Etapa 2](docs/CONTRATOS_APROVADOS_ETAPA2.md). A implementação e a validação são acompanhadas separadamente.

| Regra | Definição |
|---|---|
| Empréstimos simultâneos | Até quatro materiais por leitor. |
| Prazos | Livros: 14 dias; mangás e HQs: 7 dias. |
| Renovações | Até duas por empréstimo; bloqueadas em atraso ou quando houver reserva de outro leitor. |
| Reservas | Fila FIFO; estados aguardando, disponível, atendida e cancelada. |
| Histórico | Preservar registros de circulação e inativar materiais quando aplicável. |
| IDs | Gerados pela persistência e preservados na edição. |
| Capas | Arquivos em diretório gerenciado, referenciados no SQLite. |

### 2.4 Arquitetura e conceitos de POO

A classe `Main` compõe os repositórios, serviços e controllers, abre a interface JavaFX e gerencia o ciclo de vida da conexão. O projeto utiliza MVC com Service e Repository, sem FXML.

```mermaid
flowchart LR
    V[View / JavaFX] --> C[Controller]
    C --> S[Service]
    S --> R[Repository]
    R --> P[ORMLite / SQLite]
    S --> M[Model]
    R --> M
    S --> E[Catálogo externo e capas]
```

| Camada | Exemplos e responsabilidades |
|---|---|
| Model | `ItemAcervo`, `Livro`, `MangaHQs`, `Leitor`, `Emprestimo`, `Reserva`: domínio e estados. |
| View | `BibliotecaView`, `EstanteVisual`, `FormularioMaterial`, `TelaHistorico`: interface e interação. |
| Controller | `BibliotecaController`, `CatalogoController`, `LeitorController`, `CirculacaoController`: encaminhamento das operações. |
| Service | `AcervoService`, `LeitorService`, `EmprestimoService`, `ReservaService`, `CapaService`: regras e casos de uso. |
| Repository | `Repositorio`, `AcervoRepository` e implementações ORMLite: contratos e acesso aos dados. |
| Persistence | `ConexaoBanco`, `InicializadorBanco`, `GerenciadorTransacao`: inicialização, mapeamento e transações. |
| Exception / Tests | Exceções específicas e testes do comportamento do sistema. |

**POO na prática:** `ItemAcervo` é a abstração comum; `Livro` e `MangaHQs` especializam os dados e o prazo de devolução. Atributos encapsulados, interfaces e generics dos repositórios, exceções, listas Java e coleções observáveis apoiam a manutenção e a apresentação dos dados.

### 2.5 Tecnologias e dependências

| Tecnologia | Uso |
|---|---|
| Java 21 (referência), JavaFX e BlueJ | Desenvolvimento e execução desktop. |
| SQLite JDBC 3.55.0.0 | Conexão ao banco local. |
| ORMLite Core e JDBC 6.1 | Mapeamento objeto-relacional. |
| Gson 2.13.2 | Interpretação de JSON do catálogo externo. |
| PlantUML | Modelagem e documentação. |

As bibliotecas estão em [`BibliotecaCultural/+libs/`](BibliotecaCultural/+libs/). Não é necessário instalar um servidor de banco de dados.

### 2.6 Como executar

1. Clone o repositório ou baixe o ZIP da versão de entrega na `main` (após a consolidação do PR #38).
2. Abra a pasta **`BibliotecaCultural`** no BlueJ, não a raiz do repositório.
3. Confira o Java/JavaFX e as dependências em `+libs`.
4. Clique em **Compilar**. Na classe `Main`, selecione **Run JavaFX Application**, quando disponível.
5. Encerre pelo botão **Sair** ou pela janela.

```bash
git clone https://github.com/POO-EC-2026-2/grupo6.git
cd grupo6
```

O banco `dados/theoria.db` e o diretório `dados/capas/` são relativos ao ambiente de execução. Dados pessoais e arquivos compilados não devem ser versionados. A internet é necessária para a pesquisa externa, não para o gerenciamento local do acervo.

Consulte o [manual de execução e uso](docs/manual.md).

### 2.7 Limitações e evolução futura

O Theoria é uma aplicação local, sem autenticação multiusuário ou sincronização remota. O catálogo depende da qualidade e disponibilidade da Open Library. A existência de testes não garante cobertura integral ou ausência de defeitos. Acessibilidade, empacotamento independente do BlueJ e exportação de relatórios são possibilidades futuras.

## Seção 3 — Divisão de tarefas e responsabilidades

| Integrante | Papel | Contribuições e responsabilidades |
|---|---|---|
| Marcos Paulo Luiz de Queiroz — [@marcoss-hash](https://github.com/marcoss-hash) | Líder, frontend e integração | Interface, temas, estante, catálogo, capas, histórico visual, indicadores, GitHub e correções de integração. Assumiu também a coordenação da validação final e tarefas adicionais de QA. |
| Uriel Fernandes dos Santos — [@Uriel239274](https://github.com/Uriel239274) | Backend, controller e QA | Implementação inicial do domínio e CRUD; participação na integração do backend e publicação de evidências de QA da Etapa 2. |
| Rychard Gomes Coelho — [@rychardgc](https://github.com/rychardgc) | Arquitetura e documentação | Contratos, organização em camadas, serviços, regras de negócio, infraestrutura, testes, manual, matriz de rastreabilidade e UML. |

A divisão não implica autoria exclusiva de cada camada. Na Etapa 1, Marcos publicou uma implementação de contingência com assistência de IA e Uriel disponibilizou sua implementação inicial em [PDF](Biblioteca_Cultural_Resumo_e_Imagens.pdf). A Etapa 2 consolidou as contribuições e o backend persistente. O histórico de commits e os relatórios preservam a autoria; a execução adicional de QA é registrada em nome de quem a realiza.

### 3.1 Entregas e rastreabilidade

| Frente | Issues e PR |
|---|---|
| Frontend | [#21](https://github.com/POO-EC-2026-2/grupo6/issues/21), [#22](https://github.com/POO-EC-2026-2/grupo6/issues/22), [#23](https://github.com/POO-EC-2026-2/grupo6/issues/23), [#24](https://github.com/POO-EC-2026-2/grupo6/issues/24), [#35](https://github.com/POO-EC-2026-2/grupo6/issues/35) |
| Backend e QA | [#25](https://github.com/POO-EC-2026-2/grupo6/issues/25), [#26](https://github.com/POO-EC-2026-2/grupo6/issues/26), [#27](https://github.com/POO-EC-2026-2/grupo6/issues/27), [#28](https://github.com/POO-EC-2026-2/grupo6/issues/28), [#29](https://github.com/POO-EC-2026-2/grupo6/issues/29) |
| Arquitetura e documentação | [#30](https://github.com/POO-EC-2026-2/grupo6/issues/30), [#31](https://github.com/POO-EC-2026-2/grupo6/issues/31) |
| Integração e entrega | [#13](https://github.com/POO-EC-2026-2/grupo6/issues/13), [#32](https://github.com/POO-EC-2026-2/grupo6/issues/32), [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38) |

## Seção 4 — Modelagem UML

Os diagramas da Etapa 2 foram revisados por Rychard e exportados por Marcos. Representam a estrutura e os fluxos documentados; mudanças finais podem exigir atualizações.

| Diagrama | Fonte | Imagem |
|---|---|---|
| Classes | [PlantUML](docs/uml/01_classes.puml) | [PNG](docs/uml/imagens/01_classes.png) |
| Casos de uso | [PlantUML](docs/uml/02_casos_de_uso.puml) | [PNG](docs/uml/imagens/02_casos_de_uso.png) |
| Cadastro | [PlantUML](docs/uml/03_sequencia_cadastro.puml) | [PNG](docs/uml/imagens/03_sequencia_cadastro.png) |
| Empréstimo | [PlantUML](docs/uml/04_sequencia_emprestimo.puml) | [PNG](docs/uml/imagens/04_sequencia_emprestimo.png) |
| Renovação | [PlantUML](docs/uml/05_sequencia_renovacao.puml) | [PNG](docs/uml/imagens/05_sequencia_renovacao.png) |
| Reserva | [PlantUML](docs/uml/06_sequencia_reserva.puml) | [PNG](docs/uml/imagens/06_sequencia_reserva.png) |
| Capas | [PlantUML](docs/uml/07_sequencia_capas.puml) | [PNG](docs/uml/imagens/07_sequencia_capas.png) |
| Modelo de dados | [PlantUML](docs/uml/08_modelo_dados.puml) | [PNG](docs/uml/imagens/08_modelo_dados.png) |

### 4.1 Diagrama de classes

![Diagrama de classes](docs/uml/imagens/01_classes.png)

### 4.2 Casos de uso

![Casos de uso](docs/uml/imagens/02_casos_de_uso.png)

### 4.3 Diagramas de sequência e modelo de dados

<details>
<summary>Cadastro</summary>

![Cadastro](docs/uml/imagens/03_sequencia_cadastro.png)

</details>
<details>
<summary>Empréstimo</summary>

![Empréstimo](docs/uml/imagens/04_sequencia_emprestimo.png)

</details>
<details>
<summary>Renovação</summary>

![Renovação](docs/uml/imagens/05_sequencia_renovacao.png)

</details>
<details>
<summary>Reserva</summary>

![Reserva](docs/uml/imagens/06_sequencia_reserva.png)

</details>
<details>
<summary>Capas</summary>

![Capas](docs/uml/imagens/07_sequencia_capas.png)

</details>
<details>
<summary>Modelo de dados</summary>

![Modelo de dados](docs/uml/imagens/08_modelo_dados.png)

</details>

Documentos complementares: [UML](docs/uml/README.md) · [Arquitetura](docs/arquitetura.md) · [Requisitos](docs/requisitos.md) · [Matriz de rastreabilidade](docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md).

## Seção 5 — Relatórios individuais

| Integrante | Etapa 1 | Etapa 2 |
|---|---|---|
| Marcos Paulo Luiz de Queiroz | [Relatório individual](relatorios/RELATORIO_INDIVIDUAL_MARCOS.md) | [Relatório individual](relatorios/RELATORIO_INDIVIDUAL_MARCOS_ETAPA2.md) |
| Uriel Fernandes dos Santos | [Relatório individual](relatorios/RELATORIO_INDIVIDUAL_URIEL.md) | [Relatório individual — em revisão](relatorios/RELATORIO_INDIVIDUAL_URIEL_ETAPA2_.md) |
| Rychard Gomes Coelho | [Relatório individual](relatorios/RELATORIO_INDIVIDUAL_ETAPA1_RYCHARD.md) | [Relatório individual](relatorios/RELATORIO_INDIVIDUAL_ETAPA2_RYCHARD.md) |

Os relatórios registram as responsabilidades, contribuições, dificuldades e experiências individuais dos integrantes durante o desenvolvimento do Theoria.

As evidências complementares estão disponíveis no [diretório de validação da Etapa 2](docs/qa/evidencias/etapa2/).

## Seção 6 — Apresentação

A demonstração aborda a interface, a arquitetura, a persistência, a circulação e os resultados da validação. O link do vídeo da Etapa 2 será incluído após a gravação e disponibilização.

## Estrutura do repositório

```text
grupo6/
├── BibliotecaCultural/
│   ├── Main.java
│   ├── +libs/
│   ├── model/
│   ├── view/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── persistence/
│   ├── exception/
│   └── tests/
├── docs/
│   ├── arquitetura.md
│   ├── manual.md
│   ├── requisitos.md
│   ├── CONTRATOS_APROVADOS_ETAPA2.md
│   ├── qa/
│   └── uml/
├── relatorios/
├── scripts/
└── README.md
```

## Validação e entrega

### Testes prioritários

| Teste | Verificação |
|---|---|
| `TesteInicializacaoBanco` | Inicialização e tabelas. |
| `TesteIntegracao` | CRUD e persistência do acervo. |
| `TesteBibliotecaController` | Operações pela fachada. |
| `TesteIntegracaoFilaReservas` | Integração de empréstimos e FIFO. |
| `TesteRollbackTransacao` | Commit e rollback. |
| `TesteValidacoesReserva` | Regras de reservas. |
| `TesteIdiomasCatalogo` | Idiomas a partir de JSON local. |

A regressão de 12/12/2026 foi executada por Marcos: 166 fontes compiladas; na primeira rodada, 80/90 classes com saída zero; após as correções, **90/90 classes com saída zero** (87 locais e três de interpretação de JSON do catálogo). Isso não representa cobertura de código nem comprova disponibilidade da API externa.

Para reproduzir pelo CMD do Windows, na raiz do repositório, com o ambiente JavaFX configurado:

```cmd
set "QA=%TEMP%\theoria-qa-%RANDOM%-%RANDOM%"
scripts\compilar-qa.cmd "%QA%"
scripts\executar-qa-cmd.cmd "%QA%" -TodosLocais
scripts\executar-qa-cmd.cmd "%QA%" -Online
```

Consulte o [compilador](scripts/compilar-qa.cmd) e o [executor](scripts/executar-qa-cmd.cmd). O modo `-Online` separa três classes de catálogo que usam dados JSON de exemplo em `main`. A validação manual da interface, do acesso real à API, de capas e da versão exportada complementa os testes.

- [Registro de testes da Etapa 1](docs/qa/REGISTRO_TESTES.md)
- [Registro de validação da Etapa 2](docs/qa/REGISTRO_TESTES_ETAPA2.md)
- [Matriz de rastreabilidade](docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md)
- [Plano de testes](docs/qa/PLANO_TESTES_ETAPA2.md)
- [Limitações conhecidas](docs/qa/LIMITACOES_CONHECIDAS_ETAPA2.md)
- [Catálogo dos testes da Etapa 2](docs/qa/CATALOGO_TESTES_ETAPA2.md)

### Evidências de execução e da interface

**Regressão automatizada — Marcos:** [87 classes da suíte local e respectivos logs](docs/qa/evidencias/etapa2/lote-local/) · [3 classes de catálogo e respectivos logs](docs/qa/evidencias/etapa2/lote-catalogo/).

**Evidências visuais — Marcos:** [diretório completo](docs/qa/evidencias/etapa2/marcos/) · [48 capturas individuais](docs/qa/evidencias/etapa2/marcos/imagens/) · [painel de capturas](docs/qa/evidencias/etapa2/marcos/qa_contact_etapa2.png) · [índice das evidências](docs/qa/evidencias/etapa2/marcos/indice_evidencias.csv).

| Caderno de evidências | Arquivo |
|---|---|
| Interface inicial | [PDF](docs/qa/evidencias/etapa2/marcos/pdfs/01-interface-inicial.pdf) |
| Acervo, catálogo e capas | [PDF](docs/qa/evidencias/etapa2/marcos/pdfs/02-acervo-catalogo-capas.pdf) |
| Leitores e empréstimos | [PDF](docs/qa/evidencias/etapa2/marcos/pdfs/03-leitores-emprestimos.pdf) |
| Reservas e histórico | [PDF](docs/qa/evidencias/etapa2/marcos/pdfs/04-reservas-historico.pdf) |
| Temas e configurações | [PDF](docs/qa/evidencias/etapa2/marcos/pdfs/05-temas-configuracoes.pdf) |
| Evidências reunidas | [testes_etapa2.pdf](docs/qa/evidencias/etapa2/marcos/pdfs/testes_etapa2.pdf) |

**Evidências de QA — Uriel:** [relatório em PDF e diretório de evidências](docs/qa/evidencias/etapa2/uriel/), publicado no [commit 0baaf46](https://github.com/POO-EC-2026-2/grupo6/commit/0baaf462e8da32cdf476d9ec63043c7da349a248).

As capturas e os documentos complementam os logs de execução. A publicação dos arquivos não equivale à confirmação automática de todos os cenários manuais ou à validação de uma versão exportada da `main`.

### Fluxo de integração

A branch `feat/integracao-final` consolida frontend, backend, correções e a documentação de `docs/finalizacao-etapa2`. A versão de entrega será a `main` após revisão e merge do [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38). A entrega deve incluir código, dependências autorizadas, documentação, relatórios e os materiais de apresentação exigidos pela disciplina. A versão exportada deve ser conferida em uma pasta separada.

---

**THEORIA · Grupo 6 · Engenharia de Computação · UFG**
