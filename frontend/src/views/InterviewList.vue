<template>
  <div class="space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">{{ isAdmin ? '所有面试' : '我的面试' }}</span>
      </template>
      <template #extra>
         <a-button v-if="isInterviewer" type="primary" @click="showCreateModal">
            <template #icon><PlusOutlined /></template>
            创建面试
         </a-button>
      </template>

      <a-table :columns="columns" :data-source="interviews" :loading="loading" rowKey="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'candidate'">
               {{ record.candidate ? record.candidate.username : '未指定' }}
          </template>
          <template v-if="column.key === 'status'">
              <a-badge :status="getStatusBadge(record.status)" :text="getStatusText(record.status)" />
          </template>
          <template v-if="column.key === 'type'">
              {{ getTypeName(record.type) }}
          </template>
          <template v-if="column.key === 'score'">
              <span v-if="record.score" :class="{'text-green-600 font-bold': record.score >= 60, 'text-red-500': record.score < 60}">{{ record.score }}分</span>
              <span v-else class="text-gray-400">-</span>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button 
                :type="record.status === 'COMPLETED' ? 'default' : 'primary'" 
                size="small" 
                @click="enterRoom(record.id)"
              >
                {{ record.status === 'COMPLETED' ? '查看结果' : '进入房间' }}
              </a-button>
              <a-button v-if="record.inviteCode" type="dashed" size="small" @click="copyInvite(record.inviteCode)">复制邀请</a-button>
              <template v-if="isInterviewer || isAdmin">
                  <a-divider type="vertical" />
                  <a-dropdown>
                      <template #overlay>
                        <a-menu>
                          <a-menu-item key="1" @click="openFeedback(record)">评分/记录</a-menu-item>
                          <a-menu-item key="2" @click="editInterview(record)">编辑</a-menu-item>
                          <a-menu-divider />
                          <a-menu-item key="3" danger>
                             <a-popconfirm title="确定删除此面试吗?" @confirm="deleteInterview(record.id)" ok-text="确定" cancel-text="取消">
                                <span>删除</span>
                             </a-popconfirm>
                          </a-menu-item>
                        </a-menu>
                      </template>
                      <a-button type="text" size="small">
                         更多 <DownOutlined />
                      </a-button>
                  </a-dropdown>
              </template>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- Create/Edit Modal -->
    <a-modal v-model:visible="visible" :title="editingId ? '编辑面试' : '创建面试'" @ok="handleOk" width="600px">
        <a-form layout="vertical">
            <a-form-item label="面试标题" required>
                <a-input v-model:value="formState.title" />
            </a-form-item>
            <a-form-item label="候选人">
                <a-select v-model:value="formState.candidateId" placeholder="选择候选人" allowClear>
                    <a-select-option v-for="c in candidates" :key="c.id" :value="c.id">
                        {{ c.username }} ({{ c.email }})
                    </a-select-option>
                </a-select>
            </a-form-item>
            <a-form-item label="描述">
                <a-textarea v-model:value="formState.description" />
            </a-form-item>
            <a-row :gutter="16">
                <a-col :span="12">
                    <a-form-item label="开始时间" required>
                        <a-date-picker show-time v-model:value="formState.startTime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" />
                    </a-form-item>
                </a-col>
                <a-col :span="12">
                    <a-form-item label="结束时间">
                        <a-date-picker show-time v-model:value="formState.endTime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" />
                    </a-form-item>
                </a-col>
            </a-row>
            <a-form-item label="类型">
                <a-select v-model:value="formState.type">
                    <a-select-option value="QA">问答面试</a-select-option>
                    <a-select-option value="CODING">编程面试</a-select-option>
                </a-select>
            </a-form-item>

            <a-divider v-if="!editingId">随机抽题</a-divider>
            <div v-if="!editingId">
                <a-form-item>
                    <a-checkbox v-model:checked="formState.autoPick">启用自动抽题</a-checkbox>
                </a-form-item>
                <div v-if="formState.autoPick" class="bg-gray-50 p-4 rounded">
                    <a-row :gutter="16">
                        <a-col :span="8">
                            <a-form-item label="岗位/分类">
                                <a-select v-model:value="formState.pickCategory" placeholder="选择分类" allowClear>
                                    <a-select-option v-for="cat in categoryOptions" :key="cat" :value="cat">
                                        {{ cat }}
                                    </a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="难度">
                                <a-select v-model:value="formState.pickDifficulty">
                                    <a-select-option value="EASY">简单</a-select-option>
                                    <a-select-option value="MEDIUM">中等</a-select-option>
                                    <a-select-option value="HARD">困难</a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>
                        <a-col :span="8">
                            <a-form-item label="数量">
                                <a-input-number v-model:value="formState.pickCount" :min="1" :max="20" />
                            </a-form-item>
                        </a-col>
                    </a-row>
                </div>
            </div>
        </a-form>
    </a-modal>

    <!-- Feedback Modal -->
    <a-modal v-model:visible="feedbackVisible" title="面试评分与记录" @ok="submitFeedback" width="600px">
        <a-form layout="vertical">
            <a-form-item label="评分 (0-100)">
                <a-input-number v-model:value="feedbackForm.score" :min="0" :max="100" style="width: 100%" :disabled="feedbackReadOnly" />
            </a-form-item>
            <a-form-item label="反馈意见">
                <a-textarea v-model:value="feedbackForm.feedback" :rows="4" :disabled="feedbackReadOnly" />
            </a-form-item>
            
            <a-divider>面试记录</a-divider>
            <a-form-item label="文字对话记录">
                <a-textarea v-model:value="feedbackForm.chatLog" :rows="6" placeholder="对话内容..." :disabled="feedbackReadOnly" />
            </a-form-item>
        </a-form>
        <template #footer>
            <a-button @click="feedbackVisible = false">关闭</a-button>
            <a-button v-if="!feedbackReadOnly" type="primary" @click="submitFeedback">保存</a-button>
        </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { PlusOutlined, DownOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const interviews = ref<any[]>([]);
const candidates = ref<any[]>([]);
const allQuestions = ref<any[]>([]);
const loading = ref(false);
const user = ref<any>({});
const visible = ref(false);
const editingId = ref<number | null>(null);

const formState = reactive({
    title: '',
    description: '',
    startTime: '',
    endTime: '',
    type: 'QA',
    candidateId: undefined as number | undefined,
    // Auto pick
    autoPick: false,
    pickCategory: '',
    pickDifficulty: '',
    pickCount: 5
});

const feedbackVisible = ref(false);
const feedbackReadOnly = ref(false);
const currentFeedbackId = ref<number | null>(null);
const feedbackForm = reactive({
    score: undefined as number | undefined,
    feedback: '',
    chatLog: ''
});

const openFeedback = (record: any) => {
    currentFeedbackId.value = record.id;
    feedbackForm.score = record.score;
    feedbackForm.feedback = record.feedback || '';
    feedbackForm.chatLog = record.chatLog || '';
    
    // Read-only if COMPLETED and has been edited (score exists or feedback exists)
    // Checking record.score !== null because score can be 0.
    const hasScore = record.score !== null && record.score !== undefined;
    const hasFeedback = record.feedback && record.feedback.trim() !== '';
    feedbackReadOnly.value = record.status === 'COMPLETED' && (hasScore || hasFeedback);
    
    feedbackVisible.value = true;
};

const submitFeedback = async () => {
    if (!currentFeedbackId.value) return;
    try {
        await axios.put(`/api/interviews/${currentFeedbackId.value}/feedback`, feedbackForm);
        message.success('评价/记录已保存');
        feedbackVisible.value = false;
        fetchInterviews();
    } catch (e: any) {
        message.error(e.response?.data?.message || '保存失败');
    }
};

const isInterviewer = computed(() => user.value.roles?.includes('ROLE_INTERVIEWER') || user.value.role === 'INTERVIEWER');
const isAdmin = computed(() => user.value.roles?.includes('ROLE_ADMIN') || user.value.role === 'ADMIN');

const columns = [
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '候选人', key: 'candidate' },
  { title: '时间', dataIndex: 'startTime', key: 'startTime' },
  { title: '类型', dataIndex: 'type', key: 'type' },
  { title: '状态', dataIndex: 'status', key: 'status' },
  { title: '评分', key: 'score' },
  { title: '操作', key: 'action', width: 250 },
];

