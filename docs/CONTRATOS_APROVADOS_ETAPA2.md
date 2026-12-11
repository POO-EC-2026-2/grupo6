THEORIA — CONTRATOS DE SOFTWARE | ETAPA 2

Projeto: Theoria — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Data de referência das decisões técnicas: 11/12/2026
Versão: 2.0
Status: Especificação técnica alinhada às decisões aprovadas
Linguagem: Java
Arquitetura: MVC + Repository + Service
Persistência: SQLite + ORMLite

⸻

1. Objetivo

Este documento estabelece os contratos de software da Etapa 2 do Theoria, definindo atributos, tipos de dados, construtores, métodos públicos, parâmetros, retornos, responsabilidades e relacionamentos das classes.

A especificação deverá orientar a implementação do backend e a integração entre os integrantes do Grupo 6.

Os contratos deverão manter alinhamento com:

* Código atualmente existente na branch principal.
* Decisões técnicas aprovadas pela equipe em 11/12/2026.
* Requisitos funcionais e não funcionais da Etapa 2.
* Diagramas UML.
* Interface gráfica já desenvolvida.

As decisões aprovadas neste documento substituem propostas anteriores que apresentem valores ou comportamentos diferentes.

2. Decisões técnicas oficiais

As seguintes decisões foram aprovadas pela equipe em 11/12/2026:

Decisão	Definição
Limite de empréstimos simultâneos	4 materiais por leitor
Prazo para livros	14 dias
Prazo para mangás e HQs	7 dias
Quantidade de renovações	Até 2 por empréstimo
Renovação de empréstimo atrasado	Bloqueada
Renovação com reserva de outro leitor	Bloqueada
Fila de reservas	FIFO — ordem de solicitação
Material com histórico	Inativar e preservar histórico
Armazenamento das capas	Diretório gerenciado + referência no SQLite
Identificadores internos	Gerados pela persistência
Persistência	SQLite + ORMLite
Política de prazos	Preservar o polimorfismo atual

Essas definições são obrigatórias para a implementação.

3. Padrões técnicos e organização

3.1. Organização de pacotes

A estrutura lógica prevista será:

BibliotecaCultural/
└── src/
    ├── controller/
    ├── model/
    ├── repository/
    │   └── impl/
    ├── service/
    ├── exception/
    └── view/

Responsabilidades:

* model: entidades e enums.
* repository: interfaces de persistência.
* repository.impl: implementações dos repositórios com ORMLite.
* service: regras de negócio.
* controller: intermediação entre interface e serviços.
* exception: exceções específicas da aplicação.
* view: interface gráfica.

3.2. Convenções

* Atributos privados e encapsulados.
* Datas representadas por LocalDate.
* Identificadores internos gerados pela persistência.
* Consultas individuais utilizando Optional<T>.
* Consultas múltiplas utilizando List<T>.
* Estados representados por enums.
* Persistência realizada por SQLite com ORMLite.
* Operações que envolvam múltiplas alterações deverão utilizar transações.
* A interface não deverá acessar diretamente o banco de dados.
* Exceções JDBC não deverão ser expostas à camada de interface.
* O histórico de circulação deverá ser preservado.

3.3. Identificadores

Os IDs internos das novas entidades serão gerados automaticamente pela persistência.

As entidades Leitor, Emprestimo e Reserva utilizarão identificadores gerados pelo SQLite/ORMLite.

O material deverá seguir a mesma política de geração de identificadores na persistência, respeitando a compatibilidade com os contratos públicos já existentes.

Os métodos antigos que recebem identificadores deverão ser preservados como contratos de compatibilidade do frontend, mas não poderão permitir que a interface determine ou sobrescreva o identificador interno gerado pelo banco.

4. Contratos existentes — preservação obrigatória

As classes já existentes deverão manter compatibilidade com o frontend.

4.1. BibliotecaController

Pacote: controller

Responsabilidade: disponibilizar as operações de gerenciamento do acervo já utilizadas pela interface.

Atributo:

private final Acervo acervo;

Construtor:

public BibliotecaController();

