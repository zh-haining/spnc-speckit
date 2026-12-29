import { api } from './client';
export type ThemeCode = 'light' | 'dark';
export const themeApi = {
  get: () => api.get<{ data: { themeCode: ThemeCode } }>('/theme'),
  set: (theme: ThemeCode) => api.put('/theme', { theme }),
};
