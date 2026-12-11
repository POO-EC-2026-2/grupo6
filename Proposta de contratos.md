PROPOSTA DE CONTRATOS — ETAPA 2

Theoria — Sistema de Gerenciamento de Biblioteca Cultural

Projeto: Theoria
Grupo: 6 — Engenharia de Computação
Disciplina: Programação Orientada a Objetos
Etapa: 2
Responsável pela documentação arquitetural: Rychard Gomes Coelho
Status: Proposta para análise e aprovação do grupo.

⸻

1. INTRODUÇÃO

Este documento apresenta a proposta de evolução arquitetural do sistema Theoria — Sistema de Gerenciamento de Biblioteca Cultural, desenvolvido pelo Grupo 6.

A Etapa 2 tem como objetivo ampliar a estrutura existente, organizando melhor as responsabilidades do sistema e preparando sua evolução para o gerenciamento de leitores, empréstimos e reservas.

A proposta considera a arquitetura já desenvolvida na Etapa 1, preservando a estrutura MVC e introduzindo as camadas Service e Repository.

Também são consideradas as atualizações recentes da interface gráfica, que incluem painel de visão geral, estante interativa, filtros de pesquisa e visualização detalhada dos materiais.

As alterações descritas neste documento representam uma proposta arquitetural. Sua implementação dependerá da análise e aprovação dos integrantes do grupo.

2. ANÁLISE DA ARQUITETURA ATUAL

Na primeira etapa, o sistema foi desenvolvido utilizando Java e JavaFX, com separação entre as responsabilidades de interface, controle e modelo.

A estrutura atual apresenta os seguintes componentes principais:

2.1 Model

Responsável pela representação dos materiais da biblioteca e suas características.

Classes existentes:

* ItemAcervo.java
* Acervo.java
* Livro.java
* MangaHQs.java

A classe ItemAcervo representa a estrutura comum dos materiais, enquanto Livro e MangaHQs especializam suas características.

A classe Acervo é responsável pelo gerenciamento dos materiais cadastrados.

2.2 Controller

A classe BibliotecaController realiza a comunicação entre a interface e o modelo.

Entre suas responsabilidades atuais estão:

* Cadastrar livros.
* Cadastrar mangás e histórias em quadrinhos.
* Consultar os materiais do acervo.
* Pesquisar materiais.
* Atualizar materiais.
* Remover materiais.
* Consultar o prazo previsto de devolução.

2.3 View

A interface gráfica utiliza JavaFX para permitir a interação dos usuários com o sistema.

Além das telas já existentes, foram incorporadas novas classes à interface:

* BibliotecaView.java
* PainelVisaoGeral.java
* EstanteVisual.java
* CardMaterial.java
* DetalhesMaterial.java
* TabelaAcervo.java
* FormularioMaterial.java
* EstiloVisual.java

As novas funcionalidades incluem indicadores do acervo, gráfico de categorias, estante visual, filtros, ordenação e apresentação detalhada dos materiais.

2.4 Limitações identificadas

A arquitetura atual ainda concentra parte das responsabilidades de gerenciamento diretamente no Controller e no Acervo.

Também não existem, na estrutura integrada analisada, classes específicas para leitores, empréstimos e reservas, nem camadas dedicadas de serviços e repositórios.

Por esse motivo, propõe-se a evolução da arquitetura sem eliminar as funcionalidades já existentes.

3. OBJETIVO DA NOVA ARQUITETURA

A proposta é organizar o sistema em cinco responsabilidades principais:

1. View: apresentar informações e receber interações dos usuários.
2. Controller: receber as solicitações da interface e encaminhá-las aos serviços.
3. Service: concentrar as regras de negócio.
4. Repository: definir as operações de armazenamento e recuperação dos dados.
5. Model: representar as entidades e seus relacionamentos.

Essa separação busca facilitar a manutenção, os testes, a organização do código e a evolução futura do sistema.

4. PROPOSTA DE ENTIDADES

4.1 Classe Leitor

