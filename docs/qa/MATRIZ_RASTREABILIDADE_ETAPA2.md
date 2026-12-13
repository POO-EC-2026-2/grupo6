Matriz de Rastreabilidade — Theoria | Etapa 2

1. Objetivo

Esta matriz relaciona os requisitos funcionais e não funcionais do Theoria às classes, métodos, documentos arquiteturais, diagramas UML e testes existentes no repositório.

O documento acompanha a implementação da Etapa 2 e distingue a existência de código e testes da validação efetiva do comportamento.

A matriz deve refletir a versão de integração utilizada como base para a documentação, sem antecipar resultados de testes ainda não confirmados pela equipe de backend e QA.

2. Legenda de status

* Implementado: existe implementação identificável no código-fonte.
* Implementado e aguardando testes: existe implementação e há testes relacionados, mas a execução e o resultado ainda não foram confirmados.
* Validado: implementação e execução dos testes foram confirmadas, com evidências registradas.
* Parcialmente implementado: parte do requisito está implementada, mas ainda existem componentes ou integrações pendentes.
* Pendente: não foi identificada implementação suficiente para atender ao requisito.

A existência de um arquivo de teste não significa que ele tenha sido executado com sucesso.

3. Requisitos funcionais

ID	Descrição	Classes e métodos relacionados	Documentação e UML	Testes existentes	Status
RF01	Cadastrar materiais do acervo	AcervoService.cadastrar; CatalogoController; ItemAcervo; Livro; MangaHQs	docs/requisitos.md; 01_classes.puml; 03_sequencia_cadastro.puml	TesteAcervoService; TesteCatalogo; TesteEdicoes; TesteTransacaoCadastroMaterial	Testes relacionados executados (saida 0); ver registro de QA
RF02	Consultar acervo	AcervoService.listarTodos; listarAtivos; listarDisponiveis; buscarPorId	01_classes.puml; 02_casos_de_uso.puml	TesteAcervoService; TesteCatalogo; TesteIntegracao	Testes relacionados executados (saida 0); ver registro de QA
RF03	Pesquisar materiais	AcervoService.buscarPorTitulo; CatalogoController	01_classes.puml; 02_casos_de_uso.puml	TesteAcervoService; TesteCatalogo	Testes relacionados executados (saida 0); ver registro de QA
RF04	Atualizar materiais	AcervoService.atualizar; CatalogoController	01_classes.puml	TesteAcervoService; TesteAtualizacaoDadosLivro; TesteAtualizacaoDadosMangaHQ; TesteTransacaoAtualizacaoMaterial; TesteTransacaoAtualizacaoMangaHQ	Testes relacionados executados (saida 0); ver registro de QA
RF05	Remover ou inativar materiais	AcervoService.inativar; CatalogoController	01_classes.puml; 08_modelo_dados.puml	TesteAcervoService; TesteInativacaoPreservaHistoricoMaterial; TesteTransacaoInativacaoMaterial; TesteConsultasMaterialInativado	Testes relacionados executados (saida 0); ver registro de QA
RF06	Calcular prazo de devolução conforme o material	ItemAcervo; Livro; MangaHQs; EmprestimoService	docs/requisitos.md; 01_classes.puml; 04_sequencia_emprestimo.puml	TesteEmprestimoService; TesteValidacoesEmprestimo	Testes relacionados executados (saida 0); ver registro de QA
E2-RF01	Cadastrar, consultar, atualizar e inativar leitores	LeitorService.cadastrar; buscarPorId; buscarPorEmail; listarTodos; listarAtivos; atualizar; inativar; LeitorController	01_classes.puml; 02_casos_de_uso.puml; 08_modelo_dados.puml; docs/CONTRATOS_APROVADOS_ETAPA2.md	TesteLeitorService; TesteLeitorController; TesteValidacoesLeitorService; TesteUnicidadeEmailLeitor; TesteInativacaoPreservaHistoricoLeitor	Testes relacionados executados (saida 0); ver registro de QA
E2-RF02	Realizar empréstimos	EmprestimoService.realizarEmprestimo; CirculacaoController; repositórios de leitores, materiais, empréstimos e reservas	01_classes.puml; 02_casos_de_uso.puml; 04_sequencia_emprestimo.puml; 08_modelo_dados.puml	TesteEmprestimoService; TesteLimiteEmprestimos; TesteBloqueiosEmprestimo; TesteTransacaoEmprestimo; TesteTransacaoCadastroEmprestimo; TesteValidacoesEmprestimo	Testes relacionados executados (saida 0); ver registro de QA
E2-RF03	Renovar empréstimos	EmprestimoService.renovarEmprestimo; CirculacaoController	01_classes.puml; 02_casos_de_uso.puml; 05_sequencia_renovacao.puml	TesteTransacaoRenovacaoEmprestimo; TesteValidacoesEmprestimo; TesteBloqueiosEmprestimo	Testes relacionados executados (saida 0); ver registro de QA
E2-RF04	Registrar, consultar e cancelar reservas	ReservaService.realizarReserva; cancelarReserva; consultarFila; consultarProximaReserva; atualizarFila; CirculacaoController	01_classes.puml; 02_casos_de_uso.puml; 06_sequencia_reserva.puml; 08_modelo_dados.puml	TesteReservaService; TesteFilaFIFOReservas; TesteEstadosReserva; TesteValidacoesReserva; TesteValidacoesConsultasReserva; TesteTransacaoReserva; TesteTransacaoCancelamentoReserva; TesteIntegracaoFilaReservas	Testes relacionados executados (saida 0); ver registro de QA
E2-RF05	Importar, associar, substituir e remover capas locais	CapaService; ArmazenadorCapas; CapasSessao	01_classes.puml; 02_casos_de_uso.puml; 07_sequencia_capas.puml; 08_modelo_dados.puml	Não foi identificado, nesta revisão, um teste automatizado dedicado ao ciclo completo de capas locais	Implementado e aguardando testes
E2-RF06	Pesquisar sugestões de capas na Open Library	OpenLibraryService; ClienteOpenLibrary; ProvedorCapas	01_classes.puml; 02_casos_de_uso.puml; 07_sequencia_capas.puml	TesteOpenLibrary; TesteGson	JSON validado; consulta externa real a conferir
E2-RF07	Persistir dados em SQLite	ConexaoBanco; InicializadorBanco; repositórios ORMLite; GerenciadorTransacao; mappers	docs/arquitetura.md; 01_classes.puml; 08_modelo_dados.puml	TesteInicializacaoBanco; TesteIntegracao; TesteAcervoService; TesteLeitorService; TesteEmprestimoRepositoryORMLite; TesteReservaRepositoryORMLite; testes transacionais	Testes relacionados executados (saida 0); ver registro de QA

