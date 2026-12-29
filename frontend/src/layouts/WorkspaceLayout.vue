<template>
  <el-container class="workspace-shell">
    <el-aside class="workspace-aside" width="248px">
      <div class="brand">
        <div class="brand-mark">S</div>
        <div class="brand-copy"><strong>SPNC</strong><span>{{ companyLabel }}</span></div>
      </div>
      <div class="workspace-section-label">工作区</div>
      <el-menu :default-active="route.path" router class="workspace-menu">
        <el-menu-item index="/">
          <el-icon><House /></el-icon><span>工作台</span>
        </el-menu-item>
        <el-sub-menu v-if="auth.user?.platformAdmin" index="platform">
          <template #title>
            <el-icon><Setting /></el-icon><span>平台管理</span>
          </template>
          <el-menu-item index="/platform/companies">公司管理</el-menu-item>
          <el-menu-item index="/platform/company-admins">公司管理员</el-menu-item>
        </el-sub-menu>
        <DynamicMenuItem v-for="menu in permission.menus" :key="menu.id" :menu="menu" />
      </el-menu>
      <div class="aside-footer">
        <div class="aside-status"><span class="status-dot"></span><span>系统运行正常</span></div>
        <div class="aside-user">
          <span class="aside-user-avatar">{{ (auth.user?.username || 'U').slice(0, 1).toUpperCase() }}</span>
          <div class="aside-user-copy"><strong>{{ auth.user?.username || '当前用户' }}</strong><span>{{ companyLabel }}</span></div>
          <span class="aside-user-arrow">⌄</span>
        </div>
      </div>
    </el-aside>

    <el-container>
      <el-header class="workspace-header">
        <div class="header-main">
          <div class="breadcrumb">
            <span class="breadcrumb-root">SPNC</span><span class="breadcrumb-separator">/</span><strong>{{ pageTitle }}</strong>
          </div>
          <div class="announcement-bar" aria-label="系统公告">
            <span class="announcement-label">公告</span>
            <span class="announcement-track"><span class="announcement-content">系统运行稳定 · {{ companyLabel }}工作区已就绪 · 请定期检查组织、权限与审计记录 ·</span></span>
          </div>
        </div>
        <div class="header-actions">
          <ThemeSwitcher v-if="!auth.user?.platformAdmin" />
          <el-divider v-if="!auth.user?.platformAdmin" direction="vertical" />
          <div class="user-chip"><span class="user-avatar">{{ (auth.user?.username || 'U').slice(0, 1).toUpperCase() }}</span><span>{{ auth.user?.username || '当前用户' }}</span></div>
          <el-button class="logout-button" link @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="workspace-main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { House, Setting } from '@element-plus/icons-vue';
import DynamicMenuItem from '../components/DynamicMenuItem.vue';
import ThemeSwitcher from '../components/theme/ThemeSwitcher.vue';
import { useAuthStore } from '../stores/auth';
import { useThemeStore } from '../stores/theme';
import { usePermissionStore } from '../stores/permission';
import type { MenuItem } from '../stores/permission';

const auth = useAuthStore();
const theme = useThemeStore();
const permission = usePermissionStore();
const route = useRoute();
const router = useRouter();

const pageTitle = computed(() => {
  if (route.meta.title) return route.meta.title as string;
  return findMenu(permission.menus, route.path)?.name || '工作台';
});

const companyLabel = computed(() => {
  if (auth.user?.platformAdmin) return '平台管理';
  const company = auth.user?.companies?.find((item) => item.id === auth.user?.companyId);
  return company?.name || company?.code || '当前公司';
});

function findMenu(items: MenuItem[], path: string): MenuItem | undefined {
  for (const item of items) {
    if (item.route === path) return item;
    const nested = findMenu(item.children ?? [], path);
    if (nested) return nested;
  }
  return undefined;
}

