import { api } from './client';
import type { ApiResponse, Company, LoginResult } from '../types/api';
export const authApi = {
  accountCompanies: (account: string) =>
    api.get<ApiResponse<{ platformAdmin: boolean; companies: Company[] }>>('/auth/account-companies', {
      params: { account },
    }),
  login: (companyCode: string, account: string, password: string) =>
    api.post<ApiResponse<LoginResult>>('/auth/login', { companyCode, account, password }),
  me: () => api.get<ApiResponse<LoginResult>>('/auth/me'),
  refresh: () => api.post('/auth/refresh'),
  logout: () => api.post('/auth/logout'),
};
