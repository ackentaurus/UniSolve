<script setup>
import { onMounted, ref } from 'vue';
import { catalogoService } from '../services/catalogoService';
import { usuarioService } from '../services/usuarioService';
import { useAuthStore } from '../stores/auth';
import '../assets/css/usuarios.css';

const auth = useAuthStore();

const usuarios = ref([]);
const roles = ref([]);
const areas = ref([]);
const cargando = ref(true);
const guardando = ref(false);
const error = ref('');
const aviso = ref('');

// Formulario (crear o editar)
const editandoId = ref(null);
const usuario = ref('');
const nombre = ref('');
const clave = ref('');
const rolCodigo = ref('ESTUDIANTE');
const idArea = ref('');

function limpiarFormulario() {
  editandoId.value = null;
  usuario.value = '';
  nombre.value = '';
  clave.value = '';
  rolCodigo.value = 'ESTUDIANTE';
  idArea.value = '';
}

function seleccionarParaEditar(u) {
  error.value = '';
  aviso.value = '';
  editandoId.value = u.idUsuario;
  usuario.value = u.usuario;
  nombre.value = u.nombre;
  clave.value = '';
  rolCodigo.value = u.rolCodigo;
  idArea.value = u.idArea || '';
}

async function cargarDatos() {
  cargando.value = true;
  error.value = '';
  try {
    const [listaUsuarios, listaRoles, listaAreas] = await Promise.all([
      usuarioService.listar(),
      catalogoService.listarRoles(),
      catalogoService.listarAreas(),
    ]);
    usuarios.value = listaUsuarios;
    roles.value = listaRoles;
    areas.value = listaAreas;
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudieron cargar los usuarios';
  } finally {
    cargando.value = false;
  }
}

async function guardarUsuario() {
  error.value = '';
  aviso.value = '';

  if (rolCodigo.value === 'AREA' && !idArea.value) {
    error.value = 'Debes seleccionar un área responsable para el rol AREA.';
    return;
  }

  guardando.value = true;
  try {
    const areaPayload = rolCodigo.value === 'AREA' ? Number(idArea.value) : null;

    if (editandoId.value) {
      await usuarioService.actualizar(editandoId.value, {
        nombre: nombre.value.trim(),
        clave: clave.value.trim() ? clave.value : null,
        rolCodigo: rolCodigo.value,
        idArea: areaPayload,
      });
      aviso.value = 'Usuario actualizado correctamente.';
    } else {
      await usuarioService.crear({
        usuario: usuario.value.trim(),
        nombre: nombre.value.trim(),
        clave: clave.value,
        rolCodigo: rolCodigo.value,
        idArea: areaPayload,
      });
      aviso.value = 'Usuario creado correctamente.';
    }

    limpiarFormulario();
    usuarios.value = await usuarioService.listar();
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo guardar el usuario';
  } finally {
    guardando.value = false;
  }
}

async function toggleEstado(u) {
  error.value = '';
  aviso.value = '';
  try {
    const actualizado = await usuarioService.cambiarEstado(u.idUsuario, !u.activo);
    const idx = usuarios.value.findIndex((item) => item.idUsuario === u.idUsuario);
    if (idx !== -1) {
      usuarios.value[idx] = actualizado;
    }
    aviso.value = `Usuario ${actualizado.usuario} ${actualizado.activo ? 'activado' : 'desactivado'}.`;
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo cambiar el estado del usuario';
  }
}

onMounted(cargarDatos);
</script>

