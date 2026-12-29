import type { ThemeCode } from '../api/theme';
export function applyTheme(theme: ThemeCode): void {
  document.documentElement.dataset.theme = theme;
}
export function safeTheme(value: unknown): ThemeCode {
  return value === 'dark' ? 'dark' : 'light';
}
