
<template>
  <q-page class="owner-page q-pa-lg">

    <!-- CABEÇALHO -->
    <div class="row items-center justify-between q-mb-lg">
      <div>
        <div class="text-h4 text-weight-bold">Visão geral</div>
        <div class="text-subtitle2 text-grey-6">
          Acompanhe os resultados e a rotina do seu salão.
        </div>
      </div>

      <!-- MENU DE SALÕES -->
      <q-btn-dropdown
        split
        color="grey-2"
        text-color="dark"
        unelevated
        rounded
        no-caps
        label="Meus salões"
        dropdown-icon="expand_more"
      >
        <q-list style="min-width: 240px">

          <q-item
            v-for="salao in saloes"
            :key="salao.cdSalao"
            clickable
            v-close-popup
            :active="salaoSelecionado?.cdSalao === salao.cdSalao"
            active-class="bg-yellow-2 text-dark"
            @click="selecionarSalao(salao)"
          >
            <q-item-section avatar>
              <q-icon name="storefront" />
            </q-item-section>

            <q-item-section>
              <q-item-label>{{ salao.nmSalao }}</q-item-label>
              <q-item-label caption>
                Código: {{ salao.cdSalao }}
              </q-item-label>
            </q-item-section>

            <q-item-section
              v-if="salaoSelecionado?.cdSalao === salao.cdSalao"
              side
            >
              <q-icon name="check" color="positive" />
            </q-item-section>
          </q-item>

          <q-separator />

          <q-item
            clickable
            v-close-popup
            @click="abrirDialogSalao"
          >
            <q-item-section avatar>
              <q-icon name="add_circle_outline" color="primary" />
            </q-item-section>

            <q-item-section>
              <q-item-label class="text-weight-medium">
                Adicionar salão
              </q-item-label>
            </q-item-section>
          </q-item>

        </q-list>
      </q-btn-dropdown>
    </div>

    <!-- INDICADORES -->
    <div class="row q-col-gutter-md q-mb-md">
      <div class="col-12 col-sm-6 col-xl-3">
        <CartaoIndicador
          id="faturamento"
          title="Faturamento"
          :value="revenueValues[revenueFilter]"
          icon="payments"
          :filters="periodFilters"
          :filter="revenueFilter"
          :active="selectedPanel === 'faturamento'"
          :currency="true"
          description="Receita de todos os profissionais"
          @select="selectPanel"
          @update:filter="revenueFilter = $event; selectPanel('faturamento')"
        />
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <CartaoIndicador
          id="clientes"
          title="Clientes atendidos"
          :value="clientValues[clientFilter]"
          icon="groups"
          :filters="periodFilters"
          :filter="clientFilter"
          :active="selectedPanel === 'clientes'"
          description="Clientes atendidos no período"
          @select="selectPanel"
          @update:filter="clientFilter = $event; selectPanel('clientes')"
        />
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <CartaoIndicador
          id="aceite"
          title="Pendentes de aceite"
          :value="4"
          icon="pending_actions"
          description="Solicitações aguardando confirmação"
          :active="selectedPanel === 'aceite'"
          @select="selectPanel"
        />
      </div>

      <div class="col-12 col-sm-6 col-xl-3">
        <CartaoIndicador
          id="realizacao"
          title="Pendentes de realização"
          :value="8"
          icon="event_available"
          description="Serviços ainda não realizados"
          :active="selectedPanel === 'realizacao'"
          @select="selectPanel"
        />
      </div>
    </div>

    <!-- PAINEL DINÂMICO -->
    <div class="q-mb-lg">
      <PainelDinamico :type="selectedPanel" :filter="activeFilter" />
    </div>

    <!-- RESUMO DO DASHBOARD -->
    <div class="row q-col-gutter-md">

      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="row items-center justify-between">
              <div class="text-subtitle1 text-weight-bold">Cancelamentos</div>
              <q-avatar rounded class="summary-icon">
                <q-icon name="event_busy" />
              </q-avatar>
            </div>
            <div class="text-h4 text-weight-bold q-mt-sm">6</div>
            <div class="text-caption text-grey-6">
              Cancelamentos registrados neste mês
            </div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="row items-center justify-between">
              <div class="text-subtitle1 text-weight-bold">
                Serviço mais pedido
              </div>
              <q-avatar rounded class="summary-icon">
                <q-icon name="content_cut" />
              </q-avatar>
            </div>
            <div class="text-h5 text-weight-bold q-mt-sm">Coloração</div>
            <div class="text-caption text-grey-6">
              32 solicitações neste mês
            </div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="text-subtitle1 text-weight-bold">
              Desempenho dos funcionários
            </div>
            <div class="text-caption text-grey-6">
              Avaliações e resultados individuais
            </div>

            <div class="q-mt-md column q-gutter-md">
              <div
                v-for="employee in employees"
                :key="employee.name"
                class="employee-row"
              >
                <div class="row items-center justify-between">
                  <div class="text-weight-medium">
                    {{ employee.name }}
                  </div>
                  <div class="row items-center no-wrap text-caption">
                    <q-icon name="star" color="amber-8" size="16px" />
                    <span class="q-ml-xs">
                      {{ employee.rating.toFixed(1) }}/5
                    </span>
                  </div>
                </div>

                <div class="text-caption text-grey-6 q-mt-xs">
                  {{ employee.attendances }} atendimentos ·
                  {{ formatCurrency(employee.revenue) }}
                </div>

                <div class="row items-center q-gutter-xs q-mt-xs">
                  <q-linear-progress
                    class="col"
                    rounded
                    size="7px"
                    :value="employee.performance / 100"
                    color="brown-5"
                    track-color="grey-3"
                  />
                  <span class="text-caption text-grey-7">
                    {{ employee.performance }}%
                  </span>
                </div>
              </div>
            </div>

            <q-separator class="q-my-md" />

            <div class="text-caption text-grey-6">
              Estrelas = média das avaliações dos clientes.
              Desempenho = indicador ilustrativo baseado em atendimentos
              e faturamento.
            </div>
          </q-card-section>
        </q-card>
      </div>

    </div>

    <!-- ÚNICO FORMULÁRIO DE CADASTRO -->
    <q-dialog v-model="dialogSalao">
      <q-card class="cadastro-salao-card">

        <q-card-section class="text-center q-pb-sm">
          <div class="text-h5 text-weight-bold titulo">
            Adicionar salão
          </div>

          <div class="text-subtitle2 texto-secundario q-mt-sm">
            Cadastre outro estabelecimento para administrar.
          </div>
        </q-card-section>

        <q-card-section>
          <q-form @submit.prevent="adicionarSalao">

            <!-- INFORMAÇÕES DO SALÃO -->
            <div class="campo-titulo">
              Informações do salão
            </div>

            <q-input
              v-model="novoSalao.nmSalao"
              outlined
              rounded
              label="Nome do salão *"
              placeholder="Ex.: Studio Beleza"
              class="q-mb-md"
              :rules="[regraObrigatoria]"
            >
              <template #prepend>
                <q-icon name="store" />
              </template>
            </q-input>

            <q-separator class="q-my-lg" />

            <!-- ENDEREÇO -->
            <div class="campo-titulo">
              Endereço
            </div>

            <q-input
              v-model="novoSalao.cep"
              outlined
              rounded
              label="CEP *"
              mask="#####-###"
              placeholder="00000-000"
              class="q-mb-md"
              :rules="[regraObrigatoria]"
            >
              <template #prepend>
                <q-icon name="location_on" />
              </template>
            </q-input>

            <q-input
              v-model="novoSalao.logradouro"
              outlined
              rounded
              label="Logradouro *"
              placeholder="Rua, avenida..."
              class="q-mb-md"
              :rules="[regraObrigatoria, regraSemNumeros]"
            />

            <div class="row q-col-gutter-md">
              <div class="col-5">
                <q-input
                  v-model="novoSalao.numero"
                  outlined
                  rounded
                  label="Número *"
                  class="q-mb-md"
                  :rules="[regraObrigatoria]"
                />
              </div>

              <div class="col-7">
                <q-input
                  v-model="novoSalao.complemento"
                  outlined
                  rounded
                  label="Complemento (opcional)"
                  class="q-mb-md"
                />
              </div>
            </div>

            <q-input
              v-model="novoSalao.bairro"
              outlined
              rounded
              label="Bairro *"
              class="q-mb-md"
              :rules="[regraObrigatoria]"
            />

            <q-input
              v-model="novoSalao.cidade"
              outlined
              rounded
              label="Cidade *"
              class="q-mb-md"
              :rules="[regraObrigatoria, regraSemNumeros]"
            />

            <q-select
              v-model="novoSalao.estado"
              outlined
              rounded
              label="Estado *"
              :options="estados"
              emit-value
              map-options
              class="q-mb-md"
              :rules="[regraObrigatoria]"
            />

            <!-- BOTÕES -->
            <div class="row q-gutter-sm q-mt-lg">
              <q-btn
                outline
                color="dark"
                label="Cancelar"
                class="col action-button"
                no-caps
                v-close-popup
              />

              <q-btn
                type="submit"
                color="warning"
                text-color="dark"
                unelevated
                class="col action-button"
                no-caps
                label="Cadastrar salão"
                icon-right="check"
                :loading="salvandoSalao"
              />
            </div>

          </q-form>
        </q-card-section>

      </q-card>
    </q-dialog>

  </q-page>
