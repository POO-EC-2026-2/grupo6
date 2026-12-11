
# Matriz de Rastreabilidade — Theoria | Etapa 2

## 1. Objetivo

Esta matriz relaciona os requisitos funcionais e não funcionais do Theoria com os documentos arquiteturais, diagramas UML e cenários de teste previstos para a Etapa 2.

O objetivo é facilitar a verificação da cobertura dos requisitos e acompanhar o que já foi documentado, implementado e validado.

## 2. Legenda de status

- **Documentado:** existe registro na documentação ou modelagem.
- **Proposto:** existe uma definição arquitetural aguardando implementação ou validação.
- **Pendente:** ainda necessita de implementação, teste ou confirmação.
- **Validado:** foi implementado e comprovado por teste ou evidência registrada.

## 3. Requisitos funcionais

| ID | Requisito | Documentação / UML | Cenário de teste previsto | Status |
|---|---|---|---|---|
| RF01 | Cadastrar materiais | `docs/requisitos.md`; `01_classes.puml`; `03_sequencia_cadastro.puml` | Cadastrar livro, mangá e HQ; validar dados e duplicidade de identificador. | Documentado na Etapa 1 |
| RF02 | Consultar acervo | `docs/requisitos.md`; `01_classes.puml` | Consultar acervo vazio e preenchido. | Documentado na Etapa 1 |
| RF03 | Pesquisar materiais | `docs/requisitos.md`; `01_classes.puml` | Pesquisar por título e identificador. | Documentado na Etapa 1 |
| RF04 | Atualizar materiais | `docs/requisitos.md`; `01_classes.puml` | Atualizar dados de material existente. | Documentado na Etapa 1 |
| RF05 | Remover materiais | `docs/requisitos.md`; `01_classes.puml` | Remover material existente e consultar o acervo após a operação. | Documentado na Etapa 1 |
| RF06 | Calcular prazo de devolução | `docs/requisitos.md`; `01_classes.puml` | Verificar prazo de livro e mangá/HQ. | Documentado na Etapa 1 |
| E2-RF01 | Cadastrar e consultar leitores | `01_classes.puml`; `02_casos_de_uso.puml`; `08_modelo_dados.puml`; `PROPOSTA_CONTRATOS_ETAPA2.md` | Cadastrar leitor, consultar por identificador e validar situação cadastral. | Proposto |
| E2-RF02 | Realizar empréstimos | `01_classes.puml`; `02_casos_de_uso.puml`; `04_sequencia_emprestimo.puml`; `08_modelo_dados.puml` | Validar leitor, disponibilidade do material e limite de empréstimos. | Documentado em UML; implementação pendente |
| E2-RF03 | Renovar empréstimos | `02_casos_de_uso.puml`; `05_sequencia_renovacao.puml`; `08_modelo_dados.puml` | Verificar situação do empréstimo, atraso, limite de renovações e reservas impeditivas. | Documentado em UML; implementação pendente |
| E2-RF04 | Registrar reservas | `02_casos_de_uso.puml`; `06_sequencia_reserva.puml`; `08_modelo_dados.puml` | Validar leitor, material, duplicidade e posição na fila. | Documentado em UML; implementação pendente |
| E2-RF05 | Gerenciar capas locais | `02_casos_de_uso.puml`; `07_sequencia_capas.puml`; `08_modelo_dados.puml` | Importar imagem válida, rejeitar arquivo inválido e substituir ou remover capa. | Documentado em UML; implementação pendente |
| E2-RF06 | Pesquisar capas online | `02_casos_de_uso.puml`; `07_sequencia_capas.puml` | Pesquisar por termo, selecionar sugestão e tratar ausência de conexão ou resultados. | Documentado em UML; implementação pendente |
| E2-RF07 | Persistir dados em SQLite | `01_classes.puml`; `02_casos_de_uso.puml`; `08_modelo_dados.puml`; `docs/arquitetura.md` | Salvar, consultar, atualizar e recuperar dados após reinicialização. | Proposto |

## 4. Requisitos não funcionais

| ID | Requisito | Documentação relacionada | Verificação prevista | Status |
|---|---|---|---|---|
| RNF01 | Preservar arquitetura MVC com expansão para Service e Repository | `docs/arquitetura.md`; `01_classes.puml` | Verificar separação de responsabilidades. | Proposto |
| RNF02 | Manter compatibilidade com JavaFX e BlueJ | `docs/arquitetura.md` | Abrir, compilar e executar no ambiente previsto. | Pendente |
| RNF03 | Preservar compatibilidade com métodos públicos utilizados pelo frontend | `docs/PROPOSTA_CONTRATOS_ETAPA2.md` | Verificar assinaturas e integração com a interface. | Proposto |
| RNF04 | Utilizar SQLite como persistência definitiva | `docs/arquitetura.md`; `01_classes.puml`; `08_modelo_dados.puml` | Verificar operações de persistência e recuperação. | Proposto |
| RNF05 | Permitir funcionamento offline das funcionalidades locais | `docs/arquitetura.md`; `07_sequencia_capas.puml` | Desconectar a internet e verificar o uso das funcionalidades locais. | Documentado como diretriz |
| RNF06 | Desacoplar a integração com a Open Library do domínio | `docs/arquitetura.md`; `01_classes.puml` | Verificar dependência por meio de `ProvedorCapas`. | Proposto |

## 5. Evidências e registros de teste

O documento `docs/qa/REGISTRO_TESTES.md` contém evidências de testes da Etapa 1, incluindo operações de cadastro, consulta, pesquisa, atualização, remoção e cálculo de prazos.

Os cenários desta matriz referentes à Etapa 2 representam testes previstos. Eles deverão ser executados após a implementação das respectivas funcionalidades e registrados com seus resultados e evidências.

Não considerar um requisito validado somente porque existe um diagrama ou uma proposta arquitetural.

## 6. Critérios para conclusão

Um requisito poderá ser considerado validado quando:

1. Sua implementação estiver disponível na branch de integração.
2. O comportamento esperado estiver definido.
3. O teste correspondente tiver sido executado.
4. O resultado e as evidências estiverem registrados.
5. A documentação estiver alinhada ao comportamento implementado.

## 7. Manutenção da matriz

A matriz deverá ser atualizada durante a implementação da Etapa 2, especialmente quando houver alterações nos contratos, nas regras de negócio, nos diagramas UML ou nos testes.

A rastreabilidade deve refletir o estado real do projeto, distinguindo requisitos documentados, propostos, pendentes e efetivamente validados.
