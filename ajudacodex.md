# Contexto do projeto Cobiar — Integração Spring Boot com Keycloak

Estou desenvolvendo o **Cobiar**, uma plataforma de agendamento e gerenciamento de salões de beleza.

Preciso que você analise meu projeto e me ajude a concluir a integração do cadastro de usuários com o Keycloak.

Quero que você examine os arquivos reais do projeto antes de propor alterações. Não presuma que a implementação atual está correta e não saia modificando vários arquivos sem explicar o motivo.

## 1. Tecnologias utilizadas

- Frontend: Vue 3 + Quasar.
- Backend: Java 25 + Spring Boot 4.2.0.
- Autenticação e autorização: Keycloak 26.8.2.
- Banco de dados: PostgreSQL 17.
- Ambiente: Docker Compose.

## 2. Estrutura do Docker

Atualmente, os serviços estão configurados no `docker-compose.yml`:

**API — cobiar-api**
- Container: `cobiar-api`.
- Porta externa: `8082`.
- Porta interna: `8080`.
- Construída a partir do Dockerfile em `./cobiar-api`.
- Utiliza o arquivo `.env`.
- Depende do PostgreSQL e do Keycloak.

**Keycloak**
- Imagem: `quay.io/keycloak/keycloak:26.8.2`.
- Container: `cobiar-keycloak`.
- Comando: `start-dev`.
- Porta externa: `8081`.
- Porta interna: `8080`.
- Volume persistente: `cobiar_keycloak_data`.

**PostgreSQL**
- Imagem: `postgres:17`.
- Container: `cobiar-postgres`.
- Porta externa: `5433`.
- Porta interna: `5432`.
- Banco: `cobiar_database`.
- Usuário: `cobiar_admin`.
- Volume persistente: `cobiar_postgres_data`.

**pgAdmin**
- Container: `cobiar-pgadmin`.
- Porta externa: `8051`.
- Porta interna: `80`.
- Volume persistente: `cobiar_pgadmin_data`.

IMPORTANTE: não quero perder os dados dos volumes. Não execute `docker compose down -v` nem remova volumes.

A API, quando executada dentro do Docker, utiliza os nomes dos serviços para se comunicar com os outros containers.

## 3. Configurações do .env

Atualmente, as variáveis relacionadas ao Keycloak estão configuradas assim:

```env
KEYCLOAK_SERVER_URL=http://keycloak:8080
KEYCLOAK_REALM=cobiar
KEYCLOAK_CLIENT_ID=cobiar_api
KEYCLOAK_CLIENT_SECRET=VALOR_CONFIGURADO_LOCALMENTE
```

O valor real do client secret está configurado localmente e não deve ser exposto em logs, respostas ou código-fonte.

As variáveis do PostgreSQL são:

```env
DB_URL=jdbc:postgresql://postgres:5432/cobiar_database
DB_USERNAME=cobiar_admin
DB_PASSWORD=VALOR_CONFIGURADO_LOCALMENTE
```

O `application.properties` utiliza essas variáveis, com valores alternativos para execução local.

## 4. Configurações atuais do Keycloak

Já existe um realm chamado:

`cobiar`

Existe um cliente chamado:

`cobiar_api`

Configurações desse cliente:
- Client authentication: ON.
- Service accounts roles: ON.
- Cliente habilitado.
- Client secret configurado.
- Fluxo `client_credentials` utilizado para obter o token administrativo.

Na aba **Service account roles**, a conta de serviço possui:

`realm-management → manage-users`

Também aparece:

`default-roles-cobiar`

Verifiquei essa configuração tanto na aba Service account roles do cliente quanto na aba Role mapping do usuário `service-account-cobiar_api`.

A role `manage-users` aparece com `Inherited: False`, portanto está atribuída diretamente.

Também existem três Realm Roles cadastradas:

- `cliente`
- `cabeleireiro`
- `adm`

Esses são os nomes exatos das roles. Não quero que sejam renomeadas sem necessidade.

O Keycloak está acessível externamente em:

`http://localhost:8081`

E internamente, para os containers:

`http://keycloak:8080`

## 5. Objetivo da integração

Quero que o cadastro seja realizado pelo formulário do frontend Vue, enviando os dados ao backend Spring Boot.

O backend deve:

1. Receber os dados do formulário.
2. Obter um token administrativo do Keycloak usando `client_credentials`.
3. Criar o usuário no Keycloak.
4. Definir o e-mail como username.
5. Definir nome e sobrenome.
6. Configurar a senha informada pelo usuário.
7. Atribuir a Realm Role correspondente ao perfil.
8. Recuperar o ID do usuário criado no Keycloak.
9. Salvar os dados específicos do usuário no PostgreSQL, vinculando o registro ao ID do Keycloak.

A senha não deve ser salva no PostgreSQL. Ela deve ficar exclusivamente no Keycloak.

Quero implementar primeiro o cadastro de cliente. Depois, reutilizaremos a estrutura para cabeleireiros e administradores.

## 6. Estrutura atual do backend

O pacote principal é:

`com.cobiar.api`

Existem as seguintes pastas:

