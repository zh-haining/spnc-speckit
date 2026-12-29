import { defineStore } from 'pinia';
import { ref } from 'vue';
import { permissionApi } from '../api/permission';

export interface MenuItem {
  id: number;
  parentId: number | null;
  code: string;
  name: string;
  type: string;
  route?: string;
  sort?: number;
  status?: string;
  children?: MenuItem[];
}

export const usePermissionStore = defineStore('permission', () => {
  const menus = ref<MenuItem[]>([]);
  const roles = ref<Record<string, unknown>[]>([]);
  const granted = ref<Set<string>>(new Set());

  async function load() {
    const response = await permissionApi.effective();
    const source = response.data.data.menus as MenuItem[];
    menus.value = buildTree(source);
    granted.value = new Set(response.data.data.permissions);
  }

  function can(permission: string) {
    return granted.value.has('*') || granted.value.has(permission);
  }

  function buildTree(source: MenuItem[]) {
    const nodes = source.map((item) => ({ ...item, children: [] as MenuItem[] }));
    const byId = new Map(nodes.map((item) => [item.id, item]));
    const roots: MenuItem[] = [];
    for (const node of nodes) {
      if (node.parentId && byId.has(node.parentId)) byId.get(node.parentId)!.children!.push(node);
      else roots.push(node);
    }
    const sort = (items: MenuItem[]) => {
      items.sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0));
      items.forEach((item) => sort(item.children ?? []));
    };
    sort(roots);
    return roots;
  }

  return { menus, roles, granted, load, can };
});