<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">Usuarios del sistema</h1>
    </div>
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item">
          <router-link to="/incidencias" class="text-decoration-none text-muted-green">Inicio</router-link>
        </li>
        <li class="breadcrumb-item active text-main" aria-current="page">Usuarios</li>
      </ol>
    </nav>
  </div>

  <div class="contenido">
    <div v-if="error" class="alert alert-danger">{{ error }}</div>
    <div v-if="aviso" class="alert alert-success">{{ aviso }}</div>

    <div class="row g-3">
      <div class="col-12 col-xl-8">
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">
              Usuarios registrados
              <span class="badge text-bg-light border ms-1">{{ usuarios.length }}</span>
            </h3>
          </div>
          <div class="card-body">
            <div v-if="cargando" class="text-center py-4 text-secondary">Cargando usuarios...</div>
            <div v-else class="table-responsive">
              <table class="table table-hover align-middle">
                <thead>
                  <tr>
                    <th>Usuario</th>
                    <th>Nombre</th>
                    <th>Rol</th>
                    <th>Área</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="u in usuarios" :key="u.idUsuario">
                    <td class="fw-semibold">{{ u.usuario }}</td>
                    <td>{{ u.nombre }}</td>
                    <td>{{ u.rolNombre }}</td>
                    <td>{{ u.areaNombre || '-' }}</td>
                    <td>
                      <span class="badge" :class="u.activo ? 'text-bg-success' : 'text-bg-secondary'">
                        {{ u.activo ? 'Activo' : 'Inactivo' }}
                      </span>
                    </td>
                    <td class="text-end">
                      <div class="d-inline-flex gap-1">
                        <button
                          type="button"
                          class="btn btn-sm btn-outline-primary"
                          @click="seleccionarParaEditar(u)"
                        >
                          <i class="bi bi-pencil"></i>
                        </button>
                        <button
                          type="button"
                          class="btn btn-sm"
                          :class="u.activo ? 'btn-outline-danger' : 'btn-outline-success'"
                          :disabled="auth.usuario?.idUsuario === u.idUsuario"
                          :title="u.activo ? 'Desactivar' : 'Activar'"
                          @click="toggleEstado(u)"
                        >
                          <i class="bi" :class="u.activo ? 'bi-person-x' : 'bi-person-check'"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      <div class="col-12 col-xl-4">
        <form class="card card-primary card-outline" @submit.prevent="guardarUsuario">
          <div class="card-header d-flex justify-content-between align-items-center">
            <h3 class="card-title mb-0">
              {{ editandoId ? `Editar usuario (${usuario})` : 'Crear usuario' }}
            </h3>
            <button
              v-if="editandoId"
              type="button"
              class="btn btn-sm btn-outline-secondary"
              @click="limpiarFormulario"
            >
              Cancelar
            </button>
          </div>

          <div class="card-body">
            <label for="nuevoUsuario" class="form-label">Usuario</label>
            <input
              id="nuevoUsuario"
              v-model="usuario"
              type="text"
              class="form-control"
              maxlength="20"
              :disabled="Boolean(editandoId)"
              required
            />

            <label for="nuevoNombre" class="form-label mt-3">Nombre completo</label>
            <input
              id="nuevoNombre"
              v-model="nombre"
              type="text"
              class="form-control"
              maxlength="60"
              required
            />

            <label for="nuevaClave" class="form-label mt-3">
              Contraseña
              <span v-if="editandoId" class="text-secondary small">(dejar vacío para mantener)</span>
            </label>
            <input
              id="nuevaClave"
              v-model="clave"
              type="password"
              class="form-control"
              minlength="4"
              maxlength="60"
              :required="!editandoId"
            />

            <label for="nuevoRol" class="form-label mt-3">Rol</label>
            <select id="nuevoRol" v-model="rolCodigo" class="form-select" required>
              <option v-for="r in roles" :key="r.idRol" :value="r.codigo">
                {{ r.nombre }}
              </option>
            </select>

            <div v-if="rolCodigo === 'AREA'">
              <label for="nuevaArea" class="form-label mt-3">Área responsable</label>
              <select id="nuevaArea" v-model="idArea" class="form-select" required>
                <option value="" disabled>Selecciona un área...</option>
                <option v-for="a in areas" :key="a.idArea" :value="a.idArea">
                  {{ a.nombre }}
                </option>
              </select>
            </div>
          </div>

          <div class="card-footer">
            <button class="btn btn-primary w-100" type="submit" :disabled="guardando">
              <i class="bi me-1" :class="editandoId ? 'bi-save' : 'bi-person-plus'"></i>
              {{ guardando ? 'Guardando...' : editandoId ? 'Guardar cambios' : 'Crear usuario' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
