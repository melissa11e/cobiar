# Alterações realizadas

## Layout principal

- O botão **Página inicial** agora aponta para a página inicial do perfil do usuário: administrador (`/sistema/adm`), cabeleireiro (`/sistema/cabeleireiro`) ou cliente (`/sistema/cliente`). A prioridade segue a ordem usada no redirecionamento após o login: administrador, cabeleireiro e cliente.
- **Gerenciar Serviços** aparece para administradores.
- **Agendar** e **Serviços** aparecem para clientes.
- **Meus agendamentos** aparece para clientes e cabeleireiros. Usuários com os dois perfis também recebem a opção.

## Carregamento dos serviços

- A página `PaginaServicosAdm` consultava a API na porta `8080`, mas o `docker-compose.yml` publica a API na porta `8082`. As duas consultas da página agora usam `8082`.
- A consulta dos serviços do salão usava o código fixo `1`. O cadastro do sistema gera códigos alfanuméricos para os salões, então esse valor podia não corresponder a nenhum salão.
- Foi adicionada a consulta autenticada `GET /api/me/salao/servicos`. Ela identifica o usuário pelo `sub` do token já autenticado, encontra o salão vinculado ao administrador ou cabeleireiro e retorna os serviços desse salão.
- A consulta existente `GET /api/saloes/{cdSalao}/servicos` foi mantida.

## Autenticação

O fluxo de login, a inicialização do Keycloak e as regras existentes de proteção de rotas não foram alterados. O novo endpoint usa a autenticação já exigida pela configuração atual da API.

## Verificação

O build do frontend (`npm.cmd run build`) e a compilação/empacotamento da API (`./mvnw -DskipTests package`) foram concluídos com sucesso. Os testes automatizados não foram executados. A disponibilidade de registros na tela depende de existirem serviços cadastrados para o salão vinculado ao usuário.
