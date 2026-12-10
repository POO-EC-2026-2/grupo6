PROPOSTA DE CONTRATOS — ETAPA 2

Projeto Theoria — Sistema de Gerenciamento de Biblioteca Cultural

Grupo: 6
Disciplina: Programação Orientada a Objetos
Etapa: 2
Repositório: POO-EC-2026-2/grupo6
Documento: Proposta arquitetural e contratos Java

⸻

## 1. Objetivo

Este documento estabelece a proposta de evolução arquitetural do sistema Theoria para a Etapa 2, definindo as entidades, responsabilidades, contratos Java, regras de negócio e estratégias de persistência necessárias à implementação das novas funcionalidades.

O objetivo é organizar a integração entre os integrantes da equipe, evitando incompatibilidades entre backend, frontend e documentação UML.

As definições apresentadas consideram as sugestões discutidas pela equipe, especialmente as contribuições de Marcos, e deverão ser confirmadas pelos integrantes antes da implementação definitiva.

## 2. Situação atual do sistema

O sistema Theoria possui uma arquitetura baseada no padrão MVC, com separação entre modelo, controlador e interface gráfica.

Entre as classes existentes estão:

* ItemAcervo
* Livro
* MangaHQs
* Acervo
* BibliotecaController

O BibliotecaController concentra operações relacionadas ao gerenciamento do acervo, incluindo cadastro, consulta, pesquisa, atualização, remoção e cálculo de prazo de devolução.

O sistema utiliza coleções Java para armazenamento em memória.

A Etapa 2 prevê a evolução dessa estrutura para incluir:

* Cadastro e gerenciamento de leitores.
* Controle de empréstimos e devoluções.
* Renovação de empréstimos.
* Sistema de reservas com fila de atendimento.
* Persistência em banco de dados SQLite.
* Separação das regras de negócio por meio da camada Service.
* Acesso aos dados por meio da camada Repository.

## 3. Arquitetura proposta

A arquitetura manterá o padrão MVC, complementado pelas camadas Service e Repository.

### 3.1. Model

Responsável por representar as entidades e os dados do sistema.

Entidades previstas:

* ItemAcervo
* Livro
* MangaHQs
* Leitor
* Emprestimo
* Reserva

### 3.2. View

Responsável pela interface gráfica e pela interação com o usuário.

A interface continuará utilizando JavaFX, preservando a compatibilidade com as classes existentes.

### 3.3. Controller

Responsável por receber as solicitações da interface e encaminhá-las aos serviços correspondentes.

O BibliotecaController deverá preservar ou adaptar, mediante acordo da equipe, os contratos públicos utilizados atualmente pelo frontend.

### 3.4. Service

Responsável pelas regras de negócio, validações e coordenação das operações do sistema.

Serviços propostos:

* AcervoService
* LeitorService
* EmprestimoService
* ReservaService

### 3.5. Repository

Responsável pelo acesso e pela persistência dos dados.

Interfaces propostas:

* AcervoRepository
* LeitorRepository
* EmprestimoRepository
* ReservaRepository

As implementações concretas deverão encapsular as operações de acesso ao banco de dados.

### 3.6. Banco de dados

SQLite será adotado como banco de dados definitivo da versão acadêmica, conforme proposta apresentada por Marcos.

A comunicação com o banco deverá ocorrer pela camada Repository, evitando que comandos SQL e regras de persistência sejam implementados diretamente nas Views ou nos Controllers.

⸻

## 4. Entidades propostas

### 4.1. Leitor

Representa uma pessoa cadastrada no sistema e autorizada a utilizar os serviços da biblioteca.

Atributos obrigatórios propostos:

* id: identificador único.
* nome: nome do leitor.
* email: endereço eletrônico.
* ativo: situação do cadastro, indicando se o leitor está ativo ou inativo.

Os demais dados cadastrais poderão ser opcionais.

Responsabilidades:

* Armazenar os dados cadastrais.
* Identificar a situação do leitor.
* Permitir a validação da situação antes de empréstimos e reservas.

### 4.2. Emprestimo

Representa a operação de retirada de um material do acervo por um leitor.

Atributos propostos:

* id: identificador único.
* leitor: leitor responsável pelo empréstimo.
* material: material emprestado.
* dataEmprestimo: data de realização do empréstimo.
* dataPrevistaDevolucao: data prevista para devolução.
* dataDevolucao: data efetiva da devolução, quando realizada.
* status: situação atual do empréstimo.
* renovado: indica se o empréstimo já foi renovado.

Responsabilidades:

* Registrar a retirada de um material.
* Controlar as datas do empréstimo.
* Identificar empréstimos ativos, atrasados e encerrados.
* Registrar devoluções.
* Controlar a possibilidade de renovação.

