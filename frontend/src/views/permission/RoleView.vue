<template>
  <el-card
    ><template #header
      ><div class="card-header">
        <strong>角色管理</strong
        ><el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
      </div></template
    ><el-table v-loading="loading" :data="items" stripe
      ><el-table-column prop="code" label="编码" min-width="150" /><el-table-column
        prop="name"
        label="名称"
        min-width="180"
      /><el-table-column prop="description" label="描述" min-width="220" /><el-table-column
        label="状态"
        width="100"
        ><template #default="{ row }"
          ><el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{
            row.status === 'ENABLED' ? '启用' : '停用'
          }}</el-tag></template
        ></el-table-column
      ><el-table-column label="操作" width="260" fixed="right"
        ><template #default="{ row }"
          ><el-button link type="primary" @click="openEdit(row)">编辑</el-button
          ><el-button link type="primary" @click="openMatrix(row)">权限配置</el-button
          ><el-button v-if="row.status === 'ENABLED'" link type="warning" @click="disable(row)"
            >停用</el-button
          ><el-button v-else link type="success" @click="restore(row)">恢复</el-button></template
        ></el-table-column
      ></el-table
    ><el-empty v-if="!loading && !items.length" description="暂无角色，请先新增角色"
  /></el-card>
  <el-dialog v-model="visible" :title="editing ? '编辑角色' : '新增角色'" width="520px"
    ><el-form ref="formRef" :model="form" :rules="rules" label-width="90px"
      ><el-form-item label="角色编码" prop="code"
        ><el-input v-model="form.code" :disabled="Boolean(editing)" /></el-form-item
      ><el-form-item label="角色名称" prop="name"><el-input v-model="form.name" /></el-form-item
      ><el-form-item label="角色描述"
        ><el-input v-model="form.description" type="textarea" /></el-form-item
      ><el-form-item v-if="editing" label="状态"
        ><el-radio-group v-model="form.status"
          ><el-radio value="ENABLED">启用</el-radio
          ><el-radio value="DISABLED">停用</el-radio></el-radio-group
        ></el-form-item
      ></el-form
    ><template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template
    ></el-dialog
  >
  <el-dialog v-model="matrixVisible" title="角色权限配置" width="760px"
    ><el-table :data="menus" stripe
      ><el-table-column prop="name" label="菜单" min-width="200" /><el-table-column
        v-for="permission in permissions"
        :key="permission.key"
        :label="permission.label"
        width="100"
        ><template #default="{ row }"
          ><el-checkbox
            v-model="
              matrixState[`${row.id}-${permission.key}`]
            " /></template></el-table-column></el-table
    ><template #footer
      ><el-button @click="matrixVisible = false">取消</el-button
      ><el-button type="primary" :loading="matrixSaving" @click="saveMatrix"
        >保存权限</el-button
      ></template
    ></el-dialog
  >
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { permissionApi } from '../../api/permission';
type Role = {
  id: number;
  code: string;
  name: string;
  description?: string;
  status: 'ENABLED' | 'DISABLED';
};
type Menu = { id: number; name: string; code: string };
const items = ref<Role[]>([]);
const menus = ref<Menu[]>([]);
const loading = ref(false);
const saving = ref(false);
const matrixSaving = ref(false);
const visible = ref(false);
const matrixVisible = ref(false);
const editing = ref<number | null>(null);
const selectedRole = ref<Role | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({ code: '', name: '', description: '', status: 'ENABLED' });
const rules: FormRules = {
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
};
const permissions = [
  { key: 'queryAllowed', label: '查询' },
  { key: 'createAllowed', label: '新增' },
  { key: 'updateAllowed', label: '修改' },
  { key: 'deleteAllowed', label: '删除' },
];
const matrixState = reactive<Record<string, boolean>>({});
async function load() {
  loading.value = true;
  try {
    items.value = (await permissionApi.roles()).data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}
function reset() {
  Object.assign(form, { code: '', name: '', description: '', status: 'ENABLED' });
}
function openCreate() {
  editing.value = null;
  reset();
  visible.value = true;
}
function openEdit(row: Role) {
  editing.value = row.id;
  Object.assign(form, row);
  visible.value = true;
}
async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    if (editing.value) {
      await permissionApi.updateRole(editing.value, form);
      ElMessage.success('角色已更新');
    } else {
      await permissionApi.createRole(form);
      ElMessage.success('角色已创建');
    }
    visible.value = false;
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '保存失败');
  } finally {
    saving.value = false;
  }
}
async function disable(row: Role) {
  await ElMessageBox.confirm(`确定停用角色“${row.name}”吗？`, '停用确认', { type: 'warning' });
  try {
    await permissionApi.disableRole(row.id);
    ElMessage.success('角色已停用');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '停用失败');
  }
}
async function restore(row: Role) {
  try {
    await permissionApi.restoreRole(row.id);
    ElMessage.success('角色已恢复');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '恢复失败');
  }
}
async function openMatrix(row: Role) {
  selectedRole.value = row;
  menus.value = (await permissionApi.allMenus()).data.data;
  const entries = (await permissionApi.matrix(row.id)).data.data;
  Object.keys(matrixState).forEach((key) => delete matrixState[key]);
  entries.forEach((entry: any) =>
    permissions.forEach((permission) => {
      matrixState[`${entry.menuId}-${permission.key}`] = Boolean(entry[permission.key]);
    }),
  );
  matrixVisible.value = true;
}
async function saveMatrix() {
  if (!selectedRole.value) return;
  matrixSaving.value = true;
  try {
    for (const menu of menus.value) {
      const body: any = { roleId: selectedRole.value.id, menuId: menu.id };
      permissions.forEach((permission) => {
        body[permission.key] = Boolean(matrixState[`${menu.id}-${permission.key}`]);
      });
      await permissionApi.setMatrix(body);
    }
    ElMessage.success('权限已保存');
    matrixVisible.value = false;
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '权限保存失败');
  } finally {
    matrixSaving.value = false;
  }
}
onMounted(load);
</script>
<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
