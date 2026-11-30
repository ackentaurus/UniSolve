import api from './api';

export const catalogoService = {
  async listarRoles() {
    const { data } = await api.get('/catalogos/roles');
    return data.data;
  },

  async listarAreas() {
    const { data } = await api.get('/catalogos/areas');
    return data.data;
  },

  async listarEstados() {
    const { data } = await api.get('/catalogos/estados');
    return data.data;
  },

  async listarCategorias() {
    const { data } = await api.get('/catalogos/categorias');
    return data.data;
  },
};
