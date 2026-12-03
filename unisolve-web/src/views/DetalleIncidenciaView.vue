<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { SERVER_BASE_URL } from '../services/api';
import { catalogoService } from '../services/catalogoService';
import { incidenciaService } from '../services/incidenciaService';
import { suscribirIncidenciasRealtime } from '../services/realtimeService';
import { useAuthStore } from '../stores/auth';
import BadgeEstado from '../components/BadgeEstado.vue';
import BadgePrioridad from '../components/BadgePrioridad.vue';
import PasosProgreso from '../components/PasosProgreso.vue';
import '../assets/css/detalle.css';

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const idIncidencia = route.params.id;

const inc = ref(null);
const areas = ref([]);
const cargando = ref(true);
const procesando = ref(false);
const error = ref('');
const aviso = ref('');

// Formularios de acción
const areaAsignar = ref('');
const prioridadAsignar = ref('MEDIA');
const estadoDestino = ref('EN_PROCESO');
const solucionTexto = ref('');
const motivoReapertura = ref('');
const comentarioTexto = ref('');

const esDueno = computed(() => inc.value && auth.usuario?.idUsuario === inc.value.idUsuario);

const puedeEditarOCancelar = computed(() => {
  if (!inc.value) return false;
  if (auth.esAdmin) return true;
  return esDueno.value && inc.value.estadoCodigo === 'PENDIENTE';
});

const puedeAsignar = computed(() => Boolean(inc.value && auth.esAdmin));

const puedeActualizarEstado = computed(() => {
  if (!inc.value) return false;
  if (auth.esAdmin) return true;
  return auth.esArea && auth.usuario?.idArea && auth.usuario.idArea === inc.value.idArea;
});

const puedeCerrarOReabrir = computed(() => {
  if (!inc.value || inc.value.estadoCodigo !== 'RESUELTA') return false;
  return auth.esAdmin || esDueno.value;
});

const puedeComentar = computed(() => {
  if (!inc.value) return false;
  return auth.esAdmin || inc.value.estadoCodigo !== 'CERRADA';
});

const urlFotoCompleta = computed(() => {
  if (!inc.value?.fotoUrl) return '';
  return `${SERVER_BASE_URL}${inc.value.fotoUrl}`;
});

