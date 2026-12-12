Diagramas UML — THEORIA

Esta pasta reúne os diagramas UML do sistema THEORIA, desenvolvidos em PlantUML e organizados para documentar a arquitetura, os casos de uso, os fluxos principais e o modelo de dados da aplicação.

Diagramas disponíveis

Arquivo	Descrição
01_classes.puml	Diagrama de classes da arquitetura e do domínio.
02_casos_de_uso.puml	Casos de uso e atores do sistema.
03_sequencia_cadastro.puml	Fluxo de cadastro de materiais e leitores.
04_sequencia_emprestimo.puml	Fluxo de realização de empréstimos.
05_sequencia_renovacao.puml	Fluxo de renovação de empréstimos.
06_sequencia_reserva.puml	Fluxo de reservas, disponibilidade e atendimento FIFO.
07_sequencia_capas.puml	Importação local, pesquisa online, pré-visualização, sessão e persistência de capas.
08_modelo_dados.puml	Estrutura relacional e persistência SQLite/ORMLite.

Organização

* *.puml: fontes editáveis dos diagramas.
* imagens/: versões PNG exportadas.
* original/: materiais e versões de referência preservados.

Exportação

Os diagramas foram exportados com PlantUML 1.2026.10, utilizando Java 21 e Graphviz.

Para gerar novamente todos os PNGs a partir desta pasta:

java -jar plantuml.jar -tpng -o imagens *.puml

O comando acima é ilustrativo: o arquivo JAR deve estar disponível localmente no diretório ou ser informado pelo caminho correto.

Conferência e rastreabilidade

* [x]	Fontes PlantUML organizados.
* [x]	Diagramas separados por finalidade.
* [x]	Instruções de exportação documentadas.
* [x]	Oito imagens PNG presentes.
* [x]	Fontes revisados e corrigidos.
* [x]	Reexportação dos oito diagramas após as últimas correções.
* [x]	Conferência visual dos oito diagramas.
* [ ]	Conferência final de consistência após a integração definitiva.

As imagens PNG devem permanecer sincronizadas com seus respectivos arquivos .puml. Alterações nos fontes exigem nova exportação e conferência das imagens.

Observação

Os diagramas representam a documentação arquitetural e funcional do projeto. Em caso de divergência, a implementação integrada e os contratos aprovados devem ser utilizados como referência para a revisão.
