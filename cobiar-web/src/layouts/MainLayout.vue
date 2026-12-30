<template>
  <q-layout view="lHh Lpr lFf" class="app-layout">
    <q-header class="app-header">
      <q-toolbar class="app-toolbar">
        <q-btn
          flat
          round
          dense
          icon="menu"
          aria-label="Abrir menu"
          class="menu-toggle"
          @click="toggleLeftDrawer"
        />

        <div class="header-page-title">Início</div>

        <q-space />

        <q-btn
          flat
          round
          dense
          icon="notifications_none"
          aria-label="Notificações"
          class="notification-button"
        >
          <q-badge floating color="warning" rounded />

          <q-menu anchor="bottom right" self="top right" class="notification-menu">
            <q-card flat style="min-width: 250px">
              <q-card-section class="text-subtitle1 text-weight-medium">
                Notificações
              </q-card-section>
              <q-separator />
              <q-card-section class="text-body2 text-grey-7">
                Você não tem notificações no momento.
              </q-card-section>
            </q-card>
          </q-menu>
        </q-btn>

        <q-separator vertical inset class="header-separator" />

        <q-avatar size="34px" class="user-avatar">
          <q-icon name="person" size="20px" />
        </q-avatar>

        <div class="user-info gt-xs">
          <div class="user-name">usuário</div>
          <div class="user-caption">Minha conta</div>
        </div>
      </q-toolbar>
    </q-header>

    <q-drawer
      v-model="leftDrawerOpen"
      show-if-above
      :width="248"
      :breakpoint="900"
      class="app-drawer"
    >
      <div class="drawer-content">
        <div class="brand-area">
          <div class="brand-mark">
            <q-icon name="auto_awesome" size="26px" />
          </div>
          <div class="brand-name">Catálogo</div>
        </div>

        <q-list class="navigation-list">
          <q-item-label header class="navigation-heading">
            MENU
          </q-item-label>

          <q-item
            clickable
            v-ripple
            :to="paginaInicial"
            exact
            active-class="navigation-item--active"
            class="navigation-item"
          >
            <q-item-section avatar>
              <q-icon name="dashboard" />
            </q-item-section>
            <q-item-section>Página inicial</q-item-section>
          </q-item>

          <q-item
            v-if="ehCliente"
            clickable
            v-ripple
            to="/servicos"
            active-class="navigation-item--active"
            class="navigation-item"
          >
            <q-item-section avatar>
              <q-icon name="content_cut" />
            </q-item-section>
            <q-item-section>Serviços</q-item-section>
          </q-item>

          <q-item
            v-if="ehAdministrador"
            clickable
            v-ripple
            to="/sistema/servicosadm"
            active-class="navigation-item--active"
            class="navigation-item"
          >
            <q-item-section avatar>
              <q-icon name="content_cut" />
            </q-item-section>
            <q-item-section>Gerenciar Serviços</q-item-section>
          </q-item>

          <q-item
            v-if="ehCliente"
            clickable
            v-ripple
            to="/agendar"
            active-class="navigation-item--active"
            class="navigation-item"
          >
            <q-item-section avatar>
              <q-icon name="calendar_month" />
            </q-item-section>
            <q-item-section>Agendar</q-item-section>
          </q-item>

          <q-item
            v-if="ehCliente || ehCabeleireiro"
            clickable
            v-ripple
            to="/meus-agendamentos"
            active-class="navigation-item--active"
            class="navigation-item"
          >
            <q-item-section avatar>
              <q-icon name="event_available" />
            </q-item-section>
            <q-item-section>Meus agendamentos</q-item-section>
          </q-item>
        </q-list>

        <q-space />

        <div class="drawer-footer">
          <q-separator class="footer-separator" />
          <q-item
            clickable
            v-ripple
            class="navigation-item logout-item"
            @click="logout"
          >
            <q-item-section avatar>
              <q-icon name="logout" />
            </q-item-section>
            <q-item-section>Sair da conta</q-item-section>
          </q-item>
        </div>
      </div>
    </q-drawer>

    <q-page-container class="page-container">
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { keycloak } from '../boot/keycloak.js'
import { computed, ref } from 'vue'

