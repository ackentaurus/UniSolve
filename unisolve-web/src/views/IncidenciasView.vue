<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { catalogoService } from '../services/catalogoService';
import { incidenciaService } from '../services/incidenciaService';
import { suscribirIncidenciasRealtime } from '../services/realtimeService';
import { useAuthStore } from '../stores/auth';
import BadgeEstado from '../components/BadgeEstado.vue';
import BadgePrioridad from '../components/BadgePrioridad.vue';
import '../assets/css/consultar.css';

const auth = useAuthStore();

const incidencias = ref([]);
const estados = ref([]);
const categorias = ref([]);
const cargando = ref(true);
const error = ref('');

const buscar = ref('');
const filtroEstado = ref('');
const filtroPrioridad = ref('');
const filtroCategoria = ref('');

const tarjetasResumen = computed(() => {
  const lista = incidencias.value;
  return [
    {
      titulo: 'Total',
      valor: lista.length,
      clase: 'text-bg-primary',
      icono: 'bi-collection',
    },
    {
      titulo: 'Pendiente',
      valor: lista.filter((i) => i.estadoCodigo === 'PENDIENTE').length,
      clase: 'text-bg-warning',
      icono: 'bi-hourglass-split',
    },
    {
      titulo: 'En proceso',
      valor: lista.filter((i) => i.estadoCodigo === 'EN_PROCESO').length,
      clase: 'text-bg-info',
      icono: 'bi-gear',
    },
    {
      titulo: 'Resuelta',
      valor: lista.filter((i) => i.estadoCodigo === 'RESUELTA').length,
      clase: 'text-bg-success',
      icono: 'bi-check-circle',
    },
    {
      titulo: 'Cerrada',
      valor: lista.filter((i) => i.estadoCodigo === 'CERRADA').length,
      clase: 'text-bg-secondary',
      icono: 'bi-lock',
    },
  ];
});

const subtitulo = computed(() => {
  if (auth.esAdmin) return 'Vista general de todas las incidencias registradas en el campus.';
  if (auth.esArea) return `Incidencias asignadas a ${auth.usuario?.areaNombre || 'tu área'} y tus reportes propios.`;
  if (auth.esDocente) return 'Tus incidencias y las reportadas por estudiantes.';
  return 'Consulta el estado y avance de tus incidencias reportadas.';
});

function formatearFecha(iso) {
  if (!iso) return '-';
  return new Date(iso).toLocaleDateString('es-PE', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  });
}

async function cargarIncidencias({ silencioso = false } = {}) {
  if (!silencioso) {
    cargando.value = true;
  }
  error.value = '';
  try {
    const params = {};
    if (filtroEstado.value) params.estado = filtroEstado.value;
    if (filtroPrioridad.value) params.prioridad = filtroPrioridad.value;
    if (filtroCategoria.value) params.idCategoria = filtroCategoria.value;
    if (buscar.value.trim()) params.q = buscar.value.trim();

    incidencias.value = await incidenciaService.listar(params);
  } catch (err) {
    error.value = err.response?.data?.message || 'Error al cargar las incidencias';
  } finally {
    if (!silencioso) {
      cargando.value = false;
    }
  }
}

function limpiarFiltros() {
  buscar.value = '';
  filtroEstado.value = '';
  filtroPrioridad.value = '';
  filtroCategoria.value = '';
  cargarIncidencias();
}

let desuscribirRealtime = null;

onMounted(async () => {
  try {
    const [est, cat] = await Promise.all([
      catalogoService.listarEstados(),
      catalogoService.listarCategorias(),
    ]);
    estados.value = est;
    categorias.value = cat;
  } catch {
    // Se mostrarán los filtros disponibles al recargar
  }
  await cargarIncidencias();
  desuscribirRealtime = suscribirIncidenciasRealtime(() => {
    cargarIncidencias({ silencioso: true });
  });
});

onUnmounted(() => {
  if (desuscribirRealtime) desuscribirRealtime();
});
</script>

