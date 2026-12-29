<template>
  <el-card>
    <el-result
      icon="info"
      :title="menu?.name || '功能菜单'"
      sub-title="该菜单已由当前公司菜单配置提供"
    />
  </el-card>
</template>
<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import { usePermissionStore, type MenuItem } from '../stores/permission';
const route = useRoute();
const permission = usePermissionStore();
function find(items: MenuItem[]): MenuItem | undefined {
  for (const item of items) {
    if (item.route === route.path || `/menu/${item.id}` === route.path) return item;
    const result = find(item.children ?? []);
    if (result) return result;
  }
  return undefined;
}
const menu = computed(() => find(permission.menus));
</script>
