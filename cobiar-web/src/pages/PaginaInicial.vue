
<template>
  <div class="landing-page">

    <!-- MENU FIXO -->
    <header class="topo">
      <div class="logo">
        <span class="logo-nome">Cobiar</span>
        <small>Conectando beleza e bem-estar</small>
      </div>

      <nav class="menu">
        <a
          href="#inicio"
          :class="{ ativo: secaoAtiva === 'inicio' }"
          @click.prevent="irPara('inicio')"
        >
          Início
        </a>

        <a
          href="#sobre"
          :class="{ ativo: secaoAtiva === 'sobre' }"
          @click.prevent="irPara('sobre')"
        >
          Sobre nós
        </a>

        <a
          href="#servicos"
          :class="{ ativo: secaoAtiva === 'servicos' }"
          @click.prevent="irPara('servicos')"
        >
          Serviços
        </a>
      </nav>

      <q-btn
        unelevated
        rounded
        label="Acessar"
        icon="login"
        class="botao-entrar"
        @click="irParaAcesso"
      />
    </header>

    <main>
      <!-- INÍCIO -->
      <section id="inicio" class="secao inicio">
        <div class="inicio-texto">
          <span class="subtitulo">BEM-VINDO AO COBIAR</span>

          <h1>
            Beleza, praticidade e conexão em um só lugar.
          </h1>

          <p>
            O Cobiar é a ponte que conecta clientes a prestadores
            de serviços de beleza, por meio de uma plataforma
            de agendamento e gerenciamento de atendimentos.
          </p>

          <q-btn
            unelevated
            rounded
            label="Conheça a plataforma"
            icon-right="arrow_downward"
            class="botao-principal"
            @click="irPara('sobre')"
          />
        </div>

        <!-- IMAGEM PRINCIPAL -->
        <div class="imagem inicio-imagem">
          <img :src="inicioSalao" alt="Salão de beleza" />
        </div>
      </section>

      <!-- SOBRE NÓS -->
      <section id="sobre" class="secao sobre">
        <div class="imagem sobre-imagem">
          <img :src="telaCliente" alt="Ambiente de beleza e atendimento profissional" />
        </div>

        <div class="sobre-texto">
          <span class="subtitulo">SOBRE O COBIAR</span>

          <h2>Uma plataforma que conecta pessoas.</h2>

          <p>
            Mais do que uma agenda, o Cobiar é uma ponte entre
            clientes e profissionais do universo da beleza.
          </p>

          <p>
            Nossa plataforma integra administradores de salões,
            cabeleireiros e clientes em um só ambiente, oferecendo
            ferramentas para organizar atendimentos, facilitar
            agendamentos e melhorar a experiência de todos.
          </p>
        </div>

        <!-- PERFIS ATENDIDOS -->
        <div class="perfis">
          <article class="perfil-card">
            <q-icon name="storefront" size="32px" />
            <h3>Donos e administradores</h3>
            <p>
              Cadastre seu negócio, gerencie sua equipe,
              organize os serviços e acompanhe relatórios
              de faturamento e desempenho.
            </p>
          </article>

          <article class="perfil-card">
            <q-icon name="content_cut" size="32px" />
            <h3>Cabeleireiros</h3>
            <p>
              Organize sua agenda, acompanhe solicitações
              e aceite ou recuse atendimentos.
            </p>
          </article>

          <article class="perfil-card">
            <q-icon name="person" size="32px" />
            <h3>Clientes</h3>
            <p>
              Explore os salões cadastrados, conheça os serviços,
              escolha seus profissionais favoritos e agende
              seus horários.
            </p>
          </article>
        </div>
      </section>

      <!-- SERVIÇOS -->
      <section id="servicos" class="secao servicos">
        <div class="titulo-secao">
          <span class="subtitulo">O QUE OFERECEMOS</span>
          <h2>Recursos para cada necessidade.</h2>
          <p>
            Uma plataforma pensada para facilitar a rotina
            de todos os envolvidos.
          </p>
        </div>

        <div class="servicos-lista">
          <article class="servico-card">
            <div class="servico-imagem">
              <img :src="agendamento" alt="Agendamento de atendimentos" />
            </div>
            <h3>Agendamento</h3>
            <p>
              Escolha serviços, profissionais e horários
              de forma simples.
            </p>
          </article>

          <article class="servico-card">
            <div class="servico-imagem">
              <img :src="gerenciamento" alt="Gerenciamento de salão" />
            </div>
            <h3>Gerenciamento</h3>
            <p>
              Organize profissionais, serviços e atendimentos
              em um só lugar.
            </p>
          </article>

          <article class="servico-card">
            <div class="servico-imagem">
              <img :src="relatorio" alt="Relatórios de desempenho"/>
            </div>
            <h3>Relatórios</h3>
            <p>
              Acompanhe informações de faturamento e desempenho
              do empreendimento.
            </p>
          </article>
        </div>
      </section>

      <!-- COMO FUNCIONA -->
      <section class="como-funciona">
        <div>
          <span class="subtitulo">SIMPLES E PRÁTICO</span>
          <h2>Agendar ficou ainda mais fácil.</h2>
          <p>
            Encontre o profissional ideal e organize seu
            próximo atendimento em poucos passos.
          </p>
        </div>

        <div class="etapas">
          <div class="etapa">
            <q-icon name="login" size="32px" />
            <strong>1. Entre na plataforma</strong>
            <span>Acesse sua conta.</span>
          </div>

          <q-icon name="arrow_forward" class="seta" />

          <div class="etapa">
            <q-icon name="calendar_month" size="32px" />
            <strong>2. Escolha o serviço</strong>
            <span>Selecione o salão, profissional e horário.</span>
          </div>

          <q-icon name="arrow_forward" class="seta" />

          <div class="etapa">
            <q-icon name="check_circle" size="32px" />
            <strong>3. Confirme o agendamento</strong>
            <span>Acompanhe seu atendimento.</span>
          </div>
        </div>
      </section>
    </main>

    <!-- RODAPÉ -->
    <footer class="rodape">
      <div>
        <h2>Cobiar</h2>
        <small>Conectando beleza e bem-estar</small>
      </div>

      <div>
        <strong>Contato</strong>
        <p>contato@cobiar.com.br</p>
      </div>

      <div>
        <strong>Explore</strong>
        <p>Início · Sobre nós · Serviços</p>
      </div>

      <small>© 2026 Cobiar. Todos os direitos reservados.</small>
    </footer>

  </div>
