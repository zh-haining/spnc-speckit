import { defineStore } from 'pinia';
import { ref } from 'vue';
import { api } from '../api/client';
import { authApi } from '../api/auth';
import type { LoginResult } from '../types/api';
export const useAuthStore = defineStore('auth', () => {
  const user = ref<LoginResult | null>(null);
  const loading = ref(false);
  async function login(companyCode: string, account: string, password: string) {
    loading.value = true;
    try {
      const { data } = await authApi.login(companyCode, account, password);
      user.value = data.data;
      return data.data;
    } finally {
      loading.value = false;
    }
  }
  async function restore() {
    try {
      const { data } = await authApi.me();
      user.value = data.data;
      return data.data;
    } catch {
      user.value = null;
      return null;
    }
  }
  async function logout() {
    await api.post('/auth/logout');
    user.value = null;
  }
  return { user, loading, login, restore, logout };
});
