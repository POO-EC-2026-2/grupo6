# Manual de Execução e Uso — Theoria (Biblioteca Cultural)

Documentação inicial: Rychard Gomes Coelho ([PR #17](https://github.com/POO-EC-2026-2/grupo6/pull/17)). Revisão complementar: Marcos Paulo Luiz de Queiroz, com assistência de IA.

Este manual explica como preparar o ambiente, abrir o projeto no BlueJ, compilar, executar a aplicação e utilizar as funcionalidades disponíveis na Etapa 1.

## 1. Requisitos de ambiente

- **BlueJ:** ambiente de desenvolvimento utilizado na disciplina.
- **Java:** JDK compatível com a versão instalada do BlueJ. O backend de referência foi testado com Java 21.
- **JavaFX:** ambiente compatível com o JDK e configurado no BlueJ, conforme os tutoriais da disciplina.
- **Git:** opcional para clonar o repositório. Também é possível baixar um ZIP.

Não é necessário instalar banco de dados, pois o armazenamento do acervo é realizado em memória por meio de `ArrayList`.

## 2. Download ou clonagem do repositório

Utilize a branch `main`, que contém a versão integrada do projeto.

### Opção A — Git

```bash
git clone -b main https://github.com/POO-EC-2026-2/grupo6.git
cd grupo6
```

### Opção B — Download ZIP

1. Acesse o [repositório do Grupo 6](https://github.com/POO-EC-2026-2/grupo6).
2. Selecione a branch `main`.
3. Clique em **Code > Download ZIP**.
4. Extraia o arquivo em uma pasta de sua preferência.

## 3. Abertura, compilação e execução no BlueJ

1. Abra o BlueJ e selecione **Project > Open**.
2. Abra a pasta `BibliotecaCultural`, dentro do repositório. Ela contém `package.bluej` e `Main.java`. Não abra a raiz `grupo6` como projeto Java.
3. Clique em **Compile** e confira se a compilação termina sem erros.
4. Clique com o botão direito sobre a classe `Main`.
5. Selecione **Run JavaFX Application** para iniciar a interface gráfica. Não execute `Main.main(String[] args)` diretamente pelo menu do BlueJ, pois isso pode provocar uma exceção de inicialização do JavaFX.

A janela do Theoria será aberta com as opções Visão geral, Meu acervo, Cadastrar e Sobre.

## 4. Organização geral do projeto

| Componente | Responsabilidade |
|---|---|
| `model` | Entidades `ItemAcervo`, `Livro`, `MangaHQs` e armazenamento em `Acervo`. |
| `controller` | `BibliotecaController`: coordenação das operações do acervo. |
| `view` | `BibliotecaView`, `FormularioMaterial`, `TabelaAcervo` e `EstiloVisual`: interface gráfica. |
| `Main` | Inicialização da aplicação. |
| `tests` | `TesteIntegracao`: verificações das operações do backend. |
| `docs` | Requisitos, arquitetura, manual, diagramas UML e registro de testes. |

Os documentos de [requisitos](requisitos.md), [arquitetura](arquitetura.md) e [modelagem UML](uml/README.md) detalham a estrutura do sistema.

## 5. Como utilizar as funcionalidades

### Cadastro

Selecione **Cadastrar** ou **+ Novo material**. Preencha ID único, título, autor, ano de publicação e a categoria. Livros solicitam ISBN e número de páginas; mangás e HQs solicitam editora e volume. Confirme o cadastro. Em caso de dados inválidos, corrija as informações indicadas pelo formulário.

### Consulta e pesquisa

Na tela **Meu acervo**, consulte a tabela de materiais. Utilize a pesquisa por título ou ID, o filtro de categoria e a ordenação pelos cabeçalhos. Os indicadores da tela Visão geral são calculados a partir dos registros cadastrados.

### Edição

Selecione um material na tabela e clique em **Editar**. Altere os campos permitidos e salve. O ID e a categoria permanecem os mesmos.

### Remoção

Selecione um material, clique em **Remover** e confirme a operação. Caso cancele, o registro permanece no acervo.

### Prazo de devolução

Selecione um material e clique em **Prazo de devolução**. A regra provisória é de 14 dias para livros e 7 dias para mangás e HQs. O cálculo é polimórfico, utilizando o método `calcularPrazoDevolucao()`.

Nesta etapa, a consulta é apenas informativa: não registra empréstimos, leitores, renovações ou devoluções efetivas.

## 6. Execução dos testes

No BlueJ, após compilar o projeto:

1. Abra o pacote `tests`.
2. Clique com o botão direito em `TesteIntegracao`.
3. Execute `main(String[] args)`.
4. Confira o terminal. Se todas as 13 verificações forem bem-sucedidas, a mensagem final será `13 testes aprovados.`.

O roteiro verifica cadastro das três categorias, rejeição de entradas inválidas, pesquisa, cálculo de prazo, atualização, remoção e proteção da lista do acervo. Os testes da interface devem ser realizados separadamente, utilizando a aplicação gráfica.

Consulte o [registro de testes](qa/REGISTRO_TESTES.md) para os resultados efetivamente documentados pela equipe.

## 7. Limitações atuais da Etapa 1

- Os dados são mantidos em memória e são perdidos ao fechar a aplicação.
- Não há banco de dados, autenticação ou controle de perfis.
- Não há registro completo de empréstimos e devoluções; os prazos são fixos por categoria.
- O backend integrado é uma implementação provisória de referência, conforme registrado no [PR #18](https://github.com/POO-EC-2026-2/grupo6/pull/18).

## 8. Resolução de problemas comuns

- **Pacotes `javafx.*` não encontrados:** confira a configuração do JavaFX e a compatibilidade entre JDK, JavaFX e BlueJ. Siga o tutorial de JavaFX da disciplina para configurar bibliotecas e execução, se necessário.
- **`IllegalStateException: Application launch must not be called on the JavaFX Application Thread`:** volte ao diagrama do BlueJ e execute `Main` pela opção **Run JavaFX Application**. Se necessário, reinicie o BlueJ. Para `TesteIntegracao`, continue utilizando `main(String[] args)`.
- **Classe Main não aparece:** confirme que abriu `BibliotecaCultural`, e não a pasta raiz do repositório.
- **Erro de compilação ou inicialização:** confira a mensagem do BlueJ, a configuração do ambiente e se todos os arquivos do projeto foram extraídos.
- **Acervo vazio após reiniciar:** comportamento esperado nesta versão, pois o armazenamento é temporário.
