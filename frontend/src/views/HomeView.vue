<template>
  <div class="home-page">
    <section class="home-intro">
      <div>
        <p class="eyebrow">WORKSPACE OVERVIEW</p>
        <h2>欢迎回来，{{ auth.user?.username || '管理员' }}</h2>
        <p class="intro-copy">{{ companyLabel }} · 这里集中展示账号、权限和常用管理入口。</p>
      </div>
      <div class="intro-meta"><span class="status-dot"></span><span>服务运行正常</span><span class="meta-divider"></span><span>{{ currentDate }}</span></div>
    </section>

    <el-row :gutter="14" class="dashboard-top">
      <el-col :xs="24" :lg="6">
        <el-card class="workspace-card">
          <span class="workspace-badge">当前工作区</span>
          <div class="workspace-number">{{ menuCount }}</div>
          <div class="workspace-caption">项功能已就绪</div>
          <div class="workspace-company">{{ companyLabel }}</div>
          <div class="workspace-status"><span class="state-dot"></span><span>服务运行正常</span></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="18">
        <el-card class="metrics-card">
          <template #header><div class="metrics-header"><div><strong>核心指标</strong><span>账号与权限概览</span></div><span class="section-note">实时数据</span></div></template>
          <div class="metric-grid">
            <div class="metric-item"><span class="metric-label">当前身份</span><strong>{{ auth.user?.platformAdmin ? '平台管理员' : '公司用户' }}</strong><small>权限已同步</small></div>
            <div class="metric-item"><span class="metric-label">可访问公司</span><strong>{{ auth.user?.companies?.length || 0 }}<em> 家</em></strong><small>当前：{{ companyLabel }}</small></div>
            <div class="metric-item"><span class="metric-label">可用菜单</span><strong>{{ menuCount }}<em> 项</em></strong><small>已按角色加载</small></div>
            <div class="metric-item"><span class="metric-label">权限状态</span><strong class="metric-success">已启用</strong><small>访问控制正常</small></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="section-heading"><div><h3>管理工作台</h3><p>从常用功能开始，快速完成日常管理任务</p></div><div class="context-state"><span class="state-dot"></span><span>数据服务在线</span></div></div>

    <el-row :gutter="12" class="content-row">
      <el-col :xs="24" :lg="16">
        <el-card class="quick-card">
          <template #header><div class="card-header"><div><strong>快捷入口</strong><span>常用管理功能</span></div><span class="entry-count">{{ shortcuts.length }} 项</span></div></template>
          <el-row :gutter="10">
            <el-col v-for="item in shortcuts" :key="item.path" :xs="24" :sm="12" :lg="8">
              <router-link :to="item.path" class="shortcut"><div class="shortcut-icon"><component :is="item.icon" /></div><div class="shortcut-content"><strong>{{ item.title }}</strong><p>{{ item.description }}</p></div><span class="shortcut-arrow">→</span></router-link>
            </el-col>
          </el-row>
          <el-empty v-if="!shortcuts.length" description="暂无可用功能" :image-size="72" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="notice-card">
          <template #header><div class="card-header"><div><strong>管理提示</strong><span>今日关注</span></div><span class="notice-mark">●</span></div></template>
          <div class="notice-list">
            <div class="notice-item"><span class="notice-index">01</span><div><strong>检查权限变更</strong><p>建议定期查看角色与菜单授权范围。</p></div></div>
            <div class="notice-item"><span class="notice-index">02</span><div><strong>关注审计记录</strong><p>重要管理操作都会保留可追溯记录。</p></div></div>
            <div class="notice-item"><span class="notice-index">03</span><div><strong>维护组织信息</strong><p>保持公司、部门和岗位信息准确。</p></div></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { Briefcase, Lock, User } from '@element-plus/icons-vue';
import { useAuthStore } from '../stores/auth';
import { usePermissionStore, type MenuItem } from '../stores/permission';

const auth = useAuthStore();
const permission = usePermissionStore();
const currentDate = new Intl.DateTimeFormat('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' }).format(new Date());
const menuCount = computed(() => flattenMenus(permission.menus).filter((menu) => menu.route && menu.type !== 'ACTION').length);
const companyLabel = computed(() => {
  if (auth.user?.platformAdmin) return '平台管理';
  const company = auth.user?.companies?.find((item) => item.id === auth.user?.companyId);
  return company?.name || company?.code || '当前公司';
});

