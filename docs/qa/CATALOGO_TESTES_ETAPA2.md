Catálogo de Testes — THEORIA | Etapa 2

Projeto: THEORIA — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Diretório inventariado: BibliotecaCultural/tests/
Branch de referência: feat/integracao-final
Inventário: 90 classes Java de teste

⸻

1. Objetivo

Este documento apresenta o inventário das classes de teste automatizado existentes na Etapa 2 do THEORIA.

O catálogo identifica os grupos de testes, suas finalidades gerais e as classes correspondentes. Ele serve como referência para planejamento de regressão, rastreabilidade e manutenção da suíte.

Este documento não substitui o registro de execução. A existência de uma classe de teste não comprova que ela tenha sido executada ou aprovada.

Os resultados efetivos devem ser consultados em REGISTRO_TESTES_ETAPA2.md.

2. Resumo do inventário

Grupo	Classes
Construtores e contratos	8
Catálogo externo e interpretação de dados	5
Inativação e preservação de histórico	15
Transações e rollback	18
Atualização e validações	26
Circulação e reservas	5
Serviços, controllers e repositórios	11
Infraestrutura e integração	2
Total	90

3. Catálogo por responsabilidade

3.1. Construtores e contratos — 8 classes

Verificam a construção dos componentes e a validação das dependências necessárias.

* TesteConstrutorAcervoService
* TesteConstrutorBibliotecaController
* TesteConstrutorCatalogoController
* TesteConstrutorCirculacaoController
* TesteConstrutorEmprestimoService
* TesteConstrutorLeitorController
* TesteConstrutorLeitorService
* TesteConstrutorReservaService

3.2. Catálogo externo e interpretação de dados — 5 classes

Verificam componentes de consulta de obras e edições, interpretação de JSON e integração com o catálogo externo.

* TesteCatalogo
* TesteEdicoes
* TesteGson
* TesteIdiomasCatalogo
* TesteOpenLibrary

Os testes que dependem de serviços externos podem ser influenciados por conectividade, disponibilidade da API e respostas externas.

3.3. Inativação e preservação de histórico — 15 classes

Verificam inativação de materiais e leitores, preservação de registros históricos e restrições a novas operações.

* TesteConsultasMaterialInativado
* TesteInativacaoBloqueiaNovasOperacoesLeitor
* TesteInativacaoLeitorInexistente
* TesteInativacaoPreservaDadosLivro
* TesteInativacaoPreservaDadosMangaHQ
* TesteInativacaoPreservaHistoricoEmprestimos
* TesteInativacaoPreservaHistoricoLeitor
* TesteInativacaoPreservaHistoricoMaterial
* TesteInativacaoPreservaHistoricoReservas
* TesteInativacaoPreservaLeitor
* TesteInativacaoPreservaMultiplasReservas
* TesteInativacaoPreservaReservaAguardando
* TesteInativacaoPreservaReservasFinalizadas
* TesteInativacaoRepetidaMaterial
* TesteListagemLeitoresAtivosPreservaInativos

A política de negócio aprovada exige preservar os registros históricos. Reservas ativas relacionadas à inativação devem ser canceladas, sem apagar seus registros. Reservas finalizadas devem manter seus estados.

3.4. Transações e rollback — 18 classes

Verificam atomicidade das operações, tratamento de falhas e reversão de alterações quando uma transação não pode ser concluída.

* TesteFalhaAtualizacaoPreservaDadosLeitor
* TesteRollbackAtualizacaoLeitor
* TesteRollbackAtualizacaoPreservaEstadosMangaHQ
* TesteRollbackInativacaoLeitor
* TesteRollbackTransacao
* TesteTransacaoAtendimentoReserva
* TesteTransacaoAtualizacaoMangaHQ
* TesteTransacaoAtualizacaoMaterial
* TesteTransacaoCadastroEmprestimo
* TesteTransacaoCadastroMaterial
* TesteTransacaoCancelamentoReserva
* TesteTransacaoEmprestimo
* TesteTransacaoFalhaAtualizacaoMaterialPrincipal
* TesteTransacaoFalhaInativacaoMaterial
* TesteTransacaoInativacaoMaterial
* TesteTransacaoRenovacaoEmprestimo
* TesteTransacaoReserva
* TesteTransacaoReservaMaterial

3.5. Atualização e validações — 26 classes

Verificam regras de atualização de materiais e leitores, normalização de e-mail, unicidade, preservação de estados e validação de operações.