<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">Incidencias</h1>
    </div>
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item"><span class="text-muted-green">Inicio</span></li>
        <li class="breadcrumb-item active text-main" aria-current="page">Incidencias</li>
      </ol>
    </nav>
  </div>

  <div class="contenido">
    <div class="card resumen-barra mb-3" aria-label="Resumen de incidencias">
      <div class="resumen-grid">
        <div v-for="t in tarjetasResumen" :key="t.titulo" class="resumen-item">
          <span class="resumen-icono-suave" :class="t.clase" aria-hidden="true">
            <i class="bi" :class="t.icono"></i>
          </span>
          <div class="resumen-texto">
            <div class="resumen-label">{{ t.titulo }}</div>
            <div class="resumen-valor">{{ t.valor }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <h3 class="card-title">
          Incidencias registradas
          <span class="badge text-bg-light border ms-1">{{ incidencias.length }}</span>
        </h3>
        <div class="card-tools">
          <router-link class="btn btn-primary btn-sm" to="/incidencias/nueva">
            <i class="bi bi-plus-lg me-1"></i>Nueva incidencia
          </router-link>
        </div>
      </div>

      <div class="card-body">
        <p class="text-secondary">{{ subtitulo }}</p>

        <div class="row g-2 mb-3">
          <div class="col-lg-4">
            <input
              v-model="buscar"
              type="text"
              class="form-control"
              placeholder="Buscar por título o ubicación..."
              @keyup.enter="cargarIncidencias"
            />
          </div>
          <div class="col-md-4 col-lg-2">
            <select v-model="filtroEstado" class="form-select" @change="cargarIncidencias">
              <option value="">Todos los estados</option>
              <option v-for="e in estados" :key="e.idEstado" :value="e.codigo">
                {{ e.nombre }}
              </option>
            </select>
          </div>
          <div class="col-md-4 col-lg-2">
            <select v-model="filtroPrioridad" class="form-select" @change="cargarIncidencias">
              <option value="">Todas las prioridades</option>
              <option value="ALTA">Alta</option>
              <option value="MEDIA">Media</option>
              <option value="BAJA">Baja</option>
            </select>
          </div>
          <div class="col-md-4 col-lg-2">
            <select v-model="filtroCategoria" class="form-select" @change="cargarIncidencias">
              <option value="">Todas las categorías</option>
              <option v-for="c in categorias" :key="c.idCategoria" :value="c.idCategoria">
                {{ c.nombre }}
              </option>
            </select>
          </div>
          <div class="col-lg-2 d-flex gap-2">
            <button type="button" class="btn btn-outline-primary w-100" @click="cargarIncidencias">
              <i class="bi bi-search"></i>
            </button>
            <button type="button" class="btn btn-outline-secondary" title="Limpiar filtros" @click="limpiarFiltros">
              <i class="bi bi-x-lg"></i>
            </button>
          </div>
        </div>

        <div v-if="error" class="alert alert-danger">{{ error }}</div>

        <div v-if="cargando" class="text-center py-4 text-secondary">
          Cargando incidencias...
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle">
            <thead>
              <tr>
                <th>ID</th>
                <th>Incidencia</th>
                <th>Categoría</th>
                <th>Ubicación</th>
                <th>Fecha</th>
                <th>Registrado por</th>
                <th>Área</th>
                <th>Prioridad</th>
                <th>Estado</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="incidencias.length === 0">
                <td colspan="10" class="text-center text-secondary py-4">
                  No se encontraron incidencias con los filtros actuales.
                </td>
              </tr>
              <tr v-for="inc in incidencias" :key="inc.idIncidencia">
                <td>#{{ inc.idIncidencia }}</td>
                <td class="fw-semibold">{{ inc.titulo }}</td>
                <td>{{ inc.categoriaNombre }}</td>
                <td>{{ inc.ubicacion }}</td>
                <td>{{ formatearFecha(inc.fechaRegistro) }}</td>
                <td>{{ inc.reportadorNombre }}</td>
                <td>{{ inc.areaNombre || 'Sin asignar' }}</td>
                <td><BadgePrioridad :prioridad="inc.prioridad" /></td>
                <td><BadgeEstado :codigo="inc.estadoCodigo" :nombre="inc.estadoNombre" /></td>
                <td class="text-end">
                  <router-link
                    :to="`/incidencias/${inc.idIncidencia}`"
                    class="btn btn-sm btn-outline-primary"
                  >
                    Ver
                  </router-link>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>