Assinaturas públicas que deverão ser preservadas:

public String cadastrarLivro(
    int id,
    String titulo,
    String autor,
    int ano,
    String isbn,
    int paginas
);
public String cadastrarMangaHQ(
    int id,
    String titulo,
    String autor,
    int ano,
    int volume,
    String editora,
    String tipo
);
public ArrayList<ItemAcervo> consultarAcervo();
public ArrayList<ItemAcervo> pesquisarMaterial(String termo);
public boolean atualizarMaterial(ItemAcervo item);
public boolean removerMaterial(int id);
public int calcularPrazo(int id);

Compatibilidade: os métodos existentes deverão continuar disponíveis. A integração com a persistência deverá ser adaptada internamente, sem permitir que os IDs enviados pelo frontend substituam os IDs gerados pelo banco.

A remoção de materiais com histórico deverá resultar em inativação, preservando os registros de circulação.

4.2. ItemAcervo

Pacote: model

Responsabilidade: representar a classe abstrata base dos materiais disponíveis no acervo.

Atributos:

private int id;
private String titulo;
private String autor;
private int anoPublicacao;
private boolean disponivel;
private boolean ativo;
private String caminhoCapa;

Construtor principal para novos registros:

public ItemAcervo(
    String titulo,
    String autor,
    int anoPublicacao
);

Construtor de compatibilidade com o código existente:

public ItemAcervo(
    int id,
    String titulo,
    String autor,
    int anoPublicacao
);

Métodos:

public int getId();
public String getTitulo();
public String getAutor();
public int getAnoPublicacao();
public boolean isDisponivel();
public boolean isAtivo();
public String getCaminhoCapa();
public void setTitulo(String titulo);
public void setAutor(String autor);
public void setAnoPublicacao(int anoPublicacao);
public void setDisponivel(boolean disponivel);
public void setAtivo(boolean ativo);
public void setCaminhoCapa(String caminhoCapa);
public abstract int calcularPrazoDevolucao();

O identificador deverá ser gerado pela persistência nos novos registros. O construtor de compatibilidade não deverá permitir que um ID fornecido pelo frontend substitua o identificador persistido.

O atributo ativo permitirá inativar materiais sem apagar seus dados ou histórico.

O atributo disponivel representará a disponibilidade para circulação. Um material inativo não poderá receber novos empréstimos ou reservas.

O atributo caminhoCapa armazenará a referência ao arquivo de capa no diretório gerenciado, não a imagem diretamente no banco.

O método calcularPrazoDevolucao() deverá continuar abstrato.

4.3. Livro

Pacote: model

Herda de ItemAcervo.

Atributos:

private String isbn;
private int numeroPaginas;

Construtores:

public Livro(
    String titulo,
    String autor,
    int ano,
    String isbn,
    int paginas
);
public Livro(
    int id,
    String titulo,
    String autor,
    int ano,
    String isbn,
    int paginas
);

Métodos:

public String getIsbn();
public int getNumeroPaginas();
public void setIsbn(String isbn);
public void setNumeroPaginas(int paginas);
@Override
public int calcularPrazoDevolucao();

Regra: livros possuem prazo de empréstimo de 14 dias.

4.4. MangaHQs

Pacote: model

Herda de ItemAcervo.

Atributos:

private int volume;
private String editora;
private String tipo;

Construtores:

public MangaHQs(
    String titulo,
    String autor,
    int ano,
    int volume,
    String editora,
    String tipo
);
public MangaHQs(
    int id,
    String titulo,
    String autor,
    int ano,
    int volume,
    String editora,
    String tipo
);

Métodos:

public int getVolume();
public String getEditora();
public String getTipo();
public String getTipoMaterial();
public void setVolume(int volume);
public void setEditora(String editora);
public void setTipo(String tipo);
@Override
public int calcularPrazoDevolucao();

Regra: mangás e HQs possuem prazo de empréstimo de 7 dias.

5. Entidades da circulação

5.1. Leitor

Pacote: model

Responsabilidade: representar os usuários cadastrados no sistema.

Atributos:

private int id;
private String nome;
private String email;
private boolean ativo;