const getStatusBadge = (status: string) => {
    if (status === 'SCHEDULED') return 'processing';
    if (status === 'ONGOING') return 'success';
    return 'default';
};

const getTypeName = (type: string) => {
    const map: Record<string, string> = {
        'QA': '问答面试',
        'CODING': '编程面试',
        'VIDEO': '视频面试'
    };
    return map[type] || type;
};

const getStatusText = (status: string) => {
    if (status === 'SCHEDULED') return '未开始';
    if (status === 'ONGOING') return '进行中';
    return '已结束';
};

const fetchInterviews = async () => {
    loading.value = true;
    try {
        const res = await axios.get('/api/interviews');
        interviews.value = res.data;
    } catch (e: any) {
        message.error(e.response?.data?.message || '获取面试列表失败');
    } finally {
        loading.value = false;
    }
};

const categoryOptions = computed(() => {
    const set = new Set<string>();
    allQuestions.value.forEach((q: any) => {
        if (q.category) set.add(q.category);
    });
    return Array.from(set);
});

const fetchCandidates = async () => {
    if (!isInterviewer.value && !isAdmin.value) return;
    try {
        const res = await axios.get('/api/users');
        candidates.value = res.data.filter((u: any) => u.role === 'CANDIDATE');
    } catch {
        console.error("Failed to fetch candidates");
    }
};

