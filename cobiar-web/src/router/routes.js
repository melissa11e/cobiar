
const routes = [
  {
    path: '/',
    component: () => import('../pages/PaginaInicial.vue')
  },
  {
    path: '/cadastro',
    component: () => import('../pages/PaginaCadastro.vue')
  },
  {
    path: '/sistema',
    component: () => import('../layouts/MainLayout.vue'),

    // Todas as páginas dentro de /sistema exigem login
    meta: {
      requiresAuth: true
    },

    children: [
      {
        path: 'cliente',
        component: () => import('../pages/PaginaInicialCl.vue'),
        meta: {
          roles: ['cliente']
        }
      },
      {
        path: 'cabeleireiro',
        component: () => import('../pages/PaginaInicialCa.vue'),
        meta: {
          roles: ['cabeleireiro']
        }
      },
      {
        path: 'adm',
        component: () => import('../pages/PaginaInicialAdm.vue'),
        meta: {
          roles: ['adm']
        }
      },
      {
        path: 'servicosadm',
        component: () => import('../pages/PaginaServicosAdm.vue'),
        meta: {
          roles: ['adm']
        }
      }
    ]
  }
]

export default routes