- `config`
- `controller`
- `dto`
- `entity`
- `repository`
- `service`

Entre os arquivos existentes, temos:

**Config**
- `SecurityConfig.java`
- `RestClientConfig.java`

**Controllers**
- `ServicoController.java`
- `TesteKeycloakController.java`

**Services**
- `CodigoSalaoService.java`
- `KeycloakAdminService.java`

**Entities**
- `Administrador.java`
- `Cabeleireiro.java`
- `Catalogo.java`
- `Cliente.java`
- `Salao.java`
- `SalaoServico.java`

**Repositories**
- Repositórios correspondentes às entidades.

A API já consegue iniciar normalmente, conectar ao PostgreSQL e executar dentro do Docker.

## 7. Problema atual

Estamos tentando integrar a criação de usuários no Keycloak.

O arquivo `KeycloakAdminService.java` possui métodos para:

- `obterTokenAdministrativo()`
- `testarConexao()`
- `criarUsuario()`
- `atribuirRole()`
- `cadastrarUsuario()`

O token é obtido por meio do endpoint:

`/realms/cobiar/protocol/openid-connect/token`

Utilizando:

`grant_type=client_credentials`

O código também utiliza a API administrativa do Keycloak para criar usuários:

`/admin/realms/cobiar/users`

Entretanto, a tentativa de cadastro retorna:

```json
{
  "erro": "401 Unauthorized"
}
```

O stack trace apontou inicialmente para:

`KeycloakAdminService.criarUsuario()`

Mais especificamente, na chamada `.retrieve().toBodilessEntity()`.

## 8. O que já foi verificado

Decodificamos temporariamente o payload do token administrativo e obtivemos:

```json
{
  "aud": [
    "realm-management",
    "account"
  ],
  "azp": "cobiar_api",
  "preferred_username": "service-account-cobiar_api",
  "resource_access": {
    "realm-management": {
      "roles": [
        "manage-users"
      ]
    },
    "account": {
      "roles": [
        "manage-account",
        "manage-account-links",
        "view-profile"
      ]
    }
  }
}
```

Isso confirma que o token foi emitido para `cobiar_api` e contém `manage-users`.

Também apareceu este aviso nos logs do Keycloak:

```text
Client 'cobiar_api' in the realm 'cobiar' has 'Full scope allowed' switch enabled.
This client switch is deprecated.
```

Entretanto, ainda não sabemos se esse aviso tem alguma relação com o problema.

O token é obtido com sucesso, mas as chamadas à API administrativa estão apresentando problemas de autorização.

Também tentamos fazer uma requisição GET para:

`/admin/realms/cobiar`

usando o token administrativo, como teste isolado.

A resposta exibida pelo endpoint de teste foi:

```json
{
  "erro": "Não foi possível autenticar no Keycloak."
}
```

A investigação ainda não foi concluída.

## 9. O que preciso que você faça

Quero que você analise o projeto inteiro, principalmente:

- `KeycloakAdminService.java`
- `TesteKeycloakController.java`
- `SecurityConfig.java`
- `RestClientConfig.java`
- `application.properties`
- `.env`
- `docker-compose.yml`
- `pom.xml`

Verifique especialmente:

1. Se o token administrativo está sendo obtido corretamente.
2. Se a URL utilizada para acessar a API administrativa está correta.
3. Se o header Authorization está sendo enviado corretamente.
4. Se existe algum problema na configuração do cliente `cobiar_api`.
5. Se a configuração de Service Account Roles e Client Scopes está adequada.
6. Se as permissões atuais são suficientes para criar usuários e atribuir Realm Roles.
7. Se existe algum problema de compatibilidade entre Spring Boot 4, Spring Framework e o `RestClient`.
8. Se há algum erro na forma como o corpo JSON da criação do usuário está sendo enviado.

Quero que você identifique a causa real do erro antes de propor uma solução.

## 10. Muito importante: alterações no Keycloak

Você tem acesso ao código do projeto, mas algumas configurações precisam ser feitas manualmente no painel do Keycloak.

**Se identificar que preciso alterar alguma configuração no Keycloak, não presuma que pode fazer isso automaticamente.**

Quero que você me informe claramente:

- Em qual tela devo entrar.
- Qual configuração devo localizar.
- O que está configurado atualmente.
- O que precisa ser alterado.
- Por que essa alteração é necessária.

Não quero adicionar permissões excessivas como `realm-admin` sem uma justificativa técnica concreta.

Também não quero recriar o realm, excluir clientes, apagar volumes ou perder os usuários e configurações já existentes.

## 11. Como quero trabalhar

Prefiro que você avance por etapas.

Primeiro, analise o código e me apresente o diagnóstico.

Depois, proponha as correções necessárias, explicando quais arquivos precisam ser alterados e por quê.

Não altere vários arquivos simultaneamente sem explicar as dependências entre eles.

Quero concluir primeiro o cadastro de cliente funcionando corretamente, antes de implementar os outros perfis.

**Meu objetivo é ter uma integração segura e funcional entre Vue, Spring Boot, Keycloak e PostgreSQL, sem soluções improvisadas ou permissões administrativas desnecessárias.**