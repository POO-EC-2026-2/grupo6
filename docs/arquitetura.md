# Arquitetura do Sistema — Biblioteca Cultural

## 1. Visão Geral do Padrão MVC
A **Biblioteca Cultural** segue o padrão arquitetural **MVC (Model-View-Controller)** para separar a representação dos dados e regras de negócio, a interface gráfica em JavaFX e o controle das ações do usuário.

* **Model (`ItemAcervo`, `Livro`, `MangaHQs`, `Acervo`):** Representa os dados do domínio e as regras de negócio (cadastro/consulta/atualização/remoção em memória e cálculo do prazo de devolução). Não depende de JavaFX nem conhece a `BibliotecaView`.
* **View (`BibliotecaView`):** Camada de apresentação construída com **JavaFX**. Exibe formulários, listas/tabelas e mensagens, delegando as ações do usuário ao `BibliotecaController`.
* **Controller (`BibliotecaController`):** Camada intermediária que recebe os pedidos da `BibliotecaView`, valida entradas básicas quando necessário, aciona o `Acervo` e devolve os resultados para a interface exibir.
* **Ponto de Entrada (`Main`):** Inicializa a aplicação JavaFX, instancia `BibliotecaController` e `BibliotecaView` e abre a janela principal.

---

## 2. Camada Model (Classes e Regras de Negócio)

### 2.1. `ItemAcervo` (Classe Abstrata)
* **Responsabilidade:** Define os atributos e comportamentos comuns a qualquer material do acervo, servindo como superclasse para `Livro` e `MangaHQs`.
* **Atributos principais:** `id`, `titulo`, `autor`, `anoPublicacao`, `disponivel` (encapsulados como `private`, acessados via getters/setters).
* **Regras de negócio:**
  * Declara o método abstrato `calcularPrazoDevolucao()`, obrigando cada subclasse concreta a definir sua própria regra de prazo.

### 2.2. `Livro` e `MangaHQs` (Subclasses Concretas)
* **Responsabilidade:** Especializam `ItemAcervo` com dados específicos de cada tipo de material e implementam `calcularPrazoDevolucao()` (**polimorfismo**).
* **`Livro`:** Adiciona atributos como `isbn` e `numeroPaginas`.
* **`MangaHQs`:** Adiciona atributos como `volume`, `editora` e `tipo` (mangá ou HQ).
* **Regra de prazo de devolução:** Cada classe sobrescreve `calcularPrazoDevolucao()` retornando a quantidade de dias definida pela equipe (a ser confirmada com Uriel e Marcos).

### 2.3. `Acervo`
* **Responsabilidade:** Gerencia a coleção de materiais em memória usando `ArrayList<ItemAcervo>`.
* **Regras de negócio:**
  * Armazena `Livro` e `MangaHQs` na mesma lista por meio de polimorfismo (`ItemAcervo`).
  * Executa as operações de adicionar, listar todos, buscar (por título ou ID), atualizar dados de um item existente e remover por ID.
  * Evita duplicidade de ID (caso o ID seja único no acervo).

---

## 3. Camada View (`BibliotecaView` — JavaFX)

* **Responsabilidade:** Construir e gerenciar a interface gráfica em JavaFX (`Stage`, `Scene`, layouts, campos de texto, botões e visualização dos itens).
* **Comunicação com o Controller:**
  * Mantém uma referência para `BibliotecaController`.
  * Nos eventos de clique dos botões (cadastrar, pesquisar, atualizar, remover, calcular prazo), lê os valores dos campos da tela e chama os métodos correspondentes no `BibliotecaController`.
  * Recebe o retorno do `BibliotecaController` (lista de itens, sucesso/falha ou número de dias do prazo) e atualiza a tela ou exibe alertas (`Alert`) ao usuário.
* **Restrição:** A `BibliotecaView` **não** manipula diretamente o `ArrayList` do `Acervo` nem contém regras de cálculo de prazo.

---

## 4. Camada Controller (`BibliotecaController`)

* **Responsabilidade:** Coordenar o fluxo entre a `BibliotecaView` e o `Acervo`.
* **Comunicação com a View e o Model:**
  * Recebe dados primitivos ou valores enviados pela `BibliotecaView` (ex.: título, autor, ano, campos específicos de Livro ou Mangá/HQ, ID ou termo de busca).
  * Instancia o objeto concreto (`Livro` ou `MangaHQs`) e solicita ao `Acervo` que o armazene, consulte, atualize ou remova.
  * Localiza o item pelo ID e invoca `calcularPrazoDevolucao()` para retornar o prazo à View.
  * Trata exceções simples (como formato numérico inválido ou item não encontrado) para que a View mostre mensagens claras sem quebrar a aplicação.

---
## 5. Compatibilidade e preservação dos contratos públicos

Para evitar incompatibilidades durante a integração entre o frontend e o backend, os contratos públicos já utilizados pela interface devem ser preservados ou adaptados mediante alinhamento prévio entre os integrantes do Grupo 6.

### 5.1. Métodos do BibliotecaController

Os seguintes métodos devem permanecer disponíveis, mantendo suas assinaturas e comportamentos compatíveis com o frontend:

