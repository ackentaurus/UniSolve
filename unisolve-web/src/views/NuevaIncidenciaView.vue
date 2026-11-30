<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { catalogoService } from '../services/catalogoService';
import { incidenciaService } from '../services/incidenciaService';
import '../assets/css/registrar.css';

const router = useRouter();

const categorias = ref([]);
const titulo = ref('');
const idCategoria = ref('');
const ubicacion = ref('');
const prioridad = ref('MEDIA');
const descripcion = ref('');
const archivoFoto = ref(null);
const vistaPrevia = ref('');
const inputFoto = ref(null);

const validado = ref(false);
const enviando = ref(false);
const error = ref('');

function seleccionarFoto(e) {
  const archivo = e.target.files?.[0];
  if (!archivo) {
    quitarFoto();
    return;
  }
  if (!archivo.type.startsWith('image/')) {
    error.value = 'El archivo seleccionado debe ser una imagen.';
    quitarFoto();
    return;
  }
  archivoFoto.value = archivo;
  vistaPrevia.value = URL.createObjectURL(archivo);
}

function quitarFoto() {
  if (vistaPrevia.value) {
    URL.revokeObjectURL(vistaPrevia.value);
  }
  archivoFoto.value = null;
  vistaPrevia.value = '';
  if (inputFoto.value) {
    inputFoto.value.value = '';
  }
}

async function enviar() {
  validado.value = true;
  error.value = '';

  if (!titulo.value.trim() || !idCategoria.value || !ubicacion.value.trim() || !descripcion.value.trim()) {
    error.value = 'Completa todos los campos obligatorios.';
    return;
  }

  enviando.value = true;
  try {
    const formData = new FormData();
    formData.append('titulo', titulo.value.trim());
    formData.append('idCategoria', idCategoria.value);
    formData.append('ubicacion', ubicacion.value.trim());
    formData.append('prioridad', prioridad.value);
    formData.append('descripcion', descripcion.value.trim());
    if (archivoFoto.value) {
      formData.append('foto', archivoFoto.value);
    }

    const creada = await incidenciaService.crear(formData);
    router.push({ name: 'incidencias-detalle', params: { id: creada.idIncidencia } });
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo registrar la incidencia';
  } finally {
    enviando.value = false;
  }
}

onMounted(async () => {
  try {
    categorias.value = await catalogoService.listarCategorias();
  } catch {
    error.value = 'No se pudieron cargar las categorías';
  }
});
</script>

<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">Registrar incidencia</h1>
    </div>
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Inicio</router-link>
        </li>
        <li class="breadcrumb-item active text-main" aria-current="page">Registrar</li>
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
          @submit.prevent="enviar"
        >
          <div class="card-header">
            <h3 class="card-title">Datos de la incidencia</h3>
          </div>

          <div class="card-body">
            <div v-if="error" class="alert alert-danger">{{ error }}</div>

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
              <div class="col-md-4">
                <label for="categoria" class="form-label mt-3">Categoría</label>
                <select id="categoria" v-model="idCategoria" class="form-select" required>
                  <option value="" disabled>Selecciona...</option>
                  <option v-for="c in categorias" :key="c.idCategoria" :value="c.idCategoria">
                    {{ c.nombre }}
                  </option>
                </select>
                <div class="invalid-feedback">Selecciona una categoría.</div>
              </div>

              <div class="col-md-5">
                <label for="ubicacion" class="form-label mt-3">Ubicación</label>
                <input
                  id="ubicacion"
                  v-model="ubicacion"
                  type="text"
                  class="form-control"
                  maxlength="120"
                  placeholder="Ej: Pabellón B, aula 203"
                  required
                />
                <div class="invalid-feedback">Indica dónde ocurrió la incidencia.</div>
              </div>

              <div class="col-md-3">
                <label for="prioridad" class="form-label mt-3">Prioridad</label>
                <select id="prioridad" v-model="prioridad" class="form-select">
                  <option value="BAJA">Baja</option>
                  <option value="MEDIA">Media</option>
                  <option value="ALTA">Alta</option>
                </select>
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

            <label for="foto" class="form-label mt-3">
              Fotografía de evidencia <span class="text-secondary">(opcional)</span>
            </label>
            <input
              id="foto"
              ref="inputFoto"
              type="file"
              class="form-control"
              accept="image/*"
              @change="seleccionarFoto"
            />
            <img
              v-if="vistaPrevia"
              :src="vistaPrevia"
              class="vista-previa img-fluid rounded border mt-2"
              alt="Vista previa de la fotografía"
            />
            <div v-if="vistaPrevia">
              <button type="button" class="btn btn-sm btn-outline-danger mt-2" @click="quitarFoto">
                <i class="bi bi-x-lg me-1"></i>Quitar fotografía
              </button>
            </div>
          </div>

          <div class="card-footer d-flex gap-2">
            <button class="btn btn-primary" type="submit" :disabled="enviando">
              <i class="bi bi-send me-1"></i>{{ enviando ? 'Registrando...' : 'Registrar' }}
            </button>
            <router-link class="btn btn-secondary" to="/incidencias">Volver</router-link>
          </div>
        </form>
      </div>

      <div class="col-lg-4">
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">¿Qué pasa después?</h3>
          </div>
          <div class="card-body">
            <p>
              Tu incidencia quedará en estado <span class="badge text-bg-warning">Pendiente</span>
              hasta que el administrador la asigne a un área.
            </p>
            <ol class="flujo">
              <li><strong>Registro</strong> de la incidencia</li>
              <li><strong>Validación</strong> por el administrador</li>
              <li><strong>Asignación</strong> al área responsable</li>
              <li><strong>Atención</strong> y solución</li>
              <li><strong>Cierre</strong> al confirmar la solución</li>
            </ol>
            <p class="mb-0 text-secondary small">
              Podrás seguirla y comentarla desde "Incidencias".
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
