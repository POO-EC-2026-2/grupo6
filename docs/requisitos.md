# Documento de Requisitos — Biblioteca Cultural

## 1. Objetivo do Sistema
O sistema **Biblioteca Cultural** é uma aplicação desktop desenvolvida para gerenciar o acervo de materiais de leitura da instituição (livros, mangás e histórias em quadrinhos - HQs). O objetivo principal é permitir o controle organizado dos itens cadastrados, facilitar a busca de materiais e calcular automaticamente os prazos de devolução conforme o tipo de obra.

## 2. Público-Alvo (Usuários do Sistema)
* **Atendentes / Bibliotecários:** Responsáveis por cadastrar novos materiais, atualizar informações, remover itens danificados ou extraviados, consultar o acervo e verificar prazos de devolução.

## 3. Funcionalidades Principais
O sistema contempla exclusivamente as seguintes operações:
* Cadastro de novos materiais no acervo (Livros, Mangás e HQs);
* Consulta geral (listagem) de todos os materiais cadastrados;
* Pesquisa de materiais específicos no acervo;
* Atualização de dados de materiais já existentes;
* Remoção de materiais do acervo;
* Cálculo do prazo de devolução com base nas regras de cada tipo de material.

## 4. Tecnologias Utilizadas
* **Linguagem de Programação:** Java;
* **Interface Gráfica:** JavaFX;
* **Ambiente de Desenvolvimento (IDE):** BlueJ;
* **Padrão Arquitetural:** MVC (Model-View-Controller);
* **Armazenamento de Dados:** Em memória, utilizando a estrutura `ArrayList`.

## 5. Limitações do Sistema
Por se tratar de um projeto acadêmico focado nos conceitos de Programação Orientada a Objetos, o sistema possui as seguintes restrições de escopo:
* **Persistência em memória:** Os dados são armazenados apenas em `ArrayList` durante a execução do programa. Não há integração com banco de dados relacional ou salvamento automático em arquivos externos (os dados são perdidos ao fechar o sistema);
* **Sem controle de usuários/login:** Não existe tela de autenticação ou perfis de acesso distintos;
* **Sem histórico completo de empréstimos:** O sistema realiza o cálculo do prazo de devolução para os itens, mas não gerencia cadastro de leitores, multas financeiras ou reservas online;
* **Execução local:** Aplicação desktop monoposto, sem comunicação em rede ou acesso via navegador.

---

## 6. Requisitos Funcionais (RF)

| Código | Requisito | Descrição |
| :--- | :--- | :--- |
| **RF01** | Cadastrar Material | O sistema deve permitir o cadastro de **Livros**, **Mangás** e **HQs**, armazenando seus atributos básicos e específicos. |
| **RF02** | Consultar Acervo | O sistema deve listar todos os itens atualmente armazenados no acervo. |
| **RF03** | Pesquisar Material | O sistema deve permitir buscar materiais no acervo (por exemplo, por título ou código identificador). |
| **RF04** | Atualizar Material | O sistema deve permitir editar as informações de um material previamente cadastrado. |
| **RF05** | Remover Material | O sistema deve permitir excluir um material do acervo. |
| **RF06** | Calcular Prazo de Devolução | O sistema deve calcular a data ou quantidade de dias de devolução de acordo com a categoria do item (`Livro` ou `MangaHQs`). |

---

## 7. Requisitos Não Funcionais (RNF)

| Código | Requisito | Descrição |
| :--- | :--- | :--- |
| **RNF01** | Linguagem e Plataforma | O sistema deve ser implementado em **Java** e executado como aplicação desktop. |
| **RNF02** | Interface Gráfica | A interface visual deve ser construída utilizando **JavaFX**. |
| **RNF03** | Compatibilidade de IDE | A estrutura do projeto deve ser compatível com abertura, compilação e execução no **BlueJ**. |
| **RNF04** | Arquitetura MVC | O código deve separar responsabilidades entre Model (`ItemAcervo`, `Livro`, `MangaHQs`, `Acervo`), View (`BibliotecaView`) e Controller (`BibliotecaController`). |
| **RNF05** | Estrutura de Dados | O gerenciamento dinâmico dos itens em memória deve utilizar exclusivamente `java.util.ArrayList`. |
| **RNF06** | Aplicação de Conceitos POO | O modelo deve aplicar encapsulamento (atributos privados com getters/setters), herança e polimorfismo no cálculo de prazos. |


---

### 8. Evolução dos Requisitos — Etapa 2

A Etapa 2 amplia o escopo original do sistema Biblioteca Cultural, mantendo as funcionalidades da Etapa 1 e acrescentando recursos de gerenciamento de leitores, empréstimos, renovações, reservas, persistência em banco de dados e gerenciamento híbrido de capas.

Os requisitos desta seção representam o escopo previsto para a evolução do sistema. Sua inclusão neste documento não significa que todas as funcionalidades já estejam implementadas ou validadas.

## 8.1 Novos Requisitos Funcionais

