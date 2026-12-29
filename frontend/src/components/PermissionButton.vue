<template>
  <el-button v-if="visible" v-bind="$attrs">
    <slot />
  </el-button>
</template>
<script setup lang="ts">
import { computed } from 'vue';
const props = defineProps<{ allowed?: boolean }>();
const visible = computed(() => props.allowed !== false);
</script>
