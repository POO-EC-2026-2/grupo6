Arquitetura do Sistema — Theoria

1. Visão geral

O Theoria é uma aplicação desktop de gerenciamento de biblioteca cultural, desenvolvida em Java e JavaFX. A arquitetura mantém a separação MVC e incorpora camadas de serviço, repositório e persistência para organizar as regras de negócio e o acesso ao banco de dados SQLite.

A arquitetura implementada é composta pelas seguintes partes:

* Model: entidades e conceitos do domínio da biblioteca.
* View: interface gráfica construída com JavaFX.
* Controller: recebe as ações da interface e encaminha as operações aos serviços.
* Service: concentra regras de negócio e coordena operações que envolvem mais de um repositório.
* Repository: define contratos de acesso aos dados e implementações com ORMLite.
* Persistence: configura a conexão SQLite, inicializa tabelas, controla transações e converte entidades de domínio em registros persistidos.

O ponto de entrada Main realiza a composição das dependências e inicia a interface.

A arquitetura não atribui regras de negócio à View nem concentra o acesso ao banco nos Controllers. Os serviços trabalham com abstrações de repositório, enquanto as implementações ORMLite cuidam da comunicação com a persistência.

2. Organização dos pacotes

A estrutura principal do código está organizada em:

Pacote	Responsabilidade
model	Entidades, estados e abstrações do domínio
view	Telas, componentes e elementos visuais JavaFX
controller	Coordenação das solicitações da interface
service	Regras de negócio e coordenação dos casos de uso
repository	Contratos e implementações de persistência
persistence	Conexão, transações, registros e mapeadores
exception	Exceções de negócio e de persistência
tests	Testes automatizados e de integração

Os serviços são subdivididos por responsabilidade, incluindo acervo, leitores, empréstimos, reservas e capas. A integração HTTP com a Open Library possui um cliente próprio.

3. Model — domínio

O pacote model representa os conceitos centrais do sistema, sem delegar a ele a comunicação direta com SQLite ou com a interface JavaFX.

3.1. Materiais do acervo

ItemAcervo é uma classe abstrata que representa os atributos comuns aos materiais:

* Identificador;
* Título;
* Autor;
* Ano de publicação;
* Disponibilidade;
* Situação ativa ou inativa;
* Caminho da capa local.

Os atributos são encapsulados e acessados por métodos públicos. A classe declara o comportamento abstrato calcularPrazoDevolucao(), implementado pelas subclasses.

Livro estende ItemAcervo e acrescenta ISBN e número de páginas. Seu prazo de empréstimo é de 14 dias.

MangaHQs estende ItemAcervo e acrescenta volume, editora e tipo de material. Seu prazo de empréstimo é de 7 dias.

O cálculo de prazo é polimórfico: o serviço pode trabalhar com a abstração ItemAcervo e invocar o método sobrescrito pelo tipo concreto.

3.2. Leitores e circulação

O domínio também contém:

* Leitor: representa o leitor cadastrado e sua situação ativa;
* Emprestimo: representa a relação de circulação entre leitor e material, incluindo datas, situação e quantidade de renovações;
* Reserva: representa a solicitação de reserva de um material por um leitor;
* StatusEmprestimo e StatusReserva: representam os estados das operações de circulação.

Essas entidades representam os dados e estados do domínio. As regras que coordenam persistência, limites e operações entre diferentes entidades são centralizadas nos serviços correspondentes.

3.3. Classe Acervo da estrutura anterior

A classe model.Acervo, baseada em coleção em memória, permanece no projeto. Ela pertence à estrutura inicial da Etapa 1 e não deve ser confundida com o fluxo principal de persistência da Etapa 2.

No fluxo configurado em Main, as operações do catálogo são realizadas por AcervoService, que utiliza AcervoRepository e sua implementação AcervoRepositoryORMLite.

Portanto, o armazenamento principal dos dados do acervo é o SQLite, não um ArrayList mantido durante a execução.

4. View — interface gráfica

O pacote view contém a interface JavaFX, incluindo BibliotecaView, telas de leitores, empréstimos e reservas, componentes de navegação, formulários, tabelas, diálogos e elementos visuais.

A BibliotecaView recebe por construtor o BibliotecaController e o CapaService. A tela principal organiza a navegação e apresenta as páginas do sistema.

