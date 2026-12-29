<template>
  <el-card class="user-card">
    <template #header>
      <div class="card-header">
        <div>
          <strong>{{ isPlatformAdminView ? '公司管理员' : '用户管理' }}</strong>
          <span>{{ isPlatformAdminView ? '平台管理员仅维护公司管理员账号' : '维护本公司用户账号、手机号和启用状态' }}</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增{{ isPlatformAdminView ? '公司管理员' : '用户' }}</el-button>
      </div>
    </template>

    <el-table v-loading="loading" :data="items" stripe>
      <el-table-column prop="username" label="用户名" min-width="180" />
      <el-table-column prop="phone" label="手机号" min-width="150" />
      <el-table-column v-if="isPlatformAdminView" label="所属公司" min-width="180">
        <template #default="{ row }">{{ companyName(row.companyId) }}</template>
      </el-table-column>
      <el-table-column v-else label="身份" width="130">
        <template #default="{ row }">
          <el-tag :type="row.companyAdmin ? 'warning' : 'info'">
            {{ row.companyAdmin ? '公司管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">
            {{ row.status === 'ENABLED' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="210">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 'ENABLED'" link type="warning" @click="disableUser(row)">停用</el-button>
          <el-button v-else link type="success" @click="restoreUser(row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && !items.length" description="暂无用户数据" />
  </el-card>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : `新增${isPlatformAdminView ? '公司管理员' : '用户'}`" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item v-if="isPlatformAdminView" label="所属公司" prop="companyId">
        <el-select v-model="form.companyId" :disabled="Boolean(editingId)" filterable placeholder="选择公司" style="width: 100%">
          <el-option v-for="item in companies" :key="item.id" :label="item.name || item.code" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" :disabled="Boolean(editingId)" autocomplete="off" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" maxlength="32" autocomplete="off" /></el-form-item>
      <el-form-item :label="editingId ? '重置密码' : '初始密码'" prop="passwordHash">
        <el-input v-model="form.passwordHash" type="password" show-password autocomplete="new-password" :placeholder="editingId ? '不修改密码可留空' : '至少 8 位，包含字母和数字'" />
      </el-form-item>
      <el-form-item v-if="editingId" label="状态" prop="status">
        <el-radio-group v-model="form.status"><el-radio value="ENABLED">启用</el-radio><el-radio value="DISABLED">停用</el-radio></el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { api } from '../../api/client';

type UserItem = { id: number; username: string; phone: string | null; status: 'ENABLED' | 'DISABLED'; platformAdmin: boolean; companyAdmin: boolean; companyId?: number };
type Company = { id: number; name?: string; code?: string };
type UserForm = { username: string; phone: string; passwordHash: string; status: 'ENABLED' | 'DISABLED'; companyId?: number };

const route = useRoute();
const isPlatformAdminView = computed(() => route.path === '/platform/company-admins');
const items = ref<UserItem[]>([]);
const companies = ref<Company[]>([]);
const loading = ref(false);
const saving = ref(false);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive<UserForm>({ username: '', phone: '', passwordHash: '', status: 'ENABLED' });
const rules: FormRules<UserForm> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  companyId: [{ required: true, message: '请选择公司', trigger: 'change' }],
  passwordHash: [{ validator: (_rule, value, callback) => {
    if (!editingId.value && !value) return callback(new Error('请输入初始密码'));
    if (value && (value.length < 8 || !/[A-Za-z]/.test(value) || !/\d/.test(value))) return callback(new Error('密码至少 8 位，且包含字母和数字'));
    callback();
  }, trigger: 'blur' }],
};

function companyName(id?: number) { return companies.value.find((item) => item.id === id)?.name || `公司 ${id ?? ''}`; }
async function load() {
  loading.value = true;
  try {
    if (isPlatformAdminView.value) {
      const [users, companyList] = await Promise.all([api.get('/users/company-admins'), api.get('/companies')]);
      items.value = users.data.data; companies.value = companyList.data.data;
    } else items.value = (await api.get('/users')).data.data;
  } catch { items.value = []; } finally { loading.value = false; }
}
function resetForm() { Object.assign(form, { username: '', phone: '', passwordHash: '', status: 'ENABLED', companyId: undefined }); }
function openCreate() { editingId.value = null; resetForm(); dialogVisible.value = true; }
function openEdit(row: UserItem) { editingId.value = row.id; Object.assign(form, { username: row.username, phone: row.phone || '', passwordHash: '', status: row.status, companyId: row.companyId }); dialogVisible.value = true; }
async function submit() {
  if (!formRef.value || !(await formRef.value.validate().catch(() => false))) return;
  saving.value = true;
  try {
    const payload: Record<string, unknown> = { username: form.username, phone: form.phone, status: form.status, passwordHash: form.passwordHash };
    if (isPlatformAdminView.value) payload.companyId = form.companyId;
    const base = isPlatformAdminView.value ? '/users/company-admins' : '/users';
    if (editingId.value) await api.put(`${base}/${editingId.value}`, payload); else await api.post(base, payload);
    ElMessage.success('用户已保存'); dialogVisible.value = false; await load();
  } catch (error: any) { ElMessage.error(error.response?.data?.message || '保存失败'); } finally { saving.value = false; }
}
async function disableUser(row: UserItem) {
  await ElMessageBox.confirm(`确定停用用户“${row.username}”吗？`, '停用确认', { type: 'warning' });
  try { await api.delete(`${isPlatformAdminView.value ? '/users/company-admins' : '/users'}/${row.id}`); ElMessage.success('用户已停用'); await load(); }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '停用失败'); }
}
async function restoreUser(row: UserItem) {
  try { await api.post(`${isPlatformAdminView.value ? '/users/company-admins' : '/users'}/${row.id}/restore`); ElMessage.success('用户已恢复'); await load(); }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '恢复失败'); }
}
onMounted(load);
</script>

<style scoped>
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-header span { display: block; margin-top: 6px; color: var(--el-text-color-secondary); font-size: 13px; }
</style>
