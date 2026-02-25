<template>
  <div class="space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">系统日志</span>
      </template>
      <a-table :columns="columns" :data-source="logs" :loading="loading" rowKey="id" :pagination="{ pageSize: 20 }">
        <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'params'">
                <a-tooltip v-if="record.params && record.params.length > 50" :title="record.params">
                    <span class="cursor-pointer text-gray-500">{{ record.params.substring(0, 50) }}...</span>
                </a-tooltip>
                <span v-else class="text-gray-500">{{ record.params }}</span>
            </template>
            <template v-if="column.key === 'operation'">
                <a-tag color="blue">{{ record.operation }}</a-tag>
            </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';

const logs = ref([]);
const loading = ref(false);

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '操作人', dataIndex: 'username', key: 'username', width: 120 },
  { title: '操作', dataIndex: 'operation', key: 'operation', width: 150 },
  { title: '方法', dataIndex: 'method', key: 'method', ellipsis: true },
  { title: '参数', dataIndex: 'params', key: 'params', ellipsis: true },
  { title: 'IP', dataIndex: 'ip', key: 'ip', width: 120 },
  { title: '时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
];

onMounted(async () => {
    loading.value = true;
    try {
        const res = await axios.get('/api/logs');
        logs.value = res.data;
    } catch {
        message.error('加载日志失败');
    } finally {
        loading.value = false;
    }
});
</script>