| Código | Requisito | Descrição |
|---|---|---|
| E2-RF01 | Gerenciar Leitores | O sistema deverá permitir cadastrar, consultar e manter os dados dos leitores, incluindo sua situação cadastral. |
| E2-RF02 | Realizar Empréstimos | O sistema deverá permitir registrar empréstimos, relacionando um leitor a um material disponível e verificando as regras de empréstimo. |
| E2-RF03 | Renovar Empréstimos | O sistema deverá permitir solicitar a renovação de empréstimos, respeitando as condições e os limites definidos pela política de empréstimos. |
| E2-RF04 | Gerenciar Reservas | O sistema deverá permitir registrar e consultar reservas de materiais, respeitando as regras de elegibilidade e organização da fila. |
| E2-RF05 | Gerenciar Capas Locais | O sistema deverá permitir importar, associar, substituir e remover imagens locais utilizadas como capas dos materiais. |
| E2-RF06 | Pesquisar Capas Online | O sistema deverá permitir pesquisar sugestões de capas na Open Library API mediante solicitação do usuário. |
| E2-RF07 | Persistir Dados | O sistema deverá utilizar SQLite para armazenar e recuperar os dados de forma persistente, conforme a integração definida para a Etapa 2. |

## 8.2 Requisitos Não Funcionais da Etapa 2

| Código | Requisito | Descrição |
|---|---|---|
| E2-RNF01 | Separação de Responsabilidades | A arquitetura deverá preservar MVC e incorporar as camadas Service e Repository, mantendo responsabilidades bem definidas. |
| E2-RNF02 | Compatibilidade | A evolução deverá preservar a compatibilidade com Java, JavaFX e o ambiente BlueJ utilizado pelo projeto. |
| E2-RNF03 | Compatibilidade com o Frontend | Os contratos públicos utilizados pela interface existente deverão ser preservados ou adaptados de forma coordenada, evitando incompatibilidades. |
| E2-RNF04 | Persistência SQLite | A camada de persistência deverá manter a comunicação com o banco de dados desacoplada das regras de negócio. |
| E2-RNF05 | Funcionamento Offline | A indisponibilidade da internet não deverá impedir o uso das funcionalidades locais da biblioteca. |
| E2-RNF06 | Integração Externa Desacoplada | A comunicação com a Open Library deverá ocorrer por meio de abstrações próprias, sem acoplar diretamente as entidades de domínio à API externa. |

## 8.3 Regras e Restrições de Negócio

As operações de empréstimo, renovação e reserva deverão respeitar as políticas aprovadas pela equipe.

Entre as verificações previstas estão:

- Situação cadastral do leitor.
- Disponibilidade do material.
- Limite de empréstimos ativos.
- Prazo de devolução conforme a categoria do material.
- Condições e limite de renovação.
- Existência de reservas que impeçam a renovação.
- Verificação de reservas já existentes e organização da fila.

Os prazos definidos na Etapa 1 permanecem como referência: 14 dias para livros e 7 dias para mangás/HQs, sujeitos à política de empréstimos aprovada para a Etapa 2.

## 8.4 Regras para o Sistema Híbrido de Capas

O gerenciamento de capas deverá oferecer duas possibilidades:

1. Importação de imagens armazenadas localmente.
2. Pesquisa de sugestões online na Open Library API, somente quando solicitada pelo usuário.

A arquitetura deverá prever:

- `ProvedorCapas`: contrato para consulta de provedores de capas.
- `ResultadoCapa`: representação dos dados de uma capa encontrada.
- Serviço de integração externa: responsável pela comunicação com a API.
- `referenciaCapa`: referência da imagem associada ao material.
- `origemCapa`: identificação da origem local ou externa.
- `identificadorExternoCapa`: identificador do catálogo externo, quando aplicável.

A ausência de conexão deverá ser tratada sem comprometer o funcionamento das funcionalidades locais.

## 8.5 Persistência e Evolução Arquitetural

A persistência definitiva deverá utilizar SQLite, com acesso realizado por meio das interfaces Repository e das implementações correspondentes.

A camada Service deverá concentrar as regras de negócio, evitando que a View ou o Controller assumam diretamente responsabilidades de persistência.

A implementação deverá respeitar os contratos técnicos acordados entre os integrantes responsáveis pelo backend, frontend e arquitetura.

## 8.6 Relação com a Documentação Técnica

Os requisitos da Etapa 2 deverão ser acompanhados pelos seguintes documentos:

- `docs/arquitetura.md` — organização e responsabilidades da arquitetura.
- `docs/PROPOSTA_CONTRATOS_ETAPA2.md` — contratos técnicos propostos e alinhados pela equipe.
- `docs/uml/` — diagramas de classes, casos de uso e sequências.
- `docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md` — relação entre requisitos, documentação e testes.
- `docs/qa/REGISTRO_TESTES.md` — evidências e resultados dos testes executados.

A matriz de rastreabilidade deverá acompanhar a evolução dos requisitos, distinguindo documentação, proposta, implementação e validação.