Método	Finalidade
consultarAcervo()	Retornar a lista de materiais cadastrados.
pesquisarMaterial(String termo)	Pesquisar materiais pelo termo informado.
cadastrarLivro(int id, String titulo, String autor, int ano, String isbn, int paginas)	Cadastrar um livro.
cadastrarMangaHQ(int id, String titulo, String autor, int ano, int volume, String editora, String tipo)	Cadastrar um mangá ou HQ.
atualizarMaterial(ItemAcervo item)	Atualizar os dados de um material.
removerMaterial(int id)	Remover um material pelo identificador.
calcularPrazo(int id)	Consultar o prazo de devolução de um material.

Os tipos de retorno atualmente definidos também devem ser considerados no planejamento da integração:

* consultarAcervo() e pesquisarMaterial(String termo): ArrayList<ItemAcervo>;
* cadastrarLivro(...) e cadastrarMangaHQ(...): String;
* atualizarMaterial(...) e removerMaterial(...): boolean;
* calcularPrazo(int id): int.

Caso seja necessária alguma mudança nesses contratos, ela deverá ser discutida e aprovada pela equipe antes da alteração do código.

### 5.2. Compatibilidade da classe ItemAcervo

A classe abstrata ItemAcervo deve continuar disponibilizando os seguintes métodos de acesso utilizados pelo frontend:

* getId();
* getTitulo();
* getAutor();
* getAnoPublicacao();
* isDisponivel().

Esses métodos permitem que a interface consulte as informações comuns aos materiais cadastrados.

### 5.3. Compatibilidade das classes Livro e MangaHQs

As classes concretas também devem preservar os atributos específicos e seus respectivos métodos de acesso.

Livro:

* isbn;
* numeroPaginas;
* getIsbn();
* getNumeroPaginas().

MangaHQs:

* volume;
* editora;
* tipo;
* getVolume();
* getEditora();
* getTipo();
* getTipoMaterial().

Novos atributos, métodos e validações poderão ser adicionados, desde que não provoquem incompatibilidade com as funcionalidades existentes.

### 5.4. Evolução da arquitetura

A equipe poderá evoluir a arquitetura atual, incorporando:

* Camada Repository para abstrair o armazenamento e a consulta dos dados;
* Camada Service para concentrar as regras de negócio;
* Banco de dados SQLite para persistência;
* Novas entidades, como Leitor, Emprestimo e Reserva.

A introdução dessas camadas deverá manter a compatibilidade com os contratos públicos existentes ou prever uma adaptação coordenada do frontend e do backend.

### 5.5. Comunicação e alinhamento da equipe

Antes de modificar métodos públicos do BibliotecaController ou alterar os métodos de acesso das classes do Model, os integrantes deverão comunicar a mudança e alinhar os novos contratos.

Uriel deverá avisar a equipe antes de alterar os métodos públicos e disponibilizar sua versão original do backend para comparação.

Marcos ficará responsável por sinalizar eventuais necessidades de adaptação do frontend.

Rychard ficará responsável por registrar na documentação arquitetural os contratos existentes, as propostas de evolução e as decisões aprovadas pelo grupo.

Status: os contratos descritos representam a referência de compatibilidade para a integração. Alterações futuras dependem de alinhamento e aprovação da equipe.

___
## 6.  Fluxo de Comunicação (Visão Geral)

```text
[Usuário] --> [BibliotecaView (JavaFX)] --> [BibliotecaController] --> [Acervo (ArrayList<ItemAcervo>)]
                    ^                           |                             |
                    |                           +---- retorna dados/status ---+
                    +--- atualiza tela / alerta <---+

___


## Sistema híbrido de gerenciamento de capas

O Theoria contará com um sistema híbrido de gerenciamento de capas, permitindo utilizar imagens armazenadas localmente ou pesquisar sugestões em catálogos online.

### Importação local

O usuário poderá selecionar imagens do próprio computador para associá-las aos materiais cadastrados no acervo.

A referência da imagem será armazenada de forma compatível com a estratégia de persistência definida pela equipe.

### Pesquisa online

A pesquisa de capas será realizada por meio da Open Library API, mediante solicitação explícita do usuário.

A arquitetura prevê:

- `ProvedorCapas`: interface responsável por definir o contrato de consulta de provedores de capas.
- `ResultadoCapa`: representação dos dados de uma capa encontrada.
- Serviço de integração externa: responsável pela comunicação com a Open Library API.

### Persistência

O modelo de dados deverá prever os seguintes campos opcionais para os materiais:

- `referenciaCapa`: referência ou caminho da imagem.
- `origemCapa`: identifica se a capa é local ou externa.
- `identificadorExternoCapa`: identificador do catálogo externo, quando aplicável.

### Funcionamento offline

A pesquisa online depende de conexão com a internet. Sua indisponibilidade não deverá impedir o uso das imagens locais nem o funcionamento das demais funcionalidades da biblioteca.

### Diretrizes arquiteturais

- A pesquisa online deverá ocorrer somente mediante solicitação do usuário.
- A integração externa deverá permanecer desacoplada das entidades de domínio.
- Falhas de comunicação com a API deverão ser tratadas sem comprometer o acervo.
- A implementação inicial deverá preservar a compatibilidade com o backend existente.
- A persistência definitiva deverá seguir os contratos aprovados para integração com SQLite.
                                                     
---