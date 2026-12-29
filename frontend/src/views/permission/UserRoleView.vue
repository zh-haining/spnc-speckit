<template>
  <el-card>
    <template #header>
      <div class="card-header"><strong>用户角色</strong><span>用户通过已分配角色获得角色对应的菜单和 CRUD 权限</span></div>
    </template>
    <el-table v-loading="loading" :data="users" stripe>
      <el-table-column prop="username" label="用户" min-width="180" />
      <el-table-column prop="phone" label="手机号" min-width="150" />
      <el-table-column label="角色" min-width="300"><template #default="{ row }"><el-tag v-for="role in assigned(row.id)" :key="role.id" class="role-tag">{{ role.name }}</el-tag><span v-if="!assigned(row.id).length">未分配角色</span></template></el-table-column>
      <el-table-column label="操作" width="130"><template #default="{ row }"><el-button link type="primary" @click="open(row)">分配角色</el-button></template></el-table-column>
    </el-table>
    <el-empty v-if="!loading && !users.length" description="暂无公司用户" />
  </el-card>
  <el-dialog v-model="visible" title="分配用户角色" width="520px">
    <el-checkbox-group v-model="selectedRoleIds"><el-checkbox v-for="role in roles" :key="role.id" :value="role.id">{{ role.name }}（{{ role.code }}）</el-checkbox></el-checkbox-group>
    <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { api } from '../../api/client';
import { permissionApi } from '../../api/permission';

type User = { id: number; username: string; phone?: string | null };
type Role = { id: number; code: string; name: string };
type Link = { roleId: number };
const users = ref<User[]>([]); const roles = ref<Role[]>([]); const links = ref<Record<number, Link[]>>({}); const loading = ref(false); const saving = ref(false); const visible = ref(false); const selectedUser = ref<User | null>(null); const selectedRoleIds = ref<number[]>([]);
function assigned(userId: number) { return (links.value[userId] || []).map((link) => roles.value.find((role) => role.id === link.roleId)).filter((role): role is Role => Boolean(role)); }
async function load() { loading.value = true; try { const [userResponse, roleResponse] = await Promise.all([api.get('/users'), permissionApi.roles()]); users.value = userResponse.data.data; roles.value = roleResponse.data.data; await Promise.all(users.value.map(async (user) => { links.value[user.id] = (await permissionApi.userRoles(user.id)).data.data; })); } catch { users.value = []; } finally { loading.value = false; } }
async function open(user: User) { selectedUser.value = user; selectedRoleIds.value = (links.value[user.id] || []).map((link) => link.roleId); visible.value = true; }
async function save() { if (!selectedUser.value) return; saving.value = true; try { const oldIds = (links.value[selectedUser.value.id] || []).map((link) => link.roleId); for (const id of selectedRoleIds.value.filter((id) => !oldIds.includes(id))) await permissionApi.addUserRole(selectedUser.value!.id, id); for (const id of oldIds.filter((id) => !selectedRoleIds.value.includes(id))) await permissionApi.removeUserRole(selectedUser.value!.id, id); links.value[selectedUser.value.id] = (await permissionApi.userRoles(selectedUser.value.id)).data.data; visible.value = false; ElMessage.success('角色已保存'); } catch (error: any) { ElMessage.error(error.response?.data?.message || '角色保存失败'); } finally { saving.value = false; } }
onMounted(load);
</script>
<style scoped>
.card-header { display: flex; justify-content: space-between; }
.card-header span { color: var(--el-text-color-secondary); font-size: 13px; }
.role-tag { margin-right: 6px; }
</style>
