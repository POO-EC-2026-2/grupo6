RELATÓRIO INDIVIDUAL — ETAPA 2

Projeto: Theoria — Biblioteca Cultural
Disciplina: Programação Orientada a Objetos (POO) — UFG
Grupo: Grupo 6
Discente: Rychard Gomes Coelho
GitHub: rychardgc
Cargo: Arquiteto de Software e Documentação

⸻

1. Atribuição e responsabilidades

Na segunda etapa do projeto THEORIA, continuei atuando como responsável pela arquitetura de software e documentação técnica. Minha participação esteve voltada à evolução da estrutura inicial do sistema, acompanhando a ampliação das funcionalidades e a integração dos novos componentes.

As principais responsabilidades assumidas foram:

* Revisar e atualizar a arquitetura do sistema.
* Definir e revisar contratos entre controllers, services e repositories.
* Documentar as regras de negócio relacionadas a leitores, empréstimos e reservas.
* Atualizar os diagramas UML de acordo com a implementação.
* Manter a matriz de rastreabilidade entre requisitos, regras de negócio, classes, métodos e testes.
* Atualizar a documentação técnica e o manual de execução.
* Acompanhar a integração das alterações e identificar divergências entre documentação e implementação.

2. Evolução da arquitetura de software

Uma das principais atividades da Etapa 2 foi acompanhar a evolução da arquitetura inicial, baseada no padrão MVC e no armazenamento em memória, para uma estrutura mais completa, com persistência em banco de dados e separação de responsabilidades.

A arquitetura passou a contemplar as seguintes camadas:

Camada	Responsabilidade
Model	Representação das entidades e regras fundamentais do domínio.
View	Interface gráfica desenvolvida com JavaFX.
Controller	Comunicação entre a interface e os serviços.
Service	Implementação e coordenação das regras de negócio.
Repository	Contratos e operações de acesso aos dados.
Persistence	Conexão SQLite, inicialização das tabelas e gerenciamento de transações.

Trabalhei na documentação dessa organização e na revisão da coerência entre as responsabilidades de cada camada.

Também acompanhei a utilização de SQLite e ORMLite para persistência, considerando a necessidade de manter os dados dos leitores, materiais, empréstimos e reservas após o encerramento da aplicação.

Documento principal: docs/arquitetura.md.

3. Contratos técnicos e integração

Participei da revisão dos contratos técnicos da Etapa 2, buscando manter consistência entre os construtores, assinaturas de métodos, dependências e responsabilidades dos componentes.

Essa atividade envolveu a análise das relações entre controllers, services e repositories, especialmente nos fluxos de cadastro, atualização, inativação, empréstimo, devolução, renovação e reserva.

Também acompanhei a integração dos serviços com os repositórios e a infraestrutura de persistência, considerando o compartilhamento da conexão com o banco de dados e o gerenciamento transacional das operações.

O trabalho foi documentado em:

* docs/CONTRATOS_APROVADOS_ETAPA2.md
* docs/arquitetura.md

4. Regras de negócio e modelagem do domínio

Participei da definição, revisão e documentação das regras de negócio relacionadas à circulação de materiais.

As principais decisões aprovadas pelo grupo foram:

Regra	Definição
Empréstimos simultâneos	Limite de quatro empréstimos por leitor.
Prazo de livros	14 dias.
Prazo de mangás e HQs	7 dias.
Renovações	Até duas por empréstimo.
Empréstimo atrasado	Não permite renovação.
Reserva de outro leitor	Pode impedir a renovação.
Fila de reservas	Organização FIFO, pela ordem de solicitação.
Preservação de histórico	Materiais e leitores com histórico devem ser inativados, evitando a exclusão dos registros históricos.

Também acompanhei a modelagem dos relacionamentos entre Leitor, ItemAcervo, Emprestimo e Reserva, considerando os estados das operações e a preservação dos vínculos históricos.

5. Participação na implementação e nos testes

Além das atividades de arquitetura e documentação, meu histórico de contribuições na branch refactor/contratos-etapa2 registra alterações em componentes da implementação e em testes automatizados.

Entre as atividades registradas estão:

* Refinamento de AcervoService, LeitorService e EmprestimoService.
* Ajustes em LeitorRepositoryORMLite.
* Revisões na inicialização da aplicação e na composição de controllers e serviços.
* Alterações em CapaService e ArmazenadorCapas.
* Ajustes em componentes relacionados à estante visual, detalhes dos materiais e gerenciamento de capas.
* Desenvolvimento e ampliação de testes automatizados relacionados às regras de negócio, transações e preservação de histórico.

Entre os cenários contemplados nos testes desenvolvidos ou ampliados estão:

* Validação de cadastro e atualização de materiais.
* Preservação da disponibilidade e da fila FIFO durante atualizações.
* Preservação do histórico de empréstimos e reservas na inativação.
* Normalização e unicidade de e-mails de leitores.
* Bloqueio de operações para leitores inativos.
* Rollback em operações que falham.
* Validações de consultas e operações de reserva.
* Verificação de construtores e integração entre controllers e services.

Essas contribuições estão registradas no histórico de commits do repositório.

A execução consolidada das 90 classes de testes foi conduzida e registrada por Marcos na etapa de QA. Na segunda rodada, o registro oficial documentou 166 fontes Java compiladas, 87 processos do lote local e três do lote de catálogo com código de saída zero. Esses resultados devem ser interpretados conforme as ressalvas do registro oficial, pois código de saída zero, isoladamente, não comprova todas as asserções nem substitui a validação funcional completa.