type Shortcut = { path: string; title: string; description: string; icon: typeof Lock };

function flattenMenus(menus: MenuItem[]): MenuItem[] {
  return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children ?? [])]);
}

const shortcuts = computed<Shortcut[]>(() => {
  const items = flattenMenus(permission.menus)
    .filter((menu) => menu.route && menu.type !== 'ACTION')
    .slice(0, 6)
    .map((menu) => ({
      path: menu.route!,
      title: menu.name,
      description: `进入${menu.name}`,
      icon: Lock,
    }));
  if (auth.user?.platformAdmin) {
    items.unshift(
      { path: '/platform/companies', title: '公司管理', description: '维护平台公司信息', icon: Briefcase },
      { path: '/platform/company-admins', title: '公司管理员', description: '维护公司管理员账号', icon: User },
    );
  }
  return items;
});
</script>

<style scoped>
.home-page { max-width: 1320px; margin: 0 auto; }
.home-intro { display: flex; align-items: flex-end; justify-content: space-between; padding: 2px 0 20px; border-bottom: 1px solid var(--spnc-border); }
.eyebrow { margin: 0 0 8px; color: var(--spnc-primary); font-size: 10px; font-weight: 800; letter-spacing: 0.14em; }
.home-intro h2 { margin: 0; color: var(--spnc-text); font-size: clamp(24px, 3vw, 30px); letter-spacing: -0.03em; }
.intro-copy { margin: 8px 0 0; color: var(--spnc-muted); font-size: 13px; }
.intro-meta { display: flex; align-items: center; gap: 9px; color: var(--spnc-muted); font-size: 12px; white-space: nowrap; }
.status-dot { width: 7px; height: 7px; flex: 0 0 7px; border-radius: 50%; background: var(--spnc-success); box-shadow: 0 0 0 4px rgb(22 128 60 / 12%); }
.meta-divider { width: 1px; height: 14px; margin: 0 3px; background: var(--spnc-border); }
.dashboard-top { margin-top: 14px; }
.workspace-card { min-height: 240px; padding: 20px; border-color: #bdd4ff; background: linear-gradient(145deg, #e8f1ff 0%, #f4f8ff 56%, #ffffff 100%); box-shadow: 0 8px 24px rgb(37 99 235 / 9%); }
.workspace-badge { display: inline-flex; padding: 5px 9px; border: 1px solid #a9c9ff; border-radius: 999px; background: #dbeafe; color: var(--spnc-primary); font-size: 11px; font-weight: 700; }
.workspace-number { margin-top: 30px; color: #0f2d66; font-size: 44px; font-weight: 750; line-height: 1; letter-spacing: -0.06em; }
.workspace-caption { margin-top: 10px; color: #546b8b; font-size: 13px; }
.workspace-company { margin-top: 22px; overflow: hidden; color: var(--spnc-primary); font-size: 14px; font-weight: 700; text-overflow: ellipsis; white-space: nowrap; }
.workspace-status { display: flex; align-items: center; gap: 8px; margin-top: 12px; color: var(--spnc-success); font-size: 12px; font-weight: 600; }
.metrics-card { min-height: 240px; }
.metrics-header { display: flex; align-items: baseline; justify-content: space-between; }
.metrics-header > div { display: flex; align-items: baseline; gap: 10px; }
.metrics-header strong { color: var(--spnc-text); font-size: 16px; }
.metrics-header span { color: var(--spnc-muted); font-size: 12px; }
.metric-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; padding: 0 2px 2px; }
.metric-item { min-height: 140px; padding: 16px; border: 1px solid var(--spnc-border); border-radius: 9px; background: linear-gradient(180deg, #ffffff 0%, #f8fbff 100%); }
.metric-label,
.metric-item small { display: block; color: var(--spnc-muted); font-size: 11px; }
.metric-item strong { display: block; margin-top: 16px; color: var(--spnc-text); font-size: 22px; letter-spacing: -0.03em; }
.metric-item strong em { color: var(--spnc-muted); font-size: 11px; font-style: normal; font-weight: 400; letter-spacing: 0; }
.metric-item small { margin-top: 10px; }
.metric-success { color: var(--spnc-success) !important; font-size: 18px !important; }
.section-heading { display: flex; align-items: center; justify-content: space-between; margin: 20px 0 10px; }
.section-heading h3 { margin: 0; color: var(--spnc-text); font-size: 16px; }
.section-heading p { margin: 4px 0 0; color: var(--spnc-muted); font-size: 12px; }
.section-note { color: var(--spnc-primary); font-size: 11px; }
.summary-row { margin-bottom: 14px; }
.summary-card { display: flex; align-items: center; gap: 12px; min-height: 94px; padding: 14px; }
.summary-icon { display: grid; width: 36px; height: 36px; flex: 0 0 36px; place-items: center; border-radius: 9px; font-size: 17px; }
.summary-icon.blue { color: #2563eb; background: #eff6ff; }
.summary-icon.green { color: #16803c; background: #ecfdf3; }
.summary-icon.purple { color: #7c3aed; background: #f5f3ff; }
.summary-icon.orange { color: #b45309; background: #fffbeb; }
.summary-label { color: var(--spnc-muted); font-size: 11px; }
.summary-value { margin-top: 4px; color: var(--spnc-text); font-size: 18px; font-weight: 700; letter-spacing: -0.02em; }
.summary-value small { color: var(--spnc-muted); font-size: 11px; font-weight: 400; letter-spacing: 0; }
.summary-detail { margin-top: 4px; color: var(--spnc-muted); font-size: 11px; }
.status-value { color: var(--spnc-success); font-size: 15px; }
.content-row { margin-bottom: 0; }
.quick-card,
.notice-card { height: 100%; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-header > div { display: flex; align-items: baseline; gap: 9px; }
.card-header strong { color: var(--spnc-text); font-size: 15px; }
.card-header span { color: var(--spnc-muted); font-size: 12px; }
.entry-count { padding: 3px 8px; border: 1px solid var(--spnc-border); border-radius: 999px; background: var(--spnc-surface-muted); color: var(--spnc-muted); }
.notice-mark { color: #f59e0b !important; font-size: 11px !important; }
.shortcut { display: flex; align-items: center; gap: 11px; min-height: 68px; margin-bottom: 10px; padding: 12px; border: 1px solid var(--spnc-border); border-radius: 7px; color: inherit; text-decoration: none; transition: border-color 0.15s, background 0.15s, transform 0.15s, box-shadow 0.15s; }
.shortcut:hover { border-color: #93c5fd; background: var(--spnc-primary-soft); box-shadow: 0 4px 12px rgb(37 99 235 / 8%); transform: translateY(-1px); }
.shortcut:focus-visible { outline: 3px solid rgb(37 99 235 / 25%); outline-offset: 2px; }
.shortcut-icon { display: grid; width: 32px; height: 32px; flex: 0 0 32px; place-items: center; border-radius: 8px; background: var(--spnc-primary-soft); color: var(--spnc-primary); font-size: 16px; }
.shortcut-content { min-width: 0; flex: 1; }
.shortcut-content strong { color: var(--spnc-text); font-size: 13px; }
.shortcut-content p { margin: 4px 0 0; overflow: hidden; color: var(--spnc-muted); font-size: 11px; text-overflow: ellipsis; white-space: nowrap; }
.shortcut-arrow { color: var(--spnc-muted); font-size: 17px; transition: color 0.15s, transform 0.15s; }
.shortcut:hover .shortcut-arrow { color: var(--spnc-primary); transform: translateX(2px); }
.notice-list { display: grid; gap: 4px; }
.notice-item { display: flex; gap: 11px; padding: 12px 2px; border-bottom: 1px solid var(--spnc-border); }
.notice-item:last-child { border-bottom: 0; }
.notice-index { color: var(--spnc-primary); font-size: 11px; font-weight: 700; }
.notice-item strong { color: var(--spnc-text); font-size: 13px; }
.notice-item p { margin: 5px 0 0; color: var(--spnc-muted); font-size: 11px; line-height: 1.5; }
@media (max-width: 960px) { .metric-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 760px) {
  .home-intro { display: block; }
  .intro-meta { margin-top: 16px; }
  .metric-grid { grid-template-columns: 1fr 1fr; gap: 8px; }
  .metric-item { min-height: 118px; padding: 12px; }
  .metric-item strong { margin-top: 12px; font-size: 18px; }
  .section-heading .context-state { padding: 0; }
}
</style>
