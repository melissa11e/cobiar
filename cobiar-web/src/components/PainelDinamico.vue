<template>
  <q-card flat bordered class="dynamic-panel">
    <q-card-section class="row items-center justify-between">
      <div>
        <div class="text-h6 text-weight-bold">{{ panelTitle }}</div>
        <div class="text-caption text-grey-6">{{ panelDescription }}</div>
      </div>
      <q-badge color="grey-2" text-color="dark" class="q-pa-sm">
        {{ periodLabel }}
      </q-badge>
    </q-card-section>

    <q-separator />

    <q-card-section v-if="type === 'faturamento' || type === 'clientes'">
      <div class="row items-center justify-between q-mb-md">
        <div>
          <div class="text-caption text-grey-6">{{ chartSummaryLabel }}</div>
          <div class="text-h5 text-weight-bold">{{ chartSummary }}</div>
        </div>
        <q-icon name="show_chart" size="30px" color="brown-5" />
      </div>

      <div class="chart-wrap">
        <svg viewBox="0 0 720 230" role="img" :aria-label="panelTitle">
          <line
            v-for="line in 4"
            :key="line"
            x1="42"
            :y1="line * 43"
            x2="700"
            :y2="line * 43"
            stroke="#eee9df"
            stroke-width="1"
          />
          <polyline
            :points="chartPoints"
            fill="none"
            stroke="#9a8555"
            stroke-width="4"
            stroke-linecap="round"
            stroke-linejoin="round"
          />
          <circle
            v-for="(point, index) in chartCoordinates"
            :key="index"
            :cx="point.x"
            :cy="point.y"
            r="5"
            fill="#fff"
            stroke="#9a8555"
            stroke-width="3"
          />
          <text
            v-for="(label, index) in chartLabels"
            :key="label"
            :x="chartCoordinates[index].x"
            y="220"
            text-anchor="middle"
            fill="#81796d"
            font-size="12"
          >{{ label }}</text>
        </svg>
      </div>
      <div class="text-caption text-grey-6 q-mt-sm">
        Gráfico ilustrativo. Os valores serão carregados pela API posteriormente.
      </div>
    </q-card-section>

    <q-card-section v-else-if="type === 'aceite' || type === 'realizacao'">
      <div v-if="employeeGroups.length" class="column q-gutter-sm">
        <q-expansion-item
          v-for="employee in employeeGroups"
          :key="employee.name"
          expand-separator
          :label="employee.name"
          :caption="`${employee.items.length} ${type === 'aceite' ? 'solicitação(ões)' : 'serviço(s)'}`"
          :icon="'person'"
          header-class="employee-expansion"
        >
          <q-list separator>
            <q-item v-for="item in employee.items" :key="item.id">
              <q-item-section>
                <q-item-label>{{ item.client }}</q-item-label>
                <q-item-label caption>{{ item.service }} · {{ item.date }} às {{ item.time }}</q-item-label>
              </q-item-section>
              <q-item-section side>
                <q-badge :color="type === 'aceite' ? 'orange-2' : 'grey-3'" text-color="dark">
                  {{ type === 'aceite' ? 'Aguardando' : 'Pendente' }}
                </q-badge>
              </q-item-section>
            </q-item>
          </q-list>
        </q-expansion-item>
      </div>
      <div v-else class="empty-state">
        <q-icon name="task_alt" size="42px" color="grey-5" />
        <div class="text-subtitle2 q-mt-sm">Nenhum registro pendente</div>
      </div>
    </q-card-section>
  </q-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: { type: String, default: 'faturamento' },
  filter: { type: String, default: 'ano' }
})

const labelsByFilter = {
  dia: ['08h', '10h', '12h', '14h', '16h', '18h'],
  semana: ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'],
  mes: ['1ª sem.', '2ª sem.', '3ª sem.', '4ª sem.'],
  ano: ['Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun', 'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez']
}

