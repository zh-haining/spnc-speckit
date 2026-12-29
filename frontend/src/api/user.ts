import { api } from './client';
export const userApi = {
  list: () => api.get('/users'),
  get: (id: number) => api.get(`/users/${id}`),
  create: (body: unknown) => api.post('/users', body),
  update: (id: number, body: unknown) => api.put(`/users/${id}`, body),
  disable: (id: number) => api.delete(`/users/${id}`),
};