</template>

<script setup>

import { ref, onMounted, onBeforeUnmount } from 'vue'
import inicioSalao from '../assets/inicioSalao.png'
import telaCliente from '../assets/TelaCliente.png'
import agendamento from '../assets/agendamento.png'
import gerenciamento from '../assets/gerenciamento.png'
import relatorio from '../assets/relatorio.png'
import { keycloak, verificarSessao } from '../boot/keycloak.js'

const secaoAtiva = ref('inicio')
let observador = null

function irPara(id) {
  document.getElementById(id)?.scrollIntoView({
    behavior: 'smooth',
    block: 'start'
  })
}

async function irParaAcesso() {
  try {
    await verificarSessao()
  } catch (error) {
    console.error('Erro ao verificar sessão:', error)
  }
}

onMounted(() => {
  console.log('Sessão ativa:', keycloak.authenticated)

  const secoes = document.querySelectorAll('#inicio, #sobre, #servicos')

  observador = new IntersectionObserver(
    (entradas) => {
      const visiveis = entradas
        .filter((entrada) => entrada.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)

      if (visiveis.length > 0) {
        secaoAtiva.value = visiveis[0].target.id
      }
    },
    {
      rootMargin: '-100px 0px -45% 0px',
      threshold: [0, 0.2, 0.5, 0.8]
    }
  )

  secoes.forEach((secao) => observador.observe(secao))
})

onBeforeUnmount(() => {
  observador?.disconnect()
})

</script>

<style scoped>
.landing-page {
  --marrom: #482819;
  --dourado: #c58a35;
  --bege: #f8eee2;
  --creme: #fffaf4;
  color: var(--marrom);
  background: var(--creme);
}

/* MENU FIXO */
.topo {
  height: 76px;
  width: 100%;
  position: fixed;
  top: 0;
  left: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 5%;
  background: rgba(255, 250, 244, 0.96);
  box-shadow: 0 2px 12px rgba(72, 40, 25, 0.10);
  backdrop-filter: blur(10px);
}

.logo {
  display: flex;
  flex-direction: column;
}

.logo-nome {
  font-family: Georgia, serif;
  font-size: 32px;
  font-weight: bold;
}

.logo small {
  font-size: 11px;
}

.menu {
  display: flex;
  gap: 35px;
}

.menu a {
  color: var(--marrom);
  text-decoration: none;
  padding: 10px 4px;
  border-bottom: 3px solid transparent;
  transition: 0.2s;
}

