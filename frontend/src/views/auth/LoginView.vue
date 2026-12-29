<template>
  <main class="login-page">
    <div class="login-shell">
      <section class="brand-panel">
        <div class="brand-topline">
          <span class="brand-mark">S</span>
          <span class="brand-name">SPNC</span>
        </div>
        <div class="brand-copy">
          <p class="eyebrow">SYSTEM MANAGEMENT PLATFORM</p>
          <h1>让组织管理<br />更清晰、更高效</h1>
          <p class="brand-description">统一管理公司、用户、组织与权限，让每一次协作都安全可控。</p>
        </div>
        <div class="brand-features">
          <div class="feature-item"><span class="feature-dot blue"></span><span>统一身份与公司隔离</span></div>
          <div class="feature-item"><span class="feature-dot mint"></span><span>角色驱动的精细化权限</span></div>
          <div class="feature-item"><span class="feature-dot amber"></span><span>可追溯的管理操作审计</span></div>
        </div>
        <p class="brand-footer">SPNC MANAGEMENT CONSOLE · SECURE BY DESIGN</p>
      </section>

      <section class="form-panel">
        <div class="form-heading">
          <p class="form-kicker">欢迎回来</p>
          <h2>登录管理系统</h2>
          <p>输入账号、选择公司并完成身份验证</p>
        </div>
        <el-form class="login-form" @submit.prevent="submit">
          <el-form-item label="账号">
            <el-input v-model="account" autocomplete="username" placeholder="用户名或手机号" @blur="resolveAccount" />
          </el-form-item>
          <el-form-item label="公司">
            <el-input v-if="platformAdmin" model-value="平台管理员无需选择公司" disabled />
            <el-select
              v-else
              v-model="companyCode"
              :disabled="!accountResolved || resolving"
              placeholder="请输入账号后选择公司"
              style="width: 100%"
            >
              <el-option v-for="company in companies" :key="company.id" :label="`${company.name}（${company.code}）`" :value="company.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="password" type="password" show-password autocomplete="current-password" placeholder="请输入密码" />
          </el-form-item>
          <div class="form-actions">
            <el-button class="submit-button" type="primary" native-type="submit" :loading="auth.loading || resolving">
              登录
            </el-button>
          </div>
          <el-alert v-if="error" class="login-alert" :title="error" type="error" show-icon />
        </el-form>
        <p class="security-note"><span class="security-icon">✓</span> 你的会话将通过安全连接建立</p>
      </section>
    </div>
  </main>
