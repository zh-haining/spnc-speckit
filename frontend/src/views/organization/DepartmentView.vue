<template>
  <el-card>
    <template #header
      ><div class="card-header">
        <strong>部门管理</strong
        ><el-button type="primary" :icon="Plus" @click="openCreate">新增部门</el-button>
      </div></template
    >
    <el-tree v-loading="loading" :data="tree" node-key="id" default-expand-all>
      <template #default="{ data }"
        ><div class="tree-node">
          <span
            >{{ data.name }} <small>{{ data.code }}</small></span
          ><span
            ><el-tag size="small" :type="data.status === 'ENABLED' ? 'success' : 'info'">{{
              data.status === 'ENABLED' ? '启用' : '停用'
            }}</el-tag
            ><el-button link type="primary" @click.stop="openEdit(data)">编辑</el-button
            ><el-button
              v-if="data.status === 'ENABLED'"
              link
              type="warning"
              @click.stop="disable(data)"
              >停用</el-button
            ><el-button v-else link type="success" @click.stop="restore(data)"
              >恢复</el-button
            ></span
          >
        </div></template
      >
    </el-tree>
    <el-empty v-if="!loading && !tree.length" description="暂无部门，请先新增部门" />
  </el-card>
  <el-dialog v-model="visible" :title="editing ? '编辑部门' : '新增部门'" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="部门编码" prop="code"
        ><el-input v-model="form.code" :disabled="Boolean(editing)" maxlength="64"
      /></el-form-item>
      <el-form-item label="部门名称" prop="name"
        ><el-input v-model="form.name" maxlength="128"
      /></el-form-item>
      <el-form-item label="上级部门"
        ><el-select v-model="form.parentId" clearable placeholder="顶级部门" style="width: 100%"
          ><el-option
            v-for="item in flatItems"
            :key="item.id"
            :label="item.name"
            :value="item.id"
            :disabled="item.id === editing" /></el-select
      ></el-form-item>
      <el-form-item v-if="editing" label="状态"
        ><el-radio-group v-model="form.status"
          ><el-radio value="ENABLED">启用</el-radio
          ><el-radio value="DISABLED">停用</el-radio></el-radio-group
        ></el-form-item
      >
    </el-form>
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template
    >
  </el-dialog>
</template>
<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { api } from '../../api/client';
type Item = {
  id: number;
  parentId?: number | null;
  code: string;
  name: string;
  status: 'ENABLED' | 'DISABLED';
};
type TreeItem = Item & { children?: TreeItem[] };
const items = ref<Item[]>([]);
const loading = ref(false);
const saving = ref(false);
const visible = ref(false);
const editing = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({
  code: '',
  name: '',
  parentId: null as number | null,
  status: 'ENABLED' as 'ENABLED' | 'DISABLED',
});
const rules: FormRules = {
  code: [{ required: true, message: '请输入部门编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
};
const flatItems = computed(() => items.value.filter((item) => item.id !== editing.value));
const tree = computed<TreeItem[]>(() => {
  const map = new Map<number, TreeItem>();
  const roots: TreeItem[] = [];
  items.value.forEach((item) => map.set(item.id, { ...item, children: [] }));
  map.forEach((item) => {
    if (item.parentId && map.has(item.parentId)) map.get(item.parentId)!.children!.push(item);
    else roots.push(item);
  });
  return roots;
});
async function load() {
  loading.value = true;
  try {
    items.value = (await api.get('/organization/departments')).data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}
function reset() {
  form.code = '';
  form.name = '';
  form.parentId = null;
  form.status = 'ENABLED';
}
function openCreate() {
  editing.value = null;
  reset();
  visible.value = true;
}
function openEdit(row: Item) {
  editing.value = row.id;
  form.code = row.code;
  form.name = row.name;
  form.parentId = row.parentId || null;
  form.status = row.status;
  visible.value = true;
}
async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    if (editing.value) {
      await api.put(`/organization/departments/${editing.value}`, form);
      ElMessage.success('部门已更新');
    } else {
      await api.post('/organization/departments', form);
      ElMessage.success('部门已创建');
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
  await ElMessageBox.confirm(`确定停用部门“${row.name}”吗？`, '停用确认', { type: 'warning' });
  try {
    await api.delete(`/organization/departments/${row.id}`);
    ElMessage.success('部门已停用');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '停用失败');
  }
}
async function restore(row: Item) {
  try {
    await api.post(`/organization/departments/${row.id}/restore`);
    ElMessage.success('部门已恢复');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '恢复失败');
  }
}
onMounted(load);
</script>
<style scoped>
.card-header,
.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.tree-node {
  width: 100%;
  padding-right: 12px;
}
.tree-node small {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
}
</style>
