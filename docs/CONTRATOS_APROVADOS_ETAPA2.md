THEORIA — CONTRATOS DE SOFTWARE | ETAPA 2

Projeto: Theoria — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Documento: Contratos de Software da Etapa 2
Status: Especificação técnica definida para implementação e integração
Linguagem: Java
Arquitetura: MVC + Repository + Service
Persistência prevista: SQLite

⸻

1. Objetivo

Este documento estabelece os contratos de software que deverão orientar a implementação da Etapa 2 do Theoria.

O objetivo é padronizar previamente:

* Atributos e tipos de dados das classes;
* Construtores;
* Métodos públicos;
* Parâmetros e tipos de retorno;
* Interfaces de repositório;
* Responsabilidades dos serviços;
* Exceções;
* Relacionamentos entre entidades;
* Regras de negócio;
* Integração entre backend e frontend.

As assinaturas aqui definidas deverão ser utilizadas como referência durante a implementação, evitando divergências entre os integrantes.

Os contratos existentes na Etapa 1 deverão ser preservados, especialmente os utilizados pelo frontend.

⸻

2. Padrões técnicos adotados

2.1. Organização de pacotes

A estrutura lógica prevista para a Etapa 2 será:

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

* model: entidades e enums do sistema.
* repository: interfaces de acesso e persistência de dados.
* repository.impl: implementações concretas dos repositórios.
* service: regras de negócio e operações do sistema.
* controller: comunicação entre a interface e os serviços.
* exception: exceções específicas da aplicação.
* view: interface gráfica.

2.2. Convenções

* Utilizar encapsulamento, com atributos privados.
* Utilizar LocalDate para datas de empréstimos e reservas.
* Utilizar Optional<T> nos métodos de busca individual dos repositórios.
* Utilizar List<T> como retorno padrão das consultas.
* Utilizar enums para representar estados.
* Utilizar int como identificador das entidades, mantendo compatibilidade com os materiais existentes.
* Utilizar SQLite como banco de dados da persistência.
* Não permitir que a camada de interface acesse diretamente o banco de dados.
* Não expor objetos ou exceções JDBC para a camada de interface.

⸻

3. Contratos existentes — preservação obrigatória

As classes existentes deverão manter suas assinaturas públicas para não quebrar a integração com o frontend.

3.1. BibliotecaController

Pacote: controller

Responsabilidade: manter as operações já utilizadas pela interface para gerenciamento do acervo.

Atributo:

private final Acervo acervo;

Assinaturas obrigatórias:

public BibliotecaController();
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

Importante: essas assinaturas deverão ser preservadas durante a implementação dos novos serviços e repositórios. A futura integração com SQLite não deverá quebrar os métodos já utilizados pelo frontend.

3.2. ItemAcervo

Pacote: model

Atributos:

private final int id;
private String titulo;
private String autor;
private int anoPublicacao;
private boolean disponivel;

Construtor:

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
public void setTitulo(String titulo);
public void setAutor(String autor);
public void setAnoPublicacao(int anoPublicacao);
public void setDisponivel(boolean disponivel);
public abstract int calcularPrazoDevolucao();

O método calcularPrazoDevolucao() deverá continuar sendo abstrato, respeitando o polimorfismo.

Não deverão ser criados mecanismos duplicados para calcular os prazos já definidos nas subclasses.

3.3. Livro

Pacote: model

Herda de ItemAcervo.

Atributos próprios:

private String isbn;
private int numeroPaginas;

Construtor:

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

Regra: o prazo de empréstimo de livros será de 14 dias.

3.4. MangaHQs

Pacote: model

Herda de ItemAcervo.

Atributos próprios:

private int volume;
private String editora;
private String tipo;

Construtor:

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

Regra: o prazo de empréstimo de mangás e HQs será de 7 dias.

⸻

4. Novas entidades da Etapa 2

4.1. Leitor

Pacote: model

Responsabilidade: representar os usuários cadastrados que podem realizar empréstimos e reservas.

Atributos:

private int id;
private String nome;
private String email;
private boolean ativo;

Construtor:

public Leitor(
    int id,
    String nome,
    String email,
    boolean ativo
);

Métodos:

public int getId();
public String getNome();
public String getEmail();
public boolean isAtivo();
public void setNome(String nome);
public void setEmail(String email);
public void setAtivo(boolean ativo);

Regras:

* O identificador deverá ser único.
* Nome e e-mail são obrigatórios.
* O e-mail deverá ser validado.
* Um leitor inativo não poderá realizar novos empréstimos ou reservas.
* A inativação não deverá apagar o histórico do leitor.

4.2. Emprestimo

Pacote: model

Responsabilidade: representar o vínculo entre um leitor e um material durante um empréstimo.

Atributos:

private int id;
private Leitor leitor;
private ItemAcervo material;
private LocalDate dataEmprestimo;
private LocalDate dataPrevistaDevolucao;
private LocalDate dataDevolucao;
private StatusEmprestimo status;
private boolean renovado;

Construtor:

public Emprestimo(
    int id,
    Leitor leitor,
    ItemAcervo material,
    LocalDate dataEmprestimo,
    LocalDate dataPrevistaDevolucao,
    LocalDate dataDevolucao,
    StatusEmprestimo status,
    boolean renovado
);

Métodos:

public int getId();
public Leitor getLeitor();
public ItemAcervo getMaterial();
public LocalDate getDataEmprestimo();
public LocalDate getDataPrevistaDevolucao();
public LocalDate getDataDevolucao();
public StatusEmprestimo getStatus();
public boolean isRenovado();
public void setDataPrevistaDevolucao(LocalDate data);
public void setDataDevolucao(LocalDate data);
public void setStatus(StatusEmprestimo status);
public void setRenovado(boolean renovado);
public boolean isAtrasado(LocalDate dataReferencia);

O método isAtrasado() deverá identificar empréstimos ainda ativos cuja data prevista de devolução seja anterior à data de referência.

Atributos de identificação e relacionamento não deverão ser alterados livremente após a criação do empréstimo.

4.3. StatusEmprestimo

Pacote: model

Enum responsável por representar a situação do empréstimo.

public enum StatusEmprestimo {
    ATIVO,
    DEVOLVIDO
}

O atraso será identificado pela comparação entre a data atual e a data prevista de devolução, sem necessidade de criar um estado persistente duplicado.

4.4. Reserva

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

A posição na fila não será armazenada como atributo definitivo. Ela deverá ser calculada pelo repositório com base na ordem de solicitação, utilizando a data e o identificador como critérios de ordenação.

4.5. StatusReserva

Pacote: model

public enum StatusReserva {
    AGUARDANDO,
    DISPONIVEL,
    ATENDIDA,
    CANCELADA
}

Significado:

* AGUARDANDO: reserva aguardando a liberação do material.
* DISPONIVEL: material liberado para atendimento da reserva.
* ATENDIDA: reserva concluída.
* CANCELADA: reserva cancelada.

⸻

5. Contratos de Repository

Os repositórios serão responsáveis pelo acesso aos dados, isolando a persistência das regras de negócio.

5.1. Repositorio<T, ID>

Pacote: repository

Interface genérica para operações básicas de persistência.