Construtores:

public Leitor(
    String nome,
    String email
);
public Leitor(
    int id,
    String nome,
    String email,
    boolean ativo
);

O segundo construtor deverá atender à reconstrução de entidades persistidas e à compatibilidade interna. O ID de novos registros será gerado pela persistência.

Métodos:

public int getId();
public String getNome();
public String getEmail();
public boolean isAtivo();
public void setNome(String nome);
public void setEmail(String email);
public void setAtivo(boolean ativo);

Regras:

* Nome e e-mail são obrigatórios.
* O e-mail deverá ser validado.
* O e-mail deverá ser único.
* Leitores inativos não poderão realizar novos empréstimos ou reservas.
* A inativação deverá preservar o histórico de circulação.

5.2. Emprestimo

Pacote: model

Responsabilidade: representar o empréstimo de um material por um leitor.

Atributos:

private int id;
private Leitor leitor;
private ItemAcervo material;
private LocalDate dataEmprestimo;
private LocalDate dataPrevistaDevolucao;
private LocalDate dataDevolucao;
private StatusEmprestimo status;
private int quantidadeRenovacoes;

Construtor:

public Emprestimo(
    Leitor leitor,
    ItemAcervo material,
    LocalDate dataEmprestimo,
    LocalDate dataPrevistaDevolucao
);

Construtor para reconstrução de registros persistidos:

public Emprestimo(
    int id,
    Leitor leitor,
    ItemAcervo material,
    LocalDate dataEmprestimo,
    LocalDate dataPrevistaDevolucao,
    LocalDate dataDevolucao,
    StatusEmprestimo status,
    int quantidadeRenovacoes
);

Métodos:

public int getId();
public Leitor getLeitor();
public ItemAcervo getMaterial();
public LocalDate getDataEmprestimo();
public LocalDate getDataPrevistaDevolucao();
public LocalDate getDataDevolucao();
public StatusEmprestimo getStatus();
public int getQuantidadeRenovacoes();
public void setDataPrevistaDevolucao(LocalDate data);
public void setDataDevolucao(LocalDate data);
public void setStatus(StatusEmprestimo status);
public void incrementarRenovacoes();
public boolean isAtrasado(LocalDate dataReferencia);

O atributo quantidadeRenovacoes substituirá o antigo atributo booleano renovado.

O limite permitido será de duas renovações por empréstimo.

O método isAtrasado() deverá retornar verdadeiro quando o empréstimo ainda estiver ativo e sua data prevista de devolução for anterior à data de referência.

5.3. StatusEmprestimo

Pacote: model

public enum StatusEmprestimo {
    ATIVO,
    DEVOLVIDO
}

O atraso será calculado pela comparação das datas, não sendo necessário manter um estado persistente duplicado.

5.4. Reserva

Pacote: model

Responsabilidade: representar a solicitação de reserva de um material por um leitor.

Atributos:

private int id;
private Leitor leitor;
private ItemAcervo material;
private LocalDate dataSolicitacao;
private StatusReserva status;

Construtor:

public Reserva(
    Leitor leitor,
    ItemAcervo material,
    LocalDate dataSolicitacao
);

Construtor para reconstrução de registros persistidos:

public Reserva(
    int id,
    Leitor leitor,
    ItemAcervo material,
    LocalDate dataSolicitacao,
    StatusReserva status
);

Métodos:

public int getId();
public Leitor getLeitor();
public ItemAcervo getMaterial();
public LocalDate getDataSolicitacao();
public StatusReserva getStatus();
public void setStatus(StatusReserva status);

A posição na fila será calculada pelo repositório, não armazenada como atributo independente.

5.5. StatusReserva

Pacote: model

public enum StatusReserva {
    AGUARDANDO,
    DISPONIVEL,
    ATENDIDA,
    CANCELADA
}

Significados:

* AGUARDANDO: aguardando liberação do material.
* DISPONIVEL: material liberado para atendimento da reserva.
* ATENDIDA: reserva concluída.
* CANCELADA: reserva cancelada.

6. Contratos de Repository