const leftDrawerOpen = ref(false)
const rolesUsuario = computed(() => keycloak.tokenParsed?.realm_access?.roles || [])
const ehAdministrador = computed(() => rolesUsuario.value.includes('adm'))
const ehCliente = computed(() => rolesUsuario.value.includes('cliente'))
const ehCabeleireiro = computed(() => rolesUsuario.value.includes('cabeleireiro'))

const paginaInicial = computed(() => {
  if (ehAdministrador.value) return '/sistema/adm'
  if (ehCabeleireiro.value) return '/sistema/cabeleireiro'
  if (ehCliente.value) return '/sistema/cliente'
  return '/'
})

function toggleLeftDrawer () {
  leftDrawerOpen.value = !leftDrawerOpen.value
}

function logout () {
  keycloak.logout({
    redirectUri: 'http://localhost:9000/'
  })
}
</script>

<style>
:root {
  --app-ink: #292724;
  --app-ink-soft: #625d55;
  --app-cream: #f5f2eb;
  --app-cream-dark: #eee9df;
  --app-yellow: #e8e6a0;
  --app-yellow-soft: #f5f3d9;
  --app-line: #e8e4dc;
  --app-white: #ffffff;
}

.app-layout {
  background: var(--app-cream);
  color: var(--app-ink);
}

.app-header {
  background: var(--app-white);
  color: var(--app-ink);
  border-bottom: 1px solid var(--app-line);
  box-shadow: none;
}

.app-toolbar {
  min-height: 64px;
  padding: 0 24px;
  gap: 12px;
}

.menu-toggle {
  color: var(--app-ink);
}

.header-page-title {
  font-size: 15px;
  font-weight: 600;
}

.notification-button {
  color: var(--app-ink);
}

.header-separator {
  height: 30px;
  background: var(--app-line);
  margin: 0 8px;
}

.user-avatar {
  background: var(--app-ink);
  color: white;
}

.user-info {
  line-height: 1.2;
  margin-right: 4px;
}

.user-name {
  font-size: 12px;
  font-weight: 600;
}

.user-caption {
  color: #99938a;
  font-size: 10px;
}

.app-drawer {
  background: #fbfaf7;
  border-right: 1px solid var(--app-line);
}

.app-drawer .q-drawer__content {
  overflow: hidden;
}

.drawer-content {
  display: flex;
  flex-direction: column;
  min-height: 100%;
  padding: 24px 16px 16px;
}

.brand-area {
  padding: 0 8px 30px;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  margin-bottom: 16px;
  border-radius: 13px;
  background: var(--app-ink);
  color: var(--app-yellow);
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: -0.3px;
}

.brand-caption,
.navigation-heading {
  color: #99938a;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 1px;
}

.brand-caption {
  margin-top: 4px;
}

.navigation-list {
  padding: 0;
}

.navigation-heading {
  min-height: auto;
  padding: 0 10px 10px;
}

.navigation-item {
  min-height: 40px;
  margin: 3px 0;
  padding: 0 10px;
  border-radius: 9px;
  color: var(--app-ink-soft);
  font-size: 12px;
  font-weight: 500;
}

.navigation-item .q-item__section--avatar {
  min-width: 30px;
  color: #777168;
}

.navigation-item--active {
  background: var(--app-yellow-soft);
  color: var(--app-ink);
  font-weight: 700;
}

.navigation-item--active .q-item__section--avatar {
  color: var(--app-ink);
}

.drawer-footer {
  padding-top: 18px;
}

.footer-separator {
  margin: 0 8px 12px;
  background: var(--app-line);
}

.logout-item:hover {
  background: #f3eee8;
}

.page-container {
  min-height: calc(100vh - 64px);
}

.notification-menu {
  border: 1px solid var(--app-line);
  border-radius: 12px;
  box-shadow: 0 8px 28px rgba(41, 39, 36, 0.10);
}

@media (max-width: 599px) {
  .app-toolbar {
    padding: 0 12px;
  }
}
</style>
