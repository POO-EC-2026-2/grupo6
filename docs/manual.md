Manual de Execução e Uso — Theoria (Biblioteca Cultural)
Este manual explica, passo a passo, como preparar o computador, abrir o projeto Theoria — Biblioteca Cultural no BlueJ, compilar, rodar a aplicação e usar as funcionalidades disponíveis na Etapa 1.
1. Requisitos de Ambiente
Antes de começar, garanta que você tenha os seguintes itens instalados no computador:
 * Java Development Kit (JDK): Versão 17 ou superior (compatível com o BlueJ instalado).
 * JavaFX SDK: Necessário para exibir as telas e componentes gráficos (BibliotecaView, FormularioMaterial, TabelaAcervo e EstiloVisual).
   * Dica: Versões mais recentes do BlueJ já trazem suporte ao JavaFX. Se ao compilar aparecer erro informando que o pacote javafx.* não foi encontrado, baixe o JavaFX SDK correspondente à versão do seu JDK e adicione os arquivos .jar da pasta lib do JavaFX em BlueJ > Tools > Preferences > Libraries.
 * BlueJ: Ambiente integrado usado na disciplina para abrir, compilar e executar o projeto.
 * Git (opcional): Útil caso você prefira baixar o código via terminal em vez de baixar o arquivo .zip direto pelo GitHub.
 ## 2. Download ou Clonagem do Repositório

> **Importante:** Certifique-se de selecionar a branch **`main`** antes de baixar ou clonar o projeto, pois ela contém a versão integrada e funcional da Etapa 1.

Escolha apenas uma das opções abaixo para obter os arquivos do repositório na sua máquina.
Opção A — Via Git (Terminal)
 * Abra o terminal (Prompt de Comando, PowerShell ou bash) na pasta onde deseja salvar o projeto.
 * Execute o comando abaixo:
git clone https://github.com/POO-EC-2026-2/grupo6.git

 * Entre na pasta do projeto:
cd grupo6

