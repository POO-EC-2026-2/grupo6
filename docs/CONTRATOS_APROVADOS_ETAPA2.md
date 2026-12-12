THEORIA — CONTRATOS DE SOFTWARE | ETAPA 2

Projeto: Theoria — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Data de referência das decisões técnicas: 11/12/2026
Versão: 2.1
Status: Contratos revisados conforme a implementação encontrada na branch docs/finalizacao-etapa2
Linguagem: Java
Arquitetura: MVC + Service + Repository
Persistência: SQLite + ORMLite

⸻

1. Objetivo

Este documento registra os contratos de software da Etapa 2 do Theoria, incluindo entidades, serviços, repositórios, controllers, persistência e gerenciamento de capas.

A versão 2.1 atualiza as assinaturas e os relacionamentos para refletir a organização encontrada no código da branch docs/finalizacao-etapa2.

Este documento distingue:

* Decisão aprovada: regra ou comportamento definido pela equipe.
* Contrato implementado: assinatura ou responsabilidade identificada no código.
* Ponto de atenção: diferença entre a especificação anterior e a implementação que precisa ser conhecida e, quando necessário, alinhada pela equipe.

A existência de uma implementação não significa que seus testes já tenham sido executados ou aprovados.

2. Decisões técnicas oficiais

As seguintes regras foram aprovadas pela equipe em 11/12/2026:

Decisão	Definição
Limite de empréstimos simultâneos	4 materiais por leitor
Prazo para livros	14 dias
Prazo para mangás e HQs	7 dias
Quantidade de renovações	Até 2 por empréstimo
Renovação de empréstimo atrasado	Bloqueada
Renovação com reserva de outro leitor	Bloqueada
Fila de reservas	FIFO
Material com histórico	Inativar e preservar histórico
Armazenamento das capas	Diretório gerenciado e referência no SQLite
Identificadores internos	Gerados pela persistência
Persistência	SQLite + ORMLite
Política de prazos	Preservar o polimorfismo

Essas regras continuam sendo a referência funcional da Etapa 2.

3. Organização atual dos pacotes

A estrutura identificada na implementação é:

BibliotecaCultural/
├── controller/
│   ├── BibliotecaController.java
│   ├── CatalogoController.java
│   ├── CirculacaoController.java
│   └── LeitorController.java
├── model/
│   ├── ItemAcervo.java
│   ├── Livro.java
│   ├── MangaHQs.java
│   ├── Leitor.java
│   ├── Emprestimo.java
│   ├── Reserva.java
│   ├── StatusEmprestimo.java
│   └── StatusReserva.java
├── repository/
│   ├── Repositorio.java
│   ├── AcervoRepository.java
│   ├── LeitorRepository.java
│   ├── EmprestimoRepository.java
│   ├── ReservaRepository.java
│   └── implementações ORMLite
├── service/
│   ├── acervo/
│   │   └── AcervoService.java
│   ├── leitor/
│   │   └── LeitorService.java
│   ├── emprestimo/
│   │   └── EmprestimoService.java
│   ├── reserva/
│   │   └── ReservaService.java
│   ├── capas/
│   │   ├── CapaService.java
│   │   ├── ArmazenadorCapas.java
│   │   └── OpenLibraryService.java
│   └── catalogo/
│       ├── CatalogoService.java
│       └── EdicaoService.java
├── persistence/
│   └── GerenciadorTransacao.java
├── exception/
└── view/

Os pacotes representam responsabilidades distintas:

* model: entidades e estados do domínio.
* repository: contratos e implementações de persistência.
* service: regras de negócio e coordenação das operações.
* controller: intermediação entre interface e serviços.
* persistence: gerenciamento de transações e infraestrutura de banco.
* exception: exceções específicas.
* view: interface gráfica.

4. Entidades do domínio

4.1. ItemAcervo

Pacote: model

Classe abstrata que representa os materiais do acervo.

Atributos principais:

private int id;
private String titulo;
private String autor;
private int anoPublicacao;
private boolean disponivel;
private boolean ativo;
private String caminhoCapa;