const enterRoom = (id: number) => {
    router.push(`/room/${id}`);
};

const copyInvite = (code: string) => {
    const url = `${window.location.origin}/invite/${code}`;
    navigator.clipboard.writeText(url);
    message.success('邀请链接已复制');
};

const showCreateModal = () => {
    editingId.value = null;
    Object.assign(formState, { 
        title: '', 
        description: '', 
        startTime: '', 
        endTime: '', 
        type: 'QA',
        candidateId: undefined,
        autoPick: false,
        pickCategory: '',
        pickDifficulty: '',
        pickCount: 5
    });
    visible.value = true;
};

const editInterview = (record: any) => {
    editingId.value = record.id;
    Object.assign(formState, {
        title: record.title,
        description: record.description,
        startTime: record.startTime,
        endTime: record.endTime,
        type: record.type,
        candidateId: record.candidate?.id
    });
    visible.value = true;
};

const deleteInterview = async (id: number) => {
    try {
        await axios.delete(`/api/interviews/${id}`);
        message.success('面试已删除');
        fetchInterviews();
    } catch (e: any) {
        message.error(e.response?.data?.message || '删除失败');
    }
};

const handleOk = async () => {
    try {
        if (editingId.value) {
            await axios.put(`/api/interviews/${editingId.value}`, {
                ...formState,
                candidate: formState.candidateId ? { id: formState.candidateId } : null
            });
            message.success('面试更新成功');
        } else {
            let questions = [];
            if (formState.autoPick) {
                 const qRes = await axios.get('/api/questions/random', { params: {
                     category: formState.pickCategory || undefined,
                     difficulty: formState.pickDifficulty || undefined,
                     count: formState.pickCount
                 }});
                 questions = qRes.data;
            }

            const payload = {
                ...formState,
                candidate: formState.candidateId ? { id: formState.candidateId } : null,
                questions: questions
            };
            await axios.post('/api/interviews', payload);
            message.success('面试创建成功');
        }
        visible.value = false;
        fetchInterviews();
    } catch (e: any) {
        message.error(e.response?.data?.message || '操作失败');
    }
};

onMounted(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
        user.value = JSON.parse(storedUser);
    }

    fetchInterviews();
    fetchCandidates();
    axios.get('/api/questions').then(res => {
        allQuestions.value = res.data;
    }).catch((e: any) => {
        message.error(e.response?.data?.message || '加载题目分类失败');
    });
});
</script>
