import { createRouter, createWebHistory } from 'vue-router';
import { api } from '../api/client';

let sessionChecked = false;

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: () => import('../views/auth/LoginView.vue') },
    { path: '/no-permission', component: () => import('../views/NoPermissionView.vue') },
    {
      path: '/',
      component: () => import('../layouts/WorkspaceLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', component: () => import('../views/HomeView.vue'), meta: { title: '工作台' } },
        {
          path: 'platform/companies',
          component: () => import('../views/platform/CompanyView.vue'),
          meta: { title: '公司管理' },
        },
        {
          path: 'platform/company-admins',
          component: () => import('../views/platform/UserView.vue'),
          meta: { title: '公司管理员' },
        },
        {
          path: 'organization/users',
          component: () => import('../views/platform/UserView.vue'),
          meta: { title: '用户管理' },
        },
        {
          path: 'organization/departments',
          component: () => import('../views/organization/DepartmentView.vue'),
          meta: { title: '部门管理' },
        },
        {
          path: 'organization/positions',
          component: () => import('../views/organization/PositionView.vue'),
          meta: { title: '岗位管理' },
        },
        {
          path: 'permission/user-roles',
          component: () => import('../views/permission/UserRoleView.vue'),
          meta: { title: '用户角色' },
        },
        {
          path: 'permission/menus',
          component: () => import('../views/permission/MenuView.vue'),
          meta: { title: '菜单管理' },
        },
        {
          path: 'permission/roles',
          component: () => import('../views/permission/RoleView.vue'),
          meta: { title: '角色管理' },
        },
        {
          path: 'audit-logs',
          component: () => import('../views/audit/AuditView.vue'),
          meta: { title: '审计日志' },
        },
        {
          path: ':pathMatch(.*)*',
          component: () => import('../views/DynamicMenuView.vue'),
        },
      ],
    },
  ],
});

router.beforeEach(async (to) => {
  if (!to.meta.requiresAuth || sessionChecked) return true;
  try {
    const response = await api.get('/auth/me');
    if (!response.data?.data) throw new Error('invalid session response');
    sessionChecked = true;
    return true;
  } catch {
    return '/login';
  }
});