</template>


<script setup>
import { computed, onMounted, ref } from 'vue'
import { useQuasar } from 'quasar'
import CartaoIndicador from '../components/CartaoIndicador.vue'
import PainelDinamico from '../components/PainelDinamico.vue'
import { keycloak } from '../boot/keycloak.js'

const $q = useQuasar()
const dialogSalao = ref(false)
const salvandoSalao = ref(false)


const estados = [
  { label: 'Acre', value: 'AC' },
  { label: 'Alagoas', value: 'AL' },
  { label: 'Amapá', value: 'AP' },
  { label: 'Amazonas', value: 'AM' },
  { label: 'Bahia', value: 'BA' },
  { label: 'Ceará', value: 'CE' },
  { label: 'Distrito Federal', value: 'DF' },
  { label: 'Espírito Santo', value: 'ES' },
  { label: 'Goiás', value: 'GO' },
  { label: 'Maranhão', value: 'MA' },
  { label: 'Mato Grosso', value: 'MT' },
  { label: 'Mato Grosso do Sul', value: 'MS' },
  { label: 'Minas Gerais', value: 'MG' },
  { label: 'Pará', value: 'PA' },
  { label: 'Paraíba', value: 'PB' },
  { label: 'Paraná', value: 'PR' },
  { label: 'Pernambuco', value: 'PE' },
  { label: 'Piauí', value: 'PI' },
  { label: 'Rio de Janeiro', value: 'RJ' },
  { label: 'Rio Grande do Norte', value: 'RN' },
  { label: 'Rio Grande do Sul', value: 'RS' },
  { label: 'Rondônia', value: 'RO' },
  { label: 'Roraima', value: 'RR' },
  { label: 'Santa Catarina', value: 'SC' },
  { label: 'São Paulo', value: 'SP' },
  { label: 'Sergipe', value: 'SE' },
  { label: 'Tocantins', value: 'TO' }
]

