import { api } from './client';
export const organizationApi = {
  departments: () => api.get('/organization/departments'),
  createDepartment: (body: unknown) => api.post('/organization/departments', body),
  updateDepartment: (id: number, body: unknown) => api.put(`/organization/departments/${id}`, body),
  disableDepartment: (id: number) => api.delete(`/organization/departments/${id}`),
  restoreDepartment: (id: number) => api.post(`/organization/departments/${id}/restore`),
  positions: () => api.get('/organization/positions'),
  createPosition: (body: unknown) => api.post('/organization/positions', body),
  updatePosition: (id: number, body: unknown) => api.put(`/organization/positions/${id}`, body),
  disablePosition: (id: number) => api.delete(`/organization/positions/${id}`),
  restorePosition: (id: number) => api.post(`/organization/positions/${id}/restore`),
};
