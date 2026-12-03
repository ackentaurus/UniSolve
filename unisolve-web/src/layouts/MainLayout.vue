<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import {
  detenerRealtime,
  esContextoSeguro,
  iniciarRealtime,
  notificacionesSoportadas,
  permisoNotificaciones,
  solicitarPermisoNotificaciones,
} from '../services/realtimeService';

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();

const sidebarMovilAbierto = ref(false);
const sidebarMinimizado = ref(false);
const esPantallaCompleta = ref(false);

const etiquetaRol = computed(() => {
  if (!auth.usuario) return '';
  const base = auth.usuario.rolNombre || auth.usuario.rolCodigo;
  return auth.usuario.areaNombre ? `${base} · ${auth.usuario.areaNombre}` : base;
});

const itemsMenu = computed(() => {
  const base = [
    {
      to: '/incidencias',
      icono: 'bi-card-list',
      texto: 'Incidencias',
      activo: route.path.startsWith('/incidencias') && route.path !== '/incidencias/nueva',
    },
    {
      to: '/incidencias/nueva',
      icono: 'bi-plus-circle',
      texto: 'Registrar incidencia',
      activo: route.path === '/incidencias/nueva',
    },
  ];
  if (auth.esAdmin) {
    base.push({
      to: '/usuarios',
      icono: 'bi-people',
      texto: 'Usuarios',
      activo: route.path.startsWith('/usuarios'),
    });
  }
  return base;
});

watch(
  () => route.fullPath,
  () => {
    sidebarMovilAbierto.value = false;
  }
);

function toggleSidebarEscritorio() {
  sidebarMinimizado.value = !sidebarMinimizado.value;
  document.body.classList.toggle('sidebar-minimized', sidebarMinimizado.value);
}

function togglePantallaCompleta() {
  if (document.fullscreenElement) {
    document.exitFullscreen();
  } else {
    document.documentElement.requestFullscreen().catch(() => {});
  }
}

function alCambiarFullscreen() {
  esPantallaCompleta.value = Boolean(document.fullscreenElement);
}

function cerrarSesion() {
  auth.cerrarSesion();
  router.push({ name: 'login' });
}

const tituloNotificaciones = computed(() => {
  if (!notificacionesSoportadas) return 'Este navegador no soporta notificaciones del sistema';
  if (!esContextoSeguro) return 'Notificaciones del sistema requieren HTTPS en red local';
  if (permisoNotificaciones.value === 'granted') return 'Notificaciones del sistema activadas';
  if (permisoNotificaciones.value === 'denied') return 'Notificaciones bloqueadas en el navegador';
  return 'Activar notificaciones del sistema';
});

const iconoNotificaciones = computed(() => {
  if (!notificacionesSoportadas || !esContextoSeguro || permisoNotificaciones.value === 'denied') {
    return 'bi-bell-slash';
  }
  if (permisoNotificaciones.value === 'granted') {
    return 'bi-bell-fill text-success';
  }
  return 'bi-bell';
});

async function activarNotificaciones() {
  const resultado = await solicitarPermisoNotificaciones();
  if (resultado === 'insecure') {
    window.alert('Para recibir notificaciones del sistema en otro dispositivo de la LAN, la web debe abrirse por HTTPS.');
  } else if (resultado === 'denied') {
    window.alert('Las notificaciones están bloqueadas. Habilítalas desde la configuración de permisos del navegador.');
  }
}

onMounted(() => {
  document.addEventListener('fullscreenchange', alCambiarFullscreen);
  iniciarRealtime();
});

onUnmounted(() => {
  document.body.classList.remove('sidebar-minimized');
  document.removeEventListener('fullscreenchange', alCambiarFullscreen);
  detenerRealtime();
});
</script>

