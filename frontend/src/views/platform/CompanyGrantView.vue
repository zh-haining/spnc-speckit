<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <div>
          <strong>公司授权</strong>
          <span>平台管理员维护用户、公司、组织归属和角色集合</span>
        </div>
        <div class="header-actions">
          <el-select v-model="companyId" placeholder="选择公司" @change="selectCompany">
            <el-option
              v-for="item in companies"
              :key="item.id"
              :label="item.name || item.code || `公司 ${item.id}`"
              :value="item.id"
            />
          </el-select>
          <el-button type="primary" :icon="Plus" :disabled="!companyId" @click="openCreate">
            新增授权
          </el-button>
        </div>
      </div>
    </template>

    <el-table v-loading="loading" :data="items" stripe>
      <el-table-column label="用户" min-width="180">
        <template #default="{ row }">{{ userName(row.userId) }}</template>
      </el-table-column>
      <el-table-column label="公司管理员" width="130">
        <template #default="{ row }">
          <el-tag :type="row.isCompanyAdmin ? 'warning' : 'info'">
            {{ row.isCompanyAdmin ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="部门" min-width="160">
        <template #default="{ row }">{{ departmentName(row.departmentId) }}</template>
      </el-table-column>
      <el-table-column label="岗位" min-width="160">
        <template #default="{ row }">{{ positionName(row.positionId) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">
            {{ row.status === 'ENABLED' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="290" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openRoles(row)">角色</el-button>
          <el-button v-if="row.status === 'ENABLED'" link type="warning" @click="disable(row)">
            停用
          </el-button>
          <el-button v-else link type="success" @click="restore(row)">恢复</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="companyId && !loading && !items.length" description="该公司暂无授权关系" />
    <el-empty v-if="!companyId" description="请先选择公司" />
  </el-card>

  <el-dialog v-model="visible" :title="editing ? '编辑授权' : '新增授权'" width="560px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="用户" prop="userId">
        <el-select
          v-model="form.userId"
          :disabled="Boolean(editing)"
          filterable
          placeholder="选择用户"
          style="width: 100%"
        >
          <el-option
            v-for="user in availableUsers"
            :key="user.id"
            :label="`${user.username}${user.phone ? `（${user.phone}）` : ''}`"
            :value="user.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="部门">
        <el-select
          v-model="form.departmentId"
          clearable
          filterable
          placeholder="不设置部门"
          style="width: 100%"
        >
          <el-option
            v-for="item in departments"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="岗位">
        <el-select
          v-model="form.positionId"
          clearable
          filterable
          placeholder="不设置岗位"
          style="width: 100%"
        >
          <el-option v-for="item in positions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="公司管理员"><el-switch v-model="form.isCompanyAdmin" /></el-form-item>
      <el-form-item v-if="editing" label="状态">
        <el-radio-group v-model="form.status">
          <el-radio value="ENABLED">启用</el-radio>
          <el-radio value="DISABLED">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="rolesVisible" title="维护用户角色" width="520px">
    <el-checkbox-group v-model="selectedRoleIds">
      <el-checkbox v-for="role in roles" :key="role.id" :value="role.id">
        {{ role.name }}（{{ role.code }}）
      </el-checkbox>
    </el-checkbox-group>
    <template #footer>
      <el-button @click="rolesVisible = false">取消</el-button>
      <el-button type="primary" :loading="rolesSaving" @click="saveRoles">保存角色</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { api } from '../../api/client';
import { organizationApi } from '../../api/organization';
import { userApi } from '../../api/user';
import { useCompanyStore } from '../../stores/company';

type Grant = {
  id: number;
  userId: number;
  isCompanyAdmin: boolean;
  departmentId?: number | null;
  positionId?: number | null;
  status: 'ENABLED' | 'DISABLED';
};
type Company = { id: number; name?: string; code?: string };
type User = { id: number; username: string; phone?: string | null; status: string };
type Resource = { id: number; name: string; code?: string };
type Role = { id: number; code: string; name: string };

const company = useCompanyStore();
const companies = ref<Company[]>([]);
const companyId = ref<number | null>(null);
const items = ref<Grant[]>([]);
const users = ref<User[]>([]);
const departments = ref<Resource[]>([]);
const positions = ref<Resource[]>([]);
const roles = ref<Role[]>([]);
const selectedGrant = ref<Grant | null>(null);
const selectedRoleIds = ref<number[]>([]);
const loading = ref(false);
const saving = ref(false);
const rolesSaving = ref(false);
const visible = ref(false);
const rolesVisible = ref(false);
const editing = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = reactive({
  userId: undefined as number | undefined,
  departmentId: undefined as number | undefined,
  positionId: undefined as number | undefined,
  isCompanyAdmin: false,
  status: 'ENABLED',
});
const rules: FormRules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
};
const availableUsers = computed(() =>
  users.value.filter((user) => user.status === 'ENABLED' || user.id === form.userId),
);

function userName(id: number) {
  return users.value.find((item) => item.id === id)?.username || `用户 ${id}`;
}
function departmentName(id?: number | null) {
  return id ? departments.value.find((item) => item.id === id)?.name || `部门 ${id}` : '未设置';
}
function positionName(id?: number | null) {
  return id ? positions.value.find((item) => item.id === id)?.name || `岗位 ${id}` : '未设置';
}

async function init() {
  companies.value = (await api.get('/companies')).data.data;
  if (companies.value.length) {
    companyId.value = companies.value[0].id;
    await selectCompany();
  }
}

async function selectCompany() {
  if (!companyId.value) return;
  await company.select(companyId.value);
  await load();
}

async function load() {
  if (!companyId.value) return;
  loading.value = true;
  try {
    const [grantResponse, userResponse, departmentResponse, positionResponse, roleResponse] =
      await Promise.all([
        api.get(`/companies/${companyId.value}/grants`),
        userApi.list(),
        organizationApi.departments(),
        organizationApi.positions(),
        api.get('/permissions/roles'),
      ]);
    items.value = grantResponse.data.data;
    users.value = userResponse.data.data;
    departments.value = departmentResponse.data.data;
    positions.value = positionResponse.data.data;
    roles.value = roleResponse.data.data;
  } catch {
    items.value = [];
  } finally {
    loading.value = false;
  }
}

function reset() {
  Object.assign(form, {
    userId: undefined,
    departmentId: undefined,
    positionId: undefined,
    isCompanyAdmin: false,
    status: 'ENABLED',
  });
}
function openCreate() {
  editing.value = null;
  reset();
  visible.value = true;
}
function openEdit(row: Grant) {
  editing.value = row.id;
  Object.assign(form, row);
  visible.value = true;
}

async function submit() {
  if (!companyId.value || !formRef.value || !(await formRef.value.validate().catch(() => false)))
    return;
  saving.value = true;
  try {
    if (editing.value) await api.put(`/companies/${companyId.value}/grants/${editing.value}`, form);
    else await api.post(`/companies/${companyId.value}/grants`, form);
    ElMessage.success(editing.value ? '授权已更新' : '授权已创建');
    visible.value = false;
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function openRoles(row: Grant) {
  selectedGrant.value = row;
  try {
    const links = (await api.get(`/permissions/user-roles/${row.id}`)).data.data;
    selectedRoleIds.value = links.map((item: { roleId: number }) => item.roleId);
    rolesVisible.value = true;
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '角色加载失败');
  }
}

async function saveRoles() {
  if (!selectedGrant.value) return;
  rolesSaving.value = true;
  try {
    const old = (await api.get(`/permissions/user-roles/${selectedGrant.value.id}`)).data.data as {
      roleId: number;
    }[];
    const oldIds = old.map((item) => item.roleId);
    for (const id of selectedRoleIds.value.filter((id) => !oldIds.includes(id)))
      await api.post(`/permissions/user-roles/${selectedGrant.value!.id}/${id}`);
    for (const id of oldIds.filter((id) => !selectedRoleIds.value.includes(id)))
      await api.delete(`/permissions/user-roles/${selectedGrant.value!.id}/${id}`);
    ElMessage.success('角色已保存');
    rolesVisible.value = false;
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '角色保存失败');
  } finally {
    rolesSaving.value = false;
  }
}

async function disable(row: Grant) {
  await ElMessageBox.confirm('停用后该用户将无法进入此公司，确定继续吗？', '停用确认', {
    type: 'warning',
  });
  try {
    await api.delete(`/companies/${companyId.value}/grants/${row.id}`);
    ElMessage.success('授权已停用');
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '停用失败');
  }
}
async function restore(row: Grant) {
  try {
    await api.post(`/companies/${companyId.value}/grants/${row.id}/restore`);
    ElMessage.success('授权已恢复');
    await load();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '恢复失败');
  }
}

onMounted(init);
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
.card-header span {
  display: block;
  margin-top: 5px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
