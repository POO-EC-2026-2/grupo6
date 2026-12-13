Plano de Testes — THEORIA | Etapa 2

Projeto: THEORIA — Sistema de Gerenciamento de Biblioteca Cultural
Instituição: UFG — Engenharia de Computação
Disciplina: Programação Orientada a Objetos
Grupo: 6
Versão de referência: feat/integracao-final
Commit de referência: bc32057602810c989ef66a7ff4d70e8a552741b5
Responsável pela execução: Marcos — integração e validação
Responsável pela documentação: Rychard — arquitetura e documentação

⸻

1. Objetivo

Estabelecer um roteiro de execução e validação dos testes automatizados e manuais da Etapa 2 do THEORIA.

O plano contempla:

* Cadastro e gerenciamento de materiais.
* Gerenciamento de leitores.
* Empréstimos e devoluções.
* Renovações.
* Reservas e fila FIFO.
* Persistência SQLite e ORMLite.
* Transações e rollback.
* Pesquisa externa e capas.
* Interface JavaFX.
* Temas e preferências visuais.
* Histórico de operações.

A execução deverá ocorrer na versão integrada do projeto, sem utilizar resultados de versões anteriores como evidência de aprovação da versão atual.

2. Ambiente de execução

Antes de iniciar, confirmar:

* JDK 21 instalado e configurado.
* Projeto aberto no BlueJ.
* Bibliotecas SQLite JDBC, ORMLite e Gson disponíveis.
* Estrutura de diretórios preservada.
* Banco de dados de teste separado dos dados reais.
* Acesso de escrita aos diretórios temporários.
* Dependências JavaFX disponíveis para execução da interface.

Registrar o commit efetivamente testado antes de iniciar.

3. Estratégia de execução

A execução será dividida em cinco grupos.

Grupo A — Testes locais e independentes

Priorizar testes que não dependem de banco de dados ou serviços externos.

Exemplos:

* Testes de construtores.
* TesteGson.
* TesteIdiomasCatalogo.
* Interpretação de respostas JSON.
* Validações independentes.

Objetivo: identificar erros de compilação, dependências ausentes e falhas básicas.

Grupo B — Persistência e repositórios

Executar:

* TesteInicializacaoBanco.
* TesteAcervoService.
* TesteLeitorService.
* TesteEmprestimoRepositoryORMLite.
* TesteReservaRepositoryORMLite.
* TesteRepositorioException.

Verificar:

* Criação das tabelas.
* Chaves primárias e estrangeiras.
* Geração de identificadores.
* Cadastro e consulta.
* Atualização.
* Inativação lógica.
* Recuperação dos dados após reabrir o banco.
* Fechamento das conexões.
* Limpeza dos arquivos temporários.

Grupo C — Regras de negócio

Executar os testes de:

* Limite de quatro empréstimos simultâneos.
* Prazo de 14 dias para livros.
* Prazo de 7 dias para mangás e HQs.
* Limite de duas renovações.
* Bloqueios por atraso.
* Bloqueios por reserva de outro leitor.
* Fila FIFO.
* Unicidade de e-mail.
* Inativação e preservação do histórico.

Conferir se os resultados correspondem às regras aprovadas.

Grupo D — Transações e integração

Executar os testes de:

* Cadastro de materiais.
* Atualização de materiais.
* Inativação.
* Cadastro de empréstimos.
* Renovação.
* Cadastro, atendimento e cancelamento de reservas.
* Rollback.
* Integração entre controllers, services e repositories.

Verificar especialmente se uma falha intermediária não deixa dados parcialmente persistidos.

Grupo E — Integração externa

Executar separadamente os métodos auxiliares online de:

* TesteCatalogo.
* TesteEdicoes.
* TesteOpenLibrary.

Esses métodos dependem da disponibilidade da internet e dos serviços externos.

Uma falha de conexão não deve ser confundida com falha de uma regra de negócio local.

4. Critérios de aprovação

Um teste poderá receber status APROVADO somente quando:

1. A classe compilar.
2. A execução terminar sem exceções inesperadas.
3. As verificações internas forem concluídas.
4. O resultado corresponder ao comportamento esperado.
5. A evidência da execução estiver disponível.

Quando houver falha, registrar o erro e seu contexto.

Não marcar como aprovado um teste que não foi executado ou cujo resultado não pôde ser confirmado.

5. Roteiro de testes manuais da interface

Os testes devem ser realizados com a aplicação JavaFX aberta.

