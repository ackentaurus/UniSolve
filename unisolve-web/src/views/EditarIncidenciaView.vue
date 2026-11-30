<script setup>
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { catalogoService } from '../services/catalogoService';
import { incidenciaService } from '../services/incidenciaService';
import '../assets/css/editar.css';

const route = useRoute();
const router = useRouter();
const idIncidencia = route.params.id;

const categorias = ref([]);
const titulo = ref('');
const idCategoria = ref('');
const ubicacion = ref('');
const descripcion = ref('');

const cargando = ref(true);
const guardando = ref(false);
const validado = ref(false);
const error = ref('');

async function guardar() {
  validado.value = true;
  error.value = '';

  if (!titulo.value.trim() || !idCategoria.value || !ubicacion.value.trim() || !descripcion.value.trim()) {
    error.value = 'Completa todos los campos obligatorios.';
    return;
  }

  guardando.value = true;
  try {
    await incidenciaService.editar(idIncidencia, {
      titulo: titulo.value.trim(),
      idCategoria: Number(idCategoria.value),
      ubicacion: ubicacion.value.trim(),
      descripcion: descripcion.value.trim(),
    });
    router.push({ name: 'incidencias-detalle', params: { id: idIncidencia } });
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudieron guardar los cambios';
  } finally {
    guardando.value = false;
  }
}

onMounted(async () => {
  try {
    const [cats, detalle] = await Promise.all([
      catalogoService.listarCategorias(),
      incidenciaService.obtenerDetalle(idIncidencia),
    ]);
    categorias.value = cats;
    titulo.value = detalle.titulo;
    idCategoria.value = detalle.idCategoria;
    ubicacion.value = detalle.ubicacion;
    descripcion.value = detalle.descripcion;
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo cargar la incidencia';
  } finally {
    cargando.value = false;
  }
});
</script>

<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">Editar incidencia</h1>
    </div>
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Inicio</router-link>
        </li>
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Incidencias</router-link>
        </li>
        <li class="breadcrumb-item active text-main" aria-current="page">Editar</li>
      </ol>
    </nav>
  </div>

  <div class="contenido">
    <div class="row">
      <div class="col-lg-8">
        <form
          class="card card-primary card-outline needs-validation"
          :class="{ 'was-validated': validado }"
          novalidate
          @submit.prevent="guardar"
        >
          <div class="card-header">
            <h3 class="card-title">Editar incidencia #{{ idIncidencia }}</h3>
          </div>

          <div class="card-body">
            <div v-if="error" class="alert alert-danger">{{ error }}</div>
            <div v-if="cargando" class="text-secondary py-3">Cargando datos...</div>

            <template v-else>
              <label for="titulo" class="form-label">Título</label>
              <input
                id="titulo"
                v-model="titulo"
                type="text"
                class="form-control"
                maxlength="80"
                required
              />
              <div class="invalid-feedback">Escribe un título para la incidencia.</div>

              <div class="row">
                <div class="col-md-6">
                  <label for="categoria" class="form-label mt-3">Categoría</label>
                  <select id="categoria" v-model="idCategoria" class="form-select" required>
                    <option v-for="c in categorias" :key="c.idCategoria" :value="c.idCategoria">
                      {{ c.nombre }}
                    </option>
                  </select>
                </div>
                <div class="col-md-6">
                  <label for="ubicacion" class="form-label mt-3">Ubicación</label>
                  <input
                    id="ubicacion"
                    v-model="ubicacion"
                    type="text"
                    class="form-control"
                    maxlength="120"
                    required
                  />
                  <div class="invalid-feedback">Indica dónde ocurrió la incidencia.</div>
                </div>
              </div>

              <label for="descripcion" class="form-label mt-3">Descripción</label>
              <textarea
                id="descripcion"
                v-model="descripcion"
                class="form-control"
                rows="4"
                required
              ></textarea>
              <div class="invalid-feedback">Describe el problema.</div>
            </template>
          </div>

          <div class="card-footer d-flex gap-2">
            <button class="btn btn-primary" type="submit" :disabled="cargando || guardando">
              <i class="bi bi-save me-1"></i>{{ guardando ? 'Guardando...' : 'Guardar cambios' }}
            </button>
            <router-link class="btn btn-secondary" :to="`/incidencias/${idIncidencia}`">Volver</router-link>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