Os repositórios serão responsáveis pela persistência e consulta dos dados.

As implementações concretas utilizarão SQLite e ORMLite.

6.1. Repositorio<T, ID>

Pacote: repository

Interface genérica:

public interface Repositorio<T, ID> {
    T salvar(T entidade);
    Optional<T> buscarPorId(ID id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean removerPorId(ID id);
}

Comportamentos:

* salvar: persiste e retorna a entidade com seu identificador gerado.
* buscarPorId: retorna Optional.empty() quando não encontrar o registro.
* listarTodos: retorna todos os registros correspondentes.
* atualizar: retorna verdadeiro quando a atualização for realizada.
* removerPorId: retorna verdadeiro quando a remoção for realizada.

A exclusão física de registros com histórico de circulação deverá ser impedida.

6.2. AcervoRepository

Pacote: repository

public interface AcervoRepository
    extends Repositorio<ItemAcervo, Integer> {
    List<ItemAcervo> buscarPorTitulo(String termo);
    List<ItemAcervo> listarDisponiveis();
    List<ItemAcervo> listarAtivos();
    boolean inativar(int materialId);
}

A inativação deverá impedir novas operações de circulação sem apagar o material ou seu histórico.

6.3. LeitorRepository

Pacote: repository

public interface LeitorRepository
    extends Repositorio<Leitor, Integer> {
    Optional<Leitor> buscarPorEmail(String email);
    List<Leitor> listarAtivos();
}

O e-mail deverá possuir restrição de unicidade na persistência.

6.4. EmprestimoRepository

Pacote: repository

public interface EmprestimoRepository
    extends Repositorio<Emprestimo, Integer> {
    List<Emprestimo> listarPorLeitor(int leitorId);
    List<Emprestimo> listarAtivos();
    List<Emprestimo> listarAtrasados(LocalDate dataReferencia);
    List<Emprestimo> listarPorMaterial(int materialId);
    int contarAtivosPorLeitor(int leitorId);
    boolean existeEmprestimoAtivo(int materialId);
}

O histórico deverá incluir empréstimos ativos e devolvidos.

6.5. ReservaRepository

Pacote: repository

public interface ReservaRepository
    extends Repositorio<Reserva, Integer> {
    List<Reserva> listarPorLeitor(int leitorId);
    List<Reserva> listarPorMaterial(int materialId);
    List<Reserva> listarFilaPorMaterial(int materialId);
    Optional<Reserva> buscarProximaReserva(int materialId);
    boolean existeReservaAtiva(int materialId);
    boolean existeReservaPorLeitor(
        int leitorId,
        int materialId
    );
}

A fila deverá seguir FIFO, ordenada por:

1. Data da solicitação em ordem crescente.
2. Identificador em ordem crescente em caso de empate.

Reservas canceladas e atendidas não integrarão a fila de espera.

7. Contratos de Service

Os serviços deverão concentrar as regras de negócio e utilizar os
repositórios e o GerenciadorTransacao por injeção de dependência.

O GerenciadorTransacao será responsável por controlar o início,
a confirmação e o rollback das transações SQLite.

Os serviços deverão iniciar a transação antes de operações que
envolvam múltiplas alterações relacionadas, confirmar somente
quando todas as operações forem concluídas e executar rollback
em caso de falha.

Nenhum Controller ou componente de interface poderá controlar
diretamente as transações.

7.1. LeitorService

Pacote: service

Atributos:

private final LeitorRepository leitorRepository;
private final GerenciadorTransacao gerenciadorTransacao;

Construtor:

public LeitorService(
    LeitorRepository leitorRepository,
    GerenciadorTransacao gerenciadorTransacao
);

Métodos:

public Leitor cadastrarLeitor(Leitor leitor);
public Optional<Leitor> buscarLeitorPorId(int id);
public Optional<Leitor> buscarLeitorPorEmail(String email);
public List<Leitor> listarLeitores();
public List<Leitor> listarLeitoresAtivos();
public Leitor atualizarLeitor(Leitor leitor);
public void inativarLeitor(int leitorId);

Responsabilidades:

* Validar dados obrigatórios.
* Impedir e-mails duplicados.
* Impedir operações de circulação por leitores inativos.
* Preservar o histórico do leitor.
* Utilizar o GerenciadorTransacao nas operações transacionais.

7.2. EmprestimoService

Pacote: service

Atributos:

private final EmprestimoRepository emprestimoRepository;
private final LeitorRepository leitorRepository;
private final AcervoRepository acervoRepository;
private final ReservaRepository reservaRepository;
private final GerenciadorTransacao gerenciadorTransacao;

Construtor:

public EmprestimoService(
    EmprestimoRepository emprestimoRepository,
    LeitorRepository leitorRepository,
    AcervoRepository acervoRepository,
    ReservaRepository reservaRepository,
    GerenciadorTransacao gerenciadorTransacao
);

Métodos:

public Emprestimo realizarEmprestimo(
    int leitorId,
    int materialId,
    LocalDate dataEmprestimo
);

public Emprestimo registrarDevolucao(
    int emprestimoId,
    LocalDate dataDevolucao
);

public Emprestimo renovarEmprestimo(
    int emprestimoId,
    LocalDate novaDataPrevista
);

public Optional<Emprestimo> buscarEmprestimoPorId(int id);
public List<Emprestimo> listarEmprestimosPorLeitor(int leitorId);
public List<Emprestimo> listarEmprestimosAtivos();

public List<Emprestimo> listarEmprestimosAtrasados(
    LocalDate dataReferencia
);

public List<Emprestimo> consultarHistoricoPorLeitor(int leitorId);
public List<Emprestimo> consultarHistoricoPorMaterial(int materialId);

Regras obrigatórias:

1. O leitor deverá existir e estar ativo.
2. O material deverá existir e estar ativo.
3. O material deverá estar disponível para empréstimo.
4. O leitor poderá possuir no máximo quatro empréstimos simultâneos.
5. Livros terão prazo de 14 dias.
6. Mangás e HQs terão prazo de 7 dias.
7. Cada empréstimo poderá receber até duas renovações.
8. Empréstimos atrasados não poderão ser renovados.
9. A renovação será bloqueada quando existir reserva válida de outro leitor.
10. A devolução deverá registrar a data efetiva e atualizar o status.
11. O histórico deverá ser preservado.
12. As operações deverão manter a consistência da disponibilidade e da fila de reservas.

O prazo inicial deverá ser obtido exclusivamente pelo método polimórfico:

material.calcularPrazoDevolucao();

Não deverá ser implementada uma segunda regra independente de prazo
que duplique os valores de 14 e 7 dias.

A renovação deverá atualizar a data prevista e incrementar
quantidadeRenovacoes, respeitando o limite de duas renovações.

As operações que alterem simultaneamente empréstimos, materiais
ou reservas deverão utilizar uma única transação.

7.3. ReservaService

Pacote: service

Atributos:

private final ReservaRepository reservaRepository;
private final LeitorRepository leitorRepository;
private final AcervoRepository acervoRepository;
private final EmprestimoRepository emprestimoRepository;
private final GerenciadorTransacao gerenciadorTransacao;

Construtor:

public ReservaService(
    ReservaRepository reservaRepository,
    LeitorRepository leitorRepository,
    AcervoRepository acervoRepository,
    EmprestimoRepository emprestimoRepository,
    GerenciadorTransacao gerenciadorTransacao
);

Métodos:

public Reserva realizarReserva(
    int leitorId,
    int materialId,
    LocalDate dataSolicitacao
);

public void cancelarReserva(int reservaId);
public Optional<Reserva> buscarReservaPorId(int id);
public List<Reserva> listarReservasPorLeitor(int leitorId);
public List<Reserva> listarReservasPorMaterial(int materialId);
public List<Reserva> consultarFila(int materialId);
public Optional<Reserva> consultarProximaReserva(int materialId);
public void atualizarFila(int materialId);

Regras:

* Somente leitores ativos poderão reservar.
* Não poderá existir reserva ativa duplicada do mesmo material pelo mesmo leitor.
* A fila deverá respeitar FIFO.
* O cancelamento deverá preservar o registro e alterar seu status.
* A liberação de material deverá respeitar a ordem de reserva.
* Materiais inativos não poderão receber novas reservas.
* Operações que alterem reservas e disponibilidade deverão utilizar transação.

7.4. AcervoService

Pacote: service

Atributos:

private final AcervoRepository acervoRepository;
private final GerenciadorTransacao gerenciadorTransacao;

Construtor:

public AcervoService(
    AcervoRepository acervoRepository,
    GerenciadorTransacao gerenciadorTransacao
);

Métodos:

public Optional<ItemAcervo> buscarPorId(int id);
public List<ItemAcervo> consultarAcervo();
public List<ItemAcervo> pesquisarMaterial(String termo);
public boolean cadastrarMaterial(ItemAcervo item);
public boolean atualizarMaterial(ItemAcervo item);
public boolean removerMaterial(int id);

Responsabilidades:

* Centralizar as operações de gerenciamento do acervo.
* Preservar os dados específicos de Livro e MangaHQs.
* Coordenar a persistência dos dados comuns e específicos do material.
* Utilizar uma única transação no cadastro de um material,
  incluindo a inserção na tabela material e na tabela específica
  correspondente ao subtipo.
* Executar rollback caso qualquer etapa do cadastro falhe.
* Impedir exclusão física de materiais com histórico de circulação.
* Utilizar inativação quando houver histórico associado.
* Preservar a referência caminhoCapa durante atualizações.

7.5. GerenciadorTransacao

Pacote: persistence

Responsabilidade: controlar transações no banco SQLite.

Atributo:

private final Connection conexao;

Construtor:

public GerenciadorTransacao(Connection conexao);

Métodos:

public void iniciar();
public void confirmar();
public void rollback();

Responsabilidades:

* Iniciar transações SQLite.
* Confirmar operações concluídas com sucesso.
* Desfazer alterações em caso de falha.
* Garantir que operações relacionadas sejam executadas atomicamente.
* Propagar falhas de persistência por meio de RepositorioException.

A mesma transação deverá abranger todas as alterações relacionadas
de uma operação de negócio, sem confirmações parciais.

8. Contrato do Controller de circulação

8.1. CirculacaoController

Pacote: controller

Responsabilidade: intermediar a interface gráfica e os serviços de circulação.

Atributos:

private final LeitorService leitorService;
private final EmprestimoService emprestimoService;
private final ReservaService reservaService;

Construtor:

public CirculacaoController(
    LeitorService leitorService,
    EmprestimoService emprestimoService,
    ReservaService reservaService
);

Métodos:

public Leitor cadastrarLeitor(Leitor leitor);
public List<Leitor> consultarLeitores();
public Leitor atualizarLeitor(Leitor leitor);
public void inativarLeitor(int leitorId);
public Emprestimo realizarEmprestimo(
    int leitorId,
    int materialId,
    LocalDate dataEmprestimo
);
public Emprestimo registrarDevolucao(
    int emprestimoId,
    LocalDate dataDevolucao
);
public Emprestimo renovarEmprestimo(
    int emprestimoId,
    LocalDate novaDataPrevista
);
public Reserva realizarReserva(
    int leitorId,
    int materialId,
    LocalDate dataSolicitacao
);
public void cancelarReserva(int reservaId);
public List<Emprestimo> consultarEmprestimosAtivos();
public List<Emprestimo> consultarAtrasados(
    LocalDate dataReferencia
);
public List<Emprestimo> consultarHistorico(int leitorId);
public List<Reserva> consultarFila(int materialId);

O controller não deverá conter regras de negócio. As operações deverão ser encaminhadas aos respectivos serviços.

9. Exceções

Pacote: exception

9.1. RegraNegocioException

public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem);
    public RegraNegocioException(
        String mensagem,
        Throwable causa
    );
}

