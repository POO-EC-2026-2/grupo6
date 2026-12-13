# Registro de testes — Theoria | Etapa 2

**Execução e integração:** Marcos Paulo Luiz de Queiroz ([marcoss-hash](https://github.com/marcoss-hash))  
**Planejamento e documentação de QA:** Rychard Gomes Coelho ([rychardgc](https://github.com/rychardgc))  
**Data:** 12/12/2026 · Windows · JDK da instalação do BlueJ · SQLite/ORMLite

Este registro reúne o plano de validação preparado pelo Rychard e os resultados que obtive executando a suíte do projeto. O objetivo foi conferir a integração sem alterar os dados da biblioteca usados na demonstração.

## 1. Como fiz os testes

Primeiro compilei os 166 arquivos Java. As versões iniciais do executor PowerShell tiveram problemas ao recuperar o código de saída do Java, mesmo com a compilação concluída. Testei diretamente pelo CMD e confirmei que o teste de idiomas funcionava. A partir disso, utilizei dois scripts: um para compilar os fontes versionados em uma pasta temporária e outro para executar as classes de teste em processos e diretórios separados.

Não utilizei o banco de dados da demonstração. O executor registra o código de saída e o log de cada classe. Os avisos de APIs depreciadas não impediram a compilação.

## 2. Resultados das duas rodadas

| Execução | Primeira rodada | Após as correções |
|---|---:|---:|
| Compilação Java | 166 fontes; saída 0 | 166 fontes; saída 0 |
| Suíte local | 77/87 com saída 0 | 87/87 com saída 0 |
| Catálogo, edições e capas (JSON de exemplo) | 3/3 com saída 0 | 3/3 com saída 0 |
| Total de classes distintas | 80/90 (88,9%) | **90/90 (100%)** |
| Classes com falha | 10 | **0** |

Os sete testes prioritários também terminaram com saída zero na primeira rodada e fazem parte da suíte local; não foram contados novamente. O primeiro teste direto de idiomas confirmou 11 verificações. A conferência dos logs de `TesteCatalogo`, `TesteEdicoes` e `TesteOpenLibrary` registrou, respectivamente, 10, 17 e 10 verificações aprovadas com JSON de exemplo. O modo `-Online` executa os métodos `main` dessas classes, que não realizam por si só uma consulta HTTP real; a pesquisa ao vivo deve ser conferida na interface separadamente.

**Referência da primeira rodada:** [`8404cd1`](https://github.com/POO-EC-2026-2/grupo6/commit/8404cd1c25b33676ec48b8747c22d5f569e4be3c), com os fontes locais. **Segunda rodada:** fontes após aplicação do patch de nove arquivos, posteriormente registrados em [`3df2f8b`](https://github.com/POO-EC-2026-2/grupo6/commit/3df2f8b) (serviço) e [`39e21ad`](https://github.com/POO-EC-2026-2/grupo6/commit/39e21ad) (testes). O executor CMD foi publicado em [`5743665`](https://github.com/POO-EC-2026-2/grupo6/commit/5743665) e o compilador em [`6cc2f23`](https://github.com/POO-EC-2026-2/grupo6/commit/6cc2f23). Os commits foram registrados depois da aplicação local; não confundo o HEAD gravado no relatório com uma compilação limpa feita após o merge na main.

## 3. Falhas encontradas e correções

| ID | Classe | Diagnóstico e ajuste | Reexecução |
|---|---|---|---|
| QA-01 | TesteAtualizacaoPreservaIndisponibilidadeReserva | A reserva DISPONIVEL não pertence à fila de espera. Passei a conferir fila vazia e identidade da próxima reserva. | 0 |
| QA-02 | TesteAtualizacaoPreservaIndisponibilidadeReservaMangaHQ | Mesmo cenário para mangá/HQ; preservadas as verificações de disponibilidade e dados. | 0 |
| QA-03 | TesteBloqueiosEmprestimo | O teste anterior deixava um empréstimo ativo. Comparei a quantidade antes e depois das tentativas inválidas. | 0 |
| QA-04 | TesteInativacaoPreservaMultiplasReservas | A consulta retornava fila de material inativo. Corrigi o serviço sem apagar o histórico. | 0 |
| QA-05 | TesteInativacaoPreservaReservaAguardando | Mesma falha na consulta de atendimento; histórico e estados preservados. | 0 |
| QA-06 | TesteReservaService | O cenário de FIFO simulava indisponibilidade por edição bibliográfica. Passei a realizar empréstimo e devolução reais. | 0 |
| QA-07 | TesteRollbackAtualizacaoPreservaEstadosMangaHQ | Preparação do estado passou a utilizar o método próprio de disponibilidade do repositório. | 0 |
| QA-08 | TesteTransacaoAtualizacaoMangaHQ | Consulta SQL utilizava nome de coluna antigo (`anoPublicacao`). Alinhei ao esquema atual. | 0 |
| QA-09 | TesteTransacaoAtualizacaoMaterial | Consulta SQL utilizava nomes antigos; alinhei ano, páginas e chave do livro ao esquema atual. | 0 |
| QA-10 | TesteTransacaoCancelamentoReserva | A falha artificial passou a atingir a promoção da próxima reserva; conferi rollback sem preparar disponibilidade incoerente. | 0 |

As duas falhas na consulta de materiais inativos foram tratadas em `ReservaService`. As outras oito foram ajustes nos cenários de teste para que verificassem os contratos atuais. Mantive as asserções de negócio, persistência e rollback; não retirei casos apenas para aumentar a aprovação.

## 4. Reproduzir a validação

Na raiz do repositório, com o BlueJ fechado e o JDK/JavaFX compatíveis:

```cmd
set "QA=%TEMP%\theoria-qa-%RANDOM%-%RANDOM%"
scripts\compilar-qa.cmd "%QA%"
scripts\executar-qa-cmd.cmd "%QA%" -TodosLocais
scripts\executar-qa-cmd.cmd "%QA%" -Online
```

Use uma pasta nova a cada compilação. O compilador aceita `THEORIA_JDK` e `PATH_TO_FX` quando necessário. O executor de testes utiliza o Java da instalação padrão do BlueJ (ajuste o caminho `JAVA` se necessário). Os logs são gerados na pasta temporária indicada no terminal; cada rodada tem seu próprio diretório. Não há timeout automático.

### Evidências da segunda rodada

- [Relatório da suíte local](evidencias/etapa2/lote-local/RESULTADOS_LOTE_ETAPA2.md)
- [Relatório dos três testes de catálogo](evidencias/etapa2/lote-catalogo/RESULTADOS_LOTE_ETAPA2.md)

Os relatórios gerados devem ser acompanhados de seus respectivos logs para permitir conferência das asserções. A cópia de evidências deve excluir bancos, dados pessoais e arquivos temporários de execução.

## 5. Validação manual e limitações

Durante a integração, conferi a abertura da interface, estante, temas, navegação, indicadores e o filtro de reservas encerradas. O registro da issue #32 também aponta conferência da persistência de materiais e capas e dos fluxos de circulação. Uma nova conferência na versão exportada da `main` ainda é necessária; não considero uma execução anterior como prova de um ZIP que ainda não foi testado.

A execução automatizada descrita nas duas rodadas foi conduzida por mim (Marcos). Posteriormente, Uriel publicou seu próprio relatório de evidências de QA no [commit 0baaf46](https://github.com/POO-EC-2026-2/grupo6/commit/0baaf462e8da32cdf476d9ec63043c7da349a248). Também publiquei as minhas capturas e cadernos de evidências no [commit a9f79fb](https://github.com/POO-EC-2026-2/grupo6/commit/a9f79fb5d6b20293c8bac58b76c48adaa769310f).

- [Evidências visuais do Marcos](evidencias/etapa2/marcos/): 48 capturas, seis PDFs, índice e painel de imagens.
- [Relatório de evidências de QA do Uriel](evidencias/etapa2/uriel/): documentação complementar publicada pelo próprio integrante.

Esses registros preservam a autoria de cada contribuição. Os resultados específicos da validação do Uriel devem ser consultados no documento que ele publicou; não foram somados aos 90 processos da regressão automatizada. A suíte não mede cobertura de código, não substitui testes manuais de interface e não confirma a disponibilidade de serviços externos. O plano de QA e as limitações conhecidas do Rychard complementam este registro.

## 6. Parecer da rodada

Na primeira rodada encontrei dez falhas em 90 classes. Depois de corrigir os cenários e o serviço de reservas, recompilei e executei novamente a suíte: 87 testes locais e três testes de catálogo encerraram com código zero. Não encontrei falhas de processo nessa segunda execução. Considero a regressão automatizada concluída para os cenários executados; a validação da versão final exportada e a pesquisa externa real permanecem etapas distintas.

Referências: [Plano de testes](PLANO_TESTES_ETAPA2.md) · [Limitações conhecidas](LIMITACOES_CONHECIDAS_ETAPA2.md) · [Matriz de rastreabilidade](MATRIZ_RASTREABILIDADE_ETAPA2.md) · [Issue #29](https://github.com/POO-EC-2026-2/grupo6/issues/29) · [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38).
