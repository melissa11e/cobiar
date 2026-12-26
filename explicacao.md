
### 4. Manter a URL correta para cada lugar

Dentro do Docker, a API usa o nome do serviço Compose:


## Como a API conversa com o Keycloak

### 1. A API pede um token administrativo

O serviço `KeycloakAdminService` envia uma requisição `POST` para:

```text
http://keycloak:8080/realms/cobiar/protocol/openid-connect/token
```

Ela usa `grant_type=client_credentials`, o ID `cobiar_api` e o segredo configurado no ambiente. Esse fluxo significa que a própria API se autentica como a conta de serviço, sem usar a senha do cliente que está preenchendo o formulário.

O Keycloak devolve um token de curta duração. A API o envia no cabeçalho das chamadas administrativas:

```http
Authorization: Bearer <token>
```

O token não é uma senha da pessoa cadastrada. É uma credencial temporária da API para executar operações autorizadas.

### 2. A API cria o usuário

O endpoint usado é:

```text
POST /admin/realms/cobiar/users
```

A API envia um corpo JSON com `username`, `email`, `firstName`, `lastName`, `enabled` e a credencial de senha. O username é o e-mail. A senha vai para o Keycloak; ela não é gravada no PostgreSQL.

Quando a criação dá certo, o Keycloak retorna o identificador do usuário no cabeçalho `Location`. A API extrai esse ID para as etapas seguintes.

### 3. A API atribui o perfil `cliente`

A API busca a Realm Role `cliente` no Keycloak e a atribui ao usuário recém-criado usando o endpoint de role mappings. O perfil é definido no backend; o navegador não pode escolher uma role administrativa enviando outro nome.

### 4. A API grava o registro do Cobiar

Depois de o Keycloak criar o usuário e atribuir a role, o backend grava o nome e o ID do Keycloak na tabela `cliente`. Esse ID liga o cadastro do Cobiar à conta de autenticação.

Se a atribuição da role falhar, o serviço tenta remover o usuário que acabou de criar no Keycloak. Se a gravação no PostgreSQL falhar, também tenta remover a conta do Keycloak. Isso reduz a chance de ficar com uma conta incompleta em apenas um dos sistemas.

## Como o formulário chega à API

O formulário em `PaginaCadastro.vue` envia nome, e-mail e senha para:

```http
POST http://localhost:8082/api/cadastro
Content-Type: application/json
```

Exemplo do corpo, com dados fictícios:

```json
{
  "nome": "Ana Exemplo",
  "email": "ana@example.org",
  "senha": "uma-senha-de-exemplo"
}
```

O backend valida os campos e responde com status `201 Created` quando o cadastro termina. O frontend mostra uma mensagem de sucesso ou erro. Nesta etapa, somente o perfil de cliente está implementado; cabeleireiros e administradores ainda não são cadastrados por esse endpoint.

## Arquivos alterados no projeto

- `cobiar-api/src/main/java/com/cobiar/api/service/KeycloakAdminService.java`: pede token, cria usuário, busca/atribui role e remove uma conta se uma etapa posterior falhar. O log que imprimia o conteúdo do token foi removido.
- `cobiar-api/src/main/java/com/cobiar/api/dto/ClienteCadastroRequest.java`: define e valida os campos recebidos.
- `cobiar-api/src/main/java/com/cobiar/api/service/ClienteCadastroService.java`: coordena Keycloak e PostgreSQL.
- `cobiar-api/src/main/java/com/cobiar/api/controller/CadastroController.java`: expõe `POST /api/cadastro`.
- `cobiar-api/src/main/java/com/cobiar/api/config/SecurityConfig.java`: permite que o cadastro público chegue ao controller sem login prévio.
- `cobiar-api/src/main/java/com/cobiar/api/controller/TesteKeycloakController.java`: deixou de expor o cadastro genérico de teste, que aceitava um perfil enviado pelo cliente.
- `cobiar-web/src/pages/PaginaCadastro.vue`: envia o formulário de cliente para a API.
- `.env`: o client secret foi atualizado após a rotação; o valor não deve ser copiado deste documento.

## Como conferir se está funcionando

1. Confirme no painel que `kc-admin-api` está como scope padrão e que a service account tem `manage-users` e `view-realm`.
2. Confirme que as quatro variáveis `KEYCLOAK_*` estão configuradas no `.env`, sem imprimir o valor do segredo.
3. Recrie somente a API para ela carregar alterações de código ou ambiente:

   ```powershell
   docker compose up -d --build cobiar-api
   ```

4. Faça um cadastro de cliente pelo formulário.
5. Confira no Keycloak que a conta existe e recebeu a Realm Role `cliente`.
6. Confira no PostgreSQL que existe uma linha em `cliente` com o mesmo `id_keycloak`.
7. Se houver erro, consulte logs sem copiar tokens, senhas ou client secrets:

   ```powershell
   docker compose logs --since=10m cobiar-api keycloak
   ```

No diagnóstico, o 401 era da chamada da API administrativa ao Keycloak, não do login do formulário. A API podia até devolver 502 para o navegador porque transformava a falha recebida do Keycloak em erro de gateway. Depois da audiência correta, o erro avançou para 403 na consulta da role; isso apontou para a permissão de leitura que faltava.

O aviso sobre **Full scope allowed** é uma configuração depreciada, mas não foi a causa deste 401. O cadastro foi corrigido sem depender desse aviso e sem conceder `realm-admin`.
