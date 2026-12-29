<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <strong>岗位管理</strong
        ><el-button type="primary" :icon="Plus" @click="openCreate">新增岗位</el-button>
      </div>
    </template>
    <el-table v-loading="loading" :data="items" stripe>
      <el-table-column prop="code" label="岗位编码" min-width="180" />
      <el-table-column prop="name" label="岗位名称" min-width="220" />
      <el-table-column label="状态" width="110"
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
    <el-empty v-if="!loading && !items.length" description="暂无岗位，请先新增岗位" />
  </el-card>
  <el-dialog v-model="visible" :title="editing ? '编辑岗位' : '新增岗位'" width="480px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="岗位编码" prop="code"
        ><el-input v-model="form.code" :disabled="Boolean(editing)" maxlength="64"
      /></el-form-item>
      <el-form-item label="岗位名称" prop="name"
        ><el-input v-model="form.name" maxlength="128"
      /></el-form-item>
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
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { api } from '../../api/client';
type Item = { id: number; code: string; name: string; status: 'ENABLED' | 'DISABLED' };
const items = ref<Item[]>([]);
const loading = ref(false);
const saving = ref(false);
const visible = ref(false);
const editing = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({ code: '', name: '', status: 'ENABLED' as 'ENABLED' | 'DISABLED' });
const rules: FormRules = {
  code: [{ required: true, message: '请输入岗位编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
};
async function load() {
  loading.value = true;
  try {
    items.value = (await api.get('/organization/positions')).data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}
function reset() {
  form.code = '';
  form.name = '';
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
  form.status = row.status;
  visible.value = true;
}
async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    if (editing.value) {
      await api.put(`/organization/positions/${editing.value}`, form);
      ElMessage.success('岗位已更新');
    } else {
      await api.post('/organization/positions', form);
      ElMessage.success('岗位已创建');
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
  await ElMessageBox.confirm(`确定停用岗位“${row.name}”吗？`, '停用确认', { type: 'warning' });
  try {
    await api.delete(`/organization/positions/${row.id}`);
    ElMessage.success('岗位已停用');
    await load();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '停用失败');
  }
}
async function restore(row: Item) {
  try {
    await api.post(`/organization/positions/${row.id}/restore`);
    ElMessage.success('岗位已恢复');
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
