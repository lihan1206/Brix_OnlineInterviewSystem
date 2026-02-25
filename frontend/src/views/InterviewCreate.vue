<template>
  <div class="max-w-4xl mx-auto p-4">
    <h2 class="text-2xl font-bold mb-6">创建新面试</h2>
    <a-form :model="formState" @finish="onFinish" layout="vertical">
      
      <!-- Basic Info -->
      <a-card title="基本信息" class="mb-4 shadow-sm">
          <a-row :gutter="16">
              <a-col :span="12">
                  <a-form-item label="面试标题" name="title" :rules="[{ required: true, message: '请输入标题' }]">
                    <a-input v-model:value="formState.title" placeholder="例如: Java高级开发工程师面试" />
                  </a-form-item>
              </a-col>
              <a-col :span="12">
                  <a-form-item label="面试形式" name="type">
                    <a-select v-model:value="formState.type">
                      <a-select-option value="QA">问答面试</a-select-option>
                      <a-select-option value="CODING">编程面试</a-select-option>
                    </a-select>
                  </a-form-item>
              </a-col>
          </a-row>
          
          <a-row :gutter="16">
              <a-col :span="12">
                  <a-form-item label="开始时间" name="startTime">
                     <a-date-picker show-time v-model:value="formState.startTime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" />
                  </a-form-item>
              </a-col>
               <a-col :span="12">
                  <a-form-item label="结束时间" name="endTime">
                     <a-date-picker show-time v-model:value="formState.endTime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" />
                  </a-form-item>
              </a-col>
          </a-row>

          <a-form-item label="候选人" name="candidateId" :rules="[{ required: true, message: '请选择候选人' }]">
            <a-select v-model:value="formState.candidateId" placeholder="选择候选人" :loading="loadingUsers" show-search option-filter-prop="label">
                <a-select-option v-for="user in candidates" :key="user.id" :value="user.id" :label="user.username">
                    {{ user.username }} ({{ user.email }})
                </a-select-option>
            </a-select>
          </a-form-item>
          
          <a-form-item label="面试描述" name="description">
            <a-textarea v-model:value="formState.description" :rows="3" />
          </a-form-item>
      </a-card>

      <!-- Question Selection -->
      <a-card title="题目设置" class="mb-4 shadow-sm">
          <a-radio-group v-model:value="selectionMode" class="mb-4">
              <a-radio-button value="auto">自动抽取</a-radio-button>
              <a-radio-button value="manual">手动选择</a-radio-button>
          </a-radio-group>

          <div v-if="selectionMode === 'auto'" class="p-4 bg-gray-50 rounded border">
              <a-alert message="系统将根据条件随机抽取题目" type="info" show-icon class="mb-4" />
              <a-row :gutter="16">
              <a-col :span="8">
                  <a-form-item label="题目分类">
                      <a-select v-model:value="formState.pickCategory" allowClear placeholder="不限">
                          <a-select-option v-for="cat in categoryOptions" :key="cat" :value="cat">
                              {{ cat }}
                          </a-select-option>
                      </a-select>
                  </a-form-item>
              </a-col>
                  <a-col :span="8">
                      <a-form-item label="难度">
                          <a-select v-model:value="formState.pickDifficulty" allowClear placeholder="不限">
                              <a-select-option value="EASY">简单</a-select-option>
                              <a-select-option value="MEDIUM">中等</a-select-option>
                              <a-select-option value="HARD">困难</a-select-option>
                          </a-select>
                      </a-form-item>
                  </a-col>
                  <a-col :span="8">
                      <a-form-item label="抽取数量">
                          <a-input-number v-model:value="formState.pickCount" :min="1" :max="20" class="w-full" />
                      </a-form-item>
                  </a-col>
              </a-row>
          </div>

          <div v-else>
              <a-table 
                :dataSource="allQuestions" 
                :columns="questionColumns" 
                rowKey="id"
                :row-selection="{ selectedRowKeys: selectedQuestionKeys, onChange: onSelectChange }"
                size="small"
                :pagination="{ pageSize: 5 }"
                :loading="loadingQuestions"
              >
                  <template #bodyCell="{ column, record }">
                      <template v-if="column.key === 'difficulty'">
                          <a-tag :color="getDifficultyColor(record.difficulty)">{{ getDifficultyText(record.difficulty) }}</a-tag>
                      </template>
                  </template>
              </a-table>
          </div>
      </a-card>

      <div class="flex gap-4">
        <a-button type="primary" html-type="submit" :loading="submitting" size="large" class="flex-1">创建面试</a-button>
        <a-button size="large" @click="router.back()">取消</a-button>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, computed } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';

const router = useRouter();
const submitting = ref(false);
const loadingUsers = ref(false);
const loadingQuestions = ref(false);

const candidates = ref<any[]>([]);
const allQuestions = ref<any[]>([]);
const selectionMode = ref('auto');
const selectedQuestionKeys = ref<number[]>([]);

const categoryOptions = computed(() => {
    const set = new Set<string>();
    allQuestions.value.forEach((q: any) => {
        if (q.category) set.add(q.category);
    });
    return Array.from(set);
});

const formState = reactive({
  title: '',
  description: '',
  startTime: '',
  endTime: '',
  type: 'QA',
  candidateId: undefined as number | undefined,
  pickCategory: undefined,
  pickDifficulty: undefined,
  pickCount: 5
});

const questionColumns = [
    { title: '内容', dataIndex: 'content', key: 'content', ellipsis: true },
    { title: '类型', dataIndex: 'type', key: 'type', width: 100 },
    { title: '分类', dataIndex: 'category', key: 'category', width: 100 },
    { title: '难度', dataIndex: 'difficulty', key: 'difficulty', width: 80 },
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

const fetchCandidates = async () => {
    loadingUsers.value = true;
    try {
        const res = await axios.get('/api/users', { params: { role: 'CANDIDATE' } });
        // Double check filtering in frontend
        candidates.value = res.data.filter((user: any) => user.role === 'CANDIDATE'); 
    } catch (e: any) {
        message.error(e.response?.data?.message || '加载候选人列表失败');
    } finally {
        loadingUsers.value = false;
    }
};

const fetchQuestions = async () => {
    loadingQuestions.value = true;
    try {
        const res = await axios.get('/api/questions');
        allQuestions.value = res.data;
    } catch (e: any) {
        message.error(e.response?.data?.message || '加载题库失败');
    } finally {
        loadingQuestions.value = false;
    }
};

const onSelectChange = (selectedKeys: number[]) => {
    selectedQuestionKeys.value = selectedKeys;
};

const onFinish = async () => {
  submitting.value = true;
  try {
    const payload = {
        ...formState,
        autoPick: selectionMode.value === 'auto',
        questionIds: selectionMode.value === 'manual' ? selectedQuestionKeys.value : undefined
    };

    await axios.post('/api/interviews', payload);
    message.success('面试创建成功');
    router.push('/interviews'); 
  } catch (e: any) {
    message.error(e.response?.data?.message || '创建失败');
  } finally {
    submitting.value = false;
  }
};

onMounted(() => {
    fetchCandidates();
    fetchQuestions();
});
</script>
