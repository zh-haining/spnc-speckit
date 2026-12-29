import { defineStore } from 'pinia';
import { ref } from 'vue';
import { themeApi, type ThemeCode } from '../api/theme';
import { applyTheme, safeTheme } from '../theme/theme-manager';
export const useThemeStore = defineStore('theme', () => {
  const theme = ref<ThemeCode>('light');
  function apply(value: ThemeCode) {
    theme.value = value;
    applyTheme(value);
  }
  async function load() {
    try {
      const { data } = await themeApi.get();
      apply(safeTheme(data.data.themeCode));
    } catch {
      apply('light');
    }
  }
  async function set(value: ThemeCode) {
    try {
      await themeApi.set(value);
      apply(value);
    } catch {
      apply('light');
    }
  }
  return { theme, apply, load, set };
});