4. Requisitos não funcionais

ID	Descrição	Implementação identificada	Documentação relacionada	Verificação necessária	Status
RNF01 / E2-RNF01	Separar responsabilidades em MVC, Service e Repository	Pacotes model, view, controller, service, repository e persistence	docs/arquitetura.md; 01_classes.puml	Conferir responsabilidades e dependências entre camadas	Implementado e aguardando testes
RNF02 / E2-RNF02	Manter compatibilidade com Java, JavaFX e BlueJ	Projeto Java com interface JavaFX e estrutura de pacotes do projeto	docs/arquitetura.md; docs/manual.md	Confirmar compilação e execução no ambiente de integração e no BlueJ	Implementado e aguardando testes
RNF03 / E2-RNF03	Preservar compatibilidade dos contratos públicos com o frontend	Controllers e serviços utilizados pela interface	docs/CONTRATOS_APROVADOS_ETAPA2.md; 01_classes.puml	Confirmar integração final com as telas e contratos utilizados pelo frontend	Parcialmente implementado
RNF04 / E2-RNF04	Utilizar SQLite com persistência desacoplada das regras de negócio	ConexaoBanco; InicializadorBanco; interfaces Repository e implementações ORMLite	docs/arquitetura.md; 08_modelo_dados.puml	Confirmar operações de gravação, consulta, atualização e recuperação	Implementado e aguardando testes
RNF05 / E2-RNF05	Permitir funcionamento offline das funcionalidades locais	Persistência local SQLite e armazenamento local de capas	docs/arquitetura.md; 07_sequencia_capas.puml	Verificar funcionalidades locais sem conexão com a internet	Implementado e aguardando testes
RNF06 / E2-RNF06	Desacoplar a integração externa com a Open Library	Interface ProvedorCapas; implementação OpenLibraryService; cliente HTTP ClienteOpenLibrary	docs/arquitetura.md; 01_classes.puml; 07_sequencia_capas.puml	Verificar utilização da abstração e tratamento de falhas externas	Implementado e aguardando testes

5. Regras de negócio rastreadas

As regras abaixo foram aprovadas para a Etapa 2 e devem ser conferidas na implementação e nos testes de integração.

