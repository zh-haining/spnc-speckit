<template>
  <el-switch
    :model-value="theme.theme === 'dark'"
    active-text="暗色"
    inactive-text="亮色"
    @change="toggle"
  />
</template>
<script setup lang="ts">
import { useThemeStore } from '../../stores/theme';
const theme = useThemeStore();
function toggle(value: boolean | string | number) {
  theme.set(value === true ? 'dark' : 'light');
}
</script>