function formatearFechaHora(iso) {
  if (!iso) return '-';
  return new Date(iso).toLocaleString('es-PE', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

function sincronizarFormularios(detalle) {
  areaAsignar.value = detalle.idArea || '';
  prioridadAsignar.value = detalle.prioridad || 'MEDIA';
  estadoDestino.value = detalle.estadoCodigo === 'PENDIENTE' ? 'EN_PROCESO' : detalle.estadoCodigo;
}

async function cargarDetalle({ silencioso = false } = {}) {
  if (!silencioso) {
    cargando.value = true;
  }
  error.value = '';
  try {
    const detalle = await incidenciaService.obtenerDetalle(idIncidencia);
    inc.value = detalle;
    sincronizarFormularios(detalle);
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo cargar la incidencia';
  } finally {
    if (!silencioso) {
      cargando.value = false;
    }
  }
}

async function ejecutarAccion(fn, mensajeExito) {
  procesando.value = true;
  error.value = '';
  aviso.value = '';
  try {
    const detalle = await fn();
    if (detalle) {
      inc.value = detalle;
      sincronizarFormularios(detalle);
    }
    aviso.value = mensajeExito;
  } catch (err) {
    error.value = err.response?.data?.message || 'Ocurrió un error al ejecutar la acción';
  } finally {
    procesando.value = false;
  }
}

async function asignar() {
  if (!areaAsignar.value) {
    error.value = 'Selecciona un área responsable.';
    return;
  }
  await ejecutarAccion(
    () =>
      incidenciaService.asignar(idIncidencia, {
        idArea: Number(areaAsignar.value),
        prioridad: prioridadAsignar.value,
      }),
    'Área y prioridad asignadas correctamente.'
  );
}

async function cambiarEstado() {
  await ejecutarAccion(
    () =>
      incidenciaService.actualizarEstado(idIncidencia, {
        estadoCodigo: estadoDestino.value,
        solucionTexto: estadoDestino.value === 'RESUELTA' ? solucionTexto.value : null,
      }),
    'Estado actualizado correctamente.'
  );
  if (!error.value && estadoDestino.value === 'RESUELTA') {
    solucionTexto.value = '';
  }
}

async function cerrarIncidencia() {
  await ejecutarAccion(() => incidenciaService.cerrar(idIncidencia), 'Incidencia cerrada correctamente.');
}

async function reabrirIncidencia() {
  await ejecutarAccion(
    () => incidenciaService.reabrir(idIncidencia, { motivo: motivoReapertura.value }),
    'Incidencia reabierta correctamente.'
  );
  if (!error.value) {
    motivoReapertura.value = '';
  }
}

async function enviarComentario() {
  if (!comentarioTexto.value.trim()) return;
  await ejecutarAccion(
    () => incidenciaService.comentar(idIncidencia, { texto: comentarioTexto.value }),
    'Comentario publicado.'
  );
  if (!error.value) {
    comentarioTexto.value = '';
  }
}

async function cancelarIncidencia() {
  if (!window.confirm('¿Seguro que deseas cancelar y eliminar esta incidencia?')) return;
  procesando.value = true;
  error.value = '';
  try {
    await incidenciaService.cancelar(idIncidencia);
    router.push({ name: 'incidencias' });
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo cancelar la incidencia';
    procesando.value = false;
  }
}

let desuscribirRealtime = null;

onMounted(async () => {
  await cargarDetalle();
  if (auth.esAdmin) {
    try {
      areas.value = await catalogoService.listarAreas();
    } catch {
      // Silencioso si falla catálogo auxiliar
    }
  }
  desuscribirRealtime = suscribirIncidenciasRealtime((evento) => {
    if (String(evento.idIncidencia) !== String(idIncidencia)) return;
    if (evento.accion === 'CANCELADA') {
      router.push({ name: 'incidencias' });
      return;
    }
    cargarDetalle({ silencioso: true });
  });
});

onUnmounted(() => {
  if (desuscribirRealtime) desuscribirRealtime();
});
</script>

<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">Detalle de incidencia</h1>
    </div>
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Inicio</router-link>
        </li>
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Incidencias</router-link>
        </li>
        <li class="breadcrumb-item active text-main" aria-current="page">Detalle</li>
      </ol>
    </nav>
  </div>

  <div class="contenido">
    <div v-if="cargando" class="card">
      <div class="card-body text-center py-5 text-secondary">Cargando detalle...</div>
    </div>

    <div v-else-if="!inc" class="alert alert-danger">
      {{ error || 'No se encontró la incidencia' }}
    </div>

    <template v-else>
      <div v-if="error" class="alert alert-danger">{{ error }}</div>
      <div v-if="aviso" class="alert alert-success">{{ aviso }}</div>

      <PasosProgreso :estado-codigo="inc.estadoCodigo" />

      <div class="row">
        <div class="col-lg-8">
          <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center flex-wrap gap-2">
              <h3 class="card-title mb-0">#{{ inc.idIncidencia }} · {{ inc.titulo }}</h3>
              <div class="d-flex gap-2">
                <BadgePrioridad :prioridad="inc.prioridad" />
                <BadgeEstado :codigo="inc.estadoCodigo" :nombre="inc.estadoNombre" />
              </div>
            </div>

            <div class="card-body">
              <div class="row g-3 mb-3">
                <div class="col-sm-6">
                  <small class="text-secondary d-block">Categoría</small>
                  <span class="fw-semibold">{{ inc.categoriaNombre }}</span>
                </div>
                <div class="col-sm-6">
                  <small class="text-secondary d-block">Ubicación</small>
                  <span class="fw-semibold">{{ inc.ubicacion }}</span>
                </div>
                <div class="col-sm-6">
                  <small class="text-secondary d-block">Reportado por</small>
                  <span class="fw-semibold">{{ inc.reportadorNombre }}</span>
                </div>
                <div class="col-sm-6">
                  <small class="text-secondary d-block">Área asignada</small>
                  <span class="fw-semibold">{{ inc.areaNombre || 'Sin asignar' }}</span>
                </div>
                <div class="col-sm-6">
                  <small class="text-secondary d-block">Fecha de registro</small>
                  <span>{{ formatearFechaHora(inc.fechaRegistro) }}</span>
                </div>
                <div class="col-sm-6" v-if="inc.fechaCierre">
                  <small class="text-secondary d-block">Fecha de cierre</small>
                  <span>{{ formatearFechaHora(inc.fechaCierre) }}</span>
                </div>
              </div>

              <hr />

              <h6>Descripción</h6>
              <p class="mb-3">{{ inc.descripcion }}</p>

              <div v-if="urlFotoCompleta" class="mb-3">
                <h6>Evidencia fotográfica</h6>
                <img
                  :src="urlFotoCompleta"
                  alt="Evidencia de la incidencia"
                  class="img-fluid rounded border"
                  style="max-height: 360px"
                />
              </div>

              <div v-if="inc.solucionVigente" class="alert alert-success mb-0">
                <h6 class="alert-heading mb-1">
                  <i class="bi bi-check2-circle me-1"></i>Solución registrada
                </h6>
                <p class="mb-1">{{ inc.solucionVigente.texto }}</p>
                <small>
                  Por {{ inc.solucionVigente.autorNombre }} ·
                  {{ formatearFechaHora(inc.solucionVigente.fecha) }}
                </small>
              </div>
            </div>

            <div class="card-footer d-flex flex-wrap gap-2">
              <router-link class="btn btn-secondary" to="/incidencias">
                <i class="bi bi-arrow-left me-1"></i>Volver
              </router-link>
              <router-link
                v-if="puedeEditarOCancelar"
                class="btn btn-outline-primary"
                :to="`/incidencias/${inc.idIncidencia}/editar`"
              >
                <i class="bi bi-pencil me-1"></i>Editar
              </router-link>
              <button
                v-if="puedeEditarOCancelar"
                type="button"
                class="btn btn-outline-danger"
                :disabled="procesando"
                @click="cancelarIncidencia"
              >
                <i class="bi bi-trash me-1"></i>Cancelar incidencia
              </button>
            </div>
          </div>

          <div class="card">
            <div class="card-header">
              <h3 class="card-title">Seguimiento y comentarios</h3>
            </div>
            <div class="card-body">
              <div v-if="inc.seguimientos.length === 0" class="text-secondary">
                Sin movimientos registrados.
              </div>

              <ul v-else class="list-group list-group-flush mb-3">
                <li
                  v-for="seg in inc.seguimientos"
                  :key="seg.idSeguimiento"
                  class="list-group-item px-0"
                >
                  <div class="d-flex justify-content-between align-items-center mb-1">
                    <strong>
                      <i
                        class="bi me-1"
                        :class="seg.esSistema ? 'bi-gear-fill text-secondary' : 'bi-chat-dots-fill text-primary'"
                      ></i>
                      {{ seg.autorNombre }}
                      <span class="badge text-bg-light border ms-1">{{ seg.rolAutor }}</span>
                    </strong>
                    <small class="text-secondary">{{ formatearFechaHora(seg.fecha) }}</small>
                  </div>
                  <p class="mb-0">{{ seg.texto }}</p>
                </li>
              </ul>

              <form v-if="puedeComentar" @submit.prevent="enviarComentario">
                <label for="comentario" class="form-label">Agregar comentario</label>
                <div class="input-group">
                  <input
                    id="comentario"
                    v-model="comentarioTexto"
                    type="text"
                    class="form-control"
                    maxlength="600"
                    placeholder="Escribe un comentario o actualización..."
                    required
                  />
                  <button class="btn btn-primary" type="submit" :disabled="procesando">
                    Enviar
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <div class="col-lg-4">
          <div v-if="puedeAsignar" class="card mb-3">
            <div class="card-header">
              <h3 class="card-title">Asignar área y prioridad</h3>
            </div>
            <form class="card-body" @submit.prevent="asignar">
              <label for="areaAsignar" class="form-label">Área responsable</label>
              <select id="areaAsignar" v-model="areaAsignar" class="form-select mb-3" required>
                <option value="" disabled>Selecciona un área...</option>
                <option v-for="a in areas" :key="a.idArea" :value="a.idArea">{{ a.nombre }}</option>
              </select>

              <label for="prioridadAsignar" class="form-label">Prioridad</label>
              <select id="prioridadAsignar" v-model="prioridadAsignar" class="form-select mb-3">
                <option value="BAJA">Baja</option>
                <option value="MEDIA">Media</option>
                <option value="ALTA">Alta</option>
              </select>

              <button type="submit" class="btn btn-primary w-100" :disabled="procesando">
                Guardar asignación
              </button>
            </form>
          </div>

          <div v-if="puedeActualizarEstado" class="card mb-3">
            <div class="card-header">
              <h3 class="card-title">Actualizar estado</h3>
            </div>
            <form class="card-body" @submit.prevent="cambiarEstado">
              <label for="estadoDestino" class="form-label">Nuevo estado</label>
              <select id="estadoDestino" v-model="estadoDestino" class="form-select mb-3">
                <option value="EN_PROCESO">En proceso</option>
                <option value="RESUELTA">Resuelta</option>
                <option v-if="auth.esAdmin" value="CERRADA">Cerrada</option>
              </select>

              <div v-if="estadoDestino === 'RESUELTA'" class="mb-3">
                <label for="solucionTexto" class="form-label">Solución técnica</label>
                <textarea
                  id="solucionTexto"
                  v-model="solucionTexto"
                  class="form-control"
                  rows="3"
                  maxlength="500"
                  placeholder="Describe cómo se resolvió el problema..."
                  required
                ></textarea>
              </div>

              <button type="submit" class="btn btn-success w-100" :disabled="procesando">
                Actualizar estado
              </button>
            </form>
          </div>

          <div v-if="puedeCerrarOReabrir" class="card">
            <div class="card-header">
              <h3 class="card-title">Validación de cierre</h3>
            </div>
            <div class="card-body">
              <p class="small text-secondary">
                La incidencia figura como <strong>Resuelta</strong>. Puedes confirmar el cierre o reabrirla si el problema persiste.
              </p>

              <button
                type="button"
                class="btn btn-primary w-100 mb-3"
                :disabled="procesando"
                @click="cerrarIncidencia"
              >
                <i class="bi bi-lock me-1"></i>Confirmar cierre
              </button>

              <form @submit.prevent="reabrirIncidencia">
                <input
                  v-model="motivoReapertura"
                  type="text"
                  class="form-control mb-2"
                  maxlength="500"
                  placeholder="Motivo de reapertura (opcional)"
                />
                <button type="submit" class="btn btn-outline-warning w-100" :disabled="procesando">
                  <i class="bi bi-arrow-counterclockwise me-1"></i>Reabrir incidencia
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