.menu a:hover,
.menu a.ativo {
  color: var(--dourado);
  border-bottom-color: var(--dourado);
}

.botao-entrar {
  background: var(--marrom);
  color: white;
  padding: 0 22px;
}

/* SEÇÕES */
.secao {
  padding: 110px 7% 65px;
  scroll-margin-top: 75px;
}

.inicio {
  min-height: 620px;
  padding-top: 150px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  align-items: center;
  gap: 45px;
  background: var(--bege);
}

.inicio h1 {
  font-family: Georgia, serif;
  font-size: clamp(36px, 4vw, 58px);
  line-height: 1.1;
  margin: 14px 0 22px;
}

.inicio p,
.sobre p,
.servicos p,
.como-funciona p {
  font-size: 16px;
  line-height: 1.7;
}

.subtitulo {
  color: var(--dourado);
  font-size: 13px;
  font-weight: bold;
  letter-spacing: 2px;
}

.botao-principal {
  margin-top: 18px;
  background: var(--dourado);
  color: white;
  padding: 10px 24px;
}

/* IMAGENS */
.imagem {
  width: 100%;
  overflow: hidden;
  border-radius: 22px;
  background: #ead8c5;
}

.imagem img,
.servico-imagem img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.inicio-imagem {
  height: 390px;
}

.sobre-imagem {
  height: 320px;
}

/* SOBRE */
.sobre {
  display: grid;
  grid-template-columns: 1fr 1fr;
  align-items: center;
  gap: 35px;
}

.sobre h2,
.titulo-secao h2,
.como-funciona h2 {
  font-family: Georgia, serif;
  font-size: 36px;
  margin: 12px 0;
}

.perfis {
  grid-column: 1 / -1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
  margin-top: 15px;
}

.perfil-card {
  background: var(--bege);
  padding: 28px 22px;
  border-radius: 18px;
  text-align: center;
}

.perfil-card .q-icon {
  color: var(--dourado);
}

.perfil-card h3 {
  font-size: 18px;
}

.perfil-card p {
  font-size: 14px;
  margin-bottom: 0;
}

/* SERVIÇOS */
.servicos {
  background: #f9f0e7;
}

.titulo-secao {
  text-align: center;
  margin-bottom: 35px;
}

.servicos-lista {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.servico-card {
  background: var(--creme);
  border-radius: 18px;
  overflow: hidden;
  padding-bottom: 18px;
}

.servico-imagem {
  height: 190px;
  overflow: hidden;
}

.servico-card h3,
.servico-card p {
  margin-left: 18px;
  margin-right: 18px;
}

.servico-card h3 {
  margin-top: 18px;
}

/* COMO FUNCIONA */
.como-funciona {
  margin: 65px 7%;
  padding: 40px;
  border-radius: 24px;
  background: var(--bege);
}

.etapas {
  display: flex;
  justify-content: space-around;
  align-items: center;
  gap: 20px;
  margin-top: 35px;
}

.etapa {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 10px;
  max-width: 220px;
}

.etapa .q-icon {
  color: var(--dourado);
}

.etapa span {
  font-size: 13px;
}

.seta {
  color: var(--dourado);
}

/* RODAPÉ */
.rodape {
  background: var(--marrom);
  color: white;
  padding: 45px 7%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 25px;
}

.rodape h2 {
  font-family: Georgia, serif;
  font-size: 36px;
  margin: 0;
}

.rodape p,
.rodape small {
  font-size: 12px;
}

/* RESPONSIVIDADE */
@media (max-width: 750px) {
  .topo {
    height: auto;
    min-height: 70px;
    padding: 12px 4%;
    flex-wrap: wrap;
    gap: 12px;
  }

  .logo-nome {
    font-size: 25px;
  }

  .menu {
    order: 3;
    width: 100%;
    justify-content: center;
    gap: 22px;
  }

  .menu a {
    font-size: 13px;
  }

  .secao {
    padding: 110px 6% 45px;
  }

  .inicio,
  .sobre {
    grid-template-columns: 1fr;
  }

  .inicio {
    padding-top: 155px;
  }

  .inicio-imagem {
    height: 270px;
  }

  .sobre-imagem {
    height: 250px;
  }

  .perfis,
  .servicos-lista {
    grid-template-columns: 1fr;
  }

  .etapas {
    flex-direction: column;
  }

  .seta {
    transform: rotate(90deg);
  }

  .rodape {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
