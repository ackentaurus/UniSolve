<script setup>
import { useRoute } from 'vue-router';

const route = useRoute();
</script>

<template>
  <div class="container py-5">
    <div class="card shadow-sm">
      <div class="card-body">
        <h4 class="mb-2">{{ route.meta.titulo || 'Vista en construcción' }}</h4>
        <p class="text-muted mb-0">
          Ruta activa: <code>{{ route.fullPath }}</code>
        </p>
      </div>
    </div>
  </div>
</template>