public interface Repositorio<T, ID> {
    T salvar(T entidade);
    Optional<T> buscarPorId(ID id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean removerPorId(ID id);
}

Comportamento:

* salvar: persiste a entidade e retorna a entidade persistida.
* buscarPorId: retorna Optional.empty() quando não encontrar o registro.
* listarTodos: retorna uma lista de registros.
* atualizar: retorna true quando a atualização for realizada.
* removerPorId: retorna true quando a remoção for realizada.

Falhas de persistência deverão ser comunicadas por RepositorioException.

5.2. AcervoRepository

Pacote: repository

Interface responsável pelas consultas específicas do acervo.

public interface AcervoRepository
    extends Repositorio<ItemAcervo, Integer> {
    List<ItemAcervo> buscarPorTitulo(String termo);
    List<ItemAcervo> listarDisponiveis();
}

Deverá manter compatibilidade com as operações já utilizadas pelo BibliotecaController.

A exclusão física de materiais que possuam histórico de circulação deverá ser impedida, preservando a integridade dos registros.

5.3. LeitorRepository

Pacote: repository

public interface LeitorRepository
    extends Repositorio<Leitor, Integer> {
    Optional<Leitor> buscarPorEmail(String email);
    List<Leitor> listarAtivos();
}

O e-mail deverá ser único no cadastro de leitores.

5.4. EmprestimoRepository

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

Responsabilidade: disponibilizar consultas necessárias para empréstimos, devoluções, renovações e histórico.

5.5. ReservaRepository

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

A fila deverá respeitar o critério FIFO (First In, First Out), ou seja, a primeira reserva válida realizada será a primeira a ser atendida.

Para ordenar a fila, utilizar:

1. dataSolicitacao, em ordem crescente;
2. id, em ordem crescente, em caso de empate.

Reservas canceladas ou já atendidas não deverão integrar a fila de espera.

⸻

6. Contratos de Service

Os serviços serão responsáveis pela execução das regras de negócio.

Nenhuma regra de empréstimo, devolução ou reserva deverá ficar concentrada diretamente na interface gráfica ou nos repositórios.

6.1. LeitorService

Pacote: service

Atributos:

private final LeitorRepository leitorRepository;

Construtor:

public LeitorService(LeitorRepository leitorRepository);

Métodos:

public Leitor cadastrarLeitor(Leitor leitor);
public Optional<Leitor> buscarLeitorPorId(int id);
public Optional<Leitor> buscarLeitorPorEmail(String email);
public List<Leitor> listarLeitores();
public List<Leitor> listarLeitoresAtivos();
public Leitor atualizarLeitor(Leitor leitor);
public void inativarLeitor(int leitorId);

Regras:

* Não permitir cadastro com campos obrigatórios inválidos.
* Não permitir e-mails duplicados.
* Não permitir empréstimos ou reservas para leitores inativos.
* A inativação deverá preservar o histórico de circulação.

6.2. EmprestimoService

Pacote: service

Atributos:

private final EmprestimoRepository emprestimoRepository;
private final LeitorRepository leitorRepository;
private final AcervoRepository acervoRepository;
private final ReservaRepository reservaRepository;

Construtor:

public EmprestimoService(
    EmprestimoRepository emprestimoRepository,
    LeitorRepository leitorRepository,
    AcervoRepository acervoRepository,
    ReservaRepository reservaRepository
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

Regras:

1. O leitor deverá estar ativo.
2. O material deverá existir e estar disponível.
3. Um leitor poderá possuir no máximo 3 empréstimos simultâneos.
4. Livros terão prazo de 14 dias.
5. Mangás e HQs terão prazo de 7 dias.
6. Cada empréstimo poderá ser renovado apenas uma vez.
7. Não será permitida renovação de empréstimo atrasado.
8. Não será permitida renovação quando existir reserva válida para outro leitor.
9. A devolução deverá atualizar o status do empréstimo e a disponibilidade do material.
10. O histórico de empréstimos deverá ser preservado.

O prazo inicial deverá ser obtido pelo método polimórfico:

material.calcularPrazoDevolucao();

A data prevista de devolução deverá ser calculada a partir da data do empréstimo acrescida da quantidade de dias retornada pelo material.

A renovação deverá atualizar a data prevista de devolução conforme a regra de prazo definida para o material, sem ultrapassar o limite de uma renovação.

6.3. ReservaService

Pacote: service

Atributos:

private final ReservaRepository reservaRepository;
private final LeitorRepository leitorRepository;
private final AcervoRepository acervoRepository;
private final EmprestimoRepository emprestimoRepository;

Construtor:

public ReservaService(
    ReservaRepository reservaRepository,
    LeitorRepository leitorRepository,
    AcervoRepository acervoRepository,
    EmprestimoRepository emprestimoRepository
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

* Somente leitores ativos poderão realizar reservas.
* Não deverá existir mais de uma reserva ativa do mesmo leitor para o mesmo material.
* A fila deverá obedecer ao critério FIFO.
* O cancelamento deverá atualizar o status da reserva, sem apagar seu histórico.
* Quando um material for devolvido e houver reservas válidas, o sistema deverá respeitar a ordem da fila.
* A atualização da disponibilidade e da fila deverá ocorrer de maneira consistente com o empréstimo e a devolução.

⸻

7. Contratos de Controller para circulação

7.1. CirculacaoController

Pacote: controller

Responsabilidade: intermediar as solicitações da interface gráfica e os serviços de circulação.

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
public List<Emprestimo> consultarAtrasados(LocalDate dataReferencia);
public List<Emprestimo> consultarHistorico(int leitorId);
public List<Reserva> consultarFila(int materialId);

O controller não deverá implementar regras de negócio diretamente. Sua função será encaminhar as operações aos serviços correspondentes.

⸻

8. Contratos de exceções

Pacote: exception

8.1. RegraNegocioException

Responsável por representar violações das regras de negócio.

public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem);
    public RegraNegocioException(
        String mensagem,
        Throwable causa
    );
}

Exemplos de utilização:

* Leitor inativo.
* Limite de empréstimos excedido.
* Material indisponível.
* Empréstimo já devolvido.
* Renovação já utilizada.
* Tentativa de renovação de empréstimo atrasado.
* Reserva duplicada.

8.2. RepositorioException

Responsável por representar falhas de persistência.

public class RepositorioException extends RuntimeException {
    public RepositorioException(String mensagem);
    public RepositorioException(
        String mensagem,
        Throwable causa
    );
}

Falhas relacionadas ao SQLite deverão ser encapsuladas por essa exceção.

A camada Service não deverá depender diretamente de SQLException.

⸻

9. Persistência SQLite

A persistência deverá utilizar SQLite.

Tabelas previstas:

9.1. leitor

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY
nome	TEXT	NOT NULL
email	TEXT	NOT NULL, UNIQUE
ativo	INTEGER	NOT NULL

9.2. material

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY
titulo	TEXT	NOT NULL
autor	TEXT	NOT NULL
ano_publicacao	INTEGER	NOT NULL
tipo_material	TEXT	NOT NULL
disponivel	INTEGER	NOT NULL

Os atributos específicos de Livro e MangaHQs deverão ser preservados na estratégia de persistência, sem perda de informações de ISBN, páginas, volume, editora ou tipo.

9.3. emprestimo

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY
leitor_id	INTEGER	FOREIGN KEY
material_id	INTEGER	FOREIGN KEY
data_emprestimo	TEXT	NOT NULL
data_prevista_devolucao	TEXT	NOT NULL
data_devolucao	TEXT	NULL
status	TEXT	NOT NULL
renovado	INTEGER	NOT NULL

9.4. reserva

Campo	Tipo	Restrição
id	INTEGER	PRIMARY KEY
leitor_id	INTEGER	FOREIGN KEY
material_id	INTEGER	FOREIGN KEY
data_solicitacao	TEXT	NOT NULL
status	TEXT	NOT NULL

As chaves estrangeiras deverão garantir a integridade dos relacionamentos.

As datas deverão ser persistidas em formato ISO (yyyy-MM-dd).

A implementação deverá utilizar transações nas operações que alterem simultaneamente empréstimos, reservas e disponibilidade dos materiais.

⸻

10. Relacionamentos entre entidades

O modelo deverá respeitar os seguintes relacionamentos:

* Um leitor poderá possuir vários empréstimos.
* Um leitor poderá possuir várias reservas.
* Um material poderá aparecer em vários empréstimos ao longo do tempo.
* Um material poderá possuir várias reservas.
* Cada empréstimo deverá estar associado a exatamente um leitor e um material.
* Cada reserva deverá estar associada a exatamente um leitor e um material.
* O histórico deverá permanecer acessível mesmo após a devolução, cancelamento ou inativação.

Representação conceitual:

Leitor 1 -------- 0..* Emprestimo
Leitor 1 -------- 0..* Reserva
ItemAcervo 1 ---- 0..* Emprestimo
ItemAcervo 1 ---- 0..* Reserva
Livro -----------|> ItemAcervo
MangaHQs --------|> ItemAcervo

⸻

11. Regras de negócio consolidadas

Código	Regra
RN01	Um leitor poderá possuir no máximo 3 empréstimos simultâneos.
RN02	O prazo de empréstimo de livros será de 14 dias.
RN03	O prazo de empréstimo de mangás e HQs será de 7 dias.
RN04	Cada empréstimo poderá ser renovado uma única vez.
RN05	Empréstimos atrasados não poderão ser renovados.
RN06	Não será permitida renovação quando houver reserva válida de outro leitor.
RN07	A fila de reservas deverá respeitar a ordem FIFO.
RN08	Leitores inativos não poderão realizar novos empréstimos ou reservas.
RN09	O histórico de empréstimos e reservas deverá ser preservado.
RN10	Os relacionamentos deverão respeitar a integridade referencial do banco de dados.
RN11	A disponibilidade do material deverá ser atualizada conforme empréstimos, devoluções e reservas.
RN12	Não será permitida reserva ativa duplicada do mesmo material pelo mesmo leitor.

⸻

12. Responsabilidades de integração entre os integrantes

Para evitar incompatibilidades:

1. As classes de circulação deverão seguir os atributos e assinaturas deste documento.
2. Os repositórios deverão implementar as interfaces definidas na Seção 5.
3. Os serviços deverão concentrar as regras de negócio definidas na Seção 6.
4. O controller de circulação deverá atuar como intermediário entre a interface e os serviços.
5. Os contratos públicos já utilizados pelo frontend deverão ser preservados.
6. Nenhum integrante deverá criar uma segunda implementação de uma classe ou interface que já esteja sendo desenvolvida por outro integrante.
7. Alterações nas assinaturas definidas deverão ser comunicadas e alinhadas antes de serem aplicadas.
8. A integração deverá ser validada com testes unitários e de integração.

⸻

13. Critérios de implementação e validação

A implementação será considerada compatível com este documento quando:

* Todas as entidades possuírem os atributos e métodos definidos.
* Os construtores respeitarem as assinaturas especificadas.
* As interfaces de repositório forem implementadas.
* Os serviços aplicarem as regras de negócio.
* Os controllers encaminharem corretamente as operações.
* A persistência SQLite respeitar os relacionamentos.
* O histórico de circulação for preservado.
* Os contratos antigos do BibliotecaController continuarem funcionando.
* Os diagramas UML representarem os contratos efetivamente definidos.
* Os testes validarem os cenários de sucesso e de erro.

⸻

14. Histórico de alterações

Versão	Descrição
1.0	Definição dos contratos de software da Etapa 2, incluindo entidades, atributos, construtores, assinaturas, repositórios, serviços, controllers, exceções e persistência.

Observação: este documento é a referência técnica para implementação. A aprovação de eventuais mudanças deverá ocorrer por alinhamento entre os integrantes, mantendo a documentação, o código e os diagramas UML sincronizados.