Entre os componentes existentes estão:

* TelaLeitores: interface de gerenciamento de leitores;
* TelaEmprestimos: interface das operações de empréstimo;
* TelaReservas: interface das operações de reserva;
* TabelaAcervo, CardMaterial e DetalhesMaterial: apresentação de materiais;
* FormularioMaterial: entrada de dados de materiais;
* BuscaCapasDialog: diálogo preparado para receber uma implementação de ProvedorCapas;
* CapasSessao: apoio à apresentação e ao cache de imagens durante a sessão;
* EstiloVisual: centraliza constantes e métodos auxiliares de apresentação visual;
* PainelConfiguracoes: interface de configuração das preferências visuais.

A View captura as interações e encaminha as operações aos Controllers ou aos serviços explicitamente recebidos por dependência. Não é responsável por executar consultas SQL nem por implementar as regras de empréstimo e reserva.

5. Controller — coordenação da interface

O pacote controller faz a ligação entre a interface e os serviços.

5.1. BibliotecaController

BibliotecaController funciona como fachada de coordenação para os Controllers especializados:

* CatalogoController;
* LeitorController;
* CirculacaoController.

Recebe essas dependências por construtor e encaminha as operações de catálogo, leitores e circulação.

5.2. CatalogoController

Encaminha operações de cadastro, consulta, pesquisa, atualização e inativação de materiais para AcervoService.

A criação dos objetos de domínio ocorre na camada de controle, mas as regras e a persistência permanecem no serviço e no repositório.

5.3. LeitorController

Encaminha cadastro, consulta por identificador ou e-mail, listagem, atualização e inativação para LeitorService.

5.4. CirculacaoController

Encaminha operações de empréstimo e reserva para EmprestimoService e ReservaService, incluindo realização, devolução, renovação, consulta, cancelamento e consulta da fila.

Os Controllers não substituem os serviços e não devem duplicar suas regras de negócio.

6. Service — regras de negócio

A camada service centraliza os casos de uso e coordena operações que podem envolver diferentes entidades e repositórios.

6.1. AcervoService

Responsável pelas operações de materiais, incluindo:

* Cadastro;
* Busca por identificador;
* Listagem geral, de ativos e de disponíveis;
* Pesquisa por título;
* Atualização;
* Inativação.

Quando necessário, coordena operações relacionadas a reservas e utiliza o gerenciador de transações.

6.2. LeitorService

Responsável pelo cadastro, busca por identificador e e-mail, listagem, atualização e inativação de leitores.

Também aplica validações de negócio, como a unicidade do e-mail, e coordena operações relacionadas a reservas quando aplicável.

6.3. EmprestimoService

Responsável pelas regras de circulação de empréstimos:

* Realização de empréstimos;
* Registro de devoluções;
* Renovação;
* Consulta de empréstimos por leitor;
* Consulta de empréstimos ativos e atrasados;
* Consulta de histórico por leitor ou material.

O serviço coordena os repositórios de empréstimos, leitores, materiais e reservas.

As políticas aprovadas são:

* Limite de quatro empréstimos simultâneos por leitor;
* Prazo de 14 dias para livros;
* Prazo de 7 dias para mangás e HQs;
* Até duas renovações por empréstimo;
* Bloqueio de renovação de empréstimo atrasado;
* Bloqueio de renovação quando existe reserva de outro leitor para o material.

6.4. ReservaService

Responsável por registrar e cancelar reservas, consultar reservas por leitor ou material, consultar a fila, identificar a próxima reserva e atualizar a fila.

A organização da fila segue a política FIFO aprovada. O serviço coordena os repositórios necessários para verificar leitor, material e empréstimos, preservando o histórico das reservas.

6.5. Serviços de capas

CapaService coordena o armazenamento local das imagens e a atualização da referência da capa no material por meio de AcervoService.

ArmazenadorCapas é responsável pelas operações sobre arquivos de imagem, incluindo gravação em PNG, carregamento e remoção. O diretório gerenciado é dados/capas.

A implementação cria nomes de arquivo próprios e valida a imagem e seus limites antes de armazená-la. Ao substituir uma capa, o serviço atualiza a referência do material e trata a limpeza do arquivo anterior.

6.6. Integração com Open Library

A integração externa é organizada por:

* ProvedorCapas: interface que define o nome do provedor e a operação de pesquisa;
* ResultadoCapa: representa os dados de uma sugestão encontrada;
* OpenLibraryService: implementação de ProvedorCapas para a Open Library;
* ClienteOpenLibrary: cliente HTTP responsável por consultar os endpoints de pesquisa e edições.

O serviço interpreta a resposta JSON e produz resultados de capa. O cliente realiza as requisições, aplica timeout, valida respostas HTTP e JSON, mantém cache em memória e limita a frequência das consultas.

O diálogo BuscaCapasDialog recebe a abstração ProvedorCapas, evitando que o componente visual dependa diretamente da implementação HTTP concreta.

A pesquisa online depende de conectividade e de solicitação do usuário. O cadastro, a circulação e as operações locais não devem depender da disponibilidade da Open Library.

7. Repository — contratos e acesso aos dados

O pacote repository define contratos para as operações de persistência e implementações concretas com ORMLite.

Os principais contratos são:

* AcervoRepository;
* LeitorRepository;
* EmprestimoRepository;
* ReservaRepository.

Esses contratos especializam a abstração genérica Repositorio e definem operações específicas, como pesquisa por título, listagem de materiais disponíveis, consulta de leitores e operações de circulação.

As implementações correspondentes são:

* AcervoRepositoryORMLite;
* LeitorRepositoryORMLite;
* EmprestimoRepositoryORMLite;
* ReservaRepositoryORMLite.

As implementações recebem uma ConnectionSource compartilhada e utilizam DAOs do ORMLite para criar, consultar e atualizar registros.

Erros de infraestrutura e de acesso ao banco são encapsulados em RepositorioException.

O controle transacional das operações de negócio pertence à camada Service, não aos repositórios.

8. Persistence — SQLite, ORMLite e transações

8.1. ConexaoBanco

ConexaoBanco centraliza a abertura e o ciclo de vida da conexão SQLite.

O caminho padrão do arquivo é:

dados/theoria.db

A classe cria o diretório necessário, carrega o driver JDBC do SQLite e configura a conexão. Também ativa as chaves estrangeiras e define busy_timeout para a conexão.

A mesma conexão JDBC é compartilhada com o ORMLite por meio de JdbcSingleConnectionSource e com GerenciadorTransacao.

O fechamento da conexão é controlado por ConexaoBanco.

8.2. InicializadorBanco

InicializadorBanco utiliza TableUtils.createTableIfNotExists para inicializar as tabelas necessárias, sem apagar os dados já existentes.

As tabelas registradas são:

* Leitor;
* MaterialRegistro;
* LivroRegistro;
* MangaHQRegistro;
* EmprestimoRegistro;
* ReservaRegistro.

8.3. Registros de persistência

As classes de registro representam a estrutura relacional mapeada pelo ORMLite:

* MaterialRegistro: dados comuns dos materiais;
* LivroRegistro: dados específicos dos livros;
* MangaHQRegistro: dados específicos de mangás e HQs;
* EmprestimoRegistro: dados persistidos dos empréstimos;
* ReservaRegistro: dados persistidos das reservas.

Os registros de materiais específicos referenciam a tabela principal de materiais. Empréstimos e reservas mantêm associações com leitores e materiais persistidos.

Os identificadores são gerados pela persistência por meio dos campos configurados com generatedId, não definidos manualmente pelos Controllers.

8.4. Mappers

Os mapeadores separam as entidades de domínio dos registros do banco:

* MaterialMapper: converte materiais e seus registros específicos;
* EmprestimoMapper: converte empréstimos;
* ReservaMapper: converte reservas.

Essa separação evita que as entidades de domínio precisem conhecer os detalhes de mapeamento do ORMLite.

8.5. GerenciadorTransacao

GerenciadorTransacao controla o início, a confirmação e o rollback das transações utilizando a conexão JDBC compartilhada.

As operações de negócio que precisam persistir várias alterações de forma coordenada são executadas pelos serviços dentro de uma transação. Em caso de falha, o serviço pode desfazer as alterações relacionadas.

O gerenciador não executa comandos SQL de negócio e não fecha a conexão, pois o ciclo de vida dela pertence a ConexaoBanco.

8.6. Conversão de datas

LocalDateStringType fornece o mapeamento utilizado pelo ORMLite para persistir campos LocalDate como valores textuais no SQLite.