Regra	Comportamento esperado	Implementação relacionada	Evidência de teste
Limite de empréstimos	Até 4 empréstimos simultâneos por leitor	EmprestimoService	TesteLimiteEmprestimos; TesteValidacoesEmprestimo
Prazo de livros	14 dias	Livro; EmprestimoService	TesteEmprestimoService; TesteValidacoesEmprestimo
Prazo de mangás e HQs	7 dias	MangaHQs; EmprestimoService	TesteEmprestimoService; TesteValidacoesEmprestimo
Limite de renovações	Até 2 renovações por empréstimo	EmprestimoService.renovarEmprestimo	TesteTransacaoRenovacaoEmprestimo; TesteValidacoesEmprestimo
Bloqueio de renovação	Impedir renovação de empréstimo atrasado ou com reserva de outro leitor	EmprestimoService.renovarEmprestimo; ReservaService	TesteTransacaoRenovacaoEmprestimo; TesteValidacoesEmprestimo
Fila de reservas	Atendimento FIFO, respeitando a ordem de solicitação	ReservaService.consultarFila; atualizarFila; consultarProximaReserva	TesteFilaFIFOReservas; TesteIntegracaoFilaReservas
Preservação do histórico	Materiais e leitores com histórico devem ser inativados, sem exclusão física indevida	AcervoService.inativar; LeitorService.inativar	TesteInativacaoPreservaHistoricoMaterial; TesteInativacaoPreservaHistoricoLeitor; demais testes de preservação
Identificadores	IDs gerados pela camada de persistência	Repositórios ORMLite e registros persistidos	TesteAcervoService; TesteLeitorService
Armazenamento de capas	Imagens locais em diretório gerenciado e referência armazenada no SQLite	ArmazenadorCapas; CapaService; campo caminhoCapa	Teste específico do ciclo de capas ainda deve ser confirmado

6. Evidências e situação dos testes

O diretório BibliotecaCultural/tests contém testes relacionados aos serviços, controllers, persistência, regras de negócio, transações, reservas, empréstimos e integração externa.

Entre os principais grupos identificados estão:

* Catálogo e materiais: TesteAcervoService, TesteCatalogo, TesteEdicoes.
* Leitores: TesteLeitorService, TesteValidacoesLeitorService.
* Empréstimos: TesteEmprestimoService, TesteLimiteEmprestimos, TesteValidacoesEmprestimo.
* Reservas: TesteReservaService, TesteFilaFIFOReservas, TesteValidacoesReserva.
* Transações: classes TesteTransacao....
* Persistência: TesteInicializacaoBanco, TesteIntegracao, testes de repositórios ORMLite.
* Integração externa: TesteOpenLibrary, TesteGson.

Importante: a identificação dos arquivos comprova a existência dos testes no repositório, mas não comprova sua execução, aprovação ou resultado na versão integrada.

A confirmação de execução, eventuais falhas e evidências deve ser fornecida por Uriel, responsável pelo backend e QA.

Até essa confirmação, nenhum requisito deve receber o status Validado.

7. Critérios para considerar um requisito validado

Um requisito somente poderá ser marcado como validado quando:

1. A implementação estiver presente na versão de integração.
2. O comportamento esperado estiver definido e coerente com os contratos aprovados.
3. Os testes relevantes tiverem sido executados.
4. Os resultados tiverem sido confirmados pela equipe responsável.
5. As evidências estiverem registradas.
6. A documentação estiver alinhada ao comportamento efetivamente implementado.

Quando a implementação estiver presente, mas a execução dos testes não tiver sido confirmada, utilizar Implementado e aguardando testes.

Quando houver apenas parte da funcionalidade ou integração ainda incompleta, utilizar Parcialmente implementado.

8. Pendências para a revisão final

* Confirmar com Uriel a execução e os resultados dos testes automatizados.
* Confirmar a validação integrada de empréstimos, renovações e reservas.
* Confirmar a cobertura de testes do gerenciamento de capas locais.
* Conferir a integração das telas e dos contratos públicos com Marcos.
* Atualizar os status após a confirmação das evidências.
* Verificar se os diagramas UML representam a implementação final.
* Harmonizar esta matriz com docs/requisitos.md, docs/arquitetura.md e docs/CONTRATOS_APROVADOS_ETAPA2.md.

9. Manutenção da matriz

Esta matriz deverá ser atualizada sempre que houver alterações relevantes na implementação, nos contratos, nas regras de negócio, nos diagramas UML ou nos testes.

A rastreabilidade deve representar o estado real do projeto, sem confundir requisitos previstos, implementação existente e validação comprovada.

## Atualizacao de QA - 12/12/2026

A matriz acima foi revisada com os resultados informados por Marcos na rodada final: 166 fontes Java compiladas, 87/87 classes locais e 3/3 classes de interpretacao de JSON do catalogo com codigo de saida zero, apos dez falhas na primeira rodada. A atualizacao dos requisitos funcionais indica a execucao dos testes relacionados, nao cobertura integral do requisito. Os cenarios manuais, o ciclo completo de capas e a consulta real a API precisam de evidencias proprias; os requisitos nao funcionais nao foram automaticamente marcados como aprovados.

Consulte o [registro de QA](REGISTRO_TESTES_ETAPA2.md), o [plano de testes](PLANO_TESTES_ETAPA2.md) e as [limitacoes conhecidas](LIMITACOES_CONHECIDAS_ETAPA2.md).
