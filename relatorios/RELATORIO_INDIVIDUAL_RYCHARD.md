Relatório Individual — Etapas 1 e 2

Projeto: Theoria — Biblioteca Cultural
Disciplina: Programação Orientada a Objetos (POO) — UFG
Grupo: Grupo 6
Discente: Rychard Gomes Coelho
GitHub: rychardgc
Repositório: https://github.com/POO-EC-2026-2/grupo6
Etapas: 1 e 2
Cargo: Arquiteto de Software e Documentação

⸻

PARTE I — ETAPA 1

1. Atribuição de Cargo e Tarefas

* Cargo: Arquiteto de Software e Documentação.
* Tarefas atribuídas para a Etapa 1:
    * Issue #10 — Requisitos e Arquitetura: Organizar e revisar os requisitos funcionais e não funcionais, a arquitetura MVC e as limitações atuais do sistema (armazenamento em memória via ArrayList, sem banco de dados e sem autenticação).
    * Issue #11 — Diagramas UML: Estruturar e revisar os diagramas de classes, casos de uso e sequência em PlantUML (docs/uml/), disponibilizando os arquivos .puml e suas imagens atualizadas conforme o código efetivamente implementado pela equipe.
    * Issue #12 — Manual de Execução: Elaborar o manual em Markdown (docs/manual.md) com requisitos de ambiente, clonagem, abertura no BlueJ, compilação e execução de Main.java, organização dos pacotes, uso das funcionalidades e limitações atuais.

2. Contribuição de Acordo com a Atribuição

* Requisitos e Arquitetura (docs/requisitos.md e docs/arquitetura.md): Revisão e organização da documentação referente às funcionalidades previstas (cadastro, consulta, pesquisa, atualização, remoção e cálculo de prazos de devolução), estruturação do padrão MVC e registro explícito das limitações atuais da Etapa 1 (persistência apenas em memória com ArrayList, ausência de banco de dados e ausência de autenticação).
* Modelagem UML (docs/uml/): Reorganização dos arquivos-fonte em PlantUML (classes.puml, casos-de-uso.puml e sequencia.puml) e imagens correspondentes (docs/uml/imagens/), alinhando a modelagem às classes efetivamente implementadas pelos integrantes responsáveis pelo Model/Controller (ItemAcervo, Livro, MangaHQs, Acervo, BibliotecaController) e pela View (Main, EstiloVisual, BibliotecaView e componentes de formulário).
* Manual de Execução (docs/manual.md): Redação do guia passo a passo para configuração, execução do projeto no BlueJ com Java/JavaFX e utilização das funcionalidades implementadas.

Três Commits Mais Relevantes

