<template>
  <div class="space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">系统配置</span>
      </template>
      <template #extra>
         <a-button type="primary" @click="createConfig">
            <template #icon><PlusOutlined /></template>
            新增配置
         </a-button>
      </template>

      <a-table :columns="columns" :data-source="configs" :loading="loading" rowKey="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'action'">
                <a-space>
                    <a-button type="link" size="small" @click="editConfig(record)">编辑</a-button>
                    <a-divider type="vertical" />
                    <a-popconfirm title="确定要删除吗？" @confirm="deleteConfig(record.id)" ok-text="确定" cancel-text="取消">
                        <a-button type="link" danger size="small">删除</a-button>
                    </a-popconfirm>
                </a-space>
            </template>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:open="visible" :title="currentConfig.id ? '修改配置' : '新增配置'" @ok="handleOk" :confirmLoading="confirmLoading">
        <a-form layout="vertical">
            <a-form-item label="配置项" required>
                <a-input v-model:value="currentConfig.configKey" :disabled="!!currentConfig.id" />
            </a-form-item>
            <a-form-item label="描述" required>
                <a-input v-model:value="currentConfig.description" />
            </a-form-item>
            <a-form-item label="配置值" required>
                <a-input v-model:value="currentConfig.configValue" />
            </a-form-item>
        </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { PlusOutlined } from '@ant-design/icons-vue';

const configs = ref([]);
const loading = ref(false);
const visible = ref(false);
const confirmLoading = ref(false);
const currentConfig = ref<any>({});

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '配置项', dataIndex: 'configKey', key: 'configKey' },
  { title: '配置值', dataIndex: 'configValue', key: 'configValue' },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '操作', key: 'action', width: 200 },
];

const fetchConfigs = async () => {
    loading.value = true;
    try {
        const res = await axios.get('/api/configs');
        configs.value = res.data;
    } catch {
        message.error('加载配置失败');
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    fetchConfigs();
});

const editConfig = (record: any) => {
    currentConfig.value = { ...record };
    visible.value = true;
};

const createConfig = () => {
    currentConfig.value = {};
    visible.value = true;
};

const handleOk = async () => {
    confirmLoading.value = true;
    try {
        if (currentConfig.value.id) {
            await axios.put(`/api/configs/${currentConfig.value.id}`, currentConfig.value);
            message.success('更新成功');
        } else {
            await axios.post('/api/configs', currentConfig.value);
            message.success('创建成功');
        }
        visible.value = false;
        fetchConfigs();
    } catch (e: any) {
        message.error(e.response?.data || '操作失败');
    } finally {
        confirmLoading.value = false;
    }
};

const deleteConfig = async (id: number) => {
    try {
        await axios.delete(`/api/configs/${id}`);
        message.success('删除成功');
        fetchConfigs();
    } catch {
        message.error('删除失败');
    }
};
</script>