Representa violações de regras de negócio, como:

* Leitor inativo.
* Limite de quatro empréstimos excedido.
* Material indisponível ou inativo.
* Empréstimo já devolvido.
* Limite de renovações atingido.
* Empréstimo atrasado.
* Reserva duplicada.
* Renovação bloqueada por reserva de outro leitor.

9.2. RepositorioException

public class RepositorioException extends RuntimeException {
    public RepositorioException(String mensagem);
    public RepositorioException(
        String mensagem,
        Throwable causa
    );
}

Representa falhas de persistência.

As exceções específicas do ORMLite ou SQLite deverão ser encapsuladas por essa exceção antes de chegar à camada de serviço ou interface.

10. Persistência SQLite + ORMLite

A persistência utilizará SQLite com ORMLite para mapeamento objeto-relacional.

As entidades persistidas deverão possuir os mapeamentos necessários, incluindo:

* @DatabaseTable para identificação das tabelas.
* @DatabaseField para identificação dos campos.
* generatedId = true para identificadores gerados automaticamente.
* foreign = true para relacionamentos quando aplicável.
* Construtor sem argumentos com visibilidade compatível com o ORMLite.

A implementação deverá encapsular o acesso ao banco nos repositórios.

10.1. Tabela leitor

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY AUTOINCREMENT
nome	TEXT	NOT NULL
email	TEXT	NOT NULL, UNIQUE
ativo	INTEGER	NOT NULL