function handleUnauthorized() {
  router.replace('/login');
}
function handleForbidden() {
  router.replace('/no-permission');
}

onMounted(async () => {
  const restored = await auth.restore();
  if (!restored) {
    router.replace('/login');
    return;
  }
  if (!restored.platformAdmin && !restored.companyId) {
    router.replace('/no-permission');
    return;
  }
  window.addEventListener('spnc:unauthorized', handleUnauthorized);
  window.addEventListener('spnc:forbidden', handleForbidden);
  if (!auth.user?.platformAdmin) await theme.load();
  await permission.load().catch(() => undefined);
});

onUnmounted(() => {
  window.removeEventListener('spnc:unauthorized', handleUnauthorized);
  window.removeEventListener('spnc:forbidden', handleForbidden);
});

async function logout() {
  await auth.logout();
  router.replace('/login');
}
</script>

<style scoped>
.workspace-shell { min-height: 100vh; background: var(--spnc-bg); }
.workspace-aside { position: relative; display: flex; flex-direction: column; overflow: hidden; background: var(--spnc-sidebar); color: var(--spnc-text); border-right: 1px solid var(--spnc-border); transition: width 0.2s ease; }
.brand { display: flex; align-items: center; gap: 12px; height: 72px; padding: 0 22px; border-bottom: 1px solid var(--spnc-border); background: linear-gradient(135deg, #ffffff 0%, #f1f7ff 100%); }
.brand-mark { display: grid; width: 34px; height: 34px; place-items: center; border-radius: 9px; background: linear-gradient(135deg, #2563eb, #38bdf8); color: #fff; font-size: 18px; font-weight: 800; box-shadow: 0 6px 14px rgb(37 99 235 / 20%); }
.brand-copy strong,
.brand-copy span { display: block; }
.brand-copy strong { color: #172033; font-size: 15px; letter-spacing: 0.08em; }
.brand-copy span { max-width: 152px; margin-top: 4px; overflow: hidden; color: #6b7d95; font-size: 11px; text-overflow: ellipsis; white-space: nowrap; }
.workspace-section-label { padding: 20px 22px 8px; color: #91a3ba; font-size: 10px; font-weight: 700; letter-spacing: 0.13em; text-transform: uppercase; }
.workspace-menu,
.workspace-menu :deep(.el-menu),
.workspace-menu :deep(.el-sub-menu .el-menu) { border-right: 0; background: transparent; }
.workspace-menu :deep(.el-sub-menu__title),
.workspace-menu :deep(.el-menu-item) { height: 40px; margin: 2px 10px; border-radius: 7px; color: #52647b; background: transparent; }
.workspace-menu :deep(.el-sub-menu__title:hover),
.workspace-menu :deep(.el-menu-item:hover) { color: var(--spnc-primary); background: #f1f7ff; }
.workspace-menu :deep(.el-menu-item.is-active) { color: var(--spnc-primary); background: var(--spnc-sidebar-active); font-weight: 650; box-shadow: inset 3px 0 0 var(--spnc-primary); }
.workspace-menu :deep(.el-sub-menu .el-menu-item) { min-width: auto; padding-left: 52px; }
.aside-footer { display: grid; gap: 12px; margin: auto 16px 16px; padding-top: 14px; border-top: 1px solid var(--spnc-border); color: var(--spnc-sidebar-muted); font-size: 12px; }
.aside-status { display: flex; align-items: center; gap: 8px; padding: 0 5px; }
.status-dot { width: 7px; height: 7px; flex: 0 0 7px; border-radius: 50%; background: #22c55e; box-shadow: 0 0 0 4px rgb(34 197 94 / 12%); }
.aside-user { display: flex; align-items: center; gap: 9px; padding: 10px; border: 1px solid #cfe0f5; border-radius: 10px; background: linear-gradient(135deg, #f4f8ff 0%, #ffffff 100%); }
.aside-user-avatar { display: grid; width: 30px; height: 30px; flex: 0 0 30px; place-items: center; border-radius: 50%; background: #dbeafe; color: var(--spnc-primary); font-size: 12px; font-weight: 700; }
.aside-user-copy { min-width: 0; flex: 1; }
.aside-user-copy strong,
.aside-user-copy span { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.aside-user-copy strong { color: var(--spnc-text); font-size: 12px; }
.aside-user-copy span { margin-top: 3px; color: var(--spnc-muted); font-size: 10px; }
.aside-user-arrow { color: var(--spnc-muted); font-size: 16px; }
.workspace-header { display: flex; align-items: center; justify-content: space-between; min-height: 82px; height: auto; padding: 11px 26px; border-bottom: 1px solid var(--spnc-border); background: rgb(255 255 255 / 94%); box-shadow: 0 2px 12px rgb(48 87 128 / 5%); }
.header-main { min-width: 0; flex: 1; }
.breadcrumb { display: flex; align-items: center; gap: 10px; color: var(--spnc-muted); font-size: 13px; }
.breadcrumb-root { color: var(--spnc-text); font-weight: 700; }
.breadcrumb-separator { color: var(--spnc-border-strong); }
.breadcrumb strong { color: var(--spnc-text); font-weight: 600; }
.announcement-bar { display: flex; align-items: center; gap: 10px; max-width: 720px; margin-top: 8px; padding: 5px 10px; overflow: hidden; border: 1px solid #cfe4ff; border-radius: 6px; background: linear-gradient(90deg, #eff7ff 0%, #f4fbff 48%, #eefcf8 100%); color: #53708f; font-size: 11px; }
.announcement-label { flex: 0 0 auto; padding: 2px 7px; border-radius: 999px; background: #dbeafe; color: #2563eb; font-size: 10px; font-weight: 700; }
.announcement-track { min-width: 0; overflow: hidden; white-space: nowrap; }
.announcement-content { display: inline-block; padding-left: 100%; animation: announcement-scroll 28s linear infinite; }
.announcement-bar:hover .announcement-content,
.announcement-bar:focus-within .announcement-content { animation-play-state: paused; }
@keyframes announcement-scroll { from { transform: translateX(0); } to { transform: translateX(-100%); } }
.header-actions { display: flex; align-items: center; gap: 12px; margin-left: 20px; }
.user-chip { display: flex; align-items: center; gap: 8px; color: var(--spnc-text); font-size: 13px; font-weight: 600; }
.user-avatar { display: grid; width: 30px; height: 30px; place-items: center; border: 1px solid #cfe0f5; border-radius: 50%; background: var(--spnc-primary-soft); color: var(--spnc-primary); font-size: 12px; }
.logout-button { color: var(--spnc-muted); }
.logout-button:hover { color: #dc2626; }
.workspace-main { min-height: calc(100vh - 82px); padding: 22px 26px 30px; }
@media (prefers-reduced-motion: reduce) { .announcement-content { animation: none; padding-left: 0; } }
@media (max-width: 960px) { .announcement-bar { max-width: 420px; } }
@media (max-width: 760px) {
  .workspace-aside { width: 64px !important; }
  .brand { justify-content: center; padding: 0; }
  .brand-copy,
  .workspace-section-label,
  .aside-footer,
  .workspace-menu :deep(.el-menu-item span),
  .workspace-menu :deep(.el-sub-menu__title span) { display: none; }
  .workspace-menu :deep(.el-sub-menu__title),
  .workspace-menu :deep(.el-menu-item) { justify-content: center; margin-right: 8px; margin-left: 8px; padding: 0; }
  .workspace-header { display: block; padding: 10px 16px; }
  .header-actions { justify-content: flex-end; margin: 9px 0 0; }
  .announcement-bar { max-width: none; }
  .workspace-main { min-height: calc(100vh - 132px); padding: 16px; }
  .breadcrumb-root { display: none; }
}
</style>