A classe Leitor representará as pessoas cadastradas que poderão utilizar os serviços da biblioteca.

Atributos propostos:

* id: identificador do leitor.
* nome: nome completo.
* documento: documento de identificação.
* email: endereço eletrônico.
* telefone: contato.
* ativo: indica se o cadastro está ativo.

Responsabilidades propostas:

* Armazenar os dados cadastrais.
* Permitir identificação do leitor.
* Disponibilizar informações necessárias ao processo de empréstimo e reserva.

4.2 Classe Emprestimo

A classe Emprestimo representará o registro de retirada de um material por um leitor.

Atributos propostos:

* id: identificador do empréstimo.
* leitor: leitor responsável.
* itemAcervo: material emprestado.
* dataEmprestimo: data de realização do empréstimo.
* dataPrevistaDevolucao: prazo previsto para devolução.
* dataDevolucao: data efetiva da devolução.
* quantidadeRenovacoes: quantidade de renovações realizadas.
* status: situação atual do empréstimo.

Responsabilidades propostas:

* Registrar os dados do empréstimo.
* Controlar as datas de retirada e devolução.
* Registrar renovações.
* Identificar a situação do empréstimo.

4.3 Classe Reserva

A classe Reserva representará a solicitação de um leitor para reservar determinado material.

Atributos propostos:

* id: identificador da reserva.
* leitor: leitor responsável.
* itemAcervo: material reservado.
* dataReserva: data de realização da reserva.
* status: situação atual da reserva.

Responsabilidades propostas:

* Registrar reservas.
* Identificar o leitor responsável.
* Identificar o material reservado.
* Controlar a situação da reserva.

4.4 Relacionamentos propostos

Os relacionamentos previstos são:

* Um leitor poderá possuir vários empréstimos.
* Um leitor poderá realizar várias reservas.
* Um material poderá aparecer em diferentes registros históricos de empréstimo.
* Um material poderá possuir registros de reserva.

A definição das multiplicidades e das regras de exclusividade deverá ser confirmada na atualização dos diagramas UML.

5. PROPOSTA DE CAMADA REPOSITORY

A camada Repository será responsável por definir como as informações serão armazenadas, consultadas, atualizadas e removidas.

A proposta é utilizar contratos por meio de interfaces, separando as regras de negócio da forma de armazenamento.

5.1 Interface genérica Repositorio

Operações propostas:

* salvar: armazenar um registro.
* buscarPorId: localizar um registro pelo identificador.
* listarTodos: retornar os registros existentes.
* atualizar: modificar um registro.
* remover: excluir um registro.

5.2 Repositórios especializados

São propostas as seguintes interfaces:

LeitorRepository

Responsável pelas operações de armazenamento e consulta de leitores.

EmprestimoRepository

Responsável pelas operações de armazenamento e consulta de empréstimos.

ReservaRepository

Responsável pelas operações de armazenamento e consulta de reservas.

Os contratos definitivos, tipos de retorno e parâmetros deverão ser definidos em conjunto pelos integrantes antes da implementação.

6. PROPOSTA DE CAMADA SERVICE

A camada Service será responsável por concentrar as regras de negócio do sistema.

Ela receberá as solicitações do Controller e utilizará os repositórios para consultar ou modificar os dados.

6.1 LeitorService

Responsabilidades propostas:

* Cadastrar leitores.
* Consultar leitores.
* Atualizar informações cadastrais.
* Verificar a situação do cadastro.

6.2 EmprestimoService

Responsabilidades propostas:

* Registrar empréstimos.
* Verificar a disponibilidade do material.
* Verificar a situação do leitor.
* Calcular a data prevista de devolução.
* Registrar devoluções.
* Controlar renovações, caso aprovadas pelo grupo.
* Verificar situações de atraso.

6.3 ReservaService

Responsabilidades propostas:

* Registrar reservas.
* Consultar reservas.
* Atualizar situações das reservas.
* Verificar as condições para realização de uma reserva.

As regras de prioridade, fila de espera e disponibilidade deverão ser definidas pelo grupo.