const regraObrigatoria = valor =>
  (valor !== null && valor !== undefined && String(valor).trim() !== '') ||
  'Este campo é obrigatório.'

const regraSemNumeros = valor =>
  !/[0-9]/.test(String(valor || '')) ||
  'Este campo não pode conter números.'


// Salões carregados pela API.
const saloes = ref([])

const salaoSelecionado = ref(null)
const SALAO_ATIVO_STORAGE_KEY = 'cobiar.salaoAtivo'

const novoSalao = ref({
  nmSalao: '',
  cep: '',
  logradouro: '',
  numero: '',
  complemento: '',
  bairro: '',
  cidade: '',
  estado: ''
})

function selecionarSalao(salao) {
  if (!salao) return

  salaoSelecionado.value = salao
  localStorage.setItem(SALAO_ATIVO_STORAGE_KEY, salao.cdSalao)
}

async function carregarSaloes() {
  try {
    await keycloak.updateToken(30)
    const resposta = await fetch('http://localhost:8082/api/me/saloes', {
      headers: {
        Authorization: `Bearer ${keycloak.token}`
      }
    })

    if (!resposta.ok) {
      const erro = await resposta.json().catch(() => ({}))
      throw new Error(erro.detail || erro.message || erro.erro || `Erro HTTP: ${resposta.status}`)
    }

    saloes.value = await resposta.json()
    const cdSalaoSalvo = localStorage.getItem(SALAO_ATIVO_STORAGE_KEY)
    salaoSelecionado.value = saloes.value.find(
      salao => salao.cdSalao === cdSalaoSalvo
    ) || saloes.value[0] || null

    if (salaoSelecionado.value) {
      localStorage.setItem(SALAO_ATIVO_STORAGE_KEY, salaoSelecionado.value.cdSalao)
    } else {
      localStorage.removeItem(SALAO_ATIVO_STORAGE_KEY)
    }
  } catch (error) {
    console.error('Erro ao carregar salões:', error)
    $q.notify({
      type: 'negative',
      message: error.message || 'Não foi possível carregar seus salões.'
    })
  }
}

