<template>
  <q-page class="staff-home">
    <div class="page-heading">
      <div>
        <div class="eyebrow">ÁREA DO FUNCIONÁRIO</div>
        <h1 class="page-title">Olá! Vamos organizar seu dia?</h1>
        <p class="page-subtitle">Acompanhe seus atendimentos e solicitações do salão.</p>
      </div>
    </div>

    <div class="dashboard-grid">
      <q-card flat class="dashboard-panel">
        <q-card-section class="panel-header">
          <div>
            <div class="panel-title">Minha agenda</div>
            <div class="panel-subtitle">Selecione um dia para consultar os atendimentos.</div>
          </div>
          <div class="month-navigation">
            <q-btn flat round dense icon="chevron_left" aria-label="Mês anterior" @click="changeMonth(-1)" />
            <span class="month-label">{{ monthLabel }}</span>
            <q-btn flat round dense icon="chevron_right" aria-label="Próximo mês" @click="changeMonth(1)" />
          </div>
        </q-card-section>

        <q-card-section class="calendar-section">
          <div class="calendar-grid calendar-weekdays">
            <div v-for="weekday in weekdays" :key="weekday" class="weekday">{{ weekday }}</div>
          </div>
          <div class="calendar-grid calendar-days">
            <button
              v-for="(day, index) in calendarDays"
              :key="day.key || `empty-${index}`"
              type="button"
              class="calendar-day"
              :class="{
                'calendar-day--empty': !day.date,
                'calendar-day--selected': day.date === selectedDate,
                'calendar-day--today': day.date === todayKey
              }"
              :disabled="!day.date"
              @click="selectDate(day.date)"
            >
              <span class="day-number">{{ day.number }}</span>
              <span v-if="day.hasEvents" class="day-indicators">
                <i v-for="color in day.eventColors" :key="color" class="event-dot" :style="{ backgroundColor: color }" />
              </span>
              <q-tooltip v-if="day.hasEvents" class="appointment-tooltip">
                {{ day.eventCount }} atendimento(s) — selecione para consultar
              </q-tooltip>
            </button>
          </div>
          <div class="calendar-legend">
            <span><i class="legend-dot legend-dot--appointment" /> Confirmado</span>
            <span><i class="legend-dot legend-dot--pending" /> Pendente</span>
            <span><i class="legend-dot legend-dot--canceled" /> Cancelado</span>
          </div>
        </q-card-section>

        <q-separator class="panel-separator" />

        <q-card-section class="day-appointments">
          <div class="day-heading">
            <div>
              <div class="panel-title">{{ selectedDateLabel }}</div>
              <div class="panel-subtitle">
                {{ selectedAppointments.length }}
                {{ selectedAppointments.length === 1 ? 'atendimento' : 'atendimentos' }}
              </div>
            </div>
            <q-badge color="warning" text-color="dark">Dia selecionado</q-badge>
          </div>

          <div v-if="selectedAppointments.length" class="appointment-list">
            <div v-for="appointment in selectedAppointments" :key="appointment.id" class="appointment-item">
              <div class="appointment-time"><q-icon name="schedule" size="16px" />{{ appointment.time }}</div>
              <div class="appointment-information">
                <div class="appointment-service">{{ appointment.service }}</div>
                <div class="appointment-client">Cliente: {{ appointment.client }}</div>
              </div>
              <q-badge :color="statusColor(appointment.status)" :text-color="appointment.status === 'Pendente' ? 'dark' : 'white'">
                {{ appointment.status }}
              </q-badge>
              <q-tooltip class="appointment-tooltip">Exibir mais detalhes</q-tooltip>
            </div>
          </div>
          <div v-else class="empty-day">
            <q-icon name="event_available" size="28px" />
            <div class="empty-title">Nenhum atendimento neste dia</div>
            <div class="empty-description">Se houver um novo agendamento, ele aparecerá aqui.</div>
          </div>
        </q-card-section>
      </q-card>

      <q-card flat class="dashboard-panel control-panel">
        <q-card-section class="panel-header">
          <div>
            <div class="panel-title">Controle</div>
            <div class="panel-subtitle">Gerencie as solicitações dos clientes.</div>
          </div>
          <q-icon name="tune" size="21px" class="header-icon" />
        </q-card-section>

        <q-card-section class="control-content">
          <section class="control-section">
            <div class="control-section-heading">
              <div class="section-title"><i class="status-indicator status-indicator--pending" />Solicitações pendentes</div>
              <q-badge color="warning" text-color="dark">{{ pendingAppointments.length }}</q-badge>
            </div>

            <div v-if="pendingAppointments.length" class="control-list">
              <div v-for="appointment in pendingAppointments" :key="appointment.id" class="control-item">
                <div class="control-item-top">
                  <div>
                    <div class="control-service">{{ appointment.service }}</div>
                    <div class="control-client">{{ appointment.client }}</div>
                  </div>
                  <q-icon name="schedule" size="16px" class="muted-icon" />
                </div>
                <div class="control-date">{{ formatShortDate(appointment.date) }} às {{ appointment.time }}</div>
                <div class="control-actions">
                  <q-btn unelevated no-caps size="sm" label="Aceitar" class="accept-button" @click="acceptAppointment(appointment.id)" />
                  <q-btn flat no-caps size="sm" label="Recusar" class="decline-button" @click="rejectAppointment(appointment.id)" />
                </div>
              </div>
            </div>
            <div v-else class="empty-control">
              <q-icon name="check_circle_outline" size="22px" />
              <span>Não há solicitações pendentes.</span>
            </div>
          </section>

          <q-separator class="control-divider" />

          <section class="control-section">
            <div class="control-section-heading">
              <div class="section-title"><i class="status-indicator status-indicator--canceled" />Agendamentos cancelados</div>
              <q-badge color="grey-4" text-color="dark">{{ canceledAppointments.length }}</q-badge>
            </div>

            <div v-if="canceledAppointments.length" class="control-list">
              <div v-for="appointment in canceledAppointments" :key="appointment.id" class="control-item canceled-item">
                <div class="control-item-top">
                  <div>
                    <div class="control-service">{{ appointment.service }}</div>
                    <div class="control-client">{{ appointment.client }}</div>
                  </div>
                  <q-icon name="event_busy" size="16px" class="muted-icon" />
                </div>
                <div class="control-date">{{ formatShortDate(appointment.date) }} às {{ appointment.time }}</div>
                <div class="cancel-reason">{{ appointment.reason || 'Cancelamento solicitado.' }}</div>
                <div class="control-actions control-actions--end">
                  <q-btn flat no-caps size="sm" label="Dispensar da lista" class="decline-button" @click="dismissCancellation(appointment.id)" />
                </div>
              </div>
            </div>
            <div v-else class="empty-control">
              <q-icon name="event_available" size="22px" />
              <span>Não há cancelamentos recentes.</span>
            </div>
          </section>
        </q-card-section>
      </q-card>
    </div>
  </q-page>
