import { defineStore } from 'pinia';
import { ref } from 'vue';
import { api } from '../api/client';
import type { Company } from '../types/api';
export const useCompanyStore = defineStore('company', () => {
  const current = ref<number | null>(null);
  const companies = ref<Company[]>([]);
  async function load() {
    const { data } = await api.get<{ data: Company[] }>('/auth/companies');
    companies.value = data.data;
  }
  async function select(id: number) {
    await api.post('/auth/company-context', { companyId: String(id) });
    current.value = id;
  }
  return { current, companies, load, select };
});