Construtores:

* Construtor protegido sem argumentos para suporte à persistência.
* Construtor para novos materiais sem identificador informado.
* Construtor protegido de compatibilidade para as subclasses.

Métodos públicos:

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

O identificador dos novos registros deverá ser gerado pela persistência.

O campo caminhoCapa armazena a referência ao arquivo de imagem, não seu conteúdo binário.

O método calcularPrazoDevolucao() mantém o comportamento polimórfico das subclasses.

4.2. Livro

Pacote: model

Herda de ItemAcervo.

Atributos específicos:

private String isbn;
private int numeroPaginas;

Construtores:

* Construtor para novos livros sem ID informado.
* Construtor de compatibilidade com ID.

Métodos:

public String getIsbn();
public int getNumeroPaginas();
public void setIsbn(String isbn);
public void setNumeroPaginas(int paginas);
@Override
public int calcularPrazoDevolucao();

Regra aprovada: prazo de empréstimo de 14 dias.

4.3. MangaHQs

Pacote: model

Herda de ItemAcervo.

Atributos específicos:

private int volume;
private String editora;
private String tipo;

Construtores:

* Construtor para novos materiais sem ID informado.
* Construtor de compatibilidade com ID.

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

Regra aprovada: prazo de empréstimo de 7 dias.

4.4. Leitor

Pacote: model

Representa uma pessoa cadastrada na biblioteca.

Atributos:

private int id;
private String nome;
private String email;
private boolean ativo;

Construtores:

public Leitor(String nome, String email);
public Leitor(
    int id,
    String nome,
    String email,
    boolean ativo
);

Existe também construtor protegido sem argumentos para suporte à persistência.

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
* O e-mail deve ser validado e único.
* Leitores inativos não podem realizar novos empréstimos ou reservas.
* A inativação deve preservar o histórico.

4.5. Emprestimo

Pacote: model

Representa a circulação de um material por um leitor.

Atributos:

private int id;
private Leitor leitor;
private ItemAcervo material;
private LocalDate dataEmprestimo;
private LocalDate dataPrevistaDevolucao;
private LocalDate dataDevolucao;
private StatusEmprestimo status;
private int quantidadeRenovacoes;

Construtores:

* Construtor para novo empréstimo.
* Construtor para reconstrução de registro persistido, incluindo ID, datas, status e quantidade de renovações.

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

O controle de renovações utiliza quantidadeRenovacoes, com limite aprovado de duas renovações.

4.6. StatusEmprestimo

Pacote: model

public enum StatusEmprestimo {
    ATIVO,
    DEVOLVIDO
}

O atraso é calculado pela comparação entre a data prevista e a data de referência, considerando somente empréstimos ativos.

4.7. Reserva

Pacote: model

Representa uma solicitação de reserva de material.

Atributos:

private int id;
private Leitor leitor;
private ItemAcervo material;
private LocalDate dataSolicitacao;
private StatusReserva status;

Construtores:

* Construtor para nova reserva.
* Construtor para reconstrução de registro persistido.

Métodos:

public int getId();
public Leitor getLeitor();
public ItemAcervo getMaterial();
public LocalDate getDataSolicitacao();
public StatusReserva getStatus();
public void setStatus(StatusReserva status);

A posição na fila é determinada pelas consultas de reserva, não por um atributo independente da entidade.

4.8. StatusReserva

Pacote: model

public enum StatusReserva {
    AGUARDANDO,
    DISPONIVEL,
    ATENDIDA,
    CANCELADA
}

Significados:

* AGUARDANDO: aguardando liberação.
* DISPONIVEL: material liberado para atendimento da reserva.
* ATENDIDA: reserva concluída.
* CANCELADA: reserva cancelada.

5. Contratos de Repository

As interfaces de repositório estão no pacote repository. As implementações concretas utilizam ORMLite e SQLite.

5.1. Repositorio<T, ID>

