<template>
  <div class="space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">题库管理</span>
      </template>
      <template #extra>
         <a-button type="primary" @click="showModal">
            <template #icon><PlusOutlined /></template>
            添加题目
         </a-button>
      </template>

      <a-table :columns="columns" :data-source="questions" :loading="loading" rowKey="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'type'">
            <a-tag :color="getTypeColor(record.type)">{{ getTypeName(record.type) }}</a-tag>
          </template>
          <template v-if="column.key === 'difficulty'">
            <a-tag :color="getDifficultyColor(record.difficulty)">{{ getDifficultyText(record.difficulty) }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="editQuestion(record)">编辑</a-button>
              <a-divider type="vertical" />
              <a-popconfirm title="确定删除吗?" @confirm="deleteQuestion(record.id)" ok-text="确定" cancel-text="取消">
                 <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="visible" :title="editingId ? '编辑题目' : '添加题目'" @ok="handleOk">
      <a-form layout="vertical">
        <a-form-item label="题目内容" required>
          <a-textarea v-model:value="formState.content" rows="3" />
        </a-form-item>
        <a-form-item label="类型" required>
          <a-select v-model:value="formState.type">
            <a-select-option value="CHOICE">选择题</a-select-option>
            <a-select-option value="QA">问答题</a-select-option>
            <a-select-option value="CODING">编程题</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item v-if="formState.type === 'CHOICE'" label="选项 (JSON格式或分隔符)">
          <a-input v-model:value="formState.options" placeholder='["A. Option 1", "B. Option 2"]' />
        </a-form-item>
        <a-form-item label="参考答案">
          <a-textarea v-model:value="formState.answer" rows="2" />
        </a-form-item>
        <a-form-item label="分类">
          <a-select
            v-model:value="formState.category"
            placeholder="选择或输入分类"
            mode="tags"
            :allowClear="false"
          >
            <template #removeIcon><span v-if="false"></span></template>
            <a-select-option v-for="cat in categoryOptions" :key="cat" :value="cat">
              {{ cat }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="难度">
          <a-select v-model:value="formState.difficulty">
            <a-select-option value="EASY">简单</a-select-option>
            <a-select-option value="MEDIUM">中等</a-select-option>
            <a-select-option value="HARD">困难</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { PlusOutlined } from '@ant-design/icons-vue';

const questions = ref<any[]>([]);
const loading = ref(false);
const confirmLoading = ref(false);
const visible = ref(false);
const editingId = ref<number | null>(null);

const formState = reactive<any>({
  content: '',
  type: 'QA',
  options: '',
  answer: '',
  category: [],
  difficulty: 'MEDIUM'
});

const categoryOptions = computed(() => {
  const set = new Set<string>();
  questions.value.forEach((q: any) => {
    if (q.category) set.add(q.category);
  });
  return Array.from(set);
});

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 50 },
  { title: '内容', dataIndex: 'content', key: 'content', ellipsis: true },
  { title: '类型', dataIndex: 'type', key: 'type', width: 100 },
  { title: '分类', dataIndex: 'category', key: 'category', width: 100 },
  { title: '难度', dataIndex: 'difficulty', key: 'difficulty', width: 80 },
  { title: '操作', key: 'action', width: 150 },
];

const getDifficultyText = (diff: string) => {
    const map: Record<string, string> = { 'EASY': '简单', 'MEDIUM': '中等', 'HARD': '困难' };
    return map[diff] || diff;
};

const getDifficultyColor = (diff: string) => {
  if (diff === 'EASY') return 'green';
  if (diff === 'MEDIUM') return 'orange';
  if (diff === 'HARD') return 'red';
  return 'default';
};

const getTypeColor = (type: string) => {
  if (type === 'CHOICE') return 'blue';
  if (type === 'CODING') return 'purple';
  return 'green';
};

const getTypeName = (type: string) => {
  switch (type) {
    case 'CHOICE': return '选择题';
    case 'QA': return '问答题';
    case 'CODING': return '编程题';
    default: return type;
  }
};

const fetchQuestions = async () => {
  loading.value = true;
  try {
    const res = await axios.get('/api/questions');
    questions.value = res.data;
  } catch (e) {
    message.error('获取题库失败');
  } finally {
    loading.value = false;
  }
};

const showModal = () => {
  editingId.value = null;
  Object.assign(formState, { content: '', type: 'QA', options: '', answer: '', category: [], difficulty: 'MEDIUM' });
  visible.value = true;
};

const editQuestion = (record: any) => {
  editingId.value = record.id;
  Object.assign(formState, {
    ...record,
    category: record.category ? [record.category] : []
  });
  visible.value = true;
};

const deleteQuestion = async (id: number) => {
  try {
    await axios.delete(`/api/questions/${id}`);
    message.success('删除成功');
    fetchQuestions();
  } catch (error: any) {
    message.error(error.response?.data?.message || '删除失败');
  }
};

const handleOk = async () => {
  confirmLoading.value = true;
  try {
    const payload: any = { ...formState };
    if (Array.isArray(payload.category)) {
      payload.category = payload.category[0] || '';
    }

    if (editingId.value) {
      await axios.put(`/api/questions/${editingId.value}`, payload);
      message.success('更新成功');
    } else {
      await axios.post('/api/questions', payload);
      message.success('创建成功');
    }
    visible.value = false;
    fetchQuestions();
  } catch (error: any) {
    message.error(error.response?.data?.message || '操作失败');
  } finally {
    confirmLoading.value = false;
  }
};

onMounted(fetchQuestions);
</script>
