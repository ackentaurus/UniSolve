import { ref } from 'vue';
import { API_BASE_URL } from './api';

const MENSAJES_ACCION = {
  CREADA: 'Nueva incidencia registrada',
  EDITADA: 'Incidencia actualizada',
  CANCELADA: 'Incidencia cancelada',
  ASIGNADA: 'Incidencia asignada',
  ESTADO_ACTUALIZADO: 'Estado de incidencia actualizado',
  CERRADA: 'Incidencia cerrada',
  REABIERTA: 'Incidencia reabierta',
  COMENTADA: 'Nuevo comentario en incidencia',
};

export const notificacionesSoportadas = typeof window !== 'undefined' && 'Notification' in window;
export const esContextoSeguro = typeof window !== 'undefined' && window.isSecureContext;
export const permisoNotificaciones = ref(
  notificacionesSoportadas ? Notification.permission : 'unsupported'
);
export const sseConectado = ref(false);

const listeners = new Set();
let eventSource = null;
let swRegistration = null;
let referenciasActivas = 0;

async function registrarServiceWorker() {
  if (typeof navigator === 'undefined' || !('serviceWorker' in navigator) || !window.isSecureContext) {
    return null;
  }
  if (swRegistration) return swRegistration;
  try {
    swRegistration = await navigator.serviceWorker.register('/sw.js');
    return swRegistration;
  } catch {
    return null;
  }
}

export async function solicitarPermisoNotificaciones() {
  if (!notificacionesSoportadas) {
    permisoNotificaciones.value = 'unsupported';
    return 'unsupported';
  }
  if (!window.isSecureContext) {
    return 'insecure';
  }
  await registrarServiceWorker();
  const resultado = await Notification.requestPermission();
  permisoNotificaciones.value = resultado;
  return resultado;
}

async function mostrarNotificacionSistema(evento) {
  if (!notificacionesSoportadas || Notification.permission !== 'granted') {
    return;
  }

  const titulo = MENSAJES_ACCION[evento.accion] || 'Actualización en UniSolve';
  const partes = [];
  if (evento.idIncidencia) partes.push(`#${evento.idIncidencia}`);
  if (evento.titulo) partes.push(evento.titulo);
  if (evento.estado) partes.push(`Estado: ${evento.estado}`);

  const opciones = {
    body: partes.join(' · ') || 'Se registró un cambio en las incidencias.',
    icon: '/favicon.svg',
    badge: '/favicon.svg',
    tag: `unisolve-inc-${evento.idIncidencia || 'general'}`,
    renotify: true,
    data: {
      url: evento.accion === 'CANCELADA' || !evento.idIncidencia
        ? '/incidencias'
        : `/incidencias/${evento.idIncidencia}`,
    },
  };

  try {
    const reg = await registrarServiceWorker();
    if (reg && 'showNotification' in reg) {
      await reg.showNotification(titulo, opciones);
      return;
    }
  } catch {
    // Si falla el Service Worker, intentamos con Notification directa
  }

  try {
    new Notification(titulo, opciones);
  } catch {
    // Algunos navegadores móviles solo permiten notificaciones vía Service Worker
  }
}

export function iniciarRealtime() {
  referenciasActivas += 1;
  registrarServiceWorker();

  if (eventSource) return;

  eventSource = new EventSource(`${API_BASE_URL}/incidencias/stream`);

  eventSource.addEventListener('conectado', () => {
    sseConectado.value = true;
  });

  eventSource.addEventListener('incidencia-actualizada', (msg) => {
    let evento = {};
    try {
      evento = JSON.parse(msg.data);
    } catch {
      return;
    }

    for (const cb of listeners) {
      try {
        cb(evento);
      } catch {
        // Evitar que un listener rompa a los demás
      }
    }

    mostrarNotificacionSistema(evento);
  });

  eventSource.onerror = () => {
    sseConectado.value = false;
  };
}

export function detenerRealtime() {
  referenciasActivas = Math.max(0, referenciasActivas - 1);
  if (referenciasActivas === 0 && eventSource) {
    eventSource.close();
    eventSource = null;
    sseConectado.value = false;
  }
}

export function suscribirIncidenciasRealtime(callback) {
  listeners.add(callback);
  return () => {
    listeners.delete(callback);
  };
}
