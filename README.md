# Theoria — Sistema de Gerenciamento de Acervo e Biblioteca Cultural (Grupo 6)
---

## Seção 1 — Introdução

### 1.1. Contextualização e descrição do problema

O gerenciamento manual de acervos acadêmicos e literários, por meio de fichas ou planilhas, pode dificultar a organização e a consulta dos materiais. Entre os principais problemas estão:

1. **Organização do acervo:** dificuldade para manter atualizadas as informações de livros, mangás e histórias em quadrinhos (HQs).
2. **Localização dos materiais:** necessidade de consultar vários registros para encontrar determinada obra.
3. **Prazos de devolução:** dificuldade para consultar regras de devolução específicas de cada categoria.

### 1.2. Justificativa e motivação

A **Biblioteca Cultural** propõe uma aplicação desktop simples e intuitiva para auxiliar atendentes e bibliotecários no gerenciamento de materiais de leitura. O projeto permite aplicar os conceitos de Programação Orientada a Objetos em Java, com destaque para encapsulamento, abstração, herança, polimorfismo, `ArrayList` e arquitetura MVC.

### 1.3. Referências técnicas

- [Tutoriais do professor](https://github.com/poo-ee-2025-1/tutorials): exemplos de Java, JavaFX, MVC, Git e UML.
- [JavaFX](https://openjfx.io/): desenvolvimento da interface gráfica.
- [BlueJ](https://www.bluej.org/): ambiente de desenvolvimento e aprendizagem de POO.
- [PlantUML](https://plantuml.com/): elaboração dos diagramas do sistema.

---

## Seção 2 — Plano do Projeto

### 2.1. Objetivo geral

Desenvolver uma aplicação desktop em **Java e JavaFX** para gerenciar livros, mangás e HQs, utilizando armazenamento em memória com `ArrayList` e organização nos pacotes `model`, `controller` e `view`.

### 2.2. Objetivos específicos

1. **Cadastro de materiais:** registrar atributos comuns e específicos de livros, mangás e HQs (RF01).
2. **Consulta e pesquisa:** listar o acervo e localizar materiais por título ou ID (RF02 e RF03).
3. **Atualização e remoção:** editar informações e excluir registros existentes (RF04 e RF05).
4. **Polimorfismo:** calcular o prazo de devolução de acordo com a categoria do material (RF06).
5. **Interface e qualidade:** construir uma interface gráfica intuitiva, validar entradas e testar as operações do sistema.

### 2.3. Decisões técnicas, ambiente e interface em JavaFX

O projeto adota **JavaFX + ArrayList + MVC**, com desenvolvimento no **BlueJ** e controle de versões pelo Git e GitHub. A proposta inicial é construir a interface diretamente em Java, sem depender de FXML.

| Camada | Classes previstas | Responsabilidade |
| --- | --- | --- |
| Model | `ItemAcervo`, `Livro`, `MangaHQs`, `Acervo` | Dados, armazenamento e regras de negócio |
| Controller | `BibliotecaController` | Comunicação entre a interface e o modelo |
| View | `BibliotecaView` | Formulários, tabelas, botões e mensagens JavaFX |
| Inicialização | `Main` | Iniciar a aplicação |

Os materiais serão armazenados em memória durante a execução. O sistema não contará com banco de dados, autenticação ou histórico completo de empréstimos nesta versão. Os prazos de devolução e a estratégia de atribuição de IDs deverão ser alinhados pela equipe.

### 2.4. Melhorias futuras

Para a Etapa 2, estão previstas melhorias de usabilidade, refinamento visual e ampliação dos testes, considerando o feedback do professor. A persistência em arquivos ou banco de dados poderá ser avaliada futuramente, caso seja aprovada uma ampliação do escopo.

---

## Seção 3 — Divisão de Tarefas e Responsabilidades

| Integrante | GitHub | Cargo | Responsabilidades | Issues (Etapa 1) |
| --- | --- | --- | --- | --- |
| **Marcos Paulo Luiz de Queiroz** | [@marcoss-hash](https://github.com/marcoss-hash) | Líder e Frontend | Gestão do repositório, planejamento, `Main`, `BibliotecaView`, interface gráfica e integração | A cadastrar |
| **Uriel Fernandes dos Santos** | [@Uriel239274](https://github.com/Uriel239274) | Backend, Controller e QA/Testes | Classes do modelo, `Acervo`, CRUD, `BibliotecaController`, validações e testes | A cadastrar |
| **Rychard Gomes Coelho** | [@rychardgc](https://github.com/rychardgc) | Arquiteto de Software e Documentação | Requisitos, arquitetura MVC, diagramas UML, documentação e manual | A cadastrar |

### 3.1. Organização de entregas e commits previstos

O desenvolvimento será integrado de forma incremental, com commits descritivos e Pull Requests revisados. As entregas abaixo são metas de planejamento, não registros de commits já realizados. Os prazos intermediários são propostos para confirmação pela equipe; a entrega coletiva está prevista para 05/12/2026.

| Entrega / tarefa | Responsável | Commit previsto | Prazo proposto |
| --- | --- | --- | --- |
| Organização do README e Issues | Marcos | `docs: organiza planejamento da etapa 1` | 04/12 |
| Estrutura inicial do BlueJ | Marcos | `chore: inicializa projeto BlueJ` | 04/12 |
| Requisitos e arquitetura MVC | Rychard | `docs: organiza requisitos e arquitetura` | 04/12 |
| Modelagem UML e imagens | Rychard | `docs(uml): revisa modelagem inicial` | 04/12 |
| Hierarquia de materiais | Uriel | `feat(model): implementa ItemAcervo, Livro e MangaHQs` | 04/12 |
| Acervo e operações CRUD | Uriel | `feat(model): implementa CRUD com ArrayList` | 04/12 |
| Controlador MVC | Uriel | `feat(controller): implementa BibliotecaController` | 04/12 |
| Janela principal e identidade visual | Marcos | `feat(view): implementa interface principal` | 04/12 |
| Formulários, tabela e integração | Marcos / Uriel | `feat(view): integra operacoes do acervo` | 05/12 |
| Testes das funcionalidades | Uriel | `test: valida CRUD e prazos` | 05/12 |
| Manual e atualização dos diagramas | Rychard | `docs: atualiza manual e UML` | 05/12 |
| Revisão e entrega da main | Todos | `fix: corrige problemas identificados na integracao` (se necessário) | 05/12 |

As tarefas deverão ser cadastradas nas [Issues do Grupo 6](https://github.com/POO-EC-2026-2/grupo6/issues), atribuídas aos responsáveis e vinculadas aos respectivos Pull Requests. Após o cadastro, os números reais das Issues serão incluídos neste planejamento.

---

## Seção 4 — Modelagem Inicial (UML com PlantUML)

A modelagem inicial foi elaborada por Rychard e está disponível na branch de arquitetura. Os links abaixo apontam para a versão publicada da documentação; após a integração e organização dos arquivos em `docs/`, poderão ser substituídos por links relativos.

- [Documento de requisitos](https://github.com/POO-EC-2026-2/grupo6/blob/57edd423199c80b3475d237c9f9d9dfbc983f8a8/Requisitos.md)
- [Arquitetura do sistema](https://github.com/POO-EC-2026-2/grupo6/blob/57edd423199c80b3475d237c9f9d9dfbc983f8a8/Arquitetura%20do%20Sistema.md)
- [Diagrama de classes — código PlantUML](https://github.com/POO-EC-2026-2/grupo6/blob/57edd423199c80b3475d237c9f9d9dfbc983f8a8/startuml.txt)
- [Diagrama de casos de uso — código PlantUML](https://github.com/POO-EC-2026-2/grupo6/blob/57edd423199c80b3475d237c9f9d9dfbc983f8a8/casos%20de%20uso.puml)
- [Diagrama de sequência — código PlantUML](https://github.com/POO-EC-2026-2/grupo6/blob/57edd423199c80b3475d237c9f9d9dfbc983f8a8/sequencia.puml)

### 4.1. Diagrama de classes geral

Representação resumida em Mermaid da modelagem PlantUML de Rychard, para visualização direta no GitHub. O arquivo original contém as assinaturas completas dos métodos.

```mermaid
classDiagram
    direction TB
    class ItemAcervo {
        <<abstract>>
        -int id
        -String titulo
        -String autor
        -int anoPublicacao
        -boolean disponivel
        +calcularPrazoDevolucao() int
        +getId() int
        +getTitulo() String
        +getAutor() String
        +getAnoPublicacao() int
        +isDisponivel() boolean
    }
    class Livro {
        -String isbn
        -int numeroPaginas
        +calcularPrazoDevolucao() int
    }
    class MangaHQs {
        -int volume
        -String editora
        -String tipo
        +calcularPrazoDevolucao() int
    }
    class Acervo {
        -ArrayList~ItemAcervo~ itens
        +adicionarItem(ItemAcervo item) void
        +listarTodos() ArrayList~ItemAcervo~
        +buscarPorTitulo(String titulo) ArrayList~ItemAcervo~
        +buscarPorId(int id) ItemAcervo
        +atualizarItem(ItemAcervo item) boolean
        +removerItem(int id) boolean
    }
    class BibliotecaController {
        -Acervo acervo
        +cadastrarLivro(int id, String titulo, String autor, int ano, String isbn, int paginas) void
        +cadastrarMangaHQ(int id, String titulo, String autor, int ano, int volume, String editora, String tipo) void
        +consultarAcervo() ArrayList~ItemAcervo~
        +pesquisarMaterial(String termo) ArrayList~ItemAcervo~
        +atualizarMaterial(ItemAcervo item) boolean
        +removerMaterial(int id) boolean
        +calcularPrazo(int id) int
    }
    class BibliotecaView {
        -BibliotecaController controller
        +BibliotecaView(BibliotecaController controller)
        +iniciarTela(Stage stage) void
    }
    class Main {
        +main(String[] args)$ void
    }
    ItemAcervo <|-- Livro
    ItemAcervo <|-- MangaHQs
    Acervo "1" o-- "0..*" ItemAcervo : armazena
    BibliotecaController "1" --> "1" Acervo : gerencia
    BibliotecaView "1" --> "1" BibliotecaController : solicita operacoes
    Main ..> BibliotecaController : instancia
    Main ..> BibliotecaView : inicia
```

### 4.2. Diagrama de casos de uso

![Diagrama de casos de uso elaborado por Rychard](https://raw.githubusercontent.com/POO-EC-2026-2/grupo6/57edd423199c80b3475d237c9f9d9dfbc983f8a8/diagramas%20de%20casos%20de%20uso.jpg)

O ator principal é o atendente ou bibliotecário, responsável por cadastrar, consultar, pesquisar, atualizar, remover materiais e calcular prazos de devolução.

### 4.3. Diagrama de sequência — cadastro de material

![Diagrama de sequência elaborado por Rychard](https://raw.githubusercontent.com/POO-EC-2026-2/grupo6/57edd423199c80b3475d237c9f9d9dfbc983f8a8/diagrama%20de%20sequencia.jpg)

O usuário preenche o formulário na `BibliotecaView`, que chama o `BibliotecaController`. O controlador cria o material e solicita seu armazenamento no `Acervo`. A interface recebe o resultado e atualiza a tabela.

---

## Fluxo de Branches e Pull Requests

Cada integrante trabalha em sua branch. As contribuições serão revisadas antes da integração à `main`, preservando o histórico de desenvolvimento individual.

| Branch | Responsável | Área |
| --- | --- | --- |
| `main` | Equipe | Versão integrada e estável |
| `feat/frontend` | Marcos | Liderança, interface e integração |
| `Controller-e-QA/testes-da-Biblioteca-Cultural` | Uriel | Backend, Controller e QA |
| `arquitetura-de-software-e-documentaçao` | Rychard | Arquitetura, documentação e UML |

A entrega coletiva será realizada por meio do ZIP da branch `main`. Cada integrante deverá elaborar seu relatório individual em Markdown, referenciando os commits e demais contribuições efetivamente realizados.

---

> **Universidade Federal de Goiás (UFG) — Engenharia de Computação**  
> **Disciplina:** Programação Orientada a Objetos (POO) | **Docente:** Prof. Marcelo Akira Inuzuka  
> **Status:** Etapa 1 em desenvolvimento | **Entrega prevista:** 05/12/2026