7. POLÍTICA DE PRAZO DE DEVOLUÇÃO

O sistema já possui um mecanismo de cálculo de prazo por meio do método calcularPrazoDevolucao(), definido na classe abstrata ItemAcervo e implementado pelas classes especializadas.

Na versão atual analisada:

* Livro possui prazo previsto de 14 dias.
* MangaHQs possui prazo previsto de 7 dias.

A proposta é preservar inicialmente esse comportamento polimórfico, aproveitando a estrutura existente.

O EmprestimoService poderá utilizar o método da classe ItemAcervo para calcular a data prevista de devolução.

A política de renovação ainda deverá ser aprovada pelo grupo, incluindo quantidade máxima de renovações e condições necessárias.

8. FLUXOS PRINCIPAIS PROPOSTOS

8.1 Fluxo de empréstimo

1. O usuário solicita o registro de um empréstimo.
2. O Controller recebe a solicitação.
3. O EmprestimoService verifica as condições necessárias.
4. O serviço consulta o leitor e o material por meio dos repositórios.
5. O prazo de devolução é calculado.
6. O empréstimo é registrado.
7. A disponibilidade do material é atualizada conforme a regra aprovada.
8. O resultado é encaminhado à interface.

8.2 Fluxo de devolução

1. O usuário solicita a devolução.
2. O Controller encaminha a solicitação.
3. O EmprestimoService localiza o empréstimo.
4. O serviço registra a data efetiva de devolução.
5. A situação do empréstimo é atualizada.
6. A disponibilidade do material é tratada conforme as regras de reserva aprovadas.
7. O resultado é apresentado ao usuário.

8.3 Fluxo de reserva

1. O usuário solicita uma reserva.
2. O Controller encaminha a solicitação.
3. O ReservaService verifica as condições da reserva.
4. O serviço consulta o leitor e o material.
5. A reserva é registrada.
6. Sua situação é armazenada.
7. O resultado é apresentado na interface.

9. PERSISTÊNCIA DOS DADOS

A estrutura atual utiliza armazenamento em memória para o gerenciamento do acervo.

A proposta inicial é manter a compatibilidade com essa abordagem, desenvolvendo os contratos de repositório e suas implementações de forma independente.

Uma futura integração com banco de dados, como SQLite, poderá ser avaliada pelo grupo, considerando os requisitos da disciplina e a compatibilidade com Java e BlueJ.

A adoção de banco de dados não é considerada implementada nesta proposta.

10. ESTRUTURA DE DIRETÓRIOS PROPOSTA

Considerando a organização atual do projeto dentro de BibliotecaCultural, sugere-se a seguinte evolução:

BibliotecaCultural/

* model/
    * ItemAcervo.java
    * Acervo.java
    * Livro.java
    * MangaHQs.java
    * Leitor.java
    * Emprestimo.java
    * Reserva.java
* controller/
    * BibliotecaController.java
* service/
    * LeitorService.java
    * EmprestimoService.java
    * ReservaService.java
* repository/
    * Repositorio.java
    * LeitorRepository.java
    * EmprestimoRepository.java
    * ReservaRepository.java
* view/
    * BibliotecaView.java
    * PainelVisaoGeral.java
    * EstanteVisual.java
    * CardMaterial.java
    * DetalhesMaterial.java
    * TabelaAcervo.java
    * FormularioMaterial.java
    * EstiloVisual.java
* tests/

Essa estrutura é uma organização proposta e poderá sofrer ajustes conforme os contratos aprovados.

11. PROPOSTA DE TESTES

Para verificar a evolução do sistema, são propostos os seguintes cenários:

11.1 Testes de leitores

* Cadastrar um leitor com dados válidos.
* Impedir cadastro com campos obrigatórios vazios.
* Consultar leitor existente.
* Consultar identificador inexistente.
* Atualizar dados cadastrais.

11.2 Testes de empréstimos

