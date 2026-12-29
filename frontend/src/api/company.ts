import { api } from './client';
export const companyApi = {
  list: () => api.get('/companies'),
  create: (body: unknown) => api.post('/companies', body),
  update: (id: number, body: unknown) => api.put(`/companies/${id}`, body),
  disable: (id: number) => api.delete(`/companies/${id}`),
  restore: (id: number) => api.post(`/companies/${id}/restore`),
  grants: (companyId: number) => api.get(`/companies/${companyId}/grants`),
  createGrant: (companyId: number, body: unknown) =>
    api.post(`/companies/${companyId}/grants`, body),
  updateGrant: (companyId: number, id: number, body: unknown) =>
    api.put(`/companies/${companyId}/grants/${id}`, body),
  disableGrant: (companyId: number, id: number) =>
    api.delete(`/companies/${companyId}/grants/${id}`),
  restoreGrant: (companyId: number, id: number) =>
    api.post(`/companies/${companyId}/grants/${id}/restore`),
};
