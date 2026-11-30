import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import { authService } from '../services/authService';

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '');
  const usuario = ref(null);
  const cargandoPerfil = ref(false);

  const estaAutenticado = computed(() => Boolean(token.value));
  const rolCodigo = computed(() => usuario.value?.rolCodigo || '');
  const esAdmin = computed(() => rolCodigo.value === 'ADMIN');
  const esArea = computed(() => rolCodigo.value === 'AREA');
  const esDocente = computed(() => rolCodigo.value === 'DOCENTE');
  const esEstudiante = computed(() => rolCodigo.value === 'ESTUDIANTE');

  const iniciales = computed(() => {
    const nombre = usuario.value?.nombre || usuario.value?.usuario || 'US';
    return nombre
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((p) => p[0]?.toUpperCase() || '')
      .join('');
  });

  function guardarSesion(loginResponse) {
    token.value = loginResponse.token;
    usuario.value = loginResponse.usuario;
    localStorage.setItem('token', loginResponse.token);
  }

  async function iniciarSesion(credenciales) {
    const res = await authService.login(credenciales);
    guardarSesion(res);
    return res;
  }

  async function registrarse(payload) {
    const res = await authService.register(payload);
    guardarSesion(res);
    return res;
  }

  async function cargarPerfil() {
    if (!token.value || cargandoPerfil.value) {
      return null;
    }
    cargandoPerfil.value = true;
    try {
      usuario.value = await authService.me();
      return usuario.value;
    } catch (error) {
      cerrarSesion();
      return null;
    } finally {
      cargandoPerfil.value = false;
    }
  }

  function cerrarSesion() {
    token.value = '';
    usuario.value = null;
    localStorage.removeItem('token');
  }

  return {
    token,
    usuario,
    cargandoPerfil,
    estaAutenticado,
    rolCodigo,
    esAdmin,
    esArea,
    esDocente,
    esEstudiante,
    iniciales,
    iniciarSesion,
    registrarse,
    cargarPerfil,
    cerrarSesion,
  };
});
