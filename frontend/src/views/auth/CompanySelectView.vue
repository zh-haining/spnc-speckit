<template>
  <main>
    <el-card>
      <h1>选择工作公司</h1>
      <p class="hint">选择后将进入对应公司的管理上下文。</p>
      <div class="company-list">
        <el-button
          v-for="item in company.companies"
          :key="item.id"
          type="primary"
          plain
          @click="choose(item.id)"
        >
          {{ item.name || `公司 ${item.id}` }}<small>{{ item.code }}</small>
        </el-button>
      </div>
      ><el-empty v-if="!company.companies.length" description="暂无可访问公司" />
    </el-card>
  </main>
</template>
<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCompanyStore } from '../../stores/company';
const company = useCompanyStore();
const router = useRouter();
onMounted(() => company.load());
async function choose(id: number) {
  await company.select(id);
  router.push('/');
}
</script>
<style scoped>
main {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: #f3f6fa;
}
.el-card {
  width: 460px;
}
.hint {
  color: var(--el-text-color-secondary);
}
.company-list {
  display: grid;
  gap: 12px;
}
.company-list .el-button {
  justify-content: space-between;
  height: 54px;
}
.company-list small {
  margin-left: 16px;
  color: var(--el-text-color-secondary);
}
</style>