* TesteAtualizacaoAlteraEmailNormalizado
* TesteAtualizacaoBloqueiaEmailDeLeitorInativado
* TesteAtualizacaoDadosLivro
* TesteAtualizacaoDadosMangaHQ
* TesteAtualizacaoEmailNormalizado
* TesteAtualizacaoImpedeTrocaTipoMaterial
* TesteAtualizacaoLeitorInexistente
* TesteAtualizacaoLeitorInexistenteSemAlterarDados
* TesteAtualizacaoNaoReativaLeitorInativado
* TesteAtualizacaoNaoReativaMangaHQInativado
* TesteAtualizacaoNaoReativaMaterialInativado
* TesteAtualizacaoPreservaFilaFIFOReserva
* TesteAtualizacaoPreservaFilaFIFOReservaMangaHQ
* TesteAtualizacaoPreservaIndisponibilidadeEmprestimo
* TesteAtualizacaoPreservaIndisponibilidadeReserva
* TesteAtualizacaoPreservaIndisponibilidadeReservaMangaHQ
* TesteCadastroEmailNormalizado
* TestePesquisaEmailNormalizada
* TesteUnicidadeEmailAposInativacao
* TesteUnicidadeEmailLeitor
* TesteUnicidadeEmailLeitorInativado
* TesteValidacoesAcervoService
* TesteValidacoesConsultasReserva
* TesteValidacoesEmprestimo
* TesteValidacoesLeitorService
* TesteValidacoesReserva

3.6. Circulação e reservas — 5 classes

Verificam regras de empréstimos, estados de reservas, fila FIFO e limite de empréstimos simultâneos.

* TesteBloqueiosEmprestimo
* TesteEstadosReserva
* TesteFilaFIFOReservas
* TesteIntegracaoFilaReservas
* TesteLimiteEmprestimos

As regras aprovadas incluem limite de quatro empréstimos simultâneos por leitor, prazo de 14 dias para livros, prazo de 7 dias para mangás e HQs e até duas renovações por empréstimo.

3.7. Serviços, controllers e repositórios — 11 classes

Verificam operações e responsabilidades das principais camadas da aplicação.

* TesteAcervoService
* TesteBibliotecaController
* TesteCatalogoController
* TesteCirculacaoController
* TesteEmprestimoRepositoryORMLite
* TesteEmprestimoService
* TesteLeitorController
* TesteLeitorService
* TesteRepositorioException
* TesteReservaRepositoryORMLite
* TesteReservaService

3.8. Infraestrutura e integração — 2 classes

Verificam inicialização do banco e integração dos componentes principais.

* TesteInicializacaoBanco
* TesteIntegracao

4. Estratégia de persistência e isolamento

A suíte inclui testes que utilizam SQLite e repositórios ORMLite.

Na maioria dos testes de persistência identificados durante a revisão estática, o banco é criado em arquivo temporário com Files.createTempFile(...) e a conexão é controlada por try-with-resources.

Essa abordagem reduz a interferência entre cenários e evita utilizar o banco demonstrativo da aplicação durante esses testes.

A execução em lote registrada por Marcos também utiliza processos separados e uma pasta temporária de compilação, conforme descrito no registro de QA.

Essas características devem ser preservadas quando novos testes forem adicionados.

5. Testes prioritários da regressão

O registro de execução da rodada de 12/12/2026 identifica sete classes prioritárias:

* TesteInicializacaoBanco
* TesteIntegracao
* TesteBibliotecaController
* TesteIntegracaoFilaReservas
* TesteRollbackTransacao
* TesteValidacoesReserva
* TesteIdiomasCatalogo

Essas classes estão incluídas no inventário de 90 testes. Não devem ser somadas novamente ao total da suíte.

6. Testes online

O registro de QA da rodada de 12/12/2026 identifica três testes online:

* TesteCatalogo
* TesteEdicoes
* TesteOpenLibrary

O encerramento normal do processo não comprova isoladamente que a consulta externa foi concluída com sucesso. Devem ser conferidos os logs e as verificações realizadas por cada classe.

7. Lacunas identificadas na revisão estática

Durante a revisão do inventário, não foi identificado um teste automatizado específico que cubra o ciclo completo de armazenamento e recuperação de capas locais.

Existem testes relacionados à integração com a Open Library, mas isso não equivale à validação completa do armazenamento local de imagens.

Essa observação é uma lacuna identificada no inventário, não uma afirmação de que a funcionalidade esteja quebrada.

A necessidade de testes adicionais deverá ser avaliada pela equipe, evitando duplicar verificações já cobertas.

8. Relação com os demais documentos

Documento	Finalidade
PLANO_TESTES_ETAPA2.md	Estratégia, grupos e critérios de execução
REGISTRO_TESTES_ETAPA2.md	Resultados reais das execuções
MATRIZ_RASTREABILIDADE_ETAPA2.md	Relação entre requisitos, implementação e testes
LIMITACOES_CONHECIDAS_ETAPA2.md	Limitações técnicas e decisões de escopo

9. Manutenção do catálogo

Sempre que uma classe de teste for criada, removida ou renomeada, este inventário deverá ser atualizado.

A contagem deve refletir os arquivos .java existentes em BibliotecaCultural/tests/, sem contabilizar duas vezes uma mesma classe por ter sido executada em mais de uma rodada.

⸻

THEORIA — Biblioteca Cultural
Grupo 6 · Engenharia de Computação · UFG
Programação Orientada a Objetos — Etapa 2
