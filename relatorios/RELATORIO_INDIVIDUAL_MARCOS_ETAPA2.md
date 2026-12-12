# Relatório individual — Etapa 2 | Theoria

**Aluno:** Marcos Paulo Luiz de Queiroz  
**Cargo:** Líder, frontend e integração  
**Disciplina:** Programação Orientada a Objetos — Prof. Marcelo Akira Inuzuka  
**Instituição:** UFG — Engenharia de Computação · Grupo 6  
**GitHub:** [marcoss-hash](https://github.com/marcoss-hash) · [Repositório](https://github.com/POO-EC-2026-2/grupo6)  
**Relatório anterior:** [Etapa 1](RELATORIO_INDIVIDUAL_MARCOS.md)

## 1. Minha função e as responsabilidades previstas

Na segunda etapa, meu objetivo era evoluir a interface que já tínhamos apresentado, integrar o backend persistente e organizar a entrega do grupo. A ideia não era apenas deixar o aplicativo bonito, mas facilitar o uso de uma biblioteca, desde o cadastro de uma obra até o empréstimo e a consulta do histórico.

| Demanda | Minha responsabilidade |
|---|---|
| [#21](https://github.com/POO-EC-2026-2/grupo6/issues/21) | Dashboard, estante e navegação modular. |
| [#22](https://github.com/POO-EC-2026-2/grupo6/issues/22) | Gerenciamento de capas e integração com o catálogo. |
| [#23](https://github.com/POO-EC-2026-2/grupo6/issues/23) | Temas, animações e configurações. |
| [#24](https://github.com/POO-EC-2026-2/grupo6/issues/24) | Interfaces de leitores, empréstimos, reservas e histórico. |
| [#35](https://github.com/POO-EC-2026-2/grupo6/issues/35) | Cadastro assistido por catálogo externo. |
| [#32](https://github.com/POO-EC-2026-2/grupo6/issues/32) | Integração, revisão e preparação da entrega. |
| [#29](https://github.com/POO-EC-2026-2/grupo6/issues/29) | Organização e execução adicional do QA na reta final. |

## 2. Evolução da interface

Na Etapa 1, o Theoria era principalmente um catálogo com formulários e uma tabela. Na segunda etapa, comecei a pensar mais na experiência de quem iria utilizar o sistema. Mantive a identidade Forest Acrylic, mas organizei a aplicação em páginas independentes para não concentrar tudo na mesma tela.

A visão geral passou a apresentar um gráfico com as categorias do acervo e indicadores de leitores, empréstimos, atrasos e reservas. Escolhi azul para livros (`#2C68B6`), laranja para mangás (`#BB421C`) e verde para HQs (`#31AB6A`), para facilitar a distinção visual. Também desenvolvi a estante em cartões, com capas e detalhes de cada material.

Em `EstiloVisual`, `GerenciadorTema`, `TemaVisual`, `GerenciadorMovimento` e `PreferenciasUsuario`, trabalhei para separar os estilos das telas e oferecer personalização. A interface ganhou seis temas, controle de animações e preferências persistentes. Quando percebi que alguns componentes ainda utilizavam cores fixas do tema original, revisei a integração visual para que acompanhassem a configuração escolhida.

No acabamento, organizei `MenuNavegacao` em Biblioteca, Organização e Sistema. Acrescentei o botão Sair, agrupei as telas e ajustei a altura do menu quando a janela é maximizada. Na tela de reservas, as encerradas passaram a ser ocultadas por padrão, com uma opção para consultá-las sem apagar o histórico.

## 3. Cadastro assistido e capas

Uma parte que gostei de desenvolver foi a busca de obras e edições pela Open Library. Em vez de obrigar o usuário a digitar todos os dados, a interface permite pesquisar e aproveitar informações bibliográficas, desde que sejam conferidas antes de salvar. Trabalhei com `FormularioMaterial`, `BuscaObrasDialog`, `BuscaEdicoesDialog`, `CatalogoService` e `EdicaoService`, inclusive na prioridade de edições em português.

Também integrei o carregamento local de capas e as sugestões externas à interface, aproveitando os contratos de armazenamento de capas do backend. O desafio foi preservar a experiência visual enquanto o cadastro deixava de depender de identificadores informados manualmente e passava a utilizar o ID gerado pelo SQLite.

## 4. Integração e responsabilidades adicionais

Durante a integração, precisei recuperar recursos visuais de uma branch anterior sem sobrescrever as alterações de arquitetura, serviços e persistência. A consolidação envolveu as branches de frontend, backend e contratos revisados pelo Rychard. Trabalhei com conflitos, commits pequenos e comparação entre versões para manter os avanços de cada integrante.

Além do frontend, participei das correções de inicialização e fechamento do SQLite, mapeamento das tabelas especializadas, consultas de contagem do ORMLite e conversão de datas. Também ajustei a edição bibliográfica para preservar o identificador e o estado de circulação. Na integração das reservas, diferenciei a atualização de disponibilidade da edição dos dados do material e conferi a consulta do estado persistido.

Na reta final, assumi a organização e execução do QA para que a entrega pudesse avançar. Fiz essas atividades usando minha própria conta, sem alterar os commits anteriores do Uriel ou do Rychard. Minha contribuição adicional foi integrar e validar o que tínhamos, não atribuir a mim a implementação completa do backend. Usei assistência de IA para apoiar a elaboração de código, scripts, diagnósticos e documentação, conferindo os resultados pela execução local e pelo histórico do repositório.

## 5. Compilação, testes e regressão

Tentei inicialmente automatizar a execução com PowerShell, mas a captura dos códigos de saída apresentou problemas. A compilação já funcionava; o problema estava na ferramenta de execução. Depois de confirmar um teste diretamente pelo Java do BlueJ, passei a utilizar scripts CMD para compilar e executar cada classe separadamente em diretórios temporários.

| Etapa | Resultado |
|---|---|
| Compilação | 166 fontes Java; código 0 |
| Sete testes prioritários | 7/7 com saída zero |
| Primeira regressão local e catálogo | 80/90 com saída zero; dez falhas |
| Segunda regressão local | 87/87 com saída zero |
| Segunda regressão de catálogo | 3/3 com saída zero |
| Total da segunda rodada | **90/90 classes, nenhuma falha de processo** |

A primeira rodada apontou problemas de consulta de reservas inativas e cenários que não refletiam os contratos atuais. Corrigi o serviço e revisei oito classes de teste, preservando verificações de FIFO, rollback, disponibilidade e histórico. Depois recompilei e executei novamente toda a suíte. Os três testes de catálogo verificam interpretação de JSON; não considerei seus resultados como prova de acesso ao serviço externo. O percentual de classes com saída zero também não é cobertura de código.

O histórico das falhas, correções, comandos e evidências está no [registro de QA da Etapa 2](../docs/qa/REGISTRO_TESTES_ETAPA2.md). O planejamento documental foi desenvolvido pelo Rychard. Não obtive validação independente do Uriel nessa rodada final.

## 6. Principais commits e Pull Requests

Dos commits desta etapa, três representam bem o trabalho que tive de fazer:

| Commit | O que fiz | Relação |
|---|---|---|
| [`965d358`](https://github.com/POO-EC-2026-2/grupo6/commit/965d358) | Consolidei a interface, temas, catálogo, capas, histórico e indicadores com o backend persistente. | #22, #23, #24, #32 |
| [`f369157`](https://github.com/POO-EC-2026-2/grupo6/commit/f369157) | Corrigi incompatibilidades de persistência, consultas e datas na integração. | #26, #32 |
| [`39e21ad`](https://github.com/POO-EC-2026-2/grupo6/commit/39e21ad) | Ajustei os cenários de regressão aos contratos vigentes, mantendo as asserções. | #29, #32 |

Outras contribuições registradas:

| Referência | Entrega |
|---|---|
| [PR #20](https://github.com/POO-EC-2026-2/grupo6/pull/20), [PR #33](https://github.com/POO-EC-2026-2/grupo6/pull/33) | Dashboard, estante e navegação modular. |
| [PR #36](https://github.com/POO-EC-2026-2/grupo6/pull/36) | Cadastro assistido e gerenciamento de capas. |
| [`4cefe04`](https://github.com/POO-EC-2026-2/grupo6/commit/4cefe04) | Menu agrupado, responsividade e filtro de reservas. |
| [`dbd3c08`](https://github.com/POO-EC-2026-2/grupo6/commit/dbd3c08), [`bc32057`](https://github.com/POO-EC-2026-2/grupo6/commit/bc32057) | Exportei os oito diagramas preparados pelo Rychard e incorporei a documentação. |
| [`8404cd1`](https://github.com/POO-EC-2026-2/grupo6/commit/8404cd1) | Atualizei o README principal e preservei o acesso à Etapa 1. |
| [`5743665`](https://github.com/POO-EC-2026-2/grupo6/commit/5743665), [`6cc2f23`](https://github.com/POO-EC-2026-2/grupo6/commit/6cc2f23) | Executor e compilador de QA pelo CMD. |
| [`3df2f8b`](https://github.com/POO-EC-2026-2/grupo6/commit/3df2f8b) | Correção das consultas de atendimento para materiais inativos. |
| [PR #38](https://github.com/POO-EC-2026-2/grupo6/pull/38) | Consolidação das contribuições da Etapa 2. |

## 7. Evidências e dificuldades

As evidências da regressão estão no [diretório de QA](../docs/qa/evidencias/etapa2/) e no [registro dos testes](../docs/qa/REGISTRO_TESTES_ETAPA2.md). A documentação de arquitetura, contratos e diagramas está em [docs](../docs/). Durante o desenvolvimento, os maiores desafios foram conciliar versões diferentes do código, evitar que as correções do backend apagassem a interface já desenvolvida e manter os testes separados dos dados usados na demonstração.

## 8. Considerações finais

Essa etapa foi bem diferente da primeira. Comecei pensando principalmente na interface, mas acabei aprendendo bastante sobre integração, persistência, organização de branches e testes. Aprendi que um aplicativo funcionar na minha máquina não é suficiente para considerar uma entrega pronta: é preciso registrar como compilar, como reproduzir os testes e o que ainda tem limitações.

O resultado que mais me marcou foi conseguir reunir as contribuições do grupo e chegar à segunda rodada de regressão com as 90 classes encerrando normalmente. Ainda assim, deixo a conferência do ZIP final e a validação manual da versão exportada como passos próprios da entrega, sem registrar resultados que ainda não foram obtidos.
