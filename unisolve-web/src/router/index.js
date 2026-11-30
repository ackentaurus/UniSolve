import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import MainLayout from '../layouts/MainLayout.vue';
import LoginView from '../views/LoginView.vue';
import RegistroView from '../views/RegistroView.vue';
import IncidenciasView from '../views/IncidenciasView.vue';
import NuevaIncidenciaView from '../views/NuevaIncidenciaView.vue';
import DetalleIncidenciaView from '../views/DetalleIncidenciaView.vue';
import EditarIncidenciaView from '../views/EditarIncidenciaView.vue';
import UsuariosView from '../views/UsuariosView.vue';

const routes = [
  {
    path: '/',
    redirect: '/incidencias',
  },
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { publica: true, titulo: 'Iniciar sesión' },
  },
  {
    path: '/registro',
    name: 'registro',
    component: RegistroView,
    meta: { publica: true, titulo: 'Crear cuenta' },
  },
  {
    path: '/',
    component: MainLayout,
    meta: { requiereAuth: true },
    children: [
      {
        path: 'incidencias',
        name: 'incidencias',
        component: IncidenciasView,
        meta: { requiereAuth: true, titulo: 'Consultar incidencias' },
      },
      {
        path: 'incidencias/nueva',
        name: 'incidencias-nueva',
        component: NuevaIncidenciaView,
        meta: { requiereAuth: true, titulo: 'Registrar incidencia' },
      },
      {
        path: 'incidencias/:id',
        name: 'incidencias-detalle',
        component: DetalleIncidenciaView,
        meta: { requiereAuth: true, titulo: 'Detalle de incidencia' },
      },
      {
        path: 'incidencias/:id/editar',
        name: 'incidencias-editar',
        component: EditarIncidenciaView,
        meta: { requiereAuth: true, titulo: 'Editar incidencia' },
      },
      {
        path: 'usuarios',
        name: 'usuarios',
        component: UsuariosView,
        meta: { requiereAuth: true, roles: ['ADMIN'], titulo: 'Gestión de usuarios' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/incidencias',
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to) => {
  const auth = useAuthStore();

  if (auth.token && !auth.usuario) {
    await auth.cargarPerfil();
  }

  if (to.meta.requiereAuth && !auth.estaAutenticado) {
    return { name: 'login' };
  }

  if (to.meta.publica && auth.estaAutenticado) {
    return { name: 'incidencias' };
  }

  if (to.meta.roles && !to.meta.roles.includes(auth.rolCodigo)) {
    return { name: 'incidencias' };
  }

  return true;
});

export default router;
