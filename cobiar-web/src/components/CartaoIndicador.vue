<template>
  <q-card
    flat
    bordered
    class="indicator-card cursor-pointer"
    :class="{ 'indicator-card--active': active }"
    @click="$emit('select', id)"
  >
    <q-card-section class="q-pb-sm">
      <div class="row items-start justify-between no-wrap">
        <div>
          <div class="text-caption text-grey-7">{{ title }}</div>
          <div class="text-h4 text-weight-bold q-mt-xs">{{ formattedValue }}</div>
        </div>
        <q-avatar rounded size="42px" class="indicator-icon">
          <q-icon :name="icon" size="22px" />
        </q-avatar>
      </div>
      <div v-if="description" class="text-caption text-grey-6 q-mt-sm">
        {{ description }}
      </div>
    </q-card-section>

    <q-card-section v-if="filters.length" class="q-pt-none">
      <q-btn-toggle
        :model-value="filter"
        :options="filters"
        dense
        no-caps
        unelevated
        toggle-color="dark"
        color="grey-2"
        text-color="grey-8"
        class="period-toggle"
        @update:model-value="$emit('update:filter', $event)"
        @click.stop
      />
    </q-card-section>

    <q-card-section v-if="actionLabel" class="q-pt-none text-caption text-weight-medium action-label">
      {{ actionLabel }} <q-icon name="arrow_forward" size="14px" />
    </q-card-section>
  </q-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  id: { type: String, required: true },
  title: { type: String, required: true },
  value: { type: [String, Number], required: true },
  icon: { type: String, default: 'insights' },
  description: { type: String, default: '' },
  filters: { type: Array, default: () => [] },
  filter: { type: String, default: '' },
  active: { type: Boolean, default: false },
  actionLabel: { type: String, default: 'Ver detalhes' },
  currency: { type: Boolean, default: false }
})

defineEmits(['select', 'update:filter'])

const formattedValue = computed(() => {
  if (!props.currency) return props.value

  return Number(props.value).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  })
})
</script>

<style scoped>
.indicator-card {
  height: 100%;
  border-color: #e9e3d9;
  border-radius: 16px;
  background: #fff;
  transition: border-color 0.2s, box-shadow 0.2s, transform 0.2s;
}

.indicator-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 18px rgba(45, 39, 32, 0.07);
}

.indicator-card--active {
  border: 2px solid #b7a66a;
  background: #fffefa;
}

.indicator-icon {
  color: #514637;
  background: #f0efcf;
}

.period-toggle {
  border-radius: 8px;
  overflow: hidden;
}

.action-label {
  color: #806c43;
}
</style>