6. Modelagem UML

Na Etapa 2, atualizei e ampliei a documentação UML para acompanhar a evolução da arquitetura e das funcionalidades do sistema.

Os diagramas passaram a representar não apenas as entidades principais, mas também os fluxos de circulação, persistência, reservas, renovação e gerenciamento de capas.

Os oito arquivos PlantUML organizados foram:

Arquivo	Conteúdo
01_classes.puml	Classes e relacionamentos arquiteturais.
02_casos_de_uso.puml	Casos de uso e atores do sistema.
03_sequencia_cadastro.puml	Fluxo de cadastro de material.
04_sequencia_emprestimo.puml	Fluxo de realização de empréstimo.
05_sequencia_renovacao.puml	Fluxo de renovação.
06_sequencia_reserva.puml	Fluxo de criação e atualização de reservas.
07_sequencia_capas.puml	Pesquisa e gerenciamento de capas.
08_modelo_dados.puml	Modelo de dados e relacionamentos.

Também atualizei docs/uml/README.md, organizando o índice dos diagramas e as instruções para manutenção e exportação.

A atualização buscou manter os diagramas coerentes com os componentes efetivamente implementados. A conferência visual final das imagens deve ser considerada uma validação independente da atualização dos arquivos-fonte.

7. Documentação de qualidade e rastreabilidade

Outra frente importante foi a organização da documentação de QA e rastreabilidade.

Trabalhei na estruturação e revisão dos seguintes documentos:

* docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md
* docs/qa/PLANO_TESTES_ETAPA2.md
* docs/qa/CATALOGO_TESTES_ETAPA2.md
* docs/qa/LIMITACOES_CONHECIDAS_ETAPA2.md

A matriz relaciona requisitos funcionais e não funcionais às regras de negócio, componentes e evidências de validação.

O catálogo organiza as 90 classes de teste por grupos funcionais, facilitando a identificação da cobertura existente.

Também foram documentadas limitações conhecidas, como a ausência de migração automática de esquemas antigos do SQLite e a possibilidade de permanência de arquivos de capas órfãos caso a exclusão de um arquivo antigo falhe.

A documentação foi organizada para distinguir funcionalidades implementadas, testes registrados e atividades que ainda dependem de validação específica.

8. Atualização do manual de execução

Atualizei docs/manual.md para refletir a versão evoluída do THEORIA, substituindo as orientações que descreviam exclusivamente a estrutura inicial da Etapa 1.

O manual passou a contemplar:

* Requisitos de ambiente e bibliotecas.
* Abertura e execução pelo BlueJ.
* Inicialização da aplicação JavaFX.
* Persistência local com SQLite.
* Organização das camadas e dos pacotes.
* Cadastro e consulta de materiais.
* Gerenciamento de leitores.
* Empréstimos, devoluções e renovações.
* Reservas e organização FIFO.
* Gerenciamento de capas e pesquisa no catálogo externo.
* Cuidados com os dados e resolução de problemas comuns.
* Limitações conhecidas da versão entregue.

O objetivo foi oferecer um guia atualizado para execução e utilização do sistema, inclusive para pessoas que não participaram diretamente do desenvolvimento.

9. Organização das branches e integração

Durante a Etapa 2, utilizei branches específicas para organizar as atividades de arquitetura, contratos e documentação.

A branch refactor/contratos-etapa2 concentrou alterações relacionadas ao refinamento técnico e aos contratos, sendo posteriormente incorporada à branch feat/integracao-final.

Depois, a branch docs/finalizacao-etapa2 foi utilizada para organizar a atualização da documentação técnica e acadêmica.

Também foi criada a branch docs/auditoria-final-qa para concentrar atividades de auditoria técnica e documentação final.

Essa organização contribuiu para separar as atividades de desenvolvimento, integração e documentação, facilitando a revisão das alterações antes da conclusão da entrega.

10. Principais registros de commits

Os commits abaixo representam exemplos relevantes de contribuições registradas no histórico da Etapa 2.

Implementação e testes

Commit	Contribuição
8332b14	Testes de validação do AcervoService.
959eec6	Atualização do AcervoService.
7f5793e	Testes de validação do LeitorService.
9c8d46b	Atualização do repositório ORMLite de leitores.
e5ad6f5	Teste de transação para cadastro de material.
b3a478a	Atualização do CapaService.
94bb623	Ajustes na inicialização e no fluxo de inativação de leitores.

Arquitetura e documentação

Commit	Contribuição
80b291e	Atualização da matriz de rastreabilidade.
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

Os registros apresentados são representativos e não correspondem à totalidade das alterações realizadas.

11. Considerações finais

Na segunda etapa do THEORIA, minha atuação evoluiu da documentação da arquitetura MVC inicial para o acompanhamento de uma arquitetura mais completa, com serviços, repositórios, persistência, transações e regras de circulação.

Além das atividades de documentação, participei de alterações na implementação e no desenvolvimento de testes automatizados, especialmente em cenários de validação, preservação de dados, transações e integração entre componentes.

Uma parte fundamental do trabalho foi manter a coerência entre os contratos técnicos, os diagramas UML, as regras de negócio e a implementação efetiva.

A experiência reforçou a importância da arquitetura como referência para a integração do grupo e da documentação como instrumento de comunicação, rastreabilidade e manutenção do software.

⸻

Theoria — Biblioteca Cultural
Grupo 6 — Universidade Federal de Goiás
Engenharia de Computação — Programação Orientada a Objetos
