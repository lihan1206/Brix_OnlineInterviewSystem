<template>
  <div class="space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">用户管理</span>
      </template>
      <template #extra>
         <a-button type="primary" @click="showCreateModal">
            <template #icon><PlusOutlined /></template>
            新增用户
         </a-button>
      </template>
      
      <a-table :columns="columns" :data-source="users" :loading="loading" rowKey="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'role'">
                <a-tag :color="getRoleColor(record.role)">{{ getRoleName(record.role) }}</a-tag>
            </template>
            <template v-if="column.key === 'action'">
                <a-space>
                    <a-button type="link" size="small" @click="editUser(record)">编辑</a-button>
                    <a-divider type="vertical" />
                    <a-popconfirm title="确定删除此用户吗?" @confirm="deleteUser(record.id)" ok-text="确定" cancel-text="取消">
                        <a-button type="link" danger size="small">删除</a-button>
                    </a-popconfirm>
                </a-space>
            </template>
        </template>
      </a-table>
    </a-card>

    <!-- Create/Edit Modal -->
    <a-modal v-model:visible="visible" :title="editingId ? '编辑用户' : '新增用户'" @ok="handleOk">
        <a-form layout="vertical">
            <a-form-item label="用户名" required>
                <a-input v-model:value="formState.username" :disabled="!!editingId" />
            </a-form-item>
            <a-form-item label="邮箱" required>
                <a-input v-model:value="formState.email" />
            </a-form-item>
            <a-form-item label="密码" v-if="!editingId" required>
                <a-input-password v-model:value="formState.password" />
            </a-form-item>
            <a-form-item label="手机号">
                <a-input v-model:value="formState.phone" />
            </a-form-item>
            <a-form-item label="角色" required>
                <a-select v-model:value="formState.role">
                    <a-select-option value="ADMIN">管理员</a-select-option>
                    <a-select-option value="INTERVIEWER">面试官</a-select-option>
                    <a-select-option value="CANDIDATE">候选人</a-select-option>
                </a-select>
            </a-form-item>
        </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { PlusOutlined } from '@ant-design/icons-vue';

const users = ref<any[]>([]);
const loading = ref(false);
const confirmLoading = ref(false);
const visible = ref(false);
const editingId = ref<number | null>(null);

const getRoleName = (role: string) => {
    const map: Record<string, string> = {
        'ADMIN': '管理员',
        'INTERVIEWER': '面试官',
        'CANDIDATE': '候选人'
    };
    return map[role] || role;
};

const getRoleColor = (role: string) => {
    switch (role) {
        case 'CANDIDATE': return 'green';
        case 'ADMIN': return 'red';
        case 'INTERVIEWER': return 'blue';
        default: return 'default';
    }
};

const formState = reactive({
    username: '',
    email: '',
    password: '',
    phone: '',
    role: 'CANDIDATE'
});

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '角色', dataIndex: 'role', key: 'role' },
  { title: '邮箱', dataIndex: 'email', key: 'email' },
  { title: '手机号', dataIndex: 'phone', key: 'phone' },
  { title: '操作', key: 'action' },
];

const fetchUsers = async () => {
    loading.value = true;
    try {
        const res = await axios.get('/api/users');
        users.value = res.data;
    } catch (e) {
        message.error('加载用户失败');
    } finally {
        loading.value = false;
    }
};

const showCreateModal = () => {
    editingId.value = null;
    Object.assign(formState, { username: '', email: '', password: '', phone: '', role: 'CANDIDATE' });
    visible.value = true;
};

const editUser = (record: any) => {
    editingId.value = record.id;
    Object.assign(formState, {
        username: record.username,
        email: record.email,
        phone: record.phone,
        password: '', // Don't show password
        role: record.role
    });
    visible.value = true;
};

const deleteUser = async (id: number) => {
    try {
        await axios.delete(`/api/users/${id}`);
        message.success('用户已删除');
        fetchUsers();
    } catch {
        message.error('删除失败');
    }
};

const handleOk = async () => {
    confirmLoading.value = true;
    try {
        if (editingId.value) {
            await axios.put(`/api/users/${editingId.value}`, formState);
            message.success('更新成功');
        } else {
            await axios.post('/api/users', formState);
            message.success('创建成功');
        }
        visible.value = false;
        fetchUsers();
    } catch (e: any) {
        message.error(e.response?.data || '操作失败');
    } finally {
        confirmLoading.value = false;
    }
};

onMounted(fetchUsers);
</script>
