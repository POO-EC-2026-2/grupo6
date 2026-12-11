
# Modelagem UML — Theoria

Esta pasta reúne os diagramas UML do sistema Theoria, incluindo a arquitetura inicial e os fluxos previstos para a Etapa 2.

## Diagramas

| Diagrama | Fonte PlantUML | Finalidade |
|---|---|---|
| Classes | [01_classes.puml](01_classes.puml) | Representa classes, atributos, métodos e relacionamentos da arquitetura. |
| Casos de uso | [02_casos_de_uso.puml](02_casos_de_uso.puml) | Apresenta os atores e as funcionalidades do sistema. |
| Sequência de cadastro | [03_sequencia_cadastro.puml](03_sequencia_cadastro.puml) | Representa o fluxo de cadastro de materiais. |
| Sequência de empréstimo | [04_sequencia_emprestimo.puml](04_sequencia_emprestimo.puml) | Representa a realização de empréstimos. |
| Sequência de renovação | [05_sequencia_renovacao.puml](05_sequencia_renovacao.puml) | Apresenta as validações e o fluxo de renovação. |
| Sequência de reserva | [06_sequencia_reserva.puml](06_sequencia_reserva.puml) | Representa o registro e a validação de reservas. |
| Sequência de gerenciamento de capas | [07_sequencia_capas.puml](07_sequencia_capas.puml) | Apresenta a importação local e a pesquisa online de capas pela Open Library. |

| Modelo de dados | [08_modelo_dados.puml](08_modelo_dados.puml) | Representa as entidades, os relacionamentos e a estrutura conceitual de persistência SQLite. |


## Organização

- `*.puml`: arquivos-fonte editáveis dos diagramas.
- `imagens/`: espaço destinado às imagens exportadas dos diagramas.
- `original/`: preservação da modelagem UML original.

## Como visualizar e editar

Os arquivos `.puml` podem ser abertos em ferramentas compatíveis com PlantUML.

Para gerar imagens, utilize uma ferramenta PlantUML e salve os arquivos exportados na pasta `imagens/`, mantendo os nomes correspondentes aos diagramas.

## Observações

Os diagramas documentam a arquitetura e os fluxos propostos para o sistema. Os nomes de classes, métodos, interfaces e regras de negócio devem permanecer alinhados aos contratos aprovados pela equipe e à implementação efetiva.

A documentação deve ser atualizada sempre que houver mudanças relevantes na arquitetura.