9. Composição e injeção de dependências

A composição principal ocorre em Main, que estende javafx.application.Application.

Durante a inicialização, Main:

1. Cria ConexaoBanco;
2. Cria os repositórios ORMLite usando a fonte de conexão compartilhada;
3. Cria os serviços e fornece os repositórios e o gerenciador de transações necessários;
4. Cria os Controllers especializados;
5. Compõe BibliotecaController com os Controllers especializados;
6. Cria CapaService e ArmazenadorCapas;
7. Cria BibliotecaView com o Controller principal e o serviço de capas;
8. Inicia a tela JavaFX.

As dependências são fornecidas por construtores. Essa composição explícita facilita identificar as relações entre componentes e reduz a necessidade de criação de dependências dentro das classes de negócio.

Ao encerrar a aplicação, o método stop() de Main fecha a conexão centralizada por ConexaoBanco.

10. Tratamento de exceções

O projeto diferencia falhas de negócio de falhas de infraestrutura:

* RegraNegocioException: representa uma operação recusada por uma regra funcional, como uma condição que impede empréstimo ou reserva;
* RepositorioException: representa falhas ocorridas durante operações de persistência, encapsulando problemas de consulta, gravação ou acesso ao banco.

Também são utilizadas exceções padrão do Java, como IllegalArgumentException, para argumentos inválidos, e exceções de I/O nas operações de arquivos e integração HTTP.

A camada de apresentação deve converter falhas em mensagens adequadas ao usuário, sem assumir a responsabilidade pelas regras de negócio.

11. Aplicação dos conceitos de Programação Orientada a Objetos

Abstração

ItemAcervo representa as características e operações comuns dos materiais, enquanto Repositorio e ProvedorCapas definem contratos para operações especializadas.

Encapsulamento

Os atributos das entidades e dos registros são mantidos privados e acessados por métodos. As validações de valores são aplicadas nos métodos de construção e atualização correspondentes.

Herança

Livro e MangaHQs herdam de ItemAcervo, reutilizando os atributos e comportamentos comuns e acrescentando informações específicas.

Polimorfismo

As subclasses implementam calcularPrazoDevolucao() com prazos diferentes. O código que trabalha com ItemAcervo pode invocar o comportamento sem precisar concentrar o cálculo em condicionais externas para cada categoria.

Interfaces

As interfaces de repositório desacoplam os serviços das implementações ORMLite. ProvedorCapas desacopla o componente de pesquisa da implementação concreta do catálogo externo.

Composição e associação

Main compõe os serviços, repositórios e Controllers por meio de injeção por construtor. Os serviços mantêm referências aos repositórios necessários aos casos de uso. Empréstimos e reservas se associam a leitores e materiais.

Separação de responsabilidades

Cada camada possui uma função definida: a View apresenta, o Controller encaminha, o Service aplica regras e coordena casos de uso, o Repository acessa os dados e a Persistence gerencia os detalhes técnicos do banco e das transações.

12. Fluxos arquiteturais principais

12.1. Cadastro e consulta de material

1. A View recebe os dados do material.
2. BibliotecaController encaminha a solicitação ao CatalogoController.
3. O Controller utiliza AcervoService.
4. O serviço valida a operação e utiliza AcervoRepository.
5. A implementação ORMLite grava ou consulta os registros no SQLite.
6. MaterialMapper converte entre registros e entidades de domínio quando necessário.
7. O resultado retorna à interface.

12.2. Empréstimo

1. A View solicita o empréstimo.
2. BibliotecaController encaminha a operação ao CirculacaoController.
3. CirculacaoController chama EmprestimoService.
4. O serviço consulta leitor, material, empréstimos e reservas pelos respectivos repositórios.
5. As regras de elegibilidade, limite e prazo são aplicadas.
6. As alterações relacionadas são coordenadas em transação.
7. O resultado retorna à interface.

12.3. Reserva

1. A View solicita uma reserva.
2. O Controller de circulação encaminha a operação ao ReservaService.
3. O serviço verifica leitor, material e condições de reserva.
4. A reserva é persistida por ReservaRepository.
5. A consulta e a atualização da fila respeitam a ordem FIFO.
6. A operação retorna à interface.

12.4. Gerenciamento de capa local

