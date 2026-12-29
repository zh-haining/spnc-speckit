<template>
  <el-sub-menu v-if="menu.children?.length" :index="menuKey">
    <template #title>
      <el-icon><component :is="menuIcon" /></el-icon>
      <span>{{ menu.name }}</span>
    </template>
    <DynamicMenuItem v-for="child in menu.children" :key="child.id" :menu="child" />
  </el-sub-menu>
  <el-menu-item v-else :index="menuPath(menu)">
    <el-icon><component :is="menuIcon" /></el-icon>
    <span>{{ menu.name }}</span>
  </el-menu-item>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import {
  Briefcase,
  Collection,
  Document,
  Grid,
  Menu as MenuIcon,
  Setting,
  User,
} from '@element-plus/icons-vue';
import type { MenuItem } from '../stores/permission';

const props = defineProps<{ menu: MenuItem }>();
const menuKey = computed(() => `menu-${props.menu.id}`);
const menuIcon = computed(() => {
  const code = props.menu.code;
  if (code.startsWith('organization-users')) return User;
  if (code.startsWith('organization-departments')) return Collection;
  if (code.startsWith('organization-positions')) return Briefcase;
  if (code.startsWith('permission-menus')) return Grid;
  if (code.startsWith('permission-roles') || code.startsWith('permission-user-roles')) return Setting;
  if (code === 'audit') return Document;
  if (code === 'organization' || code === 'permission') return Setting;
  return MenuIcon;
});

function menuPath(menu: MenuItem) {
  return menu.route || `/menu/${menu.id}`;
}
</script>