</template>

<script setup>
import { computed, ref } from 'vue'

const weekdays = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom']
const today = new Date()
const todayKey = toDateKey(today)
const displayedMonth = ref(new Date(today.getFullYear(), today.getMonth(), 1))
const selectedDate = ref(toDateKey(addDays(today, 1)))
const appointments = ref(createExampleAppointments())

const pendingAppointments = computed(() =>
  appointments.value.filter(item => item.status === 'Pendente')
)

const canceledAppointments = computed(() =>
  appointments.value.filter(item => item.status === 'Cancelado')
)

const selectedAppointments = computed(() =>
  appointments.value
    .filter(item => item.date === selectedDate.value && item.status !== 'Cancelado')
    .sort((a, b) => a.time.localeCompare(b.time))
)

const monthLabel = computed(() =>
  displayedMonth.value.toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' })
)

const selectedDateLabel = computed(() =>
  parseDateKey(selectedDate.value).toLocaleDateString('pt-BR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long'
  })
)

const calendarDays = computed(() => {
  const year = displayedMonth.value.getFullYear()
  const month = displayedMonth.value.getMonth()
  const firstDayOffset = (new Date(year, month, 1).getDay() + 6) % 7
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const days = Array.from({ length: firstDayOffset }, () => ({
    date: null, number: '', hasEvents: false, eventColors: [], eventCount: 0
  }))

  for (let number = 1; number <= daysInMonth; number += 1) {
    const date = toDateKey(new Date(year, month, number))
    const dayAppointments = appointments.value.filter(item => item.date === date)
    days.push({
      key: date,
      date,
      number,
      hasEvents: dayAppointments.length > 0,
      eventCount: dayAppointments.length,
      eventColors: [...new Set(dayAppointments.map(item => statusDotColor(item.status)))]
    })
  }
  return days
})

