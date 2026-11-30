<script setup>
import { computed } from 'vue';

const props = defineProps({
  prioridad: { type: String, required: true },
});

const CLASES = {
  ALTA: 'text-bg-danger',
  MEDIA: 'text-bg-warning',
  BAJA: 'text-bg-info',
};

const ETIQUETAS = {
  ALTA: 'Alta',
  MEDIA: 'Media',
  BAJA: 'Baja',
};

const clase = computed(() => CLASES[props.prioridad] || 'text-bg-light');
const texto = computed(() => ETIQUETAS[props.prioridad] || props.prioridad);
</script>

<template>
  <span class="badge" :class="clase">{{ texto }}</span>
</template>
