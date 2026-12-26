//testeeee
import { boot } from 'quasar/wrappers'
import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: 'http://localhost:8081',
  realm: 'cobiar',
  clientId: 'cobiar-web'
})

// Define a página inicial de cada perfil.
const ROTAS_POR_PERFIL = {
  adm: '/sistema/adm',
  cabeleireiro: '/sistema/cabeleireiro',
  cliente: '/sistema/cliente'
}

// Retorna as roles presentes no token do usuário.
function obterRolesUsuario() {
  return keycloak.tokenParsed?.realm_access?.roles || []
}

// Identifica a página inicial correspondente ao perfil.
function obterRotaPorPerfil(rolesUsuario) {
  return Object.entries(ROTAS_POR_PERFIL)
    .find(([perfil]) => rolesUsuario.includes(perfil))?.[1] || '/'
}

// Verifica se o usuário possui alguma das roles exigidas.
function possuiPermissao(rolesUsuario, rolesPermitidas) {
  return rolesPermitidas.some(role => rolesUsuario.includes(role))
}

// Controla o acesso às rotas da aplicação.
async function controlarAcesso(to) {
  const rolesUsuario = obterRolesUsuario()

  const exigeAutenticacao = to.matched.some(
    rota => rota.meta.requiresAuth
  )

  

  // Permite acesso às páginas públicas.
  if (!exigeAutenticacao) {
    return true
  }

  // Solicita login caso o usuário não esteja autenticado.
  if (!keycloak.authenticated) {
    await keycloak.login({
      redirectUri: window.location.origin + to.path
    })

    return false
  }

  // Identifica a rota que possui restrição de perfil.
  const rotaProtegida = [...to.matched]
    .reverse()
    .find(rota => rota.meta.roles)

  // Se não houver restrição de perfil, permite o acesso.
  if (!rotaProtegida) {
    return true
  }

  const rolesPermitidas = rotaProtegida.meta.roles

  // Verifica se o usuário possui a permissão necessária.
  if (possuiPermissao(rolesUsuario, rolesPermitidas)) {
    return true
  }

  // Redireciona para a página correspondente ao perfil.
  return obterRotaPorPerfil(rolesUsuario)
}

function iniciarLogin() {
  const redirectUri = new URL(window.location.origin)

  redirectUri.searchParams.set('apos-login', 'true')

  return keycloak.login({
    redirectUri: redirectUri.toString()
  })
}


export default boot(async ({ router }) => {
  try {
    // Guarda os parâmetros de retorno antes da inicialização.
    const parametros = new URLSearchParams(window.location.search)

    const aposLogin = parametros.get('apos-login') === 'true'
    const verificandoSessao =
      parametros.get('verificar-sessao') === 'true'

    const erroKeycloak = parametros.get('error')

    // Primeiro, inicializa o Keycloak e processa o retorno da autenticação.
    await keycloak.init({
      pkceMethod: 'S256',
      responseMode: 'query',
      checkLoginIframe: false
    })

    console.log('Keycloak inicializado!')
    console.log('Usuário autenticado:', keycloak.authenticated)
    console.log('Roles:', obterRolesUsuario())

    // Registra a proteção das rotas.
    router.beforeEach(controlarAcesso)

    // Retorno do botão Entrar, na página de cadastro.
    if (aposLogin) {
      window.history.replaceState(
        {},
        document.title,
        window.location.pathname
      )

      if (keycloak.authenticated) {
        await router.replace(obterRotaPorPerfil(obterRolesUsuario()))
      } else {
        await router.replace('/cadastro')
      }

      return
    }

    // Retorno do botão Acessar, na página inicial.
    if (verificandoSessao) {
      window.history.replaceState(
        {},
        document.title,
        window.location.pathname
      )

      if (erroKeycloak === 'login_required' || !keycloak.authenticated) {
        await router.replace('/cadastro')
      } else {
        await router.replace(obterRotaPorPerfil(obterRolesUsuario()))
      }

      return
    }

  } catch (error) {
    console.error('Falha ao inicializar o Keycloak:', error)
    throw error
  }
})


function verificarSessao() {
  const redirectUri = new URL(window.location.origin)

  redirectUri.searchParams.set('verificar-sessao', 'true')

  return keycloak.login({
    prompt: 'none',
    redirectUri: redirectUri.toString()
  })
}

export { keycloak, verificarSessao, iniciarLogin }