function createExampleAppointments () {
  // Dados demonstrativos. Posteriormente, substitua esta lista pelos dados da API.
  const tomorrow = addDays(today, 1)
  const dayAfterTomorrow = addDays(today, 2)
  const inFourDays = addDays(today, 4)
  const inFiveDays = addDays(today, 5)

  return [
    { id: 1, date: toDateKey(tomorrow), time: '09:00', service: 'Coloração', client: 'Ana Souza', status: 'Confirmado' },
    { id: 2, date: toDateKey(tomorrow), time: '14:00', service: 'Corte', client: 'Julia Santos', status: 'Confirmado' },
    { id: 3, date: toDateKey(dayAfterTomorrow), time: '10:30', service: 'Alisamento', client: 'Mariana Lima', status: 'Pendente' },
    { id: 4, date: toDateKey(inFourDays), time: '11:00', service: 'Loiro dos Sonhos', client: 'Beatriz Costa', status: 'Pendente' },
    { id: 5, date: toDateKey(inFiveDays), time: '15:00', service: 'Corte', client: 'Camila Rocha', status: 'Cancelado', reason: 'Cancelado pelo cliente' }
  ]
}

function toDateKey (date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function parseDateKey (key) {
  const [year, month, day] = key.split('-').map(Number)
  return new Date(year, month - 1, day)
}

function addDays (date, amount) {
  const result = new Date(date)
  result.setDate(result.getDate() + amount)
  return result
}

function changeMonth (amount) {
  displayedMonth.value = new Date(
    displayedMonth.value.getFullYear(),
    displayedMonth.value.getMonth() + amount,
    1
  )
  selectedDate.value = toDateKey(displayedMonth.value)
}

function selectDate (date) {
  if (date) selectedDate.value = date
}

function formatShortDate (key) {
  return parseDateKey(key).toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' })
}

function statusColor (status) {
  if (status === 'Pendente') return 'warning'
  if (status === 'Confirmado') return 'positive'
  return 'grey-6'
}

function statusDotColor (status) {
  if (status === 'Pendente') return '#D6A94A'
  if (status === 'Cancelado') return '#B7B1A8'
  return '#7B8D73'
}

function acceptAppointment (id) {
  const appointment = appointments.value.find(item => item.id === id)
  if (appointment) appointment.status = 'Confirmado'
}

function rejectAppointment (id) {
  const appointment = appointments.value.find(item => item.id === id)
  if (appointment) {
    appointment.status = 'Cancelado'
    appointment.reason = 'Solicitação recusada pelo funcionário'
  }
}

function dismissCancellation (id) {
  // Remove apenas da lista demonstrativa da tela; não representa exclusão no banco.
  appointments.value = appointments.value.filter(item => item.id !== id)
}
</script>

<style scoped>
.staff-home {
  min-height: calc(100vh - 64px);
  padding: 30px;
  background: #f5f2eb;
  color: #292724;
}

.page-heading { margin-bottom: 24px; }
.eyebrow {
  margin-bottom: 7px;
  color: #99938a;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 1.2px;
}
.page-title {
  margin: 0;
  color: #292724;
  font-size: 25px;
  font-weight: 700;
  letter-spacing: -0.7px;
}
.page-subtitle { margin: 6px 0 0; color: #817b72; font-size: 13px; }

.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(300px, 1fr);
  align-items: start;
  gap: 20px;
}
.dashboard-panel {
  overflow: hidden;
  border: 1px solid #e8e4dc;
  border-radius: 15px;
  background: #fff;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 21px 22px 16px;
}
.panel-title { color: #292724; font-size: 14px; font-weight: 700; }
.panel-subtitle { margin-top: 4px; color: #99938a; font-size: 11px; }
.month-navigation { display: flex; align-items: center; gap: 5px; color: #625d55; }
.month-label {
  min-width: 125px;
  color: #292724;
  font-size: 12px;
  font-weight: 700;
  text-align: center;
  text-transform: capitalize;
}
.calendar-section { padding: 8px 22px 18px; }
.calendar-grid { display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 5px; }
.calendar-weekdays { margin-bottom: 8px; }
.weekday { padding: 7px 0; color: #99938a; font-size: 10px; font-weight: 700; text-align: center; }
.calendar-day {
  display: flex;
  min-height: 48px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5px;
  border: 1px solid transparent;
  border-radius: 9px;
  background: #f8f6f1;
  color: #393630;
  cursor: pointer;
  transition: background 160ms ease, border-color 160ms ease;
}
.calendar-day:not(.calendar-day--empty):hover { border-color: #e4dfc8; background: #f5f3d9; }
.calendar-day--empty { visibility: hidden; cursor: default; }
.calendar-day--selected { border-color: #e6e29b; background: #eeedc7; color: #292724; font-weight: 700; }
.calendar-day--today:not(.calendar-day--selected) { border-color: #b7b1a8; }
.day-number { font-size: 11px; line-height: 1; }
.day-indicators { display: flex; min-height: 5px; align-items: center; gap: 3px; }
.event-dot, .legend-dot { display: inline-block; width: 5px; height: 5px; border-radius: 50%; }
.calendar-legend { display: flex; flex-wrap: wrap; gap: 14px; margin-top: 15px; color: #817b72; font-size: 10px; }
.calendar-legend span { display: inline-flex; align-items: center; gap: 5px; }
.legend-dot { width: 7px; height: 7px; }
.legend-dot--appointment { background: #7b8d73; }
.legend-dot--pending { background: #d6a94a; }
.legend-dot--canceled { background: #b7b1a8; }
.panel-separator, .control-divider { background: #eee9df; }
.day-appointments { padding: 18px 22px 22px; }
.day-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 13px; }
.appointment-list { display: flex; flex-direction: column; gap: 9px; }
.appointment-item {
  display: grid;
  grid-template-columns: 82px minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid #eee9df;
  border-radius: 10px;
  background: #faf9f6;
  transition: border-color 160ms ease, background 160ms ease;
}
.appointment-item:hover { border-color: #e4dfc8; background: #f8f6ef; }
.appointment-time { display: flex; align-items: center; gap: 6px; color: #625d55; font-size: 11px; font-weight: 600; }
.appointment-information { min-width: 0; }
.appointment-service { color: #393630; font-size: 12px; font-weight: 700; }
.appointment-client { margin-top: 3px; color: #99938a; font-size: 10px; }
.empty-day { display: flex; min-height: 130px; flex-direction: column; align-items: center; justify-content: center; color: #a39d93; text-align: center; }
.empty-title { margin-top: 8px; color: #625d55; font-size: 12px; font-weight: 600; }
.empty-description { margin-top: 4px; font-size: 10px; }

.control-content { padding: 4px 20px 20px; }
.control-section { padding: 10px 0 16px; }
.control-section-heading { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 12px; }
.section-title { display: flex; align-items: center; gap: 8px; color: #393630; font-size: 12px; font-weight: 700; }
.status-indicator { width: 8px; height: 8px; border-radius: 50%; }
.status-indicator--pending { background: #d6a94a; }
.status-indicator--canceled { background: #b7b1a8; }
.control-list { display: flex; flex-direction: column; gap: 10px; }
.control-item { padding: 12px; border: 1px solid #eee9df; border-radius: 10px; background: #faf9f6; }
.control-item-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; }
.control-service { color: #393630; font-size: 12px; font-weight: 700; }
.control-client { margin-top: 3px; color: #817b72; font-size: 10px; }
.control-date { margin-top: 9px; color: #625d55; font-size: 10px; }
.muted-icon { color: #99938a; }
.control-actions { display: flex; gap: 8px; margin-top: 11px; }
.accept-button { min-width: 86px; border-radius: 7px; background: #292724; color: #fff; }
.decline-button { color: #817b72; }
.cancel-reason { margin-top: 7px; color: #99938a; font-size: 10px; }
.control-actions--end { justify-content: flex-end; margin-top: 4px; }
.canceled-item { background: #fbfaf8; }
.empty-control { display: flex; align-items: center; gap: 9px; padding: 14px 12px; border-radius: 9px; background: #f8f6f1; color: #99938a; font-size: 11px; }
.appointment-tooltip { border-radius: 7px; background: #292724; color: #fff; font-size: 10px; }
.header-icon { color: #817b72; }

@media (max-width: 1100px) {
  .dashboard-grid { grid-template-columns: minmax(0, 1.35fr) minmax(280px, 1fr); gap: 14px; }
  .staff-home { padding: 24px 18px; }
  .appointment-item { grid-template-columns: 72px minmax(0, 1fr); }
  .appointment-item .q-badge { grid-column: 2; justify-self: start; }
}
@media (max-width: 850px) {
  .dashboard-grid { grid-template-columns: 1fr; }
  .control-panel { width: 100%; }
}
@media (max-width: 520px) {
  .staff-home { padding: 20px 12px; }
  .page-title { font-size: 21px; }
  .panel-header { align-items: flex-start; flex-direction: column; padding-right: 15px; padding-left: 15px; }
  .month-navigation { align-self: flex-end; margin-top: -4px; }
  .calendar-section, .day-appointments { padding-right: 14px; padding-left: 14px; }
  .calendar-grid { gap: 3px; }
  .calendar-day { min-height: 42px; }
  .appointment-item { grid-template-columns: 1fr auto; gap: 8px; }
  .appointment-time { grid-column: 1 / -1; }
  .appointment-item .q-badge { grid-column: 2; grid-row: 2; }
  .appointment-information { grid-column: 1; grid-row: 2; }
  .day-heading { align-items: flex-start; flex-direction: column; }
}
</style>
