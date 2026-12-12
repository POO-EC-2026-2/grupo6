Diagramas UML — THEORIA

Sistema de Gerenciamento de Biblioteca Cultural

Esta pasta reúne os diagramas UML desenvolvidos em PlantUML, documentando a arquitetura, os casos de uso, os principais fluxos de negócio e o modelo de dados do THEORIA.

1. Diagramas do sistema

Diagrama	Arquivo	Descrição
01 — Classes	01_classes.puml	Classes, atributos, métodos, interfaces, camadas e relacionamentos.
02 — Casos de uso	02_casos_de_uso.puml	Atores e funcionalidades disponibilizadas pelo sistema.
03 — Cadastro	03_sequencia_cadastro.puml	Cadastro de materiais e persistência.
04 — Empréstimo	04_sequencia_emprestimo.puml	Realização de empréstimos e validações das regras de negócio.
05 — Renovação	05_sequencia_renovacao.puml	Limites de renovação e bloqueios por atraso ou reserva.
06 — Reserva	06_sequencia_reserva.puml	Registro de reservas, disponibilidade e fila FIFO.
07 — Gerenciamento de capas	07_sequencia_capas.puml	Importação local, pesquisa online, pré-visualização, sessão e persistência de capas.
08 — Modelo de dados	08_modelo_dados.puml	Entidades, relacionamentos e persistência SQLite/ORMLite.

2. Organização da pasta

* *.puml: arquivos-fonte editáveis dos diagramas.
* imagens/: imagens exportadas em PNG.
* original/: preservação da modelagem UML original.
* README.md: índice e instruções de utilização.

3. Visualização e exportação

Os diagramas podem ser visualizados e editados em ferramentas compatíveis com PlantUML.

Com Java, PlantUML e Graphviz configurados, execute a partir desta pasta:

Exportar todos os diagramas em PNG:

java -jar plantuml-1.2026.10.jar -tpng -o imagens *.puml

Também é possível utilizar o comando plantuml, caso esteja disponível no PATH:

plantuml -tpng -o imagens *.puml

O arquivo JAR deve estar disponível localmente. Ele não precisa ser incluído no repositório.

4. Conferência e rastreabilidade

* [x]	Fontes PlantUML organizados.
* [x]	Diagramas separados por finalidade.
* [x]	Instruções de exportação documentadas.
* [x]	Oito imagens PNG presentes.
* [x]	Fontes revisados e corrigidos.
* [x]	Reexportação dos oito diagramas após as últimas correções.
* [x]	Conferência visual dos oito diagramas.
* [ ]	Conferência final de consistência após a integração definitiva.

As imagens PNG devem permanecer sincronizadas com seus respectivos arquivos .puml. Alterações nos fontes exigem nova exportação e conferência visual.

5. Critérios de manutenção

Os diagramas devem refletir:

* A arquitetura e a organização real dos pacotes.
* Os contratos entre Controllers, Services e Repositories.
* As entidades e as regras de negócio aprovadas.
* Os mecanismos de persistência e gerenciamento de transações.
* Os fluxos efetivamente implementados na interface.

Sempre que ocorrer uma alteração relevante na implementação, o diagrama correspondente deverá ser revisado.

Em caso de divergência, a implementação integrada e os contratos aprovados devem ser utilizados como referência.
