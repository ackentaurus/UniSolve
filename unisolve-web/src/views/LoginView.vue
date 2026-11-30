<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import '../assets/css/login.css';

const router = useRouter();
const auth = useAuthStore();

const usuario = ref('');
const clave = ref('');
const mostrarClave = ref(false);
const cargando = ref(false);
const error = ref('');

async function enviar() {
  error.value = '';
  cargando.value = true;
  try {
    await auth.iniciarSesion({
      usuario: usuario.value.trim(),
      clave: clave.value,
    });
    router.push({ name: 'incidencias' });
  } catch (err) {
    error.value = err.response?.data?.message || 'No se pudo iniciar sesión';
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
      <p class="login-subtitle">Inicia sesión para reportar y seguir incidencias del campus</p>

      <form @submit.prevent="enviar">
        <div class="login-form-group">
          <label for="usuario" class="login-form-label">Usuario</label>
          <div class="login-input-group">
            <i class="bi bi-person input-icon"></i>
            <input
              id="usuario"
              v-model="usuario"
              type="text"
              class="login-input"
              placeholder="Tu usuario"
              autocomplete="username"
              required
            />
          </div>
        </div>

        <div class="login-form-group">
          <label for="clave" class="login-form-label">Contraseña</label>
          <div class="login-input-group">
            <i class="bi bi-shield-lock input-icon"></i>
            <input
              id="clave"
              v-model="clave"
              :type="mostrarClave ? 'text' : 'password'"
              class="login-input login-input-password"
              placeholder="••••••••"
              autocomplete="current-password"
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
        </div>

        <div v-if="error" class="alert alert-danger">{{ error }}</div>

        <button type="submit" class="btn-login" :disabled="cargando">
          <span>{{ cargando ? 'Ingresando...' : 'Ingresar' }}</span>
          <i class="bi bi-arrow-right"></i>
        </button>
      </form>

      <p class="login-footer-text">
        ¿No tienes cuenta? <router-link to="/registro">Regístrate</router-link>
      </p>
      <p class="ayuda text-center mb-0">Prueba: estudiante / docente / admin / area · clave 1234</p>
    </div>
  </main>
</template>