* Registrar empréstimo de material disponível.
* Impedir empréstimo de material indisponível.
* Verificar cálculo de prazo para Livro.
* Verificar cálculo de prazo para MangaHQs.
* Registrar devolução.
* Verificar situações de atraso.
* Testar renovação, caso essa funcionalidade seja aprovada.

11.3 Testes de reservas

* Registrar reserva válida.
* Consultar reserva existente.
* Consultar reserva inexistente.
* Verificar atualização de situação.
* Verificar regras de disponibilidade e prioridade, quando definidas.

Os cenários acima são propostas de teste. Sua execução e seus resultados deverão ser registrados posteriormente.

12. MATRIZ DE RASTREABILIDADE

A matriz relaciona as funcionalidades do projeto com as responsabilidades previstas na arquitetura.

Requisito ou funcionalidade	Situação
Cadastro de livros	Existente na Etapa 1
Cadastro de mangás e HQs	Existente na Etapa 1
Consulta do acervo	Existente na Etapa 1
Pesquisa de materiais	Existente na Etapa 1
Atualização de materiais	Existente na Etapa 1
Remoção de materiais	Existente na Etapa 1
Painel de visão geral	Adicionado na branch frontend
Estante interativa	Adicionada na branch frontend
Filtros e ordenação	Adicionados na branch frontend
Detalhes dos materiais	Adicionados na branch frontend
Cadastro de leitores	Proposto para Etapa 2
Registro de empréstimos	Proposto para Etapa 2
Registro de devoluções	Proposto para Etapa 2
Reservas	Propostas para Etapa 2
Camada Service	Proposta para Etapa 2
Camada Repository	Proposta para Etapa 2

A situação das funcionalidades da branch frontend deverá ser atualizada após a integração e validação na branch principal.

13. DECISÕES PENDENTES DE APROVAÇÃO

Antes da implementação, o grupo deverá discutir e definir:

1. Quais dados serão obrigatórios no cadastro de leitores?
2. Qual padrão será utilizado para identificar leitores?
3. Qual será a quantidade máxima de empréstimos por leitor?
4. Os prazos atuais de 14 dias para livros e 7 dias para mangás e HQs serão mantidos?
5. Quantas renovações serão permitidas?
6. Quais serão as condições para renovar um empréstimo?
7. Como será organizada a fila de reservas?
8. Um material poderá ser reservado mesmo estando disponível?
9. Como será controlada a disponibilidade dos materiais?
10. Como será tratada a exclusão de materiais que possuam histórico de empréstimos?
11. O armazenamento continuará em memória ou será avaliada a utilização de banco de dados?
12. Quais versões de Java e JavaFX deverão ser preservadas para garantir compatibilidade com BlueJ?

14. PLANO DE IMPLEMENTAÇÃO

Após a aprovação dos contratos, propõe-se a seguinte sequência:

1. Atualizar os diagramas UML.
2. Implementar as entidades Leitor, Emprestimo e Reserva.
3. Criar os contratos dos repositórios.
4. Implementar os repositórios.
5. Desenvolver os serviços.
6. Integrar os serviços ao Controller.
7. Desenvolver os testes.
8. Validar a integração com a interface JavaFX.
9. Atualizar a documentação.
10. Registrar os resultados e preparar a entrega da Etapa 2.

As implementações deverão preservar as funcionalidades existentes e evitar alterações desnecessárias nas classes já desenvolvidas.

15. CONSIDERAÇÕES FINAIS

A evolução proposta busca melhorar a organização interna do Theoria, preparando o sistema para trabalhar com leitores, empréstimos e reservas de maneira estruturada.

A separação entre Controller, Service e Repository permitirá distribuir melhor as responsabilidades, facilitando a manutenção, os testes e futuras melhorias.

A proposta também considera as atualizações recentes da interface gráfica, mantendo a continuidade do desenvolvimento realizado pelo Grupo 6.

Por fim, ressalta-se que os contratos, as regras de negócio e os relacionamentos apresentados neste documento deverão ser discutidos e aprovados pelos integrantes antes de sua implementação definitiva.

Status final deste documento: proposta arquitetural para revisão e aprovação do Grupo 6.