10.2. Tabela material

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY AUTOINCREMENT
titulo	TEXT	NOT NULL
autor	TEXT	NOT NULL
ano_publicacao	INTEGER	NOT NULL
tipo_material	TEXT	NOT NULL
disponivel	INTEGER	NOT NULL
ativo	INTEGER	NOT NULL
caminho_capa	TEXT	NULL

Os dados específicos de livros e mangás/HQs deverão ser persistidos sem perda de informações:

* Livro: ISBN e número de páginas.
* Mangá/HQ: volume, editora e tipo.

A estratégia de mapeamento da herança deverá preservar o polimorfismo de ItemAcervo e permitir reconstruir corretamente o tipo concreto do material.

10.3. Tabela emprestimo

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY AUTOINCREMENT
leitor_id	INTEGER	FOREIGN KEY
material_id	INTEGER	FOREIGN KEY
data_emprestimo	TEXT	NOT NULL
data_prevista_devolucao	TEXT	NOT NULL
data_devolucao	TEXT	NULL
status	TEXT	NOT NULL
quantidade_renovacoes	INTEGER	NOT NULL

10.4. Tabela reserva

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY AUTOINCREMENT
leitor_id	INTEGER	FOREIGN KEY
material_id	INTEGER	FOREIGN KEY
data_solicitacao	TEXT	NOT NULL
status	TEXT	NOT NULL