function abrirDialogSalao() {
  novoSalao.value = {
    nmSalao: '',
    cep: '',
    logradouro: '',
    numero: '',
    complemento: '',
    bairro: '',
    cidade: '',
    estado: ''
  }

  dialogSalao.value = true
}

async function adicionarSalao() {
  const dados = {
    ...novoSalao.value,
    nmSalao: novoSalao.value.nmSalao.trim(),
    estado: novoSalao.value.estado.trim().toUpperCase()
  }

  if (!dados.nmSalao) return

  salvandoSalao.value = true

  try {
    await keycloak.updateToken(30)
    const resposta = await fetch('http://localhost:8082/api/me/saloes', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${keycloak.token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(dados)
    })

    if (!resposta.ok) {
      const erro = await resposta.json().catch(() => ({}))
      throw new Error(erro.detail || erro.message || erro.erro || `Erro HTTP: ${resposta.status}`)
    }

    const salao = await resposta.json()
    saloes.value.push(salao)
    salaoSelecionado.value = salao
    localStorage.setItem(SALAO_ATIVO_STORAGE_KEY, salao.cdSalao)
    dialogSalao.value = false
    $q.notify({ type: 'positive', message: 'Salão cadastrado com sucesso.' })
  } catch (error) {
    console.error('Erro ao cadastrar salão:', error)
    $q.notify({
      type: 'negative',
      message: error.message || 'Não foi possível cadastrar o salão.'
    })
  } finally {
    salvandoSalao.value = false
  }
}

onMounted(carregarSaloes)

// ==========================================
// DASHBOARD
// ==========================================

const periodFilters = [
  { label: 'Dia', value: 'dia' },
  { label: 'Semana', value: 'semana' },
  { label: 'Mês', value: 'mes' },
  { label: 'Ano', value: 'ano' }
]

const selectedPanel = ref('faturamento')
const revenueFilter = ref('ano')
const clientFilter = ref('ano')

const revenueValues = {
  dia: 1250,
  semana: 6800,
  mes: 24500,
  ano: 48500
}

const clientValues = {
  dia: 12,
  semana: 74,
  mes: 286,
  ano: 386
}

const activeFilter = computed(() => {
  if (selectedPanel.value === 'faturamento') {
    return revenueFilter.value
  }

  if (selectedPanel.value === 'clientes') {
    return clientFilter.value
  }

  return 'ano'
})

const employees = [
  {
    name: 'Ana Souza',
    rating: 4.9,
    attendances: 82,
    revenue: 12400,
    performance: 92
  },
  {
    name: 'Beatriz Lima',
    rating: 4.7,
    attendances: 69,
    revenue: 10800,
    performance: 84
  },
  {
    name: 'Carla Mendes',
    rating: 4.5,
    attendances: 58,
    revenue: 8900,
    performance: 73
  }
]

function selectPanel(panel) {
  selectedPanel.value = panel
}

function formatCurrency(value) {
  return value.toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
}

</script>


<style scoped>
.owner-page {
  background: #f5f2eb;
  color: #292724;
}

.summary-card {
  height: 100%;
  border-color: #e9e3d9;
  border-radius: 16px;
  background: #fff;
}

.summary-icon {
  background: #f0efcf;
  color: #514637;
}

.employee-row + .employee-row {
  padding-top: 12px;
  border-top: 1px solid #eee9df;
}

@media (max-width: 599px) {
  .owner-page {
    padding: 16px;
  }
}

.cadastro-salao-card {
  width: 100%;
  max-width: 500px;
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 8px 35px rgba(49, 41, 24, 0.08);
}

.titulo {
  color: #25231f;
}

.texto-secundario {
  color: #817c72;
}

.campo-titulo {
  color: #33302a;
  font-weight: 700;
  font-size: 15px;
  margin-bottom: 14px;
}

.action-button {
  min-height: 42px;
  border-radius: 10px;
}
</style>
