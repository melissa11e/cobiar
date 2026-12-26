<template>
  <q-page class="owner-page q-pa-lg">
    <div class="row items-center justify-between q-mb-lg">
      <div>
        <div class="text-h4 text-weight-bold">Visão geral</div>
        <div class="text-subtitle2 text-grey-6">Acompanhe os resultados e a rotina do seu salão.</div>
      </div>
      <q-chip color="grey-2" text-color="dark" icon="store">
        Meu salão
      </q-chip>
    </div>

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

    <div class="q-mb-lg">
      <PainelDinamico :type="selectedPanel" :filter="activeFilter" />
    </div>

    <div class="row q-col-gutter-md">
      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="row items-center justify-between">
              <div class="text-subtitle1 text-weight-bold">Cancelamentos</div>
              <q-avatar rounded class="summary-icon"><q-icon name="event_busy" /></q-avatar>
            </div>
            <div class="text-h4 text-weight-bold q-mt-sm">6</div>
            <div class="text-caption text-grey-6">Cancelamentos registrados neste mês</div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="row items-center justify-between">
              <div class="text-subtitle1 text-weight-bold">Serviço mais pedido</div>
              <q-avatar rounded class="summary-icon"><q-icon name="content_cut" /></q-avatar>
            </div>
            <div class="text-h5 text-weight-bold q-mt-sm">Coloração</div>
            <div class="text-caption text-grey-6">32 solicitações neste mês</div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-md-4">
        <q-card flat bordered class="summary-card">
          <q-card-section>
            <div class="text-subtitle1 text-weight-bold">Desempenho dos funcionários</div>
            <div class="text-caption text-grey-6">Avaliações e resultados individuais</div>
            <div class="q-mt-md column q-gutter-md">
              <div v-for="employee in employees" :key="employee.name" class="employee-row">
                <div class="row items-center justify-between">
                  <div class="text-weight-medium">{{ employee.name }}</div>
                  <div class="row items-center no-wrap text-caption">
                    <q-icon name="star" color="amber-8" size="16px" />
                    <span class="q-ml-xs">{{ employee.rating.toFixed(1) }}/5</span>
                  </div>
                </div>
                <div class="text-caption text-grey-6 q-mt-xs">{{ employee.attendances }} atendimentos · {{ formatCurrency(employee.revenue) }}</div>
                <div class="row items-center q-gutter-xs q-mt-xs">
                  <q-linear-progress
                    class="col"
                    rounded
                    size="7px"
                    :value="employee.performance / 100"
                    color="brown-5"
                    track-color="grey-3"
                  />
                  <span class="text-caption text-grey-7">{{ employee.performance }}%</span>
                </div>
              </div>
            </div>
            <q-separator class="q-my-md" />
            <div class="text-caption text-grey-6">
              Estrelas = média das avaliações dos clientes. Desempenho = indicador ilustrativo baseado em atendimentos e faturamento.
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { computed, ref } from 'vue'
import CartaoIndicador from '../components/CartaoIndicador.vue'
import PainelDinamico from '../components/PainelDinamico.vue'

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
  if (selectedPanel.value === 'faturamento') return revenueFilter.value
  if (selectedPanel.value === 'clientes') return clientFilter.value
  return 'ano'
})

const employees = [
  { name: 'Ana Souza', rating: 4.9, attendances: 82, revenue: 12400, performance: 92 },
  { name: 'Beatriz Lima', rating: 4.7, attendances: 69, revenue: 10800, performance: 84 },
  { name: 'Carla Mendes', rating: 4.5, attendances: 58, revenue: 8900, performance: 73 }
]

function selectPanel (panel) {
  selectedPanel.value = panel
}

function formatCurrency (value) {
  return value.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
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
</style>
