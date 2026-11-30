<script setup>
import { ref } from 'vue';
import { useAuthStore } from '../stores/auth';
import '../assets/css/login.css';

const auth = useAuthStore();

const nombre = ref('');
const usuario = ref('');
const rolCodigo = ref('ESTUDIANTE');
const clave = ref('');
const clave2 = ref('');
const mostrarClave = ref(false);
const mostrarClave2 = ref(false);
const validado = ref(false);
const cargando = ref(false);
const error = ref('');
const exito = ref('');

async function enviar() {
  validado.value = true;
  error.value = '';
  exito.value = '';

  if (!nombre.value.trim() || !usuario.value.trim() || clave.value.length < 4) {
    error.value = 'Completa todos los campos (contraseña mínimo 4 caracteres).';
    return;
  }

  if (clave.value !== clave2.value) {
    error.value = 'Las contraseñas no coinciden.';
    return;
  }

  cargando.value = true;
  try {
    await auth.registrarse({
      nombre: nombre.value.trim(),
      usuario: usuario.value.trim(),
      rolCodigo: rolCodigo.value,
      clave: clave.value,
    });
    exito.value =
      'Cuenta creada correctamente. Un administrador debe habilitarla antes de que puedas iniciar sesión.';
    nombre.value = '';
    usuario.value = '';
    rolCodigo.value = 'ESTUDIANTE';
    clave.value = '';
    clave2.value = '';
    validado.value = false;
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo completar el registro';
  } finally {
    cargando.value = false;
  }
}
</script>

<template>
  <main class="login-wrapper">
    <div class="login-bg-shape login-bg-shape-1"></div>
    <div class="login-bg-shape login-bg-shape-2"></div>

    <div class="login-card">
      <router-link to="/login" class="login-brand text-decoration-none">
        <i class="bi bi-shield-check"></i>
        <span><b>Uni</b>Solve</span>
      </router-link>
      <p class="login-subtitle">Crea tu cuenta para registrar incidencias</p>

      <form :class="{ 'was-validated': validado }" novalidate @submit.prevent="enviar">
        <div class="login-form-group">
          <label for="nombre" class="login-form-label">Nombre completo</label>
          <div class="login-input-group">
            <i class="bi bi-person-vcard input-icon"></i>
            <input
              id="nombre"
              v-model="nombre"
              type="text"
              class="login-input"
              placeholder="Nombre completo"
              maxlength="60"
              required
            />
          </div>
          <div class="invalid-feedback">Ingresa tu nombre completo.</div>
        </div>

        <div class="login-form-group">
          <label for="usuario" class="login-form-label">Usuario</label>
          <div class="login-input-group">
            <i class="bi bi-person input-icon"></i>
            <input
              id="usuario"
              v-model="usuario"
              type="text"
              class="login-input"
              placeholder="3 a 20 caracteres"
              maxlength="20"
              autocomplete="username"
              required
            />
          </div>
          <div class="invalid-feedback">Ingresa un usuario.</div>
        </div>

        <div class="login-form-group">
          <label for="rol" class="login-form-label">Tipo de usuario</label>
          <div class="login-input-group">
            <i class="bi bi-mortarboard input-icon"></i>
            <select id="rol" v-model="rolCodigo" class="login-input" required>
              <option value="ESTUDIANTE">Estudiante</option>
              <option value="DOCENTE">Docente/Personal</option>
            </select>
          </div>
        </div>

        <div class="login-form-group">
          <label for="clave" class="login-form-label">Contraseña</label>
          <div class="login-input-group">
            <i class="bi bi-lock input-icon"></i>
            <input
              id="clave"
              v-model="clave"
              :type="mostrarClave ? 'text' : 'password'"
              class="login-input login-input-password"
              placeholder="Mínimo 4 caracteres"
              minlength="4"
              autocomplete="new-password"
              required
            />
            <button
              type="button"
              class="password-toggle-btn"
              aria-label="Mostrar contraseña"
              @click="mostrarClave = !mostrarClave"
            >
              <i class="bi" :class="mostrarClave ? 'bi-eye-slash' : 'bi-eye'"></i>
            </button>
          </div>
          <div class="invalid-feedback">Ingresa una contraseña (mínimo 4 caracteres).</div>
        </div>

        <div class="login-form-group">
          <label for="clave2" class="login-form-label">Repetir contraseña</label>
          <div class="login-input-group">
            <i class="bi bi-lock-fill input-icon"></i>
            <input
              id="clave2"
              v-model="clave2"
              :type="mostrarClave2 ? 'text' : 'password'"
              class="login-input login-input-password"
              placeholder="Repite la contraseña"
              minlength="4"
              autocomplete="new-password"
              required
            />
            <button
              type="button"
              class="password-toggle-btn"
              aria-label="Mostrar contraseña"
              @click="mostrarClave2 = !mostrarClave2"
            >
              <i class="bi" :class="mostrarClave2 ? 'bi-eye-slash' : 'bi-eye'"></i>
            </button>
          </div>
          <div class="invalid-feedback">Repite la contraseña.</div>
        </div>

        <div v-if="error" class="alert alert-danger">{{ error }}</div>
        <div v-if="exito" class="alert alert-success">{{ exito }}</div>

        <button type="submit" class="btn-login" :disabled="cargando">
          <span>{{ cargando ? 'Creando cuenta...' : 'Crear cuenta' }}</span>
          <i class="bi bi-arrow-right"></i>
        </button>
      </form>

      <p class="login-footer-text">
        ¿Ya tienes cuenta? <router-link to="/login">Inicia sesión</router-link>
      </p>
    </div>
  </main>
</template>
