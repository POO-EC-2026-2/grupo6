📘 Manual de Execução e Uso — Theoria

Sistema de Gerenciamento de Biblioteca Cultural
Grupo 6 — Universidade Federal de Goiás (UFG)
Disciplina: Programação Orientada a Objetos
Etapa: 2 — Versão de desenvolvimento

Este manual apresenta os requisitos de ambiente, as instruções de execução e os procedimentos de utilização das funcionalidades implementadas no Theoria.

O sistema permite gerenciar o acervo cultural, leitores, empréstimos, devoluções, renovações e reservas. Também oferece recursos de pesquisa de obras e edições e gerenciamento de capas locais.

⸻

1. Requisitos de ambiente

Para executar o projeto, são necessários:

* Java JDK 21: versão de referência utilizada no backend.
* JavaFX compatível com o JDK instalado.
* BlueJ: ambiente de desenvolvimento utilizado na disciplina.
* Git: opcional, para clonar o repositório.
* Bibliotecas externas: ORMLite e driver JDBC do SQLite, disponibilizados na pasta BibliotecaCultural/+libs.

O ambiente JavaFX precisa estar configurado corretamente no BlueJ. As bibliotecas externas do projeto também devem estar disponíveis no classpath.

Não é necessário instalar um servidor de banco de dados. O sistema utiliza SQLite, que armazena os dados em um arquivo local.

1.1. Conectividade

A conexão com a internet é necessária para os recursos de pesquisa em catálogos externos, como a Open Library.

As operações locais de cadastro, consulta, edição e circulação utilizam a persistência local e não devem depender da disponibilidade dos serviços externos.

⸻

2. Obtenção do projeto

O repositório oficial está disponível em:

GitHub — Grupo 6

Opção A — Clonagem com Git

git clone https://github.com/POO-EC-2026-2/grupo6.git
cd grupo6

Para utilizar a versão integrada disponibilizada na branch principal:

git checkout main
git pull origin main

Durante o desenvolvimento, podem existir branches específicas de integração e documentação. Nesse caso, utilize a branch indicada pela equipe.

Opção B — Download ZIP

1. Acesse o repositório no GitHub.
2. Selecione a branch desejada.
3. Clique em Code > Download ZIP.
4. Extraia o conteúdo em uma pasta de sua preferência.

⸻

3. Abertura e execução no BlueJ

1. Abra o BlueJ.
2. Selecione Project > Open.
3. Localize a pasta BibliotecaCultural, dentro do repositório.
4. Abra essa pasta como projeto BlueJ. Não abra a raiz grupo6 como projeto Java.
5. Confira se as bibliotecas externas da pasta +libs estão disponíveis para o projeto.
6. Verifique a configuração do JavaFX e a compatibilidade com o JDK instalado.
7. Clique em Compile e confira se a compilação termina sem erros.
8. No diagrama do projeto, localize a classe Main.
9. Clique com o botão direito sobre Main.
10. Selecione Run JavaFX Application.

Importante: não execute Main.main(String[] args) diretamente pelo menu de execução comum do BlueJ. A inicialização da interface deve ser feita pela opção Run JavaFX Application.

A classe Main inicializa a conexão com o SQLite, cria os repositórios, serviços e controllers e, por fim, abre a interface gráfica.

Ao encerrar a aplicação, a conexão com o banco é fechada pelo ciclo de vida da aplicação JavaFX.

⸻

4. Persistência e armazenamento local

O Theoria utiliza SQLite com ORMLite para persistência dos dados.

Na inicialização, a classe ConexaoBanco utiliza o caminho padrão:

dados/theoria.db

O diretório é criado automaticamente quando necessário, e as tabelas são inicializadas na abertura do sistema.

As capas persistidas são armazenadas separadamente no diretório:

dados/capas/

4.1. Cuidados com os dados

* Não exclua dados/theoria.db se desejar preservar os registros cadastrados.
* Não exclua dados/capas/ se desejar preservar as imagens armazenadas.
* Faça cópias de segurança desses arquivos e diretórios antes de reinstalar ou transportar o projeto.
* Evite executar duas instâncias do sistema simultaneamente utilizando o mesmo arquivo de banco.
* A ausência de uma capa não deve impedir a consulta dos demais dados do material.

O banco local não deve ser confundido com os arquivos versionados no Git. Os dados de utilização da biblioteca pertencem ao ambiente local de execução.

4.2. Compatibilidade do banco de dados

A inicialização atual cria as tabelas que ainda não existem, mas não implementa migração automática de estruturas antigas do banco.