1. 5c66149 — Documento de requisitos
    Descrição: Elaboração e organização do documento de requisitos funcionais e não funcionais do sistema (Issue #10).
2. 4dc4955 — Diagrama de classes inicial
    Descrição: Estruturação inicial do diagrama de classes do projeto em UML (Issue #11).
3. 202fe9a — Arquitetura MVC
    Descrição: Documentação da arquitetura MVC, divisão de camadas e limitações atuais do sistema (Issue #10).

Outras Contribuições Relevantes

* fdbb495 — PlantUML de casos de uso (casos-de-uso.puml).
* 4991725 — PlantUML de sequência (sequencia.puml).
* eb4cd1a — Imagem do diagrama de casos de uso.
* 57edd42 — Imagem do diagrama de sequência.
* 9245380 — Elaboração do manual de execução do Theoria (Issue #12).

(Os commits listados possuem autoria registrada como rychardgc no repositório do grupo.)

3. Contribuição Além do Atribuído

Nesta primeira etapa, concentrei minhas contribuições na elaboração dos requisitos, documentação da arquitetura MVC, modelagem UML e preparação do manual de execução. Também participei do alinhamento da documentação com as alterações realizadas durante a integração do sistema.

4. Considerações Gerais

* A documentação arquitetural, os diagramas UML e o manual de execução foram estruturados de forma alinhada ao escopo real implementado pela equipe na Etapa 1, respeitando a divisão de responsabilidades entre Model/Controller e View.
* Como próximos passos para etapas futuras, destacou-se a evolução do sistema caso viessem a ser incorporados mecanismos de persistência, novas validações e atualização contínua dos diagramas e capturas de tela conforme o amadurecimento da interface e das regras de negócio.

⸻

PARTE II — ETAPA 2

5. Atribuição e responsabilidade na Etapa 2

Na segunda etapa do projeto, continuei responsável pela arquitetura de software e pela documentação técnica do Theoria. O foco passou a ser a evolução da estrutura inicial da Etapa 1 para uma aplicação com gerenciamento de leitores, circulação de materiais, reservas e persistência em banco de dados.

Minhas principais responsabilidades foram:

* Revisar a arquitetura existente e adequá-la à evolução do sistema.
* Modelar e alinhar os componentes relacionados a leitores, empréstimos e reservas.
* Definir e revisar contratos entre controllers, services e repositories.
* Documentar as regras de negócio de circulação.
* Acompanhar a integração das alterações entre as partes do projeto.
* Atualizar os diagramas UML conforme as implementações disponíveis.
* Manter a matriz de rastreabilidade entre requisitos, regras, classes, métodos e testes.
* Atualizar a documentação arquitetural, os contratos técnicos e o manual de execução.

A divisão de trabalho do grupo permaneceu organizada em torno das responsabilidades de frontend e integração, backend e QA, e arquitetura e documentação, com necessidade de alinhamento entre os integrantes para as alterações que atravessavam essas áreas.

6. Evolução da arquitetura e dos contratos

Uma das principais atividades da Etapa 2 foi revisar a arquitetura que, na primeira entrega, estava concentrada no padrão MVC e no armazenamento em memória.

A evolução documentada passou a considerar as seguintes responsabilidades:

Camada	Responsabilidade
Model	Entidades do domínio e regras fundamentais.
View	Interface gráfica JavaFX.
Controller	Comunicação entre a interface e os serviços.
Service	Regras de negócio e coordenação das operações.
Repository	Contratos e implementação do acesso aos dados.
Persistence	Conexão SQLite, inicialização das tabelas e transações.

Também trabalhei na revisão dos contratos dos componentes, buscando manter coerência entre as assinaturas disponíveis, os construtores, as responsabilidades e os fluxos de integração.

A documentação passou a distinguir o que estava implementado, o que precisava de integração e o que ainda dependia de validação. Essa distinção foi importante para evitar que uma proposta arquitetural ou a existência de uma classe fosse tratada automaticamente como funcionalidade validada.

Principais documentos produzidos ou atualizados

* docs/arquitetura.md
* docs/CONTRATOS_APROVADOS_ETAPA2.md
* docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md

Esses documentos foram revisados para refletir a arquitetura com MVC, Services, Repositories, persistência SQLite/ORMLite, transações e integração com os componentes de circulação e capas.

7. Regras de negócio e modelagem do domínio

Participei da definição e documentação das regras de circulação, procurando manter os contratos e os diagramas coerentes com as decisões aprovadas pelo grupo.

As principais regras registradas foram:

Regra	Definição
Limite de empréstimos	Até 4 empréstimos simultâneos por leitor.
Prazo de livros	14 dias.
Prazo de mangás e HQs	7 dias.
Renovações	Até 2 por empréstimo.
Renovação de atrasados	Bloqueada.
Reserva de outro leitor	Pode impedir a renovação e restringir o empréstimo.
Fila de reservas	FIFO, por ordem de solicitação.
Histórico	Preservado por meio da inativação quando aplicável.

Também acompanhei a modelagem dos relacionamentos entre Leitor, ItemAcervo, Emprestimo e Reserva, considerando os estados e as relações necessárias para o histórico da biblioteca.

8. Participação na implementação e no refinamento técnico

Além da responsabilidade arquitetural e documental, meu histórico de contribuições na branch refactor/contratos-etapa2 registra alterações em componentes da implementação e em testes automatizados.

As atividades registradas incluem:

* Refinamento de AcervoService, LeitorService e EmprestimoService.
* Ajustes em LeitorRepositoryORMLite.
* Revisões em Main e na composição dos controllers e serviços.
* Alterações em CapaService e ArmazenadorCapas.
* Ajustes em componentes da interface relacionados à estante, detalhes dos materiais e gerenciamento de capas.
* Desenvolvimento e ampliação de testes relacionados a validações, transações, preservação de histórico, atualização de materiais, leitores e reservas.

Entre os cenários contemplados nos testes que desenvolvi ou ampliei estão:

* Validação de cadastro e atualização de materiais.
* Preservação da disponibilidade e da fila FIFO durante atualizações.
* Preservação de histórico de empréstimos e reservas na inativação.
* Normalização e unicidade de e-mails de leitores.
* Bloqueio de operações para leitores inativos.
* Rollback em operações que falham.
* Validações de consultas e operações de reserva.
* Verificação de construtores e integração entre controllers e services.

Essas contribuições estão registradas no histórico de commits do repositório. A autoria dos commits comprova as alterações realizadas, mas não substitui o registro de execução e aprovação dos testes pela equipe de QA.

9. Modelagem UML e documentação técnica

Na Etapa 2, a documentação UML precisou acompanhar uma arquitetura mais ampla que a da primeira entrega.

Revisei os arquivos PlantUML existentes e atualizei os diagramas para representar os componentes e fluxos da versão evoluída do sistema.

Arquivo	Conteúdo
01_classes.puml	Diagrama de classes e relações arquiteturais.
02_casos_de_uso.puml	Casos de uso do sistema e ator externo.
03_sequencia_cadastro.puml	Fluxo de cadastro de material.
04_sequencia_emprestimo.puml	Fluxo de realização de empréstimo.
05_sequencia_renovacao.puml	Fluxo de renovação.
06_sequencia_reserva.puml	Fluxo de criação e atualização de reservas.
07_sequencia_capas.puml	Gerenciamento e pesquisa de capas.
08_modelo_dados.puml	Modelo conceitual e físico dos dados.

Também atualizei docs/uml/README.md, organizando o índice dos diagramas, a estrutura dos arquivos e as instruções de manutenção e exportação.

A modelagem foi alinhada aos fluxos encontrados na implementação, incluindo persistência, transações, estados de reserva, atualização da disponibilidade e armazenamento de capas.

A exportação e a conferência visual final das imagens dos diagramas permanecem como atividade separada da atualização dos arquivos-fonte PlantUML.

10. Atualização do manual de execução

Também atualizei docs/manual.md para substituir as instruções que ainda descreviam a versão inicial da Etapa 1.

O manual da Etapa 2 passou a contemplar:

* Requisitos de ambiente e bibliotecas externas.
* Abertura e execução pelo BlueJ.
* Inicialização da aplicação JavaFX.
* Configuração e armazenamento local do SQLite.
* Organização arquitetural dos pacotes.
* Cadastro e consulta de materiais.
* Gerenciamento de leitores.
* Registro e acompanhamento de empréstimos.
* Devoluções e renovações.
* Reservas e organização FIFO.
* Gerenciamento de capas locais e pesquisa online.
* Cuidados com os dados e resolução de problemas comuns.

O objetivo foi permitir que alguém que não participou do desenvolvimento consiga compreender a finalidade do sistema e os procedimentos básicos de execução e utilização.

11. Principais registros de commits da Etapa 2

Os registros abaixo foram selecionados do histórico do repositório e representam diferentes frentes de contribuição.

Implementação e testes

Commit	Contribuição registrada
8332b14	Criação de testes de validação do AcervoService.
959eec6	Atualização do AcervoService.
7f5793e	Criação de testes de validação do LeitorService.
9c8d46b	Atualização do repositório ORMLite de leitores.
e5ad6f5	Criação de teste de transação para cadastro de material.
b3a478a	Atualização do CapaService.
94bb623	Ajuste na inicialização e no fluxo de inativação de leitores.

Arquitetura e documentação

Commit	Contribuição registrada
80b291e	Atualização da matriz de rastreabilidade da Etapa 2.
a7cbf9e	Atualização da documentação arquitetural.
36b90dc	Atualização dos contratos técnicos aprovados.
e907228	Atualização do diagrama de classes.
f24dd75	Atualização dos casos de uso.
7bb5314	Atualização da sequência de empréstimo.
0ab9816	Atualização da sequência de renovação.
6b565fd	Atualização da sequência de reserva.
adf4460	Atualização da sequência de gerenciamento de capas.
c1361bb	Atualização do modelo de dados.
5348c0f	Atualização do índice e apresentação da documentação UML.
a3bbb5e	Atualização do manual de execução e uso.

Os commits acima são exemplos representativos, não uma relação exaustiva de todas as alterações realizadas.

12. Organização das branches e integração

Durante a Etapa 2, utilizei branches específicas para separar as atividades de arquitetura, contratos e documentação.

A branch refactor/contratos-etapa2 concentrou alterações relacionadas ao refinamento técnico e aos contratos. Essa linha de trabalho foi incorporada à branch de integração feat/integracao-final.

Posteriormente, foi utilizada a branch docs/finalizacao-etapa2, criada a partir da versão integrada, para concentrar a atualização da documentação acadêmica e técnica.

Essa organização permitiu manter as alterações documentais separadas da branch principal e preparar a revisão da documentação sem misturar as atividades de integração final.

13. Limitações e pendências de validação

Ao final do trabalho documental da Etapa 2, algumas atividades ainda dependiam de confirmação ou execução pela equipe:

* Confirmação da execução e dos resultados dos testes pela responsabilidade de QA.
* Conferência visual e exportação final dos diagramas PlantUML.
* Revisão visual dos componentes integrados do frontend.
* Confirmação da integração final dos fluxos de pesquisa e seleção de capas.
* Revisão das issues e dos critérios de aceite ainda pendentes.
* Revisão final da documentação após a conclusão da integração.

Por esse motivo, não considero uma funcionalidade validada apenas por estar documentada ou possuir implementação registrada. A matriz de rastreabilidade deve continuar refletindo o estado real da validação.

14. Considerações finais

Na Etapa 2, minha atuação evoluiu da documentação da arquitetura MVC inicial para o acompanhamento de uma arquitetura em camadas mais completa, com serviços, repositórios, persistência, transações e regras de circulação.

Além da documentação, participei de alterações na implementação e na criação de testes automatizados, especialmente em cenários de validação, preservação de dados, transações e integração entre componentes.

Uma parte importante do trabalho foi manter a coerência entre o que estava definido nos contratos, o que aparecia nos diagramas e o que realmente existia no código. Isso exigiu revisar os documentos à medida que a implementação evoluía e registrar explicitamente as pendências que ainda precisavam de confirmação.

A experiência reforçou a importância da arquitetura como referência para a integração do grupo, e da documentação como instrumento de comunicação entre os integrantes e de manutenção do software.

⸻

Theoria — Biblioteca Cultural
Grupo 6 — Universidade Federal de Goiás
Engenharia de Computação — Programação Orientada a Objetos
