Limitações Conhecidas — THEORIA | Etapa 2

Projeto: THEORIA — Sistema de Gerenciamento de Biblioteca Cultural
Grupo: 6
Branch de referência: feat/integracao-final
Documento: Limitações conhecidas da entrega
Situação: Registro documental

⸻

1. Objetivo

Este documento registra limitações técnicas identificadas durante a revisão da integração da Etapa 2.

Seu objetivo é deixar explícitos os comportamentos que não fazem parte do escopo desta entrega e as melhorias que poderão ser consideradas em etapas futuras.

As limitações aqui registradas não representam, por si só, falhas que impeçam a utilização das funcionalidades implementadas.

2. Compatibilidade com bancos de dados de versões anteriores

A versão definitiva do THEORIA utiliza SQLite para persistência dos dados.

A Etapa 1 utilizava armazenamento em memória. Portanto, não existe um banco SQLite anterior da Etapa 1 que precise ser migrado para a estrutura definitiva.

Nesta entrega, a inicialização do banco utiliza createTableIfNotExists, permitindo criar as tabelas necessárias quando ainda não existem.

Entretanto, esse mecanismo não realiza migrações automáticas de esquema em bancos já existentes.

Limitação conhecida:

* Não há sistema completo de versionamento e migração do esquema SQLite.
* Alterações futuras na estrutura das tabelas não serão aplicadas automaticamente a bancos antigos.
* A entrega prioriza a inicialização e utilização de um banco novo na versão definitiva.

Decisão para esta entrega:

Não implementar um mecanismo completo de migrações neste momento, mantendo o escopo de finalização da Etapa 2.

Caso seja necessário suportar atualizações futuras de esquema, deverá ser planejada uma estratégia específica de migração e compatibilidade.

3. Arquivos órfãos de capas

O THEORIA armazena localmente as imagens de capa dos materiais, utilizando um diretório gerenciado pela aplicação.

Durante operações de substituição ou remoção, podem ocorrer situações em que um arquivo antigo não seja excluído, embora sua referência já não esteja mais associada ao material no banco de dados.

Limitação conhecida:

* Uma falha na exclusão de um arquivo antigo pode deixar imagens sem referência no banco.
* Esses arquivos podem permanecer no diretório de capas e ocupar espaço em disco.
* A existência de um arquivo órfão não significa necessariamente perda do registro do material ou do histórico de circulação.

Decisão para esta entrega:

A implementação de um mecanismo automático de identificação e limpeza de arquivos órfãos fica registrada como melhoria futura.

Não faz parte do escopo atual implementar rotinas adicionais de manutenção de arquivos.

4. Escopo e validação

Este documento registra decisões de escopo e limitações técnicas conhecidas.

A presença de uma funcionalidade no código não equivale à confirmação de sua validação prática.

A compilação, a execução dos testes automatizados e a conferência dos fluxos da interface devem ser registradas separadamente no documento REGISTRO_TESTES_ETAPA2.md.

5. Revisão futura

As limitações descritas poderão ser reavaliadas em etapas posteriores, especialmente quando houver necessidade de:

* Atualizar bancos SQLite já existentes;
* Introduzir versionamento do esquema;
* Automatizar a identificação e limpeza de arquivos órfãos;
* Ampliar os mecanismos de manutenção da persistência local.

⸻

Responsabilidade: Equipe THEORIA — Grupo 6.

Observação: Este documento não substitui os contratos aprovados, a documentação arquitetural, a matriz de rastreabilidade ou o registro de execução dos testes.
