# Tema Cobiar para Keycloak

O tema `cobiar` está em `keycloak/themes/cobiar/login`. Ele usa a estrutura de tema de login do Keycloak 26, herda os templates de `keycloak.v2` e carrega os estilos de `resources/css/login.css`.

## Instalar e selecionar

1. Suba/recrie o serviço para aplicar o bind mount configurado no `docker-compose.yml`:

   ```powershell
   docker compose up -d --force-recreate keycloak
   ```

2. Abra o Admin Console em `http://localhost:8081`, selecione o realm da aplicação e vá em **Realm settings → Themes**.
3. Em **Login theme**, selecione `cobiar` e salve.
4. Se o tema não aparecer, confira o log do container e reinicie o serviço:

   ```powershell
   docker compose restart keycloak
   ```

Os arquivos mapeados no container ficam em `/opt/keycloak/themes/cobiar/login/`. O CSS efetivo é `/opt/keycloak/themes/cobiar/login/resources/css/login.css`.

## Estrutura

```text
keycloak/themes/cobiar/login/
├── theme.properties
└── resources/css/login.css
```

O `theme.properties` define `parent=keycloak.v2` e `styles=css/login.css`. As cores e o cartão seguem o fundo creme, dourado e cantos arredondados usados em `PaginaCadastro.vue`.
