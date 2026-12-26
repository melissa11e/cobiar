<template>
  <q-page class="home-page">
    <div class="page-heading">
      <div>
        <h1 class="page-title">Olá, usuário! Seja bem-vindo.</h1>
        <p class="page-subtitle">O que você gostaria de fazer hoje?</p>
      </div>
    </div>

    <div class="row q-col-gutter-lg">
      <div class="col-12 col-lg-8">
        <q-card flat class="services-panel">
          <q-card-section class="panel-heading">
            <div>
              <div class="panel-title">Mais procurados</div>
              <div class="panel-description">
                Confira os serviços mais procurados.
              </div>
            </div>
          </q-card-section>

          <q-card-section class="services-grid">
            <q-card
              v-for="service in services"
              :key="service.label"
              flat
              class="service-card"
              @click="goTo(service.to)"
            >
              <div class="service-card-content">
                <div class="service-icon">
                  <q-icon :name="service.icon" size="27px" />
                </div>
                <div class="service-label">{{ service.label }}</div>
              </div>

              <div class="service-overlay">
                <q-icon name="visibility" size="22px" />
                <span>Visualizar</span>
              </div>
            </q-card>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-lg-4">
        <q-card flat class="activity-panel">
          <q-card-section class="activity-heading">
            <div>
              <div class="panel-title">Atividade</div>
              <div class="panel-description">Acompanhe suas movimentações.</div>
            </div>
            <q-icon name="notifications_none" size="21px" class="activity-heading-icon" />
          </q-card-section>

          <q-separator class="panel-separator" />

          <q-card-section class="empty-activity">
            <div class="empty-icon">
              <q-icon name="event_note" size="30px" />
            </div>
            <div class="empty-title">Nenhuma atividade por enquanto</div>
            <div class="empty-description">
              Quando você realizar um agendamento, as informações aparecerão aqui.
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const services = [
  {
    label: 'Corte de cabelo',
    icon: 'content_cut',
    to: '/servicos/corte-de-cabelo'
  },
  {
    label: 'Coloração',
    icon: 'content_cut',
    to: '/servicos/coloracao'
  },
  {
    label: 'Alisamento',
    icon: 'content_cut',
    to: '/servicos/alisamento'
  },
  {
    label: 'Loiro dos sonhos',
    icon: 'content_cut',
    to: '/servicos/loiro-dos-sonhos'
  }
]

function goTo (route) {
  router.push(route)
}
</script>

<style scoped>
.home-page {
  padding: 30px;
  background: #f5f2eb;
}

.page-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  margin: 0;
  color: #292724;
  font-size: 25px;
  font-weight: 700;
  letter-spacing: -0.7px;
}

.services-panel,
.activity-panel {
  height: 100%;
  border: 1px solid #e8e4dc;
  border-radius: 15px;
  background: #fff;
}

.panel-heading,
.activity-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 21px 22px 12px;
}

.panel-title {
  color: #292724;
  font-size: 14px;
  font-weight: 700;
}

.panel-description {
  margin-top: 4px;
  color: #99938a;
  font-size: 11px;
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  padding: 12px 22px 22px;
}

.service-card {
  position: relative;
  display: flex;
  min-height: 142px;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid #eee9df;
  border-radius: 12px;
  background: #f5f2eb;
  cursor: pointer;
  transition: transform 180ms ease, box-shadow 180ms ease;
}

.service-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 7px 18px rgba(41, 39, 36, 0.09);
}

.service-card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  transition: opacity 180ms ease;
}

.service-icon {
  display: flex;
  width: 54px;
  height: 54px;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  background: #eeedc7;
  color: #292724;
}

.service-label {
  color: #393630;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
}

.service-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 7px;
  background: rgba(232, 230, 160, 0.91);
  color: #292724;
  font-size: 12px;
  font-weight: 700;
  opacity: 0;
  transition: opacity 180ms ease;
}

.service-card:hover .service-overlay,
.service-card:focus-visible .service-overlay {
  opacity: 1;
}

.service-card:hover .service-card-content {
  opacity: 0.12;
}

.activity-heading {
  padding-bottom: 18px;
}

.activity-heading-icon {
  color: #8c867c;
}

.panel-separator {
  background: #eee9df;
}

.empty-activity {
  display: flex;
  min-height: 300px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 28px;
  text-align: center;
}

.empty-icon {
  display: flex;
  width: 62px;
  height: 62px;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  border-radius: 19px;
  background: #f5f3d9;
  color: #625d42;
}

.empty-title {
  color: #393630;
  font-size: 13px;
  font-weight: 700;
}

.empty-description {
  max-width: 230px;
  margin-top: 7px;
  color: #99938a;
  font-size: 11px;
  line-height: 1.6;
}

@media (max-width: 1023px) {
  .activity-panel {
    min-height: 260px;
  }

  .empty-activity {
    min-height: 190px;
  }
}

@media (max-width: 599px) {
  .home-page {
    padding: 20px 14px;
  }

  .page-title {
    font-size: 21px;
  }

  .services-grid {
    gap: 10px;
    padding: 10px 14px 16px;
  }

  .service-card {
    min-height: 125px;
  }

  .panel-heading,
  .activity-heading {
    padding-right: 14px;
    padding-left: 14px;
  }
}
</style>
