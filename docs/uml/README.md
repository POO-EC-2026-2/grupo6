Modelagem UML — Theoria

Esta pasta reúne os diagramas UML do sistema Theoria — Sistema de Gerenciamento de Biblioteca Cultural.

Os diagramas documentam a estrutura do sistema, seus atores, os principais fluxos de negócio e o modelo de dados. Os arquivos-fonte são mantidos em PlantUML (.puml) para permitir edição e geração de imagens.

1. Diagramas disponíveis

Nº	Diagrama	Arquivo	Descrição
01	Diagrama de classes	01_classes.puml	Representa as classes, atributos, métodos, interfaces, camadas e relacionamentos da arquitetura.
02	Diagrama de casos de uso	02_casos_de_uso.puml	Apresenta os atores e as funcionalidades oferecidas pelo sistema.
03	Sequência de cadastro	03_sequencia_cadastro.puml	Descreve o cadastro de livros, mangás e HQs, incluindo persistência e tratamento de falhas.
04	Sequência de empréstimo	04_sequencia_emprestimo.puml	Representa a realização de empréstimos e suas validações de negócio.
05	Sequência de renovação	05_sequencia_renovacao.puml	Descreve a renovação, seus limites e os bloqueios relacionados a reservas e atrasos.
06	Sequência de reserva	06_sequencia_reserva.puml	Representa o registro de reservas e a organização da fila de atendimento.
07	Sequência de gerenciamento de capas	07_sequencia_capas.puml	Apresenta o armazenamento local, a pesquisa online e o gerenciamento de capas em memória.
08	Modelo de dados	08_modelo_dados.puml	Representa as entidades do domínio, os relacionamentos e a estrutura de persistência SQLite.

2. Organização da pasta

* *.puml: arquivos-fonte editáveis dos diagramas.
* imagens/: destino das imagens exportadas em PNG ou SVG.
* original/: preservação dos arquivos da modelagem original.
* README.md: índice e instruções de utilização dos diagramas.

3. Como visualizar os diagramas

Os arquivos .puml podem ser abertos em editores compatíveis com PlantUML ou visualizados por ferramentas que suportem essa linguagem.

Para gerar imagens, é necessário ter o PlantUML instalado e configurado no ambiente.

A partir desta pasta (docs/uml), execute:

Exportação em PNG:

plantuml -tpng -o imagens *.puml

Exportação em SVG:

plantuml -tsvg -o imagens *.puml

Os arquivos gerados serão direcionados para a pasta imagens/.

Caso o comando plantuml não esteja disponível, utilize a instalação local do PlantUML ou execute o arquivo JAR correspondente, conforme a configuração do ambiente.

4. Critérios de manutenção

Os diagramas devem permanecer coerentes com:

* A arquitetura e a organização de pacotes implementadas.
* Os contratos aprovados entre controllers, services e repositories.
* As entidades e regras de negócio do sistema.
* Os mecanismos de persistência e gerenciamento de transações.
* Os fluxos efetivamente implementados na interface.

Alterações relevantes na implementação devem ser acompanhadas da revisão dos diagramas correspondentes.

5. Observações sobre a documentação

Os arquivos PlantUML constituem os fontes oficiais da modelagem documentada nesta pasta.

A existência de um diagrama não representa, isoladamente, validação funcional do fluxo. A confirmação de funcionamento depende da implementação e da validação correspondente pela equipe.

As imagens PNG ou SVG devem ser geradas a partir dos fontes atualizados. Não se deve considerar um diagrama validado apenas por sua exportação visual.
