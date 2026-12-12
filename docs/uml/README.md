📐 Modelagem UML — Theoria

Sistema de Gerenciamento de Biblioteca Cultural

Documentação visual da arquitetura, dos processos e da estrutura de dados do Theoria.

Esta pasta reúne os diagramas UML desenvolvidos em PlantUML, representando a organização interna do sistema, seus principais fluxos de negócio e o modelo de persistência.

⸻

📚 1. Diagramas do sistema

Os oito diagramas estão organizados por finalidade para facilitar a consulta, a manutenção e a compreensão da arquitetura.

🏛️ Estrutura e funcionalidades

Diagrama	Arquivo	Descrição
01 — Classes	01_classes.puml	Classes, atributos, métodos, interfaces, camadas e relacionamentos.
02 — Casos de uso	02_casos_de_uso.puml	Atores e funcionalidades disponibilizadas pelo sistema.

🔄 Fluxos de negócio

Diagrama	Arquivo	Descrição
03 — Cadastro	03_sequencia_cadastro.puml	Cadastro de livros, mangás e HQs, incluindo persistência e tratamento de falhas.
04 — Empréstimo	04_sequencia_emprestimo.puml	Realização de empréstimos e validações das regras de negócio.
05 — Renovação	05_sequencia_renovacao.puml	Renovação, limites permitidos e bloqueios relacionados a atrasos e reservas.
06 — Reserva	06_sequencia_reserva.puml	Registro de reservas, organização FIFO e atendimento da fila.
07 — Gerenciamento de capas	07_sequencia_capas.puml	Importação local, pesquisa online, pré-visualização, gerenciamento em sessão e persistência das capas.

🗄️ Persistência

Diagrama	Arquivo	Descrição
08 — Modelo de dados	08_modelo_dados.puml	Entidades, relacionamentos, chaves e estrutura de persistência SQLite.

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
    │   └── diagramas exportados em PNG
    └── original/
        └── modelagem original

Finalidade dos arquivos e diretórios

Elemento	Finalidade
*.puml	Fontes editáveis dos diagramas.
imagens/	Armazenamento das imagens exportadas em PNG ou SVG.
original/	Preservação da modelagem original.
README.md	Índice e instruções de utilização.

⸻

🖥️ 3. Visualização e exportação

Os diagramas podem ser visualizados e editados em ferramentas compatíveis com PlantUML.

Com o PlantUML instalado e configurado, execute os comandos a partir da pasta docs/uml.

Exportar todos os diagramas em PNG:

plantuml -tpng -o imagens *.puml

Exportar todos os diagramas em SVG:

plantuml -tsvg -o imagens *.puml

Caso o comando plantuml não esteja disponível no terminal, utilize o arquivo JAR:

java -jar plantuml.jar -tpng -o imagens *.puml

As imagens geradas serão armazenadas em imagens/, preservando os arquivos-fonte originais.

Observação: os oito arquivos PNG já estão presentes no projeto. Após as últimas correções nos diagramas 06 e 07, é necessário gerar novamente as exportações para manter as imagens sincronizadas com os fontes.

⸻

📋 4. Critérios de manutenção

Para manter a documentação consistente com a implementação, os diagramas devem refletir:

* A arquitetura e a organização real dos pacotes.
* Os contratos entre Controllers, Services e Repositories.
* As entidades e as regras de negócio aprovadas.
* Os mecanismos de persistência e gerenciamento de transações.
* Os fluxos efetivamente implementados na interface.
* O armazenamento local e a integração com serviços externos.

Sempre que ocorrer uma alteração relevante na implementação, o diagrama correspondente deverá ser revisado.

As fontes .puml devem ser preservadas para permitir futuras atualizações sem reconstruir os diagramas do zero.

⸻

✅ 5. Critérios de validação

Critério	Situação
Fontes PlantUML organizadas e identificadas	[x]
Diagramas separados por responsabilidade	[x]
Instruções de visualização e exportação documentadas	[x]
Oito arquivos PNG presentes no projeto	[x]
Reexportação após as últimas correções dos diagramas 06 e 07	[ ]
Conferência visual final das imagens	[ ]
Conferência de consistência após a integração da equipe	[ ]

Importante: a existência de um diagrama ou de sua imagem exportada não comprova, isoladamente, que o fluxo representado está funcional. A validação depende da implementação e da confirmação correspondente pela equipe.

⸻

<div align="center">

THEORIA — Biblioteca Cultural

Organização, arquitetura e documentação do sistema.

Grupo 6 · Engenharia de Computação · UFG

</div>
