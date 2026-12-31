# Implementar relacionamento entre serviços do salão e cabeleireiros

Quero implementar uma funcionalidade completa no Cobiar que permita ao administrador associar um ou mais cabeleireiros a cada serviço oferecido pelo salão, mediante convite e aprovação do profissional.

Antes de modificar o código, analise a estrutura atual do projeto, entidades, repositories, services, controllers, DTOs, rotas e configurações de segurança. Reutilize os padrões já existentes. Não crie estruturas duplicadas nem altere funcionalidades que não estejam relacionadas a esta implementação.

## 1. Modelagem do banco de dados

Atualmente existem as tabelas `salao`, `cabeleireiro` e `salao_servicos`.

Criar uma tabela de relacionamento muitos-para-muitos chamada `salao_servico_cabeleireiro`, contendo:

- `cd_servico_cabeleireiro`: chave primária.
- `cd_servico`: FK para `salao_servicos`.
- `cd_cabeleireiro`: FK para `cabeleireiro`.
- `st_aprovacao`: PENDENTE, ACEITO ou RECUSADO.
- `dt_convite`: data e hora do convite.
- `dt_resposta`: data e hora da resposta, inicialmente nula.
- `dt_visualizacao_adm`: data e hora em que o administrador visualizou a recusa, inicialmente nula.

Criar uma restrição UNIQUE para `(cd_servico, cd_cabeleireiro)`.

Adicionar também um campo de situação/ativação em `salao_servicos`, se ainda não existir, para permitir que um serviço fique indisponível sem apagar seu histórico.

Antes de criar as migrations, conferir os nomes e tipos reais das chaves primárias e estrangeiras existentes. Não presumir que os nomes ou tipos são iguais aos exemplos.

## 2. Cadastro de serviços pelo administrador

Modificar os fluxos de cadastro de serviços do catálogo e de serviços personalizados.

Além dos campos já existentes de valor e duração, o administrador deve selecionar pelo menos um cabeleireiro do salão.

A lista deve conter somente profissionais vinculados ao salão selecionado e que estejam autorizados a participar dessa relação.

Ao salvar:

1. Criar o registro em `salao_servicos`.
2. Criar um relacionamento PENDENTE em `salao_servico_cabeleireiro` para cada profissional selecionado.
3. Garantir que o cadastro e os convites sejam realizados na mesma transação.
4. Não confiar nos valores de salão ou profissionais enviados pelo frontend sem validar as permissões e associações no backend.

Se não houver cabeleireiros disponíveis, impedir o cadastro e retornar uma mensagem clara.

## 3. Convites e respostas dos cabeleireiros

Criar endpoints para que o cabeleireiro autenticado consulte seus convites pendentes, aceite ou recuse um convite.

A API deve identificar o cabeleireiro pelo usuário autenticado no Keycloak, sem permitir que o frontend escolha livremente o ID de outro profissional.

Ao aceitar:
- Atualizar o status para ACEITO.
- Preencher `dt_resposta`.
- Disponibilizar o profissional para realizar o serviço.

Ao recusar:
- Atualizar para RECUSADO.
- Preencher `dt_resposta`.
- Registrar que existe uma recusa ainda não visualizada pelo administrador.

Impedir respostas duplicadas ou alterações feitas por profissionais que não sejam os destinatários do convite.

## 4. Regras de disponibilidade do serviço

Um serviço só pode ser oferecido para agendamento a clientes quando existir pelo menos um cabeleireiro com associação ACEITO.

Se todos os profissionais convidados recusarem e não houver nenhum profissional ACEITO ou PENDENTE, o serviço deve ficar inativo/indisponível.

Não apagar fisicamente serviços que possam estar associados a agendamentos históricos.

O administrador deve poder convidar outro cabeleireiro para um serviço indisponível e reativá-lo quando houver uma aprovação.

## 5. Consultas para o administrador

Criar ou adaptar endpoints para:

- Listar os serviços do salão com seus cabeleireiros associados.
- Retornar nome completo, identificador, iniciais e status de cada profissional.
- Consultar os profissionais disponíveis para convidar.
- Adicionar um profissional a um serviço existente.
- Remover um profissional de um serviço.
- Excluir/desativar um serviço.
- Consultar recusas ainda não visualizadas pelo administrador.
- Marcar as recusas como visualizadas.

Garantir que o administrador só consiga consultar e modificar serviços de salões que administra.

## 6. Consultas para o cabeleireiro

Criar endpoints para:

- Listar os serviços que o profissional já aceitou realizar.
- Listar convites pendentes.
- Aceitar convite.
- Recusar convite.

Retornar os dados necessários para exibir o nome do serviço, descrição, salão e informações relevantes.

## 7. Segurança e consistência

- Validar o vínculo entre administrador, salão, serviço e cabeleireiro.
- Validar o vínculo do cabeleireiro autenticado antes de permitir uma resposta.
- Usar transações para operações que alteram serviço e associações.
- Evitar duplicidade de convites.
- Não permitir que o frontend altere diretamente o status de aprovação.
- Preservar os relacionamentos com agendamentos antigos.
- Respeitar as roles e as regras de autorização já existentes.

## 8. Organização do código

Criar ou adaptar entities, repositories, services, controllers e DTOs seguindo o padrão atual do projeto.

Não colocar regras de negócio diretamente nos controllers.

Não modificar a estrutura do dashboard, agenda ou outras funcionalidades não relacionadas.


Ao concluir, informar em um arquivo .md:
1. Quais arquivos foram criados.
2. Quais arquivos foram alterados.
3. Quais alterações foram feitas no banco.
4. Quais endpoints foram criados, com método HTTP e finalidade.
5. Exemplos dos JSONs de requisição e resposta.
6. Como testar o fluxo completo pelo frontend ou Postman.