Por isso, bancos criados por versões anteriores podem exigir procedimentos adicionais de compatibilidade.

Antes de qualquer substituição ou alteração de banco, faça uma cópia de segurança. Não exclua um banco que contenha dados importantes sem autorização e sem preservar os registros necessários.

A implementação de um sistema completo de migrações de esquema está fora do escopo desta entrega.

⸻

5. Organização geral do sistema

A aplicação utiliza uma arquitetura organizada em camadas:

Pacote ou componente	Responsabilidade
model	Entidades e regras fundamentais do domínio.
view	Interface gráfica JavaFX e componentes visuais.
controller	Recebimento e encaminhamento das operações da interface.
service	Regras de negócio e coordenação dos casos de uso.
repository	Contratos e implementações de acesso aos dados.
persistence	Conexão SQLite, inicialização das tabelas e transações.
exception	Exceções específicas da aplicação.
tests	Testes automatizados do projeto.

A classe Main realiza a composição dos componentes necessários para iniciar o sistema.

A documentação complementar está disponível em:

* docs/arquitetura.md
* docs/CONTRATOS_APROVADOS_ETAPA2.md
* docs/uml/README.md
* docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md

⸻

6. Navegação pela interface

O menu lateral organiza as principais áreas do sistema:

Área	Finalidade
Visão geral	Apresentação inicial do sistema.
Minha estante	Visualização dos materiais em formato de cartões.
Meu acervo	Consulta e gerenciamento dos registros do acervo.
Cadastrar	Acesso ao formulário de cadastro de materiais.
Leitores	Cadastro, consulta, edição e inativação de leitores.
Empréstimos	Registro, consulta, devolução e renovação de empréstimos.
Reservas	Registro, consulta, cancelamento e acompanhamento de filas.
Sobre	Informações sobre o projeto e a equipe.

⸻

7. Gerenciamento do acervo

7.1. Cadastro de materiais

1. Acesse Cadastrar ou Meu acervo.
2. Selecione Abrir formulário ou + Novo material.
3. Escolha a categoria: Livro, Mangá ou HQ.
4. Preencha os campos solicitados.
5. Confira as informações e selecione a opção de validação e salvamento.

Os campos comuns são:

* ID;
* Título;
* Autor;
* Ano de publicação.

Para livros, informe também:

* ISBN;
* Número de páginas.

Para mangás e HQs, informe:

* Editora;
* Volume.

O formulário valida os campos obrigatórios, os números inteiros positivos e o ano de publicação.

7.2. Pesquisa assistida de obras e edições

No formulário de cadastro, a opção Pesquisar obra online permite consultar obras em catálogos externos.

Quando disponíveis, os resultados podem auxiliar no preenchimento dos dados bibliográficos e na seleção de uma edição.

Confira todas as informações antes de salvar. Dados retornados por serviços externos são sugestões e podem precisar de complementação ou correção.

7.3. Consulta e organização da estante

Acesse Minha estante para visualizar os materiais em cartões.

A tela disponibiliza:

* Pesquisa por título, autor ou ID;
* Filtro por categoria;
* Filtro por disponibilidade;
* Ordenação por título ou ano de publicação;
* Limpeza dos filtros.

Selecione um cartão para consultar os detalhes do material.

7.4. Consulta e edição no acervo

Em Meu acervo, a tabela apresenta os registros e permite selecionar um material para edição, remoção ou consulta do prazo previsto de devolução.

Ao editar um material, confira os campos antes de salvar.

O sistema preserva informações importantes de disponibilidade, situação e referência de capa durante a atualização.

Materiais que possuem histórico devem ser inativados, preservando seus registros anteriores.

7.5. Gerenciamento de capas

O sistema permite trabalhar com capas de duas formas:

Importação local

* Selecione uma imagem disponível no dispositivo.
* Confira a pré-visualização.
* Salve a capa associada ao material.

Pesquisa online

* Solicite a pesquisa em catálogo externo.
* Consulte as edições e capas disponíveis.
* Selecione a imagem desejada, quando disponível.
* Confira os dados antes de concluir o cadastro ou a operação.

As capas persistidas são armazenadas localmente. A pesquisa online é opcional e depende de conectividade.

⸻

8. Gerenciamento de leitores

Acesse Leitores para administrar os leitores cadastrados.

A tela oferece:

* Cadastro de leitor;
* Edição de nome e e-mail;
* Pesquisa por nome, e-mail ou ID;
* Consulta da situação do leitor;
* Atualização da lista;
* Inativação de leitor.