Opção B — Download Direto pelo GitHub (Sem Git)
 * Acesse a página do repositório no navegador: [https://github.com/POO-EC-2026-2/grupo6](https://github.com/POO-EC-2026-2/grupo6).
 * Se necessário, mude para a branch de trabalho (arquitetura-de-software-e-documentaçao) ou para a branch principal definida pela equipe.
 * Clique no botão verde Code e depois em Download ZIP.
 * Extraia o arquivo .zip em uma pasta sem caracteres especiais difíceis no caminho (por exemplo, C:\Projetos\grupo6 ou /home/usuario/projetos/grupo6).
## 3. Abertura, Compilação e Execução no BlueJ
Siga estes passos para colocar a aplicação Theoria em funcionamento:
 * Abra o BlueJ.
 * No menu superior, clique em Project > Open... (ou use Ctrl + O / Cmd + O).
> **Importante:** Navegue até o diretório do repositório baixado e abra especificamente a pasta BibliotecaCultural (não a pasta raiz do repositório) e selecione a pasta que contém o arquivo package.bluej (caso exista uma subpasta específica do projeto Java dentro do repositório, abra essa pasta).
 * Clique em Open. O diagrama ou de classes do BlueJ será carregado.
 * Clique no botão Compile (no canto superior esquerdo da janela do BlueJ) e aguarde a mensagem de que a compilação foi concluída sem erros.
 * Execute a aplicação:
   * Localize a classe Main no diagrama do BlueJ.
   * Clique com o botão direito sobre Main.
   * Selecione o método main(String[] args).
   * Na janela que abrir, clique em OK para iniciar a interface gráfica do Theoria — Biblioteca Cultural.
4. Organização Geral do Projeto
Embora a disposição exata das pastas e classes possa variar conforme a organização da equipe no repositório, o sistema segue a divisão da arquitetura MVC (Model-View-Controller):
 * Model (Dados e Regras de Entidade): Representa os itens do acervo e a coleção em memória (como ItemAcervo, subclasses como Livro e MangaHQs, e a estrutura de gerenciamento do acervo como Acervo).
 * Controller (Coordenação e Regras de Negócio): Faz a ponte entre a interface e os dados (como BibliotecaController), tratando ações do usuário, validações básicas e cálculo de prazos de devolução.
 * View (Interface Gráfica JavaFX): Cuida da apresentação visual, formulários, tabelas e estilos (como Main, BibliotecaView, FormularioMaterial, TabelaAcervo e EstiloVisual).
 * Documentação (docs/): Reúne os documentos de requisitos, arquitetura, manual e diagramas UML (docs/uml/ com arquivos .puml e imagens).
5. Como Usar as Funcionalidades (Etapa 1)
Com a janela do Theoria aberta após executar Main:
 * Cadastrar item no acervo: Preencha os campos do formulário (como título, autor/criador, tipo de material como livro ou mangá/HQ e demais informações solicitadas) e confirme o cadastro para adicionar o item à listagem.
 * Consultar e visualizar itens: Acompanhe os materiais cadastrados na visualização/tabela do acervo na tela principal.
 * Pesquisar itens: Utilize os campos ou opções de busca disponíveis para localizar materiais específicos no acervo.
 * Atualizar informações: Selecione um item existente, altere os dados necessários e salve a atualização.
 * Remover item: Selecione o material desejado e acione a opção de remoção para retirá-lo do acervo atual.
 * Consultar / calcular prazo de devolução: Cadastro: Selecione o tipo de material (Livro ou Mangá/HQ), preencha os campos no FormularioMaterial e confirme o cadastro. O controlador processa a operação (cadastrarLivro() ou cadastrarMangaHQ()) e retorna uma mensagem de status (String) indicando sucesso ou erro de validação.
Consulta (Listagem): Todos os itens cadastrados aparecem automaticamente na TabelaAcervo.
Pesquisa: Utilize o campo de busca da interface para filtrar materiais cadastrados no acervo.
Edição: Selecione um item na tabela, carregue seus dados no formulário, altere as informações desejadas e salve a atualização.
Remoção: Selecione o item desejado na tabela e acione a opção de exclusão para removê-lo do Acervo.
Consulta de Prazo de Devolução: O prazo é calculado polimorficamente conforme o tipo de material:
Livros: 14 dias.
Mangás e HQs: 7 dias.
Esclarecimento: Nesta Etapa 1, o cálculo de prazo é apenas informativo e ainda não representa um empréstimo efetivo (não registra retirada, vínculo com usuário, data de devolução real ou controle de devoluções).
6. Limitações Atuais da Etapa 1
Tenha em mente que esta versão corresponde à Etapa 1 do projeto e possui limitações intencionais ou ainda não implementadas:
 * Armazenamento apenas em memória (ArrayList): Os dados cadastrados, alterados ou removidos ficam salvos somente enquanto a aplicação está aberta. Ao fechar o programa, tudo volta ao estado inicial.
 * Sem banco de dados: Não há integração com banco de dados relacional ou persistência em arquivo/disco nesta etapa.
 * Sem autenticação ou controle de usuários: Não há tela de login, perfis de acesso ou permissões de usuário.
7. Resolução de Problemas Comuns
 * Erro ao compilar por causa de javafx.*: Verifique se a versão do JavaFX corresponde à versão do JDK e confira se os .jar da pasta lib do JavaFX foram adicionados em Tools > Preferences > Libraries no BlueJ.
 * Classe Main não aparece ou não compila: Certifique-se de ter aberto a pasta correta do projeto (onde fica o package.bluej e os arquivos .java) e de que todos os arquivos foram baixados/extraídos corretamente.
 * A janela não abre ao rodar main(String[] args): Veja o console do BlueJ para conferir se houve exceção de inicialização do JavaFX ou erro de configuração de ambiente. 
