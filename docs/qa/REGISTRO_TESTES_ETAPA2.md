Registro de Testes — THEORIA | Etapa 2

Projeto: THEORIA — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Branch de referência: feat/integracao-final
Commit de referência: bc32057602810c989ef66a7ff4d70e8a552741b5
Responsável pela execução: Marcos
Responsável pelo registro documental: Rychard

⸻

1. Objetivo

Registrar os resultados efetivos da execução dos testes automatizados e manuais da Etapa 2.

Este documento deverá ser atualizado após a execução dos testes no ambiente local.

Nenhum resultado será considerado aprovado sem evidência correspondente.

2. Legenda de status

Status	Significado
PENDENTE	Ainda não executado
APROVADO	Executado e resultado esperado confirmado
REPROVADO	Executado e resultado divergente
BLOQUEADO	Não foi possível executar por dependência ou problema externo
CORRIGIDO	Falha corrigida, aguardando nova execução
REVALIDADO	Executado novamente após correção e aprovado

3. Identificação da execução

Campo	Registro
Data da execução	Pendente
Responsável	Marcos
Branch	feat/integracao-final
Commit testado	Pendente de confirmação
Sistema operacional	Pendente
Versão do JDK	Pendente
Ambiente	BlueJ
Banco utilizado	Pendente
Observações gerais	Aguardando execução

4. Registro individual dos testes

Preencher uma linha para cada classe executada.

Classe executada	Requisito testado	Commit testado	Resultado esperado	Resultado real	Status	Evidência	Erro encontrado	Correção correspondente
TesteAcervoService	RF01–RF05	Pendente	Operações de acervo corretas	Não executado	PENDENTE	—	—	—
TesteLeitorService	E2-RF01	Pendente	Operações de leitores corretas	Não executado	PENDENTE	—	—	—
TesteEmprestimoService	E2-RF02, E2-RF03	Pendente	Empréstimos e renovações corretos	Não executado	PENDENTE	—	—	—
TesteReservaService	E2-RF04	Pendente	Reservas e fila FIFO corretas	Não executado	PENDENTE	—	—	—
TesteInicializacaoBanco	E2-RF07	Pendente	Banco inicializado corretamente	Não executado	PENDENTE	—	—	—
TesteIntegracao	RF01–RF06, E2-RF01–E2-RF07	Pendente	Integração e persistência corretas	Não executado	PENDENTE	—	—	—
TesteOpenLibrary	E2-RF06	Pendente	Interpretação correta das respostas externas	Não executado	PENDENTE	—	—	—
TesteFilaFIFOReservas	E2-RF04	Pendente	Ordem FIFO preservada	Não executado	PENDENTE	—	—	—
TesteLimiteEmprestimos	E2-RF02	Pendente	Limite de quatro empréstimos respeitado	Não executado	PENDENTE	—	—	—
TesteTransacaoCadastroMaterial	RF01, E2-RF07	Pendente	Rollback em falha de cadastro	Não executado	PENDENTE	—	—	—
TesteTransacaoRenovacaoEmprestimo	E2-RF03, E2-RF07	Pendente	Rollback em falha de renovação	Não executado	PENDENTE	—	—	—

Observação: esta tabela contém uma seleção inicial de testes prioritários. As demais classes devem ser registradas em novas linhas durante a execução, sem presumir que os exemplos acima representam todo o inventário.

5. Registro dos testes manuais

Funcionalidade	Resultado esperado	Resultado real	Status	Evidência	Erro/correção
Cadastro de materiais	Cadastro e persistência corretos	Não executado	PENDENTE	—	—
Edição de materiais	Atualização sem perda de dados	Não executado	PENDENTE	—	—
Pesquisa	Resultados corretos	Não executado	PENDENTE	—	—
Leitores	Cadastro, atualização e inativação corretos	Não executado	PENDENTE	—	—
Empréstimos	Regras e prazos respeitados	Não executado	PENDENTE	—	—
Devoluções	Disponibilidade e histórico atualizados	Não executado	PENDENTE	—	—
Reservas	Fila FIFO e estados corretos	Não executado	PENDENTE	—	—
Renovações	Limites e bloqueios respeitados	Não executado	PENDENTE	—	—
Histórico	Registros preservados	Não executado	PENDENTE	—	—
Capas	Associação, substituição e remoção corretas	Não executado	PENDENTE	—	—
Temas	Preferências aplicadas e persistidas	Não executado	PENDENTE	—	—

6. Registro de falhas

ID	Data	Classe/funcionalidade	Descrição do erro	Cenário de reprodução	Severidade	Responsável	Correção/commit	Reexecução
QA-001	Pendente	—	Nenhuma falha registrada até o momento	—	—	—	—	Pendente

Novas falhas devem receber identificadores sequenciais: QA-002, QA-003 e assim por diante.

7. Evidências

Organizar capturas de tela, mensagens de execução e demais arquivos em:

docs/qa/evidencias/

Padrão sugerido de nome:

* QA-001-teste-acervo.png
* QA-002-teste-leitores.png
* QA-003-teste-emprestimos.png

Cada evidência deve estar associada a uma execução identificável e ao commit testado.

8. Resumo da execução

Indicador	Quantidade inicial
Classes catalogadas	90
Classes executadas	0
Aprovadas	0
Reprovadas	0
Bloqueadas	0
Pendentes	90

Os valores deverão ser atualizados conforme as execuções forem registradas.

9. Parecer de QA

Situação inicial: Pendente de execução.

Não existe, neste registro inicial, evidência de execução ou aprovação dos testes da versão de integração.

O parecer final deverá ser elaborado após a execução dos testes prioritários, testes de integração, roteiro manual e correção das falhas identificadas.

10. Responsabilidades

* Marcos: execução dos testes, validação da interface e confirmação das correções.
* Rychard: organização das evidências, atualização da matriz de rastreabilidade e consolidação documental.
* Equipe: conferência final dos critérios de aceite e da entrega integrada.
