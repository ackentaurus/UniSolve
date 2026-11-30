import api from './api';

export const incidenciaService = {
  async listar(params = {}) {
    const { data } = await api.get('/incidencias', { params });
    return data.data;
  },

  async obtenerDetalle(id) {
    const { data } = await api.get(`/incidencias/${id}`);
    return data.data;
  },

  async crear(formData) {
    const { data } = await api.post('/incidencias', formData);
    return data.data;
  },

  async editar(id, payload) {
    const { data } = await api.put(`/incidencias/${id}`, payload);
    return data.data;
  },

  async cancelar(id) {
    const { data } = await api.delete(`/incidencias/${id}`);
    return data;
  },

  async asignar(id, payload) {
    const { data } = await api.patch(`/incidencias/${id}/asignar`, payload);
    return data.data;
  },

  async actualizarEstado(id, payload) {
    const { data } = await api.patch(`/incidencias/${id}/estado`, payload);
    return data.data;
  },

  async cerrar(id) {
    const { data } = await api.patch(`/incidencias/${id}/cerrar`);
    return data.data;
  },

  async reabrir(id, payload = {}) {
    const { data } = await api.patch(`/incidencias/${id}/reabrir`, payload);
    return data.data;
  },

  async comentar(id, payload) {
    const { data } = await api.post(`/incidencias/${id}/comentarios`, payload);
    return data.data;
  },
};
