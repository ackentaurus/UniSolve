<script setup>
import { computed } from 'vue';

const props = defineProps({
  codigo: { type: String, required: true },
  nombre: { type: String, default: '' },
});

const CLASES = {
  PENDIENTE: 'text-bg-warning',
  EN_PROCESO: 'text-bg-primary',
  RESUELTA: 'text-bg-success',
  CERRADA: 'text-bg-secondary',
};

const ETIQUETAS = {
  PENDIENTE: 'Pendiente',
  EN_PROCESO: 'En proceso',
  RESUELTA: 'Resuelta',
  CERRADA: 'Cerrada',
};

const clase = computed(() => CLASES[props.codigo] || 'text-bg-light');
const texto = computed(() => props.nombre || ETIQUETAS[props.codigo] || props.codigo);
</script>

<template>
  <span class="badge" :class="clase">{{ texto }}</span>
</template>
