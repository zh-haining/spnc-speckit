<template>
  <el-tree :data="items" node-key="id" />
</template>
<script setup lang="ts">
defineProps<{ items: unknown[] }>();
</script>
