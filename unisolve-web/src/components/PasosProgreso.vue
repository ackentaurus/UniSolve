<script setup>
import { computed } from 'vue';

const props = defineProps({
  estadoCodigo: { type: String, required: true },
});

const PASOS = [
  { codigo: 'PENDIENTE', titulo: 'Pendiente', icono: 'bi-hourglass-split' },
  { codigo: 'EN_PROCESO', titulo: 'En proceso', icono: 'bi-gear' },
  { codigo: 'RESUELTA', titulo: 'Resuelta', icono: 'bi-check2-circle' },
  { codigo: 'CERRADA', titulo: 'Cerrada', icono: 'bi-lock' },
];

const indiceActual = computed(() => {
  const idx = PASOS.findIndex((p) => p.codigo === props.estadoCodigo);
  return idx === -1 ? 0 : idx;
});
</script>

<template>
  <ul class="estado-pasos">
    <li
      v-for="(paso, idx) in PASOS"
      :key="paso.codigo"
      :class="{
        hecho: idx < indiceActual || (estadoCodigo === 'CERRADA' && idx === indiceActual),
        actual: idx === indiceActual && estadoCodigo !== 'CERRADA',
      }"
    >
      <span><i class="bi" :class="idx < indiceActual ? 'bi-check-lg' : paso.icono"></i></span>
      {{ paso.titulo }}
    </li>
  </ul>
</template>
