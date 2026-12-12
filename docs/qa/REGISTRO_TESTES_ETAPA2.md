# Registro de testes — Theoria | Etapa 2

**Responsável pela execução:** Marcos Paulo Luiz de Queiroz (`marcoss-hash`)  
**Data:** 12/12/2026  
**Ambiente:** Windows, JDK da instalação do BlueJ, JavaFX, SQLite e ORMLite  
**HEAD informado durante a compilação:** [`8404cd1`](https://github.com/POO-EC-2026-2/grupo6/commit/8404cd1c25b33676ec48b8747c22d5f569e4be3c). A execução utilizou os fontes locais; a equivalência exata com o commit depende da conferência das alterações locais.

## 1. Como organizei o QA

Na reta final, assumi também a execução dos testes. Em vez de refazer o backend ou abrir cada classe no BlueJ, aproveitei os testes existentes e organizei uma execução em lote. As primeiras versões do executor em PowerShell apresentaram problemas ao obter o código de saída dos processos. A compilação, entretanto, terminou com código zero e produziu as classes esperadas. Para contornar o problema, passei a executar o Java diretamente pelo CMD, usando as classes já compiladas e os JARs do projeto. Cada teste foi executado em um processo e diretório de trabalho separados, fora do banco demonstrativo do aplicativo.

## 2. Resultados da rodada de 12/12/2026

| Rodada | Executados | Saída zero | Saída diferente de zero |
|---|---:|---:|---:|
| Compilação (166 fontes Java) | 1 | 1 | 0 |
| Testes prioritários | 7 | 7 | 0 |
| Suíte local | 87 | 77 | 10 |
| Testes online | 3 | 3 | 0 |
| Total de classes distintas (local + online) | 90 | 80 | 10 |

Os sete testes prioritários estão incluídos na suíte local; não somei esses testes novamente ao total. Obtive saída zero em 88,5% dos processos locais e em 88,9% das 90 classes distintas. Esses percentuais não representam cobertura de código. A saída zero indica encerramento normal; a confirmação de cada cenário depende da revisão das asserções e mensagens do log, especialmente nos testes online.

### Testes prioritários

| Classe | Código de saída |
|---|---:|
| TesteInicializacaoBanco | 0 |
| TesteIntegracao | 0 |
| TesteBibliotecaController | 0 |
| TesteIntegracaoFilaReservas | 0 |
| TesteRollbackTransacao | 0 |
| TesteValidacoesReserva | 0 |
| TesteIdiomasCatalogo | 0 |

Também executei `TesteIdiomasCatalogo` diretamente pelo Java e obtive 11 verificações aprovadas, incluindo reconhecimento, prioridade e filtro de edições em português.

### Falhas da suíte local

| Classe | Código de saída |
|---|---:|
| TesteAtualizacaoPreservaIndisponibilidadeReserva | 1 |
| TesteAtualizacaoPreservaIndisponibilidadeReservaMangaHQ | 1 |
| TesteBloqueiosEmprestimo | 1 |
| TesteInativacaoPreservaMultiplasReservas | 1 |
| TesteInativacaoPreservaReservaAguardando | 1 |
| TesteReservaService | 1 |
| TesteRollbackAtualizacaoPreservaEstadosMangaHQ | 1 |
| TesteTransacaoAtualizacaoMangaHQ | 1 |
| TesteTransacaoAtualizacaoMaterial | 1 |
| TesteTransacaoCancelamentoReserva | 1 |

Ainda preciso conferir os logs dessas dez falhas para identificar as causas e distinguir regressões reais de possíveis incompatibilidades nos cenários de teste. Não alterei as asserções para obter uma aprovação artificial.

### Testes online

`TesteCatalogo`, `TesteEdicoes` e `TesteOpenLibrary` terminaram com código zero. Ainda preciso conferir as mensagens de cada um para confirmar se as consultas externas foram concluídas, pois esses testes podem tratar falhas de conexão internamente.

## 3. Como reproduzir a execução

O [executor CMD](../../scripts/executar-qa-cmd.cmd) utiliza uma pasta temporária de compilação que contém `classes/tests/` e os JARs de `BibliotecaCultural/+libs/`. A versão usada nesta rodada está configurada para o Java em `C:\Program Files\BlueJ\jdk\bin\java.exe`. Se o JDK estiver em outro caminho, ajuste a variável `JAVA` no script. A partir da raiz do repositório, informe a pasta de compilação:

```cmd
scripts\executar-qa-cmd.cmd "CAMINHO_DA_PASTA_QA"
scripts\executar-qa-cmd.cmd "CAMINHO_DA_PASTA_QA" -TodosLocais
scripts\executar-qa-cmd.cmd "CAMINHO_DA_PASTA_QA" -Online
```

O executor não possui timeout automático. Ele registra os códigos de saída e gera logs individuais. Para reproduzir a compilação, use um JDK com JavaFX compatível e os JARs da pasta `+libs`; não reutilize classes de uma versão diferente do código. Os avisos de APIs depreciadas não impediram a compilação desta rodada.

## 4. Validação manual e evidências

Durante a integração, conferi a abertura da interface, a navegação agrupada, os temas, a estante, os indicadores e o filtro de reservas encerradas. Ainda preciso registrar separadamente as verificações manuais da versão definitiva e a conferência após reiniciar o aplicativo. As evidências publicadas devem utilizar dados fictícios e não incluir banco local, arquivos compilados ou dados pessoais.

## 5. Situação da validação

O código compilou e os sete testes prioritários terminaram normalmente. A regressão mais ampla identificou dez falhas que permanecem abertas nesta rodada. O objetivo da validação é deixar visível tanto o que funcionou quanto o que ainda precisa ser corrigido ou confirmado. Qualquer nova execução deve registrar a versão testada e preservar o resultado desta rodada.

**Referências:** [matriz de rastreabilidade](MATRIZ_RASTREABILIDADE_ETAPA2.md) · [QA da Etapa 1](REGISTRO_TESTES.md) · [issue #29](https://github.com/POO-EC-2026-2/grupo6/issues/29) · [issue #32](https://github.com/POO-EC-2026-2/grupo6/issues/32) · [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38).