8.1. Cadastro

1. Clique em + Novo leitor.
2. Informe o nome completo.
3. Informe o e-mail.
4. Confirme o cadastro.

O sistema apresenta o identificador gerado para o novo registro.

8.2. Edição

1. Localize o leitor na tabela.
2. Selecione o registro.
3. Clique em Editar.
4. Atualize nome ou e-mail.
5. Salve as alterações.

8.3. Inativação

1. Selecione o leitor.
2. Clique em Inativar.
3. Confirme a operação.

A inativação preserva o histórico associado ao leitor. Um leitor inativo não deve ser tratado como apto a realizar novas operações de circulação.

As reservas ativas relacionadas são canceladas pela configuração completa dos serviços, mantendo seus registros históricos.

⸻

9. Gerenciamento de empréstimos

Acesse Empréstimos para registrar e acompanhar a circulação dos materiais.

A tela disponibiliza:

* Novo empréstimo;
* Consulta de empréstimos ativos;
* Consulta de empréstimos atrasados;
* Pesquisa por ID, leitor ou material;
* Registro de devolução;
* Renovação;
* Atualização da lista.

9.1. Registrar empréstimo

1. Acesse Empréstimos.
2. Clique em + Novo empréstimo.
3. Selecione o leitor.
4. Selecione o material.
5. Informe a data do empréstimo.
6. Confirme a operação.

O sistema verifica as condições de circulação antes de registrar o empréstimo.

Entre as regras aplicadas estão:

* O leitor deve estar ativo.
* O material deve estar ativo.
* O leitor pode possuir até quatro empréstimos simultâneos.
* Um material não pode ser emprestado livremente quando já existe empréstimo ativo.
* A existência de reserva exige respeito à ordem e às condições de atendimento da fila.

9.2. Prazos de devolução

Os prazos aprovados são:

Categoria	Prazo
Livro	14 dias
Mangá	7 dias
HQ	7 dias

O prazo é calculado de acordo com a categoria do material, por meio do comportamento polimórfico de calcularPrazoDevolucao().

A data prevista é registrada no empréstimo.

9.3. Registrar devolução

1. Localize o empréstimo na tabela.
2. Selecione o registro.
3. Clique em Registrar devolução.
4. Informe a data da devolução.
5. Confirme a operação.

A devolução atualiza a situação do empréstimo e a disponibilidade do material, respeitando as reservas existentes.

9.4. Renovar empréstimo

1. Localize o empréstimo.
2. Selecione o registro.
3. Clique em Renovar.
4. Informe a nova data prevista.
5. Confirme a operação.

As regras aprovadas permitem até duas renovações por empréstimo.

A renovação não é permitida quando:

* O empréstimo está atrasado;
* O limite de renovações foi atingido;
* Existe reserva válida de outro leitor que impeça a renovação;
* A nova data não atende às validações do sistema.

⸻

10. Gerenciamento de reservas

Acesse Reservas para registrar solicitações e acompanhar a fila de espera.

A tela disponibiliza:

* Nova reserva;
* Cancelamento de reserva;
* Consulta da fila;
* Pesquisa por ID, leitor, material ou situação;
* Atualização da lista.

10.1. Registrar reserva

1. Acesse Reservas.
2. Clique em + Nova reserva.
3. Selecione o leitor.
4. Selecione o material.
5. Informe a data da solicitação.
6. Confirme a operação.

O sistema verifica os dados informados e impede a duplicidade de reserva do mesmo leitor para o mesmo material.

10.2. Ordem da fila

As reservas seguem a política FIFO (First In, First Out), respeitando a ordem de solicitação.

Os estados utilizados são:

Estado	Significado
AGUARDANDO	Reserva aguardando disponibilidade.
DISPONIVEL	Reserva liberada para atendimento.
ATENDIDA	Reserva atendida por meio da circulação.
CANCELADA	Reserva cancelada.

Quando um material fica disponível, o sistema considera a próxima reserva elegível da fila.

10.3. Consultar fila

1. Localize uma reserva.
2. Selecione o registro correspondente.
3. Clique em Consultar fila.

A consulta permite acompanhar a organização das solicitações relacionadas ao material.

10.4. Cancelar reserva

1. Selecione a reserva desejada.
2. Clique em Cancelar reserva.
3. Confirme a operação, quando solicitado.

O sistema atualiza a situação da reserva e reavalia a fila conforme as regras de circulação.

⸻

11. Regras gerais de negócio

As principais regras aprovadas para a Etapa 2 são:

Regra	Comportamento
Limite de empréstimos	Até 4 empréstimos simultâneos por leitor.
Prazo de livros	14 dias.
Prazo de mangás e HQs	7 dias.
Renovações	Até 2 por empréstimo.
Empréstimo atrasado	Não pode ser renovado.
Reserva de outro leitor	Pode bloquear a renovação e restringir o empréstimo.
Fila de reservas	Ordem FIFO.
Histórico	Deve ser preservado nas operações de inativação aplicáveis.
Inativação	Reservas ativas relacionadas são canceladas, sem apagar o histórico.

As regras detalhadas, seus contratos e os respectivos vínculos com a implementação estão documentados na matriz de rastreabilidade e nos contratos técnicos.

⸻

12. Resolução de problemas comuns

Erro de compilação relacionado ao JavaFX

Confira:

* Se o JDK está instalado;
* Se a versão do JavaFX é compatível;
* Se as bibliotecas JavaFX estão configuradas no BlueJ;
* Se os módulos necessários estão disponíveis na execução.

Bibliotecas ORMLite ou SQLite não encontradas

Confira se os arquivos JAR da pasta BibliotecaCultural/+libs estão disponíveis no classpath do projeto.

Driver JDBC do SQLite não encontrado

Verifique a presença e a configuração da biblioteca JDBC do SQLite.

Banco de dados não inicializa

Confira:

* Se o diretório dados pode ser criado;
* Se a aplicação possui permissão de escrita;
* Se o arquivo do banco não está sendo utilizado por outra instância;
* Se as bibliotecas de persistência estão disponíveis.

Capas não aparecem

Confira se o diretório dados/capas existe e se as imagens estão acessíveis.

A ausência ou falha de carregamento de uma capa não deve impedir a consulta dos demais dados do acervo.

Pesquisa online não retorna resultados

Verifique a conexão com a internet e a disponibilidade do serviço externo. As operações locais devem continuar disponíveis sem a pesquisa online.

Erro ao iniciar a interface

No BlueJ, utilize Run JavaFX Application sobre a classe Main, em vez de executar diretamente o método main.

⸻

13. Testes e validação

O projeto possui uma suíte de testes automatizados para apoiar a verificação das regras e dos componentes do sistema.

Conforme o registro oficial de QA de 12/12/2026, a segunda rodada de regressão apresentou:

* 166 fontes Java compiladas com código de saída zero;
* 87/87 processos da suíte local encerrados com código de saída zero;
* 3/3 processos do lote de catálogo encerrados com código de saída zero;
* Total de 90/90 processos sem falha de execução na segunda rodada.

A primeira rodada havia identificado dez falhas, tratadas antes da segunda execução.

Atenção: o encerramento de um processo com código zero não comprova isoladamente a aprovação de todas as asserções nem a validação integral de todos os requisitos. Os logs e relatórios específicos devem ser consultados.

O registro oficial dos resultados está disponível em:

* docs/qa/REGISTRO_TESTES_ETAPA2.md

A documentação complementar de QA inclui:

* docs/qa/PLANO_TESTES_ETAPA2.md
* docs/qa/CATALOGO_TESTES_ETAPA2.md
* docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md
* docs/qa/LIMITACOES_CONHECIDAS_ETAPA2.md

A validação visual da interface, a conferência da versão final exportada, a consulta externa real à Open Library e o ciclo completo de capas locais são verificações distintas da regressão automatizada.

Os resultados registrados devem ser associados à versão efetivamente testada, sem presumir que commits posteriores foram automaticamente validados.

⸻

14. Documentação complementar

Documento	Conteúdo
docs/arquitetura.md	Organização arquitetural e responsabilidades das camadas.
docs/CONTRATOS_APROVADOS_ETAPA2.md	Contratos técnicos e responsabilidades dos componentes.
docs/qa/MATRIZ_RASTREABILIDADE_ETAPA2.md	Relação entre requisitos, regras, implementação e testes.
docs/qa/REGISTRO_TESTES_ETAPA2.md	Registro das execuções e resultados documentados.
docs/qa/PLANO_TESTES_ETAPA2.md	Planejamento da validação automatizada.
docs/qa/CATALOGO_TESTES_ETAPA2.md	Inventário das classes de teste.
docs/qa/LIMITACOES_CONHECIDAS_ETAPA2.md	Limitações técnicas identificadas na entrega.
docs/uml/README.md	Índice dos diagramas UML.

⸻

Theoria — Biblioteca Cultural
Grupo 6 · Universidade Federal de Goiás
Engenharia de Computação · Programação Orientada a Objetos
