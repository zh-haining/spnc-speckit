<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <strong>审计日志</strong>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </template>
    <el-table v-loading="loading" :data="items" stripe>
      <el-table-column prop="occurredAt" label="发生时间" min-width="180" />
      <el-table-column prop="action" label="操作" min-width="140" />
      <el-table-column prop="resourceType" label="资源类型" min-width="160" />
      <el-table-column prop="result" label="结果" width="100" />
      <el-table-column prop="requestId" label="请求 ID" min-width="220" />
    </el-table>
    <el-empty v-if="!loading && !items.length" description="暂无审计记录" />
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { Refresh } from '@element-plus/icons-vue';
import { api } from '../../api/client';

const items = ref<Record<string, unknown>[]>([]);
const loading = ref(false);

async function load() {
  loading.value = true;
  try {
    items.value = (await api.get('/audit-logs')).data.data;
  } finally {
    loading.value = false;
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
