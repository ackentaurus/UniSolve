import api from './api';

export const usuarioService = {
  async listar() {
    const { data } = await api.get('/usuarios');
    return data.data;
  },

  async crear(payload) {
    const { data } = await api.post('/usuarios', payload);
    return data.data;
  },

  async actualizar(id, payload) {
    const { data } = await api.put(`/usuarios/${id}`, payload);
    return data.data;
  },

  async cambiarEstado(id, activo) {
    const { data } = await api.patch(`/usuarios/${id}/estado`, { activo });
    return data.data;
  },
};