const chartValues = computed(() => {
  const values = {
    faturamento: {
      dia: [120, 260, 180, 420, 360, 510],
      semana: [950, 1200, 870, 1450, 1680, 1320, 1840],
      mes: [4200, 5100, 4700, 6200],
      ano: [3200, 4100, 3800, 5200, 4900, 6100, 5800, 6700, 6200, 7100, 6900, 7600]
    },
    clientes: {
      dia: [2, 4, 3, 6, 5, 8],
      semana: [12, 16, 14, 19, 22, 18, 25],
      mes: [42, 51, 47, 62],
      ano: [42, 51, 47, 62, 73, 68, 75, 82, 79, 88, 91, 96]
    }
  }

  return values[props.type]?.[props.filter] || values[props.type]?.ano || []
})

const chartLabels = computed(() => labelsByFilter[props.filter] || labelsByFilter.ano)
const chartCoordinates = computed(() => {
  const values = chartValues.value
  if (!values.length) return []

  const max = Math.max(...values, 1)
  const min = Math.min(...values, 0)
  const range = max - min || 1
  const left = 42
  const right = 700
  const top = 18
  const bottom = 172

  return values.map((value, index) => ({
    x: values.length === 1 ? (left + right) / 2 : left + (index / (values.length - 1)) * (right - left),
    y: bottom - ((value - min) / range) * (bottom - top)
  }))
})
const chartPoints = computed(() => chartCoordinates.value.map(point => `${point.x},${point.y}`).join(' '))
const periodLabel = computed(() => ({ dia: 'Hoje', semana: 'Esta semana', mes: 'Este mês', ano: 'Ano' }[props.filter] || 'Ano'))
const panelTitle = computed(() => ({
  faturamento: 'Evolução do faturamento',
  clientes: 'Clientes atendidos',
  aceite: 'Agendamentos pendentes de aceite',
  realizacao: 'Serviços pendentes de realização'
}[props.type] || 'Detalhes'))
const panelDescription = computed(() => ({
  faturamento: 'Acompanhe os valores arrecadados pelo salão.',
  clientes: 'Acompanhe a quantidade de clientes atendidos.',
  aceite: 'Veja quais profissionais possuem solicitações aguardando confirmação.',
  realizacao: 'Veja os profissionais que possuem serviços a realizar.'
}[props.type] || ''))
const chartSummaryLabel = computed(() => props.type === 'faturamento' ? 'Total no período selecionado' : 'Total de clientes no período')
const chartSummary = computed(() => {
  const total = chartValues.value.reduce((sum, value) => sum + value, 0)
  return props.type === 'faturamento'
    ? total.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
    : total.toLocaleString('pt-BR')
})

const employeeGroups = computed(() => {
  const data = {
    aceite: [
      { name: 'Ana Souza', items: [
        { id: 1, client: 'Mariana Costa', service: 'Coloração', date: '01/12/2026', time: '09:00' },
        { id: 2, client: 'Julia Santos', service: 'Corte', date: '01/12/2026', time: '11:00' }
      ] },
      { name: 'Beatriz Lima', items: [
        { id: 3, client: 'Camila Rocha', service: 'Alisamento', date: '02/12/2026', time: '14:00' }
      ] }
    ],
    realizacao: [
      { name: 'Ana Souza', items: [
        { id: 4, client: 'Mariana Costa', service: 'Coloração', date: '01/12/2026', time: '09:00' },
        { id: 5, client: 'Julia Santos', service: 'Corte', date: '01/12/2026', time: '11:00' }
      ] },
      { name: 'Beatriz Lima', items: [
        { id: 6, client: 'Camila Rocha', service: 'Alisamento', date: '02/12/2026', time: '14:00' },
        { id: 7, client: 'Laura Mendes', service: 'Loiro dos Sonhos', date: '02/12/2026', time: '16:00' }
      ] }
    ]
  }
  return data[props.type] || []
})
</script>

<style scoped>
.dynamic-panel {
  border-color: #e9e3d9;
  border-radius: 16px;
  background: #fff;
  min-height: 300px;
}

.chart-wrap {
  width: 100%;
  overflow: hidden;
}

.chart-wrap svg {
  display: block;
  width: 100%;
  min-width: 480px;
}

.empty-state {
  min-height: 190px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #756f65;
}
</style>