</template>
<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../../stores/auth';
import { authApi } from '../../api/auth';
import type { Company } from '../../types/api';
const account = ref('');
const companyCode = ref('');
const password = ref('');
const companies = ref<Company[]>([]);
const accountResolved = ref(false);
const platformAdmin = ref(false);
const resolving = ref(false);
const error = ref('');
const auth = useAuthStore();
const router = useRouter();
async function resolveAccount() {
  const value = account.value.trim();
  if (!value || resolving.value) return;
  resolving.value = true;
  error.value = '';
  companyCode.value = '';
  companies.value = [];
  platformAdmin.value = false;
  accountResolved.value = false;
  try {
    const response = await authApi.accountCompanies(value);
    const data = response.data.data;
    platformAdmin.value = data.platformAdmin;
    companies.value = data.companies;
    if (!data.platformAdmin && companies.value.length === 0) {
      error.value = '账号不存在、已停用或没有可用公司';
      return;
    }
    if (companies.value.length === 1) companyCode.value = companies.value[0].code ?? '';
    accountResolved.value = true;
  } catch {
    error.value = '账号查询失败';
  } finally {
    resolving.value = false;
  }
}
async function submit() {
  error.value = '';
  if (!accountResolved.value) await resolveAccount();
  if (!accountResolved.value) return;
  if (!platformAdmin.value && !companyCode.value) {
    error.value = '请选择所属公司';
    return;
  }
  try {
    const r = await auth.login(companyCode.value, account.value.trim(), password.value);
    router.push(r.platformAdmin || r.companySelected ? '/' : '/no-permission');
  } catch {
    error.value = '账号或密码错误';
  }
}
</script>
<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 32px;
  box-sizing: border-box;
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  font-feature-settings: 'kern';
  background: linear-gradient(135deg, #f3f8ff 0%, #f9fbff 48%, #effcf9 100%);
}
.login-shell {
  display: grid;
  grid-template-columns: 1.04fr 0.96fr;
  width: min(1040px, 100%);
  min-height: 600px;
  overflow: hidden;
  border: 1px solid #dce7f2;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 20px 60px rgb(49 91 134 / 12%);
}
.brand-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 48px 56px 36px;
  overflow: hidden;
  color: #172033;
}
.brand-panel::before,
.brand-panel::after {
  position: absolute;
  border: 1px solid rgb(37 99 235 / 12%);
  border-radius: 50%;
  content: '';
}
.brand-panel::before { width: 460px; height: 460px; right: -245px; top: -175px; }
.brand-panel::after { width: 330px; height: 330px; left: -210px; bottom: -180px; border-color: rgb(20 184 166 / 14%); }
.brand-topline,
.brand-copy,
.brand-features,
.brand-footer { position: relative; z-index: 1; }
.brand-topline { display: flex; align-items: center; gap: 11px; }
.brand-mark {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  border-radius: 11px;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
  color: #fff;
  font-size: 21px;
  font-weight: 800;
  box-shadow: 0 8px 18px rgb(37 99 235 / 22%);
}
.brand-name { color: #172033; font-size: 18px; font-weight: 700; letter-spacing: 0.18em; }
.brand-copy { margin: auto 0; max-width: 410px; }
.eyebrow,
.form-kicker { margin: 0 0 18px; font-size: 10px; font-weight: 750; letter-spacing: 0.18em; }
.eyebrow { color: #2563eb; }
.brand-copy h1 { max-width: 430px; margin: 0; color: #172033; font-family: 'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', sans-serif; font-size: clamp(36px, 4vw, 50px); font-weight: 700; line-height: 1.28; letter-spacing: -0.055em; word-break: keep-all; }
.brand-description { max-width: 340px; margin: 22px 0 0; color: #5d718c; font-size: 14px; line-height: 1.8; letter-spacing: 0; }
.brand-features { display: grid; gap: 12px; margin-bottom: 38px; }
.feature-item { display: flex; align-items: center; gap: 11px; color: #405977; font-size: 13px; }
.feature-dot { width: 8px; height: 8px; border-radius: 50%; box-shadow: 0 0 0 5px rgb(255 255 255 / 70%); }
.feature-dot.blue { background: #3b82f6; }
.feature-dot.mint { background: #14b8a6; }
.feature-dot.amber { background: #f59e0b; }
.brand-footer { color: #8aa0bb; font-size: 10px; letter-spacing: 0.12em; }
.form-panel { display: flex; flex-direction: column; justify-content: center; padding: 56px 64px; background: #fff; }
.form-heading { margin-bottom: 28px; }
.form-kicker { margin-bottom: 10px; color: #2563eb; }
.form-heading h2 { margin: 0; color: #172033; font-size: 30px; letter-spacing: -0.04em; }
.form-heading p:last-child { margin: 10px 0 0; color: #64748b; font-size: 14px; }
.login-form :deep(.el-form-item) { margin-bottom: 20px; }
.login-form :deep(.el-form-item__label) { color: #475569; font-size: 13px; font-weight: 650; }
.login-form :deep(.el-input__wrapper),
.login-form :deep(.el-select .el-input__wrapper) { min-height: 46px; border-radius: 8px; background: #fbfdff; box-shadow: 0 0 0 1px #dbe5f0 inset; transition: box-shadow 0.2s, background 0.2s; }
.login-form :deep(.el-input__wrapper:hover),
.login-form :deep(.el-select .el-input__wrapper:hover) { background: #fff; box-shadow: 0 0 0 1px #b8cbe1 inset; }
.login-form :deep(.el-input__wrapper.is-focus) { background: #fff; box-shadow: 0 0 0 1px #2563eb inset, 0 0 0 3px rgb(37 99 235 / 12%); }
.form-actions { display: flex; align-items: center; gap: 10px; margin-top: 10px; }
.submit-button { width: 100%; height: 46px; border: 0; border-radius: 8px; background: linear-gradient(100deg, #2563eb, #1687e8); box-shadow: 0 8px 16px rgb(37 99 235 / 18%); font-size: 14px; font-weight: 650; }
.submit-button:hover { background: linear-gradient(100deg, #1d4ed8, #087bcf); }
.login-alert { margin-top: 18px; }
.security-note { margin: 30px 0 0; color: #94a3b8; font-size: 12px; }
.security-icon { display: inline-grid; width: 16px; height: 16px; margin-right: 6px; place-items: center; border-radius: 50%; background: #dcfce7; color: #16803c; font-size: 10px; font-weight: 700; }
@media (max-width: 760px) {
  .login-page { padding: 16px; }
  .login-shell { display: block; min-height: 0; border-radius: 12px; }
  .brand-panel { min-height: 250px; padding: 30px 28px; }
  .brand-copy { margin: 42px 0 0; }
  .brand-copy h1 { font-size: 30px; }
  .brand-description,
  .brand-features,
  .brand-footer { display: none; }
  .form-panel { padding: 34px 28px 38px; }
}
</style>
