<template>
  <el-card class="company-card">
    <template #header>
      <div class="card-header">
        <div>
          <strong>公司管理</strong>
          <span>维护平台公司编码、名称和启用状态</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增公司</el-button>
      </div>
    </template>

    <el-table v-loading="loading" :data="items" stripe>
      <el-table-column prop="code" label="公司编码" min-width="180" />
      <el-table-column prop="name" label="公司名称" min-width="220" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">
            {{ row.status === 'ENABLED' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" fixed="right" width="210">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button
            v-if="row.status === 'ENABLED'"
            link
            type="warning"
            @click="disableCompany(row)"
          >
            停用
          </el-button>
          <el-button v-else link type="success" @click="restoreCompany(row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && !items.length" description="暂无公司数据，请先新增公司" />
  </el-card>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公司' : '新增公司'" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="公司编码" prop="code">
        <el-input v-model="form.code" :disabled="Boolean(editingId)" maxlength="64" />
      </el-form-item>
      <el-form-item label="公司名称" prop="name">
        <el-input v-model="form.name" maxlength="128" />
      </el-form-item>
      <el-form-item v-if="editingId" label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="ENABLED">启用</el-radio>
          <el-radio value="DISABLED">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { api } from '../../api/client';

type CompanyItem = {
  id: number;
  code: string;
  name: string;
  status: 'ENABLED' | 'DISABLED';
  createdAt?: string;
};

type CompanyForm = {
  code: string;
  name: string;
  status: 'ENABLED' | 'DISABLED';
};

const items = ref<CompanyItem[]>([]);
const loading = ref(false);
const saving = ref(false);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive<CompanyForm>({ code: '', name: '', status: 'ENABLED' });
const rules: FormRules<CompanyForm> = {
  code: [{ required: true, message: '请输入公司编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
};

async function load() {
  loading.value = true;
  try {
    items.value = (await api.get('/companies')).data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}

function resetForm() {
  form.code = '';
  form.name = '';
  form.status = 'ENABLED';
}

function openCreate() {
  editingId.value = null;
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row: CompanyItem) {
  editingId.value = row.id;
  form.code = row.code;
  form.name = row.name;
  form.status = row.status;
  dialogVisible.value = true;
}

async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    if (editingId.value) {
      await api.put(`/companies/${editingId.value}`, form);
      ElMessage.success('公司已更新');
    } else {
      await api.post('/companies', form);
      ElMessage.success('公司已创建');
    }
    dialogVisible.value = false;
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function disableCompany(row: CompanyItem) {
  await ElMessageBox.confirm(
    `确定停用公司“${row.name}”吗？停用后该公司的授权用户会立即失去访问权限。`,
    '停用确认',
    { type: 'warning' },
  );
  try {
    await api.delete(`/companies/${row.id}`);
    ElMessage.success('公司已停用');
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '停用失败');
  }
}

async function restoreCompany(row: CompanyItem) {
  try {
    await api.post(`/companies/${row.id}/restore`);
    ElMessage.success('公司已恢复');
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '恢复失败');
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

.card-header span {
  display: block;
  margin-top: 6px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
</style>