<template>
  <div class="sidebar-overlay" :class="{ show: sidebarMovilAbierto }" @click="sidebarMovilAbierto = false"></div>

  <aside class="sidebar-wrapper" :class="{ show: sidebarMovilAbierto }">
    <router-link to="/incidencias" class="sidebar-brand">
      <i class="bi bi-shield-check"></i>
      <span><b>Uni</b>Solve</span>
    </router-link>

    <div class="flex-grow-1 overflow-y-auto">
      <div class="sidebar-menu-section">
        <div class="sidebar-menu-title">Menú</div>
        <ul class="sidebar-menu-list">
          <li v-for="item in itemsMenu" :key="item.to" class="sidebar-menu-item">
            <router-link
              :to="item.to"
              class="sidebar-menu-link"
              :class="{ active: item.activo }"
              :title="item.texto"
            >
              <i class="bi" :class="item.icono"></i>
              <span>{{ item.texto }}</span>
            </router-link>
          </li>
        </ul>
      </div>
    </div>

    <div class="sidebar-profile">
      <span class="avatar-iniciales sidebar-profile-img" aria-hidden="true">{{ auth.iniciales }}</span>
      <div class="sidebar-profile-info">
        <div class="sidebar-profile-name">{{ auth.usuario?.nombre }}</div>
        <div class="sidebar-profile-email">{{ etiquetaRol }}</div>
      </div>
    </div>
  </aside>

  <div class="main-wrapper">
    <header class="navbar-custom">
      <div class="navbar-left">
        <button
          class="btn-desktop-toggle d-none d-xl-flex align-items-center justify-content-center me-3"
          type="button"
          aria-label="Minimizar menú"
          @click="toggleSidebarEscritorio"
        >
          <i class="bi" :class="sidebarMinimizado ? 'bi-chevron-bar-right' : 'bi-chevron-bar-left'"></i>
        </button>
        <button
          class="sidebar-toggle-btn me-2"
          type="button"
          aria-label="Mostrar u ocultar menú"
          @click="sidebarMovilAbierto = !sidebarMovilAbierto"
        >
          <i class="bi bi-list"></i>
        </button>
        <router-link
          to="/incidencias/nueva"
          class="btn-quick-action text-decoration-none"
          aria-label="Nueva incidencia"
          title="Nueva incidencia"
        >
          <i class="bi bi-plus-lg"></i>
          <span class="d-none d-sm-inline">Nueva incidencia</span>
        </router-link>
      </div>

      <div class="navbar-actions">
        <button
          class="navbar-action-btn me-1"
          type="button"
          :aria-label="tituloNotificaciones"
          :title="tituloNotificaciones"
          @click="activarNotificaciones"
        >
          <i class="bi" :class="iconoNotificaciones"></i>
        </button>

        <button
          class="navbar-action-btn me-1"
          type="button"
          aria-label="Pantalla completa"
          @click="togglePantallaCompleta"
        >
          <i class="bi" :class="esPantallaCompleta ? 'bi-fullscreen-exit' : 'bi-arrows-fullscreen'"></i>
        </button>

        <div class="dropdown ms-2">
          <button
            id="profile-dropdown"
            class="navbar-profile-btn dropdown-toggle"
            type="button"
            data-bs-toggle="dropdown"
            aria-expanded="false"
          >
            <span class="avatar-iniciales navbar-profile-img" aria-hidden="true">{{ auth.iniciales }}</span>
            <span class="navbar-profile-name d-none d-md-inline">{{ auth.usuario?.usuario }}</span>
            <i class="bi bi-chevron-down navbar-profile-caret"></i>
          </button>
          <ul class="dropdown-menu dropdown-menu-end dropdown-menu-profile" aria-labelledby="profile-dropdown">
            <li class="dropdown-header">
              {{ auth.usuario?.nombre }}
              <br />
              <small class="text-muted-green fw-normal">{{ etiquetaRol }}</small>
            </li>
            <li><hr class="dropdown-divider" /></li>
            <li>
              <button type="button" class="dropdown-item text-danger" @click="cerrarSesion">
                <i class="bi bi-box-arrow-right"></i> Cerrar sesión
              </button>
            </li>
          </ul>
        </div>
      </div>
    </header>

    <main>
      <router-view />
    </main>

    <footer class="footer-custom">
      <div class="footer-left">
        <span class="footer-logo"><i class="bi bi-shield-check"></i> UniSolve</span>
        <span class="footer-separator">|</span>
        <span class="footer-copy">Universidad Nacional de Cañete · 2026</span>
      </div>
      <div class="footer-right">Desarrollo Web Full Stack · Ciclo IV</div>
    </footer>
  </div>
</template>