public interface Repositorio<T, ID> {
    T salvar(T entidade);
    Optional<T> buscarPorId(ID id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean removerPorId(ID id);
}

Responsabilidades:

* Persistir entidades.
* Consultar por identificador.
* Listar registros.
* Atualizar entidades.
* Executar a operação de remoção definida pela implementação concreta.

A operação removerPorId não deve ser interpretada automaticamente como autorização para excluir fisicamente registros com histórico. A regra de preservação histórica continua obrigatória.

5.2. AcervoRepository

public interface AcervoRepository
    extends Repositorio<ItemAcervo, Integer> {
    List<ItemAcervo> buscarPorTitulo(String termo);
    List<ItemAcervo> listarDisponiveis();
    List<ItemAcervo> listarAtivos();
    boolean inativar(int materialId);
}

5.3. LeitorRepository

public interface LeitorRepository
    extends Repositorio<Leitor, Integer> {
    Optional<Leitor> buscarPorEmail(String email);
    List<Leitor> listarAtivos();
}

5.4. EmprestimoRepository

public interface EmprestimoRepository
    extends Repositorio<Emprestimo, Integer> {
    List<Emprestimo> listarPorLeitor(int leitorId);
    List<Emprestimo> listarAtivos();
    List<Emprestimo> listarAtrasados(LocalDate dataReferencia);
    List<Emprestimo> listarPorMaterial(int materialId);
    int contarAtivosPorLeitor(int leitorId);
    boolean existeEmprestimoAtivo(int materialId);
}

5.5. ReservaRepository

public interface ReservaRepository
    extends Repositorio<Reserva, Integer> {
    List<Reserva> listarPorLeitor(int leitorId);
    List<Reserva> listarPorMaterial(int materialId);
    List<Reserva> listarFilaPorMaterial(int materialId);
    Optional<Reserva> buscarProximaReserva(int materialId);
    boolean existeReservaAtiva(int materialId);
    boolean existeReservaPorLeitor(int leitorId, int materialId);
}

A fila deve respeitar FIFO, utilizando a data de solicitação em ordem crescente e o identificador como critério de desempate, conforme a decisão aprovada.

6. Contratos de Service

Os serviços concentram as regras de negócio e utilizam repositórios e o gerenciador de transações.

As assinaturas abaixo refletem os serviços identificados na implementação atual.

6.1. AcervoService

Pacote: service.acervo

Atributos principais:

private final AcervoRepository repositorio;
private final ReservaRepository reservaRepository;
private final GerenciadorTransacao transacao;

Construtores identificados:

public AcervoService(
    AcervoRepository repositorio,
    GerenciadorTransacao transacao
);
public AcervoService(
    AcervoRepository repositorio,
    ReservaRepository reservaRepository,
    GerenciadorTransacao transacao
);

Métodos públicos:

public ItemAcervo cadastrar(ItemAcervo material);
public Optional<ItemAcervo> buscarPorId(int id);
public List<ItemAcervo> listarTodos();
public List<ItemAcervo> listarAtivos();
public List<ItemAcervo> listarDisponiveis();
public List<ItemAcervo> buscarPorTitulo(String termo);
public boolean atualizar(ItemAcervo material);
public boolean inativar(int id);
public boolean remover(int id);

Responsabilidades:

* Cadastrar materiais.
* Consultar materiais.
* Atualizar dados.
* Inativar materiais preservando histórico.
* Coordenar transações de persistência.
* Quando configurado com ReservaRepository, cancelar reservas ativas associadas ao material durante sua inativação, preservando os registros.

O método remover(int id) funciona como alias para a inativação lógica.

6.2. LeitorService

Pacote: service.leitor

Atributos principais:

private final LeitorRepository repositorio;
private final ReservaRepository reservaRepository;
private final GerenciadorTransacao transacao;

Construtores identificados:

public LeitorService(
    LeitorRepository repositorio,
    GerenciadorTransacao transacao
);
public LeitorService(
    LeitorRepository repositorio,
    ReservaRepository reservaRepository,
    GerenciadorTransacao transacao
);

Métodos públicos:

public Leitor cadastrar(String nome, String email);
public Optional<Leitor> buscarPorId(int id);
public Optional<Leitor> buscarPorEmail(String email);
public List<Leitor> listarTodos();
public List<Leitor> listarAtivos();
public boolean atualizar(Leitor leitor);
public boolean inativar(int leitorId);

Responsabilidades:

* Validar os dados do leitor.
* Impedir e-mails duplicados.
* Cadastrar e consultar leitores.
* Atualizar dados.
* Inativar sem apagar o histórico.
* Quando configurado com ReservaRepository, cancelar reservas ativas do leitor durante a inativação, preservando os registros.

6.3. EmprestimoService

Pacote: service.emprestimo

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

Métodos públicos:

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

Responsabilidades:

* Validar leitor e material.
* Impedir empréstimos por leitores inativos.
* Impedir empréstimos de materiais inativos.
* Controlar disponibilidade.
* Respeitar o limite de quatro empréstimos simultâneos.
* Calcular o prazo inicial pelo método polimórfico calcularPrazoDevolucao().
* Registrar devoluções.
* Controlar as duas renovações permitidas.
* Bloquear renovação de empréstimo atrasado.
* Bloquear renovação quando houver reserva válida de outro leitor.
* Coordenar alterações relacionadas em uma única transação.
* Preservar o histórico.

6.4. ReservaService

Pacote: service.reserva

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

Métodos públicos:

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

Responsabilidades:

* Validar leitor e material.
* Impedir reservas por leitores inativos.
* Impedir reservas de materiais inativos.
* Impedir reserva ativa duplicada do mesmo leitor para o mesmo material.
* Preservar a ordem FIFO.
* Cancelar reservas sem apagar seus registros.
* Atualizar a fila e a disponibilidade.
* Coordenar alterações relacionadas em transações.

6.5. CapaService

Pacote: service.capas

Atributos:

private final AcervoService acervoService;
private final ArmazenadorCapas armazenador;

Construtor:

public CapaService(
    AcervoService acervoService,
    ArmazenadorCapas armazenador
);

Métodos públicos:

public boolean salvar(int materialId, Image imagem)
    throws IOException;
public Image carregar(int materialId)
    throws IOException;
public boolean remover(int materialId)
    throws IOException;

Responsabilidades:

* Salvar uma capa no armazenamento local.
* Atualizar a referência da capa no material.
* Carregar a imagem associada ao material.
* Remover a referência persistida e solicitar a remoção do arquivo.
* Tratar falhas de atualização e limpeza dos arquivos antigos.

6.6. ArmazenadorCapas

Pacote: service.capas

Responsável pela manipulação dos arquivos de imagem.

Métodos públicos identificados:

public ArmazenadorCapas();
public String salvar(int materialId, Image imagem)
    throws IOException;
public Image carregar(String caminhoCapa)
    throws IOException;
public boolean remover(String caminhoCapa)
    throws IOException;

O diretório gerenciado é:

dados/capas

O armazenamento utiliza arquivos PNG e referências relativas persistidas no material.

A implementação também realiza validações de imagem, dimensões, quantidade de pixels e pertencimento do arquivo ao diretório gerenciado.

6.7. OpenLibraryService e CatalogoService

O projeto possui componentes distintos para pesquisa de obras e gerenciamento de capas.

OpenLibraryService implementa o contrato ProvedorCapas e participa da pesquisa de capas online.

CatalogoService, no pacote service.catalogo, é responsável pela pesquisa de obras e interpretação das respostas do catálogo externo.

Não se deve tratar esses serviços como se fossem um único componente ou atribuir a um deles operações que pertencem ao outro.

7. Contratos de Controller

7.1. CatalogoController

Pacote: controller

Construtor:

public CatalogoController(AcervoService acervoService);

Responsabilidades:

* Encaminhar cadastro de livros e mangás/HQs.
* Consultar e pesquisar materiais.
* Atualizar materiais.
* Inativar materiais.
* Calcular o prazo conforme o tipo concreto do material.

Métodos públicos principais:

public ItemAcervo cadastrarLivroRetornandoMaterial(
    int id,
    String titulo,
    String autor,
    int ano,
    String isbn,
    int paginas
);
public ItemAcervo cadastrarMangaHQRetornandoMaterial(
    int id,
    String titulo,
    String autor,
    int ano,
    int volume,
    String editora,
    String tipo
);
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

Os parâmetros id dos métodos de compatibilidade são preservados para integração com a interface antiga. O cadastro atual instancia o material sem utilizar esse parâmetro como identificador persistido.

7.2. LeitorController

Pacote: controller

Construtor:

public LeitorController(LeitorService leitorService);

Métodos:

public Leitor cadastrar(String nome, String email);
public Optional<Leitor> buscarPorId(int id);
public Optional<Leitor> buscarPorEmail(String email);
public List<Leitor> listarTodos();
public List<Leitor> listarAtivos();
public boolean atualizar(Leitor leitor);
public boolean inativar(int leitorId);

O controller encaminha as operações para LeitorService, sem concentrar regras de negócio.

7.3. CirculacaoController

Pacote: controller

Construtor:

public CirculacaoController(
    EmprestimoService emprestimoService,
    ReservaService reservaService
);

Métodos de empréstimo:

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

Métodos de reserva:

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

7.4. BibliotecaController

Pacote: controller

A implementação atual funciona como ponto de composição dos controllers especializados.

Construtor:

public BibliotecaController(
    CatalogoController catalogoController,
    LeitorController leitorController,
    CirculacaoController circulacaoController
);

A classe encaminha as operações de catálogo, leitores e circulação aos respectivos controllers.

Mantém operações de compatibilidade utilizadas pela interface, incluindo cadastro de materiais, consultas, atualizações, inativação, empréstimos, devoluções, renovações e reservas.

O construtor sem argumentos e o atributo direto Acervo descritos na versão anterior não correspondem à implementação atual encontrada.

8. Gerenciamento de transações

Pacote: persistence

8.1. GerenciadorTransacao

Atributo:

private final Connection conexao;

Construtor:

public GerenciadorTransacao(Connection conexao);

Métodos:

public void iniciar() throws SQLException;
public void confirmar() throws SQLException;
public void rollback() throws SQLException;
public boolean isTransacaoAtiva();

Responsabilidades:

* Iniciar transações.
* Confirmar operações concluídas.
* Executar rollback em caso de falha.
* Informar se existe transação ativa.

As operações que alteram múltiplos registros relacionados devem manter atomicidade.

9. Exceções

9.1. RegraNegocioException

Pacote: exception

Representa violações de regras de negócio.

Construtores documentados:

public RegraNegocioException(String mensagem);
public RegraNegocioException(
    String mensagem,
    Throwable causa
);

9.2. RepositorioException

Pacote: exception

Representa falhas de persistência e acesso aos dados.

Construtores documentados:

public RepositorioException(String mensagem);
public RepositorioException(
    String mensagem,
    Throwable causa
);

As falhas de persistência não devem ser tratadas como regras de negócio.

10. Persistência

A aplicação utiliza SQLite com ORMLite.

A persistência é encapsulada nas implementações concretas dos repositórios, evitando acesso direto ao banco pela interface.

Os identificadores internos são gerados pela persistência. Os registros de materiais, leitores, empréstimos e reservas devem manter integridade referencial e histórico.

As operações transacionais devem preservar a consistência entre:

* Material e seus dados específicos.
* Leitor e suas operações de circulação.
* Empréstimo e disponibilidade do material.
* Reserva e posição na fila.
* Referência da capa e arquivo armazenado.

A estratégia concreta de mapeamento das entidades deve ser documentada em conjunto com os diagramas do banco de dados e a implementação ORMLite.

11. Regras de negócio consolidadas

Código	Regra
RN01	Um leitor pode possuir no máximo 4 empréstimos simultâneos.
RN02	Livros possuem prazo de 14 dias.
RN03	Mangás e HQs possuem prazo de 7 dias.
RN04	Cada empréstimo pode receber até 2 renovações.
RN05	Empréstimos atrasados não podem ser renovados.
RN06	A renovação é bloqueada quando existe reserva válida de outro leitor.
RN07	A fila de reservas respeita FIFO.
RN08	Leitores inativos não podem realizar novos empréstimos ou reservas.
RN09	O histórico de circulação deve ser preservado.
RN10	O banco deve respeitar a integridade referencial.
RN11	A disponibilidade deve ser atualizada conforme empréstimos, devoluções e reservas.
RN12	Não pode existir reserva ativa duplicada do mesmo material pelo mesmo leitor.
RN13	Materiais com histórico devem ser inativados, não excluídos fisicamente.
RN14	Os identificadores internos são gerados pela persistência.
RN15	Capas são armazenadas em diretório gerenciado, com referência no SQLite.
RN16	Os prazos devem respeitar o polimorfismo de ItemAcervo.

12. Divergências e pontos de alinhamento

A comparação entre a versão anterior dos contratos e os arquivos atuais identificou as seguintes diferenças:

Elemento	Especificação anterior	Implementação encontrada
BibliotecaController	Construtor sem argumentos e dependência direta de Acervo	Construtor recebe CatalogoController, LeitorController e CirculacaoController
AcervoService	Métodos como cadastrarMaterial e consultarAcervo	Métodos como cadastrar, listarTodos, buscarPorTitulo e inativar
LeitorService	Cadastro recebendo entidade Leitor	Cadastro recebe nome e email
LeitorService.atualizar	Retorno Leitor	Retorno boolean
LeitorService.inativar	Retorno void	Retorno boolean
CirculacaoController	Incluía dependência de LeitorService	Recebe EmprestimoService e ReservaService; leitores ficam em LeitorController
AcervoService e LeitorService	Um único construtor especificado	Existem construtores de compatibilidade e construtores com ReservaRepository
CapaService	Não possuía assinaturas detalhadas	Implementa salvar, carregar e remover com Image e IOException

Essas diferenças refletem a organização encontrada no código e não devem ser interpretadas automaticamente como falhas funcionais.

Alinhamento necessário com a equipe:

1. Confirmar com os responsáveis pela integração se as assinaturas atuais são os contratos definitivos do frontend.
2. Confirmar com o responsável pelo backend se os construtores de compatibilidade continuam necessários.
3. Verificar se todos os pontos de composição utilizam os construtores completos quando o cancelamento transacional de reservas na inativação for necessário.
4. Manter os diagramas UML e a matriz de rastreabilidade sincronizados com as assinaturas efetivamente aprovadas.

Nenhuma regra de negócio aprovada deve ser modificada apenas para fazer o código coincidir com uma assinatura antiga.

13. Critérios de validação

A compatibilidade da implementação deverá ser verificada considerando:

* Entidades e relacionamentos.
* Identificadores gerados pela persistência.
* Contratos dos repositórios.
* Assinaturas dos serviços.
* Encaminhamento dos controllers.
* Persistência SQLite/ORMLite.
* Integridade referencial.
* Limite de empréstimos simultâneos.
* Prazos polimórficos.
* Limite de renovações.
* Bloqueios de renovação.
* Fila FIFO.
* Preservação de histórico.
* Inativação de materiais e leitores.
* Gerenciamento de capas.
* Consistência transacional.

A presença dos arquivos de teste não comprova sua execução. O status de validação deverá ser atualizado somente após confirmação dos resultados pelo responsável pelo QA.

14. Histórico de versões

Versão	Descrição
1.0	Primeira definição dos contratos da Etapa 2.
2.0	Consolidação das decisões técnicas aprovadas em 11/12/2026.
2.1	Revisão das assinaturas, pacotes, construtores e responsabilidades conforme a implementação da branch docs/finalizacao-etapa2, com registro das divergências em relação à especificação anterior.

Referência: decisões técnicas aprovadas pela equipe do Theoria em 11/12/2026 e código disponível na branch docs/finalizacao-etapa2.

Este documento deve permanecer sincronizado com a implementação, os diagramas UML, a matriz de rastreabilidade e o manual técnico do projeto.