10.5. Regras de persistência

* IDs gerados pela persistência.
* Chaves estrangeiras para preservar integridade referencial.
* Datas armazenadas no formato ISO yyyy-MM-dd.
* Transações nas operações que envolvam alterações relacionadas.
* Histórico preservado.
* Exclusão física impedida quando houver registros de circulação associados.
* Inativação utilizada para retirar materiais e leitores de operação sem perder registros.

11. Gerenciamento de capas

O armazenamento das capas seguirá a decisão aprovada: diretório gerenciado + referência no SQLite.

O arquivo de imagem deverá permanecer no diretório administrado pela aplicação.

O banco de dados armazenará somente a referência ao arquivo, por meio do campo caminho_capa.

Responsabilidades:

* Importar capas locais.
* Permitir pesquisa online de capas.
* Gerenciar a associação entre material e capa.
* Preservar a referência da capa durante consultas e reconstrução dos materiais.
* Evitar armazenar o conteúdo binário da imagem diretamente no SQLite.
* Tratar arquivos inexistentes sem comprometer o cadastro do material.

A implementação deverá preservar os componentes já existentes de gerenciamento de capas, pesquisa online e cadastro assistido.

A persistência das capas deverá ser integrada à estrutura atual, sem duplicar serviços ou mecanismos já implementados.

12. Relacionamentos entre entidades

O modelo deverá respeitar:

