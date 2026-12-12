📐 Modelagem UML — Theoria

Sistema de Gerenciamento de Biblioteca Cultural

Documentação visual da arquitetura, dos processos e da estrutura de dados do Theoria.

Esta pasta reúne os diagramas UML do projeto, desenvolvidos em PlantUML, que representam a organização interna do sistema, seus principais fluxos de negócio e o modelo de dados.

⸻

📚 1. Diagramas do sistema

Os diagramas estão organizados por finalidade para facilitar a consulta e a manutenção da documentação.

🏛️ Estrutura e funcionalidades

Diagrama	Arquivo	Descrição
01 — Classes	01_classes.puml	Classes, atributos, métodos, interfaces, camadas e relacionamentos.
02 — Casos de uso	02_casos_de_uso.puml	Atores e funcionalidades disponibilizadas pelo sistema.

🔄 Fluxos de negócio

Diagrama	Arquivo	Descrição
03 — Cadastro	03_sequencia_cadastro.puml	Cadastro de livros, mangás e HQs, incluindo persistência e tratamento de falhas.
04 — Empréstimo	04_sequencia_emprestimo.puml	Realização de empréstimos e validações das regras de negócio.
05 — Renovação	05_sequencia_renovacao.puml	Renovação, limites permitidos e bloqueios relacionados a atrasos e reservas.
06 — Reserva	06_sequencia_reserva.puml	Registro de reservas e organização da fila de atendimento.
07 — Gerenciamento de capas	07_sequencia_capas.puml	Armazenamento local, pesquisa online e gerenciamento de capas em memória.

🗄️ Persistência

Diagrama	Arquivo	Descrição
08 — Modelo de dados	08_modelo_dados.puml	Entidades, relacionamentos e estrutura de persistência SQLite.

⸻

🗂️ 2. Organização da pasta

docs/
└── uml/
    ├── 01_classes.puml
    ├── 02_casos_de_uso.puml
    ├── 03_sequencia_cadastro.puml
    ├── 04_sequencia_emprestimo.puml
    ├── 05_sequencia_renovacao.puml
    ├── 06_sequencia_reserva.puml
    ├── 07_sequencia_capas.puml
    ├── 08_modelo_dados.puml
    ├── README.md
    ├── imagens/
    └── original/

Diretório/arquivo	Finalidade
*.puml	Fontes editáveis dos diagramas.
imagens/	Destino das imagens exportadas em PNG ou SVG.
original/	Preservação da modelagem original.
README.md	Índice e instruções de utilização.

⸻

🖥️ 3. Visualização e exportação

Os diagramas podem ser visualizados e editados em ferramentas compatíveis com PlantUML.

Com o PlantUML instalado e configurado, execute os comandos abaixo a partir desta pasta.

Exportar todos os diagramas em PNG:

plantuml -tpng -o imagens *.puml

Exportar todos os diagramas em SVG:

plantuml -tsvg -o imagens *.puml
<details>
<summary>💡 Alternativa utilizando o arquivo JAR</summary>

Caso o comando plantuml não esteja disponível no terminal, utilize o arquivo JAR do PlantUML:

java -jar plantuml.jar -tpng -o imagens *.puml
</details>

As imagens geradas serão armazenadas em imagens/, preservando os arquivos-fonte originais.

⸻

📋 4. Critérios de manutenção

Para manter a documentação consistente com a implementação, os diagramas devem refletir:

* A arquitetura e a organização real dos pacotes.
* Os contratos entre Controllers, Services e Repositories.
* As entidades e as regras de negócio aprovadas.
* Os mecanismos de persistência e gerenciamento de transações.
* Os fluxos efetivamente implementados na interface.

Sempre que ocorrer uma alteração relevante na implementação, o diagrama correspondente deverá ser revisado.

⸻

✅ 5. Critérios de validação

A documentação UML deve atender aos seguintes critérios:

* [x]	Fontes PlantUML organizados e identificados.
* [x]	Diagramas separados por responsabilidade.
* [x]	Instruções de visualização e exportação documentadas.
* [ ]	Exportação e conferência visual das imagens PNG ou SVG.
* [ ]	Conferência final de consistência após a integração da equipe.

Importante: a existência de um diagrama não comprova, isoladamente, que o fluxo está funcional. A validação depende da implementação e da confirmação correspondente pela equipe.

⸻

<div align="center">

THEORIA — Biblioteca Cultural

Organização, arquitetura e documentação do sistema.

Grupo 6 · Engenharia de Computação · UFG

</div>