## 4.3. Reserva

Representa a solicitação de um leitor para reservar determinado material.

Atributos propostos:

* id: identificador único.
* leitor: leitor responsável pela reserva.
* material: material reservado.
* dataSolicitacao: data e horário da solicitação.
* posicaoFila: posição da reserva na fila.
* status: situação atual da reserva.

Responsabilidades:

* Registrar solicitações de reserva.
* Organizar a fila por ordem de solicitação.
* Preservar a ordem de atendimento.
* Identificar reservas ativas, atendidas ou canceladas.

## 4.4. Relacionamentos

Os relacionamentos propostos são:

* Um leitor poderá possuir vários empréstimos.
* Um leitor poderá realizar várias reservas.
* Um material poderá aparecer em vários registros históricos de empréstimos.
* Um material poderá possuir várias reservas.
* Cada empréstimo deverá estar associado a um único leitor e a um único material.
* Cada reserva deverá estar associada a um único leitor e a um único material.

⸻

### 5. Contratos Repository propostos

As interfaces Repository deverão centralizar as operações de persistência.

Os métodos apresentados são propostas de contrato e deverão ser revisados pela equipe antes da implementação.

## 5.1. Interface genérica Repositorio

Contrato proposto:

public interface Repositorio<T, ID> {
    T salvar(T entidade);
    T buscarPorId(ID id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean removerPorId(ID id);
}

O objetivo é padronizar as operações básicas de persistência.

A implementação concreta será responsável por executar as operações necessárias no SQLite.

## 5.2. LeitorRepository

Responsável pela persistência e consulta dos leitores.

Operações propostas:

Leitor buscarPorEmail(String email);
boolean existePorEmail(String email);
List<Leitor> listarAtivos();
boolean atualizarSituacao(int id, boolean ativo);

## 5.3. EmprestimoRepository

Responsável pela persistência e consulta dos empréstimos.

Operações propostas:

List<Emprestimo> listarPorLeitor(int leitorId);
List<Emprestimo> listarAtivosPorLeitor(int leitorId);
List<Emprestimo> listarPorMaterial(int materialId);
int contarAtivosPorLeitor(int leitorId);
List<Emprestimo> listarHistorico();

## 5.4. ReservaRepository

Responsável pela persistência e consulta das reservas.

Operações propostas:

List<Reserva> listarPorMaterial(int materialId);
List<Reserva> listarPorLeitor(int leitorId);
Reserva buscarProximaDaFila(int materialId);
boolean existeReservaDeOutroLeitor(
    int materialId,
    int leitorId
);
int obterProximaPosicao(int materialId);

As consultas da fila deverão respeitar a ordem de solicitação, utilizando uma ordenação consistente por data e, quando necessário, por identificador.

## 5.5. AcervoRepository

Responsável pela persistência dos materiais do acervo.

Operações propostas:

ItemAcervo buscarPorId(int id);
List<ItemAcervo> pesquisarPorTitulo(String termo);
boolean atualizarDisponibilidade(
    int materialId,
    boolean disponivel
);

A interface deverá contemplar também as operações necessárias de cadastro, consulta, atualização e remoção, respeitando os contratos existentes no sistema.

⸻

### 6. Contratos Service propostos

Os Services serão responsáveis por aplicar as regras de negócio antes de encaminhar operações aos Repositories.

### 6.1. LeitorService

Responsável pelo gerenciamento dos leitores.

Operações propostas:

Leitor cadastrarLeitor(Leitor leitor);
Leitor buscarLeitor(int id);
List<Leitor> listarLeitores();
boolean atualizarLeitor(Leitor leitor);
boolean alterarSituacao(int id, boolean ativo);

### 6.2. EmprestimoService

Responsável pelas operações relacionadas aos empréstimos.

Operações propostas:

Emprestimo solicitarEmprestimo(
    int leitorId,
    int materialId
);
boolean registrarDevolucao(int emprestimoId);
boolean renovarEmprestimo(int emprestimoId);
List<Emprestimo> listarEmprestimosPorLeitor(
    int leitorId
);
List<Emprestimo> consultarHistorico(int leitorId);

O serviço deverá validar:

* Existência do leitor.
* Situação ativa do leitor.
* Existência do material.
* Disponibilidade do material.
* Limite de empréstimos simultâneos.
* Prazo de devolução.
* Condições para renovação.

### 6.3. ReservaService

Responsável pelo gerenciamento das reservas.

Operações propostas:

Reserva solicitarReserva(
    int leitorId,
    int materialId
);
boolean cancelarReserva(int reservaId);
Reserva consultarReserva(int reservaId);
List<Reserva> listarFila(int materialId);
Reserva consultarProximaReserva(int materialId);

O serviço deverá respeitar a ordem de solicitação e validar a situação do leitor e do material.

### 6.4. AcervoService

Responsável por intermediar as operações do acervo entre o Controller e o Repository.

Deverá contemplar:

* Consulta de materiais.
* Pesquisa de materiais.
* Cadastro de livros.
* Cadastro de mangás e HQs.
* Atualização de materiais.
* Remoção de materiais.
* Consulta de disponibilidade.

A remoção deverá respeitar as regras de integridade e não poderá excluir materiais que possuam empréstimos ativos.

⸻

### 7. Regras de negócio propostas pela equipe

As regras abaixo foram sugeridas para adoção inicial na Etapa 2 e deverão ser confirmadas formalmente pela equipe antes da implementação.

## 7.1. Cadastro de leitores

* Todo leitor deverá possuir ID, nome, e-mail e situação.
* A situação poderá ser ativa ou inativa.
* Os demais dados poderão ser opcionais.
* Somente leitores ativos poderão realizar empréstimos e reservas.

## 7.2. Limite de empréstimos

Cada leitor poderá possuir até 3 empréstimos simultâneos.

O sistema deverá verificar a quantidade de empréstimos ativos antes de permitir uma nova retirada.

Empréstimos já devolvidos não deverão ser contabilizados nesse limite.

## 7.3. Prazos de empréstimo

Os prazos-base definidos na proposta são:

* Livros: 14 dias.
* Mangás e HQs: 7 dias.

O prazo deverá ser calculado conforme o tipo do material.

A regra atual de cálculo de prazo das classes Livro e MangaHQs deverá ser considerada para evitar duplicação de lógica.

## 7.4. Renovação

Cada empréstimo poderá ser renovado apenas uma vez.

A renovação somente será permitida quando:

* O empréstimo não estiver atrasado.
* O empréstimo ainda não tiver sido renovado.
* Não existir reserva de outro leitor para o material.

Quando existir uma reserva do próprio leitor, a equipe deverá definir se ela interfere na renovação.

## 7.5. Reservas

As reservas deverão ser organizadas por ordem de solicitação.

A fila deverá respeitar a sequência dos registros, evitando favorecimento de leitores que solicitaram a reserva posteriormente.

O sistema deverá permitir consultar a próxima reserva da fila.

## 7.6. Exclusão de materiais e histórico

* Não será permitida a exclusão de materiais que possuam empréstimos ativos.
* O histórico de empréstimos deverá ser preservado.
* A remoção de materiais deverá respeitar as regras de integridade dos registros.
* A equipe deverá definir a estratégia de inativação ou remoção lógica dos materiais quando necessária.

## 7.7. Referência à capa dos materiais

Está prevista a inclusão futura de uma referência à capa de cada material no banco de dados.

A referência poderá ser armazenada como caminho ou endereço da imagem, conforme a decisão técnica da equipe.

⸻

#### 8. Política de cálculo de prazos

O sistema deverá manter uma regra consistente para o cálculo dos prazos de empréstimo.

A proposta é utilizar o comportamento já existente nas classes de materiais:

* Livro.calcularPrazoDevolucao(): 14 dias.
* MangaHQs.calcularPrazoDevolucao(): 7 dias.

Uma possível abstração futura é a interface:

public interface PoliticaPrazoEmprestimo {
    int calcularPrazo(ItemAcervo material);
}

A implementação deverá evitar regras duplicadas e preservar o comportamento esperado pelo frontend.

A equipe deverá definir se o cálculo permanecerá nas classes concretas de materiais ou se será centralizado em uma política de prazo.

⸻

### 9. Persistência com SQLite

SQLite será utilizado como banco de dados definitivo da versão acadêmica, conforme sugestão apresentada por Marcos.

A camada Repository será responsável pela comunicação com o banco.

## 9.1. Estrutura inicial sugerida

Tabela leitor

* id
* nome
* email
* ativo

Tabela material

* id
* titulo
* autor
* ano_publicacao
* disponivel
* tipo
* referencia_capa

Os atributos específicos de livros e mangás/HQs deverão respeitar os modelos já existentes.

Tabela emprestimo

* id
* leitor_id
* material_id
* data_emprestimo
* data_prevista_devolucao
* data_devolucao
* status
* renovado

Tabela reserva

* id
* leitor_id
* material_id
* data_solicitacao
* posicao_fila
* status

## 9.2. Integridade e consistência

As tabelas deverão possuir relacionamentos e restrições de integridade referencial.

A implementação deverá avaliar o uso de transações para garantir consistência entre:

* Registro de empréstimo.
* Atualização da disponibilidade do material.
* Registro de devolução.
* Atualização da situação do empréstimo.
* Organização da fila de reservas.

A estratégia de persistência deverá impedir inconsistências caso uma operação falhe durante sua execução.

⸻

### 10. Compatibilidade com o sistema atual

A evolução da arquitetura deverá preservar ou adaptar, mediante acordo da equipe, os contratos públicos atuais do BibliotecaController:

* consultarAcervo()
* pesquisarMaterial(String termo)
* cadastrarLivro(...)
* cadastrarMangaHQ(...)
* atualizarMaterial(ItemAcervo item)
* removerMaterial(int id)
* calcularPrazo(int id)

O frontend também utiliza os seguintes métodos:

* getId()
* getTitulo()
* getAutor()
* getAnoPublicacao()
* isDisponivel()

Também deverão ser preservados os atributos e acessores específicos utilizados pelas classes Livro e MangaHQs.

A introdução das novas camadas não deverá quebrar a comunicação entre a interface gráfica e o controlador.

Os contratos exatos, incluindo parâmetros e tipos de retorno, deverão ser conferidos no código-fonte atual antes de qualquer alteração.

⸻

### 11. Organização de pacotes proposta

A organização sugerida para a evolução do projeto é:

BibliotecaCultural/
    model/
        ItemAcervo.java
        Livro.java
        MangaHQs.java
        Leitor.java
        Emprestimo.java
        Reserva.java
    controller/
        BibliotecaController.java
    service/
        AcervoService.java
        LeitorService.java
        EmprestimoService.java
        ReservaService.java
    repository/
        Repositorio.java
        AcervoRepository.java
        LeitorRepository.java
        EmprestimoRepository.java
        ReservaRepository.java
        sqlite/
            SQLiteAcervoRepository.java
            SQLiteLeitorRepository.java
            SQLiteEmprestimoRepository.java
            SQLiteReservaRepository.java
    view/
        ...

Essa organização é uma proposta e deverá ser ajustada conforme a estrutura real do repositório e a compatibilidade com BlueJ e JavaFX.

⸻

### 12. Diagramas UML relacionados

A documentação UML da Etapa 2 deverá contemplar:

* Diagrama de classes, incluindo as novas entidades e interfaces.
* Diagrama de casos de uso, incluindo leitores, empréstimos, devoluções e reservas.
* Diagrama de sequência de cadastro de material.
* Diagrama de sequência de empréstimo.
* Diagrama de sequência de renovação.
* Diagrama de sequência de reserva.

Os diagramas deverão representar claramente o que já existe e o que está sendo proposto.

Os métodos e componentes apresentados nos diagramas não deverão ser considerados implementados apenas por estarem documentados.

⸻

### 13. Matriz de rastreabilidade

A matriz de rastreabilidade deverá relacionar os requisitos aos elementos de implementação e validação.

Requisito	Elemento relacionado	Validação prevista
Cadastro de leitores	Leitor / LeitorService	Cadastro e consulta
Situação do leitor	Leitor / LeitorService	Bloqueio de leitor inativo
Limite de empréstimos	EmprestimoService	Teste do limite de 3
Prazo de livros	Livro / política de prazo	Verificação de 14 dias
Prazo de mangás e HQs	MangaHQs / política de prazo	Verificação de 7 dias
Renovação única	EmprestimoService	Bloqueio da segunda renovação
Renovação sem atraso	EmprestimoService	Bloqueio de empréstimo atrasado
Renovação sem reserva	ReservaRepository / EmprestimoService	Bloqueio quando houver reserva de outro leitor
Fila de reservas	ReservaService	Verificação da ordem de solicitação
Preservação do histórico	EmprestimoRepository	Consulta de registros anteriores
Bloqueio de exclusão	AcervoService	Bloqueio com empréstimo ativo
Persistência	Repositories / SQLite	Verificação dos registros
Referência da capa	AcervoRepository	Consulta da referência armazenada

Os testes deverão ser registrados somente após sua execução efetiva.

⸻

### 14. Decisões que dependem de aprovação da equipe

Antes da implementação, deverão ser discutidos e aprovados:

1. A estrutura definitiva das entidades Leitor, Emprestimo e Reserva.
2. Os atributos, construtores e métodos de cada entidade.
3. Os contratos das interfaces Repository.
4. Os métodos e responsabilidades dos Services.
5. A integração das novas camadas com o BibliotecaController.
6. A configuração e a estratégia de persistência com SQLite.
7. A estratégia de preservação do histórico de empréstimos.
8. A organização e atualização da fila de reservas.
9. A estratégia para armazenar referências às capas dos materiais.
10. A compatibilidade com JavaFX e BlueJ.
11. O tratamento de erros e resultados das operações de negócio.
12. A estratégia de transações para operações que alteram mais de um registro.

⸻

### 15. Considerações finais

A proposta de arquitetura da Etapa 2 busca ampliar as funcionalidades do Theoria sem comprometer o funcionamento do sistema existente.

A inclusão das entidades Leitor, Emprestimo e Reserva, juntamente com as camadas Service e Repository e a persistência em SQLite, permitirá uma organização mais clara das responsabilidades e facilitará a manutenção e evolução do projeto.

A preservação dos contratos atuais do BibliotecaController e dos métodos utilizados pelo frontend é uma condição importante para garantir a integração entre os trabalhos dos integrantes.

As regras de negócio apresentadas refletem as sugestões discutidas pela equipe e deverão orientar a definição dos contratos Java concretos.

A implementação deverá ocorrer de forma gradual, após a revisão e aprovação dos contratos pelos integrantes.

Documento de proposta arquitetural da Etapa 2 — sujeito à revisão e aprovação da equipe.

___

### 16. Sistema híbrido de gerenciamento de capas

## 16.1. Objetivo

O sistema Theoria deverá permitir o gerenciamento híbrido das capas dos materiais do acervo, oferecendo duas possibilidades:

* Selecionar e importar uma imagem armazenada localmente.
* Pesquisar sugestões de capas online por meio da Open Library API.

A pesquisa online deverá ocorrer somente mediante solicitação do usuário, preservando o funcionamento offline da biblioteca.

## 16.2. Interface ProvedorCapas

Será prevista uma interface denominada ProvedorCapas, responsável por estabelecer um contrato para provedores de sugestões de capas.

Responsabilidades propostas:

* Realizar pesquisas de capas.
* Receber critérios de pesquisa, como título, autor ou ISBN.
* Retornar resultados padronizados.
* Permitir futuras integrações com outros catálogos.

A interface deverá desacoplar o serviço de integração da implementação específica da API externa.

## 16.3. Classe ResultadoCapa

A classe ResultadoCapa representará uma sugestão de capa encontrada.

Atributos propostos:

* titulo: título associado à imagem, quando disponível.
* autor: autor associado ao material, quando disponível.
* isbn: ISBN identificado, quando disponível.
* urlImagem: endereço da imagem encontrada.
* identificadorExterno: identificador do catálogo externo, quando disponível.
* origem: origem da imagem.

Os atributos definitivos deverão ser definidos durante a aprovação dos contratos Java.

## 16.4. Serviço de integração externa

Será previsto um serviço responsável por coordenar as consultas externas de capas.

Responsabilidades:

* Receber solicitações de pesquisa.
* Utilizar a interface ProvedorCapas.
* Consultar a Open Library API por meio de uma implementação específica.
* Converter os resultados externos para objetos ResultadoCapa.
* Tratar indisponibilidade da API e falhas de conexão.
* Retornar resultados sem bloquear a interface gráfica.

## 16.5. Implementação inicial

A primeira etapa da funcionalidade será conduzida pelo frontend.

O backend atual deverá permanecer compatível durante essa evolução.

A persistência definitiva das informações das capas será integrada posteriormente, por meio da arquitetura Repository e do banco SQLite.

## 16.6. Persistência futura

A estrutura de dados dos materiais deverá prever os seguintes campos opcionais:

* referenciaCapa: caminho ou referência da imagem.
* origemCapa: identificação da origem, como LOCAL ou OPEN_LIBRARY.
* identificadorExternoCapa: identificador do catálogo externo, quando aplicável.

A ausência de uma capa não deverá impedir o cadastro ou a consulta do material.

## 16.7. Regras de funcionamento

* O usuário poderá selecionar uma imagem local.
* O usuário poderá solicitar sugestões online.
* A pesquisa online não deverá ser executada automaticamente.
* A indisponibilidade da internet não deverá impedir o funcionamento da biblioteca.
* A interface deverá permitir selecionar, substituir e remover a capa.
* A origem da imagem deverá ser identificada.
* A integração deverá tratar falhas externas sem comprometer as operações locais.

## 16.8. Situação da proposta

A interface ProvedorCapas, a classe ResultadoCapa, o serviço de integração externa e os campos de persistência representam elementos arquiteturais propostos.

A implementação inicial será realizada no frontend, mantendo a compatibilidade com o backend existente. A integração definitiva com SQLite dependerá da definição e aprovação dos contratos pela equipe.