1. A interface recebe ou seleciona uma imagem.
2. CapaService localiza o material por meio de AcervoService.
3. ArmazenadorCapas grava a imagem no diretório gerenciado.
4. O caminho do arquivo é associado ao material.
5. AcervoService persiste a alteração por meio do repositório.
6. Na remoção ou substituição, a referência é atualizada e o arquivo anterior é tratado pelo serviço.

12.5. Pesquisa de capa online

1. O componente de pesquisa recebe um ProvedorCapas.
2. OpenLibraryService implementa esse contrato.
3. ClienteOpenLibrary realiza a comunicação HTTP com a Open Library.
4. A resposta JSON é interpretada e convertida em objetos ResultadoCapa.
5. Os resultados são apresentados ao componente de pesquisa.

A disponibilidade desse fluxo depende da conexão externa. A persistência local de materiais e capas não depende da API.

13. Preferências e aparência visual

A aparência da interface é organizada por componentes específicos. EstiloVisual centraliza cores, estilos e métodos auxiliares utilizados na apresentação dos componentes JavaFX.

A seleção de temas é administrada por GerenciadorTema, que utiliza o enum TemaVisual para representar as opções visuais disponíveis.

O sistema disponibiliza seis temas:

* FOREST_ACRYLIC — Forest Acrylic;
* MIDNIGHT_NOIR — Midnight Noir;
* ROYAL_PURPLE — Royal Purple;
* OCEAN_BLUE — Ocean Blue;
* PARCHMENT_LIGHT — Parchment Light;
* CRIMSON_NOIR — Crimson Noir.

O tema padrão é FOREST_ACRYLIC (Forest Acrylic).

O controle das animações da interface é centralizado em GerenciadorMovimento, que permite ativar ou desativar os efeitos de movimento. Por padrão, as animações ficam ativadas.

13.1. Persistência das preferências

PreferenciasUsuario é responsável por salvar, carregar e restaurar as configurações visuais do usuário.

A persistência utiliza a API java.util.prefs.Preferences, com armazenamento local no nó:

/ufg/poo/theoria

São armazenadas as seguintes preferências:

* Tema visual selecionado;
* Estado de ativação das animações.

Na inicialização, as preferências são carregadas. Caso não exista uma configuração anterior, o sistema utiliza Forest Acrylic e animações ativadas.

Se o tema armazenado não corresponder a uma opção válida, o sistema restaura o tema padrão. Em caso de falha no carregamento, também aplica os valores padrão para manter a interface funcional.

O método de salvamento registra o tema selecionado e o estado das animações. A gravação utiliza flush() para solicitar a persistência das alterações.

13.2. Integração com a interface

BibliotecaView integra as preferências à interface por meio do painel PainelConfiguracoes.

As operações disponíveis incluem:

* Alterar o tema visual;
* Ativar ou desativar as animações;
* Restaurar as preferências padrão.

As alterações são encaminhadas aos gerenciadores correspondentes e salvas por PreferenciasUsuario. Após a mudança, a interface é atualizada para refletir a configuração escolhida.

Assim, as preferências visuais não ficam restritas à sessão atual: o sistema possui mecanismo de armazenamento local para recuperar as configurações em execuções posteriores.

14. Limites desta documentação

Este documento descreve as classes, os pacotes e os fluxos identificados na versão de integração examinada. A presença de uma classe ou serviço não equivale, por si só, à confirmação de que todas as telas e integrações estejam concluídas ou validadas.

A validação final depende da compilação, dos testes executados e da conferência da integração entre frontend e backend pelos responsáveis.

Alterações futuras em classes, contratos, pacotes, persistência ou fluxos devem ser refletidas nesta documentação e nos diagramas UML correspondentes.

⸻

Summary

Atualiza a documentação arquitetural para refletir a implementação integrada de temas visuais e preferências persistentes do usuário.

Description

* Documenta os seis temas disponíveis e o tema padrão Forest Acrylic.
* Registra o controle de animações por GerenciadorMovimento.
* Documenta a persistência local por java.util.prefs.Preferences.
* Descreve o carregamento, salvamento e restauração das preferências.
* Registra a integração de BibliotecaView com PainelConfiguracoes.
* Preserva as demais seções da arquitetura.

Não altera código Java nem resultados de execução dos testes.
