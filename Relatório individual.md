# Relatório Individual — Etapa 1

**Projeto:** Theoria — Biblioteca Cultural
**Disciplina:** Programação Orientada a Objetos (POO) — UFG
**Grupo:** Grupo 6
**Discente:** Rychard Gomes Coelho
**GitHub:** [rychardgc](https://github.com/rychardgc)
**Repositório:** https://github.com/POO-EC-2026-2/grupo6
**Branch de trabalho:** `arquitetura-de-software-e-documentaçao`
**Pull Request:** [PR #17](https://github.com/POO-EC-2026-2/grupo6/pull/17)
**Data:** 05/12/2026

---

## 1. Atribuição de Cargo e Tarefas
- **Cargo:** Arquiteto de Software e Documentação.
- **Tarefas atribuídas para a Etapa 1:**
  - **Issue #10 — Requisitos e Arquitetura:** Organizar e revisar os requisitos funcionais e não funcionais, a arquitetura MVC e as limitações atuais do sistema (armazenamento em memória via `ArrayList`, sem banco de dados e sem autenticação).
  - **Issue #11 — Diagramas UML:** Estruturar e revisar os diagramas de classes, casos de uso e sequência em PlantUML (`docs/uml/`), disponibilizando os arquivos `.puml` e suas imagens atualizadas conforme o código efetivamente implementado pela equipe.
  - **Issue #12 — Manual de Execução:** Elaborar o manual em Markdown (`docs/manual.md`) com requisitos de ambiente, clonagem, abertura no BlueJ, compilação e execução de `Main.java`, organização dos pacotes, uso das funcionalidades e limitações atuais.

---

## 2. Contribuição de Acordo com a Atribuição
- **Requisitos e Arquitetura (`docs/requisitos.md` e `docs/arquitetura.md`):** Revisão e organização da documentação referente às funcionalidades previstas (cadastro, consulta, pesquisa, atualização, remoção e cálculo de prazos de devolução), estruturação do padrão MVC e registro explícito das limitações atuais da Etapa 1 (persistência apenas em memória com `ArrayList`, ausência de banco de dados e ausência de autenticação).
- **Modelagem UML (`docs/uml/`):** Reorganização dos arquivos-fonte em PlantUML (`classes.puml`, `casos-de-uso.puml` e `sequencia.puml`) e imagens correspondentes (`docs/uml/imagens/`), alinhando a modelagem às classes efetivamente implementadas pelos integrantes responsáveis pelo Model/Controller (`ItemAcervo`, `Livro`, `MangaHQs`, `Acervo`, `BibliotecaController`) e pela View (`Main`, `EstiloVisual`, `BibliotecaView` e componentes de formulário).
- **Manual de Execução (`docs/manual.md`):** Redação do guia passo a passo para configuração, execução do projeto no BlueJ com Java/JavaFX e utilização das funcionalidades implementadas.

### Três Commits Mais Relevantes
1. **[`5c66149`](https://github.com/POO-EC-2026-2/grupo6/commit/5c66149)** — Documento de requisitos  
   *Descrição:* Elaboração e organização do documento de requisitos funcionais e não funcionais do sistema (Issue #10).
2. **[`4dc4955`](https://github.com/POO-EC-2026-2/grupo6/commit/4dc4955)** — Diagrama de classes inicial  
   *Descrição:* Estruturação inicial do diagrama de classes do projeto em UML (Issue #11).
3. **[`202fe9a`](https://github.com/POO-EC-2026-2/grupo6/commit/202fe9a)** — Arquitetura MVC  
   *Descrição:* Documentação da arquitetura MVC, divisão de camadas e limitações atuais do sistema (Issue #10).

### Outras Contribuições Relevantes (Commits)
- **[`fdbb495`](https://github.com/POO-EC-2026-2/grupo6/commit/fdbb495)** — PlantUML de casos de uso (`casos-de-uso.puml`).
- **[`4991725`](https://github.com/POO-EC-2026-2/grupo6/commit/4991725)** — PlantUML de sequência (`sequencia.puml`).
- **[`eb4cd1a`](https://github.com/POO-EC-2026-2/grupo6/commit/eb4cd1a)** — Imagem do diagrama de casos de uso.
- **[`57edd42`](https://github.com/POO-EC-2026-2/grupo6/commit/57edd42)** — Imagem do diagrama de sequência.

*(Todos os commits listados possuem autoria registrada como `rychardgc` no repositório do grupo.)*

---
## 3. Contribuição Além do Atribuído
- [Se você realizou alguma atividade real além da sua atribuição — por exemplo, revisão de PRs de colegas, apoio na organização das issues ou alinhamento de integração entre camadas — descreva aqui com o link real correspondente. Caso tenha atuado estritamente dentro do seu escopo atribuído, escreva: *Nesta etapa, as contribuições concentraram-se integralmente nas entregas previstas para o cargo de Arquiteto de Software e Documentação (Issues #10, #11 e #12).*]

---

## 4. Considerações Gerais
- A documentação arquitetural, os diagramas UML e o manual de execução foram estruturados de forma alinhada ao escopo real implementado pela equipe na Etapa 1, respeitando a divisão de responsabilidades entre Model/Controller e View.
- Como próximos passos para etapas futuras, destaca-se a evolução do sistema caso venham a ser incorporados mecanismos de persistência, novas validações e atualização contínua dos diagramas e capturas de tela conforme o amadurecimento da interface e das regras de negócio.
