<template>
  <el-card>
    <template #header
      ><div class="card-header">
        <strong>菜单管理</strong
        ><el-button type="primary" :icon="Plus" @click="openCreate">新增菜单</el-button>
      </div></template
    >
    <el-table v-loading="loading" :data="items" row-key="id" stripe>
      <el-table-column prop="code" label="编码" min-width="150" /><el-table-column
        prop="name"
        label="名称"
        min-width="180"
      /><el-table-column prop="type" label="类型" width="120" /><el-table-column
        prop="route"
        label="路由"
        min-width="180"
      />
      <el-table-column label="状态" width="100"
        ><template #default="{ row }"
          ><el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{
            row.status === 'ENABLED' ? '启用' : '停用'
          }}</el-tag></template
        ></el-table-column
      >
      <el-table-column label="操作" width="190" fixed="right"
        ><template #default="{ row }"
          ><el-button link type="primary" @click="openEdit(row)">编辑</el-button
          ><el-button v-if="row.status === 'ENABLED'" link type="warning" @click="disable(row)"
            >停用</el-button
          ><el-button v-else link type="success" @click="restore(row)">恢复</el-button></template
        ></el-table-column
      >
    </el-table>
    <el-empty v-if="!loading && !items.length" description="暂无菜单，请先新增菜单" />
  </el-card>
  <el-dialog v-model="visible" :title="editing ? '编辑菜单' : '新增菜单'" width="540px"
    ><el-form ref="formRef" :model="form" :rules="rules" label-width="90px"
      ><el-form-item label="菜单编码" prop="code"
        ><el-input v-model="form.code" :disabled="Boolean(editing)" /></el-form-item
      ><el-form-item label="菜单名称" prop="name"><el-input v-model="form.name" /></el-form-item
      ><el-form-item label="菜单类型"
        ><el-select v-model="form.type" style="width: 100%"
          ><el-option label="目录" value="DIRECTORY" /><el-option
            label="页面"
            value="PAGE" /><el-option label="操作" value="ACTION" /></el-select></el-form-item
      ><el-form-item label="路由"><el-input v-model="form.route" /></el-form-item
      ><el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item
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
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { permissionApi } from '../../api/permission';
type Item = {
  id: number;
  code: string;
  name: string;
  type: string;
  route?: string;
  sort?: number;
  status: 'ENABLED' | 'DISABLED';
};
const items = ref<Item[]>([]);
const loading = ref(false);
const saving = ref(false);
const visible = ref(false);
const editing = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({ code: '', name: '', type: 'PAGE', route: '', sort: 0, status: 'ENABLED' });
const rules: FormRules = {
  code: [{ required: true, message: '请输入菜单编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
};
async function load() {
  loading.value = true;
  try {
    items.value = (await permissionApi.allMenus()).data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}
function reset() {
  Object.assign(form, { code: '', name: '', type: 'PAGE', route: '', sort: 0, status: 'ENABLED' });
}
function openCreate() {
  editing.value = null;
  reset();
  visible.value = true;
}
function openEdit(row: Item) {
  editing.value = row.id;
  Object.assign(form, row);
  visible.value = true;
}
async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    if (editing.value) {
      await permissionApi.updateMenu(editing.value, form);
      ElMessage.success('菜单已更新');
    } else {
      await permissionApi.createMenu(form);
      ElMessage.success('菜单已创建');
    }
    visible.value = false;
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '保存失败');
  } finally {
    saving.value = false;
  }
}
async function disable(row: Item) {
  await ElMessageBox.confirm(`确定停用菜单“${row.name}”吗？下级菜单也会被停用。`, '停用确认', {
    type: 'warning',
  });
  try {
    await permissionApi.disableMenu(row.id);
    ElMessage.success('菜单已停用');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '停用失败');
  }
}
async function restore(row: Item) {
  try {
    await permissionApi.restoreMenu(row.id);
    ElMessage.success('菜单已恢复');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '恢复失败');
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