5.1. Cadastro de materiais

* Cadastrar um livro.
* Cadastrar um mangá ou HQ.
* Conferir os campos obrigatórios.
* Verificar mensagens de validação.
* Conferir a inclusão na interface.
* Confirmar a persistência no SQLite.

5.2. Edição de materiais

* Abrir um material existente.
* Alterar seus dados.
* Salvar a atualização.
* Conferir se os dados foram preservados após reiniciar a aplicação.
* Verificar se o tipo do material não pode ser alterado indevidamente.
* Conferir a disponibilidade de materiais emprestados ou reservados.

5.3. Pesquisa e consulta

* Pesquisar por título.
* Pesquisar por outros critérios disponíveis.
* Conferir resultados.
* Verificar materiais inativados.
* Conferir a consistência das informações exibidas.

5.4. Leitores

* Cadastrar leitor.
* Tentar cadastrar e-mail duplicado.
* Atualizar dados.
* Conferir normalização do e-mail.
* Inativar leitor.
* Verificar preservação do histórico.
* Confirmar bloqueio de novas operações quando aplicável.

5.5. Empréstimos

* Realizar empréstimo de livro.
* Realizar empréstimo de mangá ou HQ.
* Conferir os prazos de devolução.
* Tentar ultrapassar o limite de quatro empréstimos.
* Verificar bloqueios de leitor ou material inativo.
* Conferir disponibilidade após a operação.

5.6. Devoluções

* Devolver um material emprestado.
* Conferir alteração de status.
* Verificar atualização da disponibilidade.
* Conferir atendimento da próxima reserva, quando houver.

5.7. Reservas

* Criar reserva.
* Tentar criar reserva duplicada.
* Criar reservas para o mesmo material com leitores diferentes.
* Conferir a ordem FIFO.
* Cancelar uma reserva.
* Verificar atendimento da próxima reserva.

5.8. Renovações

* Renovar empréstimo dentro das condições permitidas.
* Conferir atualização da data de devolução.
* Testar limite de duas renovações.
* Tentar renovar empréstimo atrasado.
* Tentar renovar material com reserva de outro leitor.

5.9. Histórico

* Consultar histórico de empréstimos.
* Consultar histórico de reservas.
* Inativar leitor com histórico.
* Inativar material com histórico.
* Reiniciar a aplicação e conferir preservação dos registros.

5.10. Capas

* Associar uma capa local.
* Pesquisar sugestões na Open Library.
* Selecionar uma sugestão, quando disponível.
* Conferir associação da imagem ao material.
* Substituir capa.
* Remover capa.
* Reiniciar a aplicação e conferir persistência.
* Verificar comportamento quando a internet estiver indisponível.

5.11. Temas e preferências

* Alterar o tema visual.
* Conferir aplicação das cores e estilos.
* Alterar preferências disponíveis.
* Encerrar a aplicação.
* Abrir novamente e conferir se as preferências foram preservadas.

6. Verificação de regressão

Após os testes individuais, repetir os fluxos mais importantes em sequência:

1. Cadastrar material.
2. Cadastrar leitor.
3. Realizar empréstimo.
4. Consultar histórico.
5. Renovar empréstimo.
6. Devolver material.
7. Criar reserva.
8. Conferir fila.
9. Atender reserva.
10. Reiniciar a aplicação e verificar persistência.

7. Evidências

Para cada teste, registrar:

* Nome da classe ou funcionalidade.
* Commit testado.
* Resultado esperado.
* Resultado real.
* Status.
* Captura de tela ou outra evidência.
* Mensagem de erro, quando houver.
* Correção correspondente, quando aplicável.

As evidências devem ser armazenadas em uma pasta organizada, preferencialmente:

docs/qa/evidencias/

Não incluir senhas, informações pessoais reais ou dados sensíveis nas capturas.

8. Situação inicial

Todos os testes automatizados e manuais permanecem com status PENDENTE DE EXECUÇÃO até a confirmação do responsável pela validação.

A existência de classes de teste no repositório não representa aprovação.

9. Resultado esperado

Ao finalizar o plano, a equipe deverá possuir:

* Testes automatizados executados.
* Fluxos manuais conferidos.
* Falhas registradas.
* Correções identificadas.
* Evidências organizadas.
* Requisitos rastreados.
* Parecer técnico fundamentado.

Responsável pela execução: Marcos.
Responsável pela consolidação documental: Rychard.