Leitor 1 -------- 0..* Emprestimo
Leitor 1 -------- 0..* Reserva
ItemAcervo 1 ---- 0..* Emprestimo
ItemAcervo 1 ---- 0..* Reserva
Livro -----------|> ItemAcervo
MangaHQs --------|> ItemAcervo

Um leitor poderá possuir diversos empréstimos e reservas ao longo do tempo.

Um material poderá estar associado a vários empréstimos históricos e reservas.

Cada empréstimo e cada reserva deverão estar associados a exatamente um leitor e um material.

O histórico deverá continuar disponível mesmo após devolução, cancelamento ou inativação.

13. Regras de negócio consolidadas

Código	Regra
RN01	Um leitor poderá possuir no máximo 4 empréstimos simultâneos.
RN02	Livros terão prazo de empréstimo de 14 dias.
RN03	Mangás e HQs terão prazo de empréstimo de 7 dias.
RN04	Cada empréstimo poderá receber até 2 renovações.
RN05	Empréstimos atrasados não poderão ser renovados.
RN06	Renovação será bloqueada quando houver reserva válida de outro leitor.
RN07	A fila de reservas deverá respeitar FIFO.
RN08	Leitores inativos não poderão realizar novos empréstimos ou reservas.
RN09	O histórico de empréstimos e reservas deverá ser preservado.
RN10	O banco deverá respeitar a integridade referencial.
RN11	A disponibilidade deverá ser atualizada conforme empréstimos, devoluções e reservas.
RN12	Não será permitida reserva ativa duplicada do mesmo material pelo mesmo leitor.
RN13	Materiais com histórico de circulação deverão ser inativados, não excluídos fisicamente.
RN14	Os identificadores internos deverão ser gerados pela persistência.
RN15	As capas serão armazenadas em diretório gerenciado, com referência no SQLite.
RN16	A política de prazos deverá preservar o polimorfismo de ItemAcervo.

14. Pontos de integração e implementação

Para evitar incompatibilidades entre os integrantes:

1. As entidades deverão seguir os atributos e assinaturas definidos.
2. Os identificadores internos deverão ser gerados pela persistência.
3. Os repositórios deverão implementar as interfaces especificadas.
4. Os serviços deverão centralizar as regras de negócio.
5. O controller de circulação deverá encaminhar as operações aos serviços.
6. A persistência deverá utilizar SQLite + ORMLite.
7. O gerenciamento de capas deverá utilizar diretório gerenciado e referência no banco.
8. Os contratos públicos existentes do frontend deverão ser preservados.
9. Não deverão ser criadas classes ou serviços duplicados.
10. Qualquer alteração nos contratos deverá ser alinhada entre os integrantes antes da implementação.
11. O código, a documentação e os diagramas UML deverão permanecer sincronizados.

15. Critérios de validação

A implementação será considerada compatível quando:

* As entidades possuírem os atributos e métodos definidos.
* Os construtores respeitarem os contratos.
* Os IDs forem gerados automaticamente pela persistência.
* Os repositórios implementarem as interfaces.
* O ORMLite realizar corretamente o mapeamento das entidades.
* Os serviços aplicarem as regras de negócio.
* O limite de quatro empréstimos simultâneos for respeitado.
* As duas renovações forem controladas corretamente.
* Os bloqueios de renovação forem aplicados.
* A fila FIFO funcionar corretamente.
* A inativação preservar os históricos.
* O gerenciamento de capas utilizar diretório e referência SQLite.
* Os contratos antigos do frontend continuarem funcionando.
* Os testes unitários e de integração validarem os cenários de sucesso e falha.

16. Histórico de versões

Versão	Descrição
1.0	Primeira definição dos contratos da Etapa 2.
2.0	Atualização conforme decisões técnicas aprovadas em 11/12/2026: quatro empréstimos simultâneos, duas renovações, IDs gerados pela persistência, SQLite + ORMLite, inativação com histórico preservado e armazenamento gerenciado de capas.

Referência oficial: decisões técnicas aprovadas pela equipe do Theoria em 11/12/2026.

Este documento deverá ser utilizado como referência para a implementação e atualização dos diagramas UML da Etapa 2.
