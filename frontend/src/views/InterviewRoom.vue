<template>
  <div class="h-screen flex flex-col bg-gray-50">
    <!-- Top Header -->
    <header class="bg-white shadow-sm border-b px-6 py-3 flex justify-between items-center z-10">
      <div class="flex items-center gap-4">
        <h1 class="text-xl font-bold text-gray-800 flex items-center gap-2">
           <span>{{ interview?.title || '面试房间' }}</span>
           <a-tag :color="getStatusColor(interview?.status)">{{ getStatusText(interview?.status) }}</a-tag>
        </h1>
        <span class="text-gray-500 text-sm">ID: {{ interviewId }}</span>
      </div>
      
      <div class="flex items-center gap-3">
        <!-- Timer (Mockup) -->
        <div v-if="interview?.status === 'ONGOING'" class="flex items-center bg-blue-50 text-blue-600 px-3 py-1 rounded-full text-sm font-mono mr-4">
            <span class="mr-1">⏳</span> 进行中
        </div>

        <a-button v-if="isInterviewer" type="primary" ghost @click="showFeedbackModal">评分/反馈</a-button>
        <a-button v-if="!isInterviewer && interview?.status === 'COMPLETED'" type="primary" ghost @click="showFeedbackModal">查看结果</a-button>
        <a-button v-if="isInterviewer" type="primary" danger @click="endInterview" :disabled="interview?.status === 'COMPLETED'">结束面试</a-button>
        
        <a-button v-if="!isInterviewer && interview?.status === 'ONGOING'" type="primary" @click="confirmSubmit">提交试卷</a-button>
        <a-button @click="router.push(isInterviewer || isAdmin ? '/interviews' : '/dashboard')">退出房间</a-button>
      </div>
    </header>

    <!-- Main Content -->
    <div class="flex-1 flex overflow-hidden">
      
      <!-- Left Sidebar: Question Navigation -->
      <aside class="w-64 bg-white border-r flex flex-col shadow-sm">
        <div class="p-4 border-b bg-gray-50">
           <h3 class="font-bold text-gray-700">题目列表</h3>
           <div class="text-xs text-gray-500 mt-1">共 {{ interview?.questions?.length || 0 }} 题</div>
        </div>
        <div class="flex-1 overflow-y-auto p-2 space-y-2">
            <template v-if="interview?.questions?.length">
                <div 
                    v-for="(q, idx) in interview.questions" 
                    :key="q.id"
                    @click="handleQuestionSwitch(idx)"
                    :class="[
                        'p-3 rounded-lg cursor-pointer border transition-all hover:shadow-md flex items-center justify-between',
                        currentQuestionIndex === idx ? 'bg-blue-50 border-blue-200 shadow-sm' : 'bg-white border-gray-100 hover:border-blue-100'
                    ]"
                >
                    <div class="flex items-center gap-2 overflow-hidden">
                        <div :class="[
                            'w-6 h-6 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0',
                            currentQuestionIndex === idx ? 'bg-blue-500 text-white' : 'bg-gray-200 text-gray-600'
                        ]">
                            {{ idx + 1 }}
                        </div>
                        <span class="truncate text-sm font-medium text-gray-700">
                            {{ q.type === 'CODING' ? '编程题' : '问答题' }}
                        </span>
                    </div>
                    <!-- Status Icon -->
                    <span v-if="answers[q.id]" class="text-green-500 text-lg">✓</span>
                </div>
            </template>
            <div v-else class="p-4 text-center text-gray-400 text-sm">
                暂无题目
            </div>
        </div>
      </aside>

      <!-- Center: Question & Answer Area -->
      <main class="flex-1 flex flex-col bg-gray-50 overflow-hidden relative">
        <div v-if="currentQuestion" class="flex-1 flex flex-col h-full max-w-5xl mx-auto w-full p-6">
            
            <!-- Question Card -->
            <div class="bg-white rounded-xl shadow-sm border p-6 mb-4 flex-shrink-0">
                <div class="flex justify-between items-start mb-4">
                    <div>
                        <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2">
                            <span class="text-blue-600">第 {{ currentQuestionIndex + 1 }} 题</span>
                            <a-tag color="blue">{{ getQuestionTypeText(currentQuestion.type) }}</a-tag>
                            <a-tag :color="getDifficultyColor(currentQuestion.difficulty)">{{ getDifficultyText(currentQuestion.difficulty) }}</a-tag>
                        </h2>
                        <div class="text-xs text-gray-400 mt-1">分类: {{ currentQuestion.category }}</div>
                    </div>
                </div>
                <div class="prose max-w-none text-gray-700 bg-gray-50 p-4 rounded-lg border border-gray-100 whitespace-pre-wrap leading-relaxed">
                    {{ currentQuestion.content }}
                </div>
            </div>

            <!-- Answer Area -->
            <div class="flex-1 bg-white rounded-xl shadow-sm border flex flex-col overflow-hidden">
                <div class="p-3 border-b bg-gray-50 flex justify-between items-center">
                    <span class="font-bold text-gray-600 text-sm">
                        {{ isInterviewer ? '候选人答案' : '作答区域' }}
                    </span>
                    <div class="space-x-2">
                        <span v-if="saving" class="text-xs text-blue-500 animate-pulse">保存中...</span>
                        <span v-if="lastSaved" class="text-xs text-green-500">已保存 {{ lastSaved }}</span>
                        <a-button v-if="!isInterviewer && interview?.status === 'ONGOING'" type="primary" size="small" @click="saveCurrentAnswer" :loading="saving">保存答案</a-button>
                    </div>
                </div>
                
                <div class="flex-1 relative">
                    <textarea
                        v-if="!isInterviewer"
                        v-model="answers[currentQuestion.id]"
                        class="w-full h-full p-4 resize-none outline-none font-mono text-gray-700 leading-relaxed"
                        :placeholder="currentQuestion.type === 'CODING' ? '// 请在此处编写代码...' : '请输入您的答案...'"
                        :disabled="interview?.status === 'COMPLETED'"
                        @input="handleInput"
                    ></textarea>
                    <div v-else class="w-full h-full p-4 overflow-auto font-mono text-gray-700 bg-gray-50">
                        <pre>{{ answers[currentQuestion.id] || '（暂无回答）' }}</pre>
                    </div>
                </div>
            </div>

            <!-- Navigation Buttons -->
            <div class="mt-4 flex justify-between">
                <a-button :disabled="currentQuestionIndex === 0" @click="currentQuestionIndex--">上一题</a-button>
                
                <a-button 
                    v-if="currentQuestionIndex < (interview?.questions?.length || 0) - 1" 
                    type="primary" 
                    @click="currentQuestionIndex++"
                >
                    下一题
                </a-button>
                <a-button 
                    v-else-if="!isInterviewer && (interview?.status === 'ONGOING' || interview?.status === 'SCHEDULED')"
                    type="primary" 
                    danger
                    @click="confirmSubmit"
                >
                    提交试卷
                </a-button>
            </div>
        </div>

        <div v-else class="flex-1 flex items-center justify-center text-gray-400 flex-col">
            <div class="text-4xl mb-4">📋</div>
            <p>请选择左侧题目开始作答</p>
        </div>
      </main>

      <!-- Right Sidebar: Chat -->
      <aside class="w-80 bg-white border-l flex flex-col shadow-sm z-20">
        <a-tabs default-active-key="1" class="flex-1 flex flex-col h-full" :tabBarStyle="{ paddingLeft: '16px' }">
          <a-tab-pane key="1" tab="💬 实时沟通" class="h-full">
            <div class="flex flex-col h-[calc(100vh-120px)]">
                <div class="flex-1 p-4 overflow-y-auto space-y-3 bg-gray-50" ref="chatContainer">
                    <div v-for="(msg, i) in messages" :key="i" :class="['flex flex-col', msg.sender === user.username ? 'items-end' : 'items-start']">
                        <div class="text-xs text-gray-400 mb-1">{{ msg.sender }}</div>
                        <div :class="['px-3 py-2 rounded-lg max-w-[90%] break-words shadow-sm text-sm', msg.sender === user.username ? 'bg-blue-500 text-white' : 'bg-white border text-gray-700']">
                            {{ msg.content }}
                        </div>
                    </div>
                </div>
                <div class="p-3 bg-white border-t">
                    <a-textarea 
                        v-model:value="inputMsg" 
                        :auto-size="{ minRows: 2, maxRows: 4 }" 
                        placeholder="输入消息 (Enter发送)..." 
                        @pressEnter.prevent="sendMsg"
                        class="mb-2"
                    />
                    <a-button type="primary" block @click="sendMsg">发送</a-button>
                </div>
            </div>
          </a-tab-pane>
        </a-tabs>
      </aside>
    </div>

    <!-- Feedback Modal -->
    <a-modal 
        v-model:visible="feedbackModalVisible" 
        :title="isInterviewer ? '面试评分与反馈' : '面试结果'" 
        :footer="isInterviewer ? undefined : null"
        @ok="submitFeedback"
    >
        <a-form layout="vertical">
            <a-form-item label="评分 (0-100)">
                <a-input-number 
                    v-model:value="feedbackForm.score" 
                    :min="0" 
                    :max="100" 
                    class="w-full"
                    :disabled="!isInterviewer"
                />
            </a-form-item>
            <a-form-item label="反馈意见" required>
                <a-textarea 
                    v-model:value="feedbackForm.feedback" 
                    :rows="4" 
                    :disabled="!isInterviewer"
                />
            </a-form-item>
        </a-form>
        <template #footer v-if="!isInterviewer">
            <a-button @click="feedbackModalVisible = false">关闭</a-button>
        </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, reactive, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';
import { message, Modal } from 'ant-design-vue';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import dayjs from 'dayjs';

const route = useRoute();
const router = useRouter();
const interviewId = route.params.id;
const user = JSON.parse(localStorage.getItem('user') || '{}');
const isInterviewer = computed(() => user.roles?.includes('ROLE_INTERVIEWER') || user.role === 'INTERVIEWER');
const isAdmin = computed(() => user.roles?.includes('ROLE_ADMIN') || user.role === 'ADMIN');

interface Question {
  id: number;
  type: string;
  content: string;
  difficulty: string;
  category: string;
}

interface Interview {
  id: number;
  title: string;
  status: string;
  questions: Question[];
  score?: number;
  feedback?: string;
  [key: string]: any;
}

const interview = ref<Interview | null>(null);
const answers = reactive<Record<number, string>>({});
const currentQuestionIndex = ref(0);
const messages = ref<{sender: string, content: string}[]>([]);
const inputMsg = ref('');
const feedbackModalVisible = ref(false);

const getQuestionTypeText = (type: string) => {
  if (type === 'CODING') return '编程题';
  if (type === 'QA') return '问答题';
  return type;
};
const feedbackForm = reactive({ score: 0, feedback: '' });
const stompClient = ref<Client | null>(null);
const saving = ref(false);
const lastSaved = ref('');
const chatContainer = ref<HTMLElement | null>(null);

const currentQuestion = computed(() => {
    if (!interview.value?.questions) return null;
    return interview.value.questions[currentQuestionIndex.value];
});

let autoSaveTimer: any = null;

const getStatusText = (status: string | undefined) => {
    const map: Record<string, string> = { 'SCHEDULED': '未开始', 'ONGOING': '进行中', 'COMPLETED': '已结束' };
    return map[status || ''] || status || '未知';
};

const getStatusColor = (status: string | undefined) => {
    if (status === 'ONGOING') return 'green';
    if (status === 'SCHEDULED') return 'blue';
    return 'default';
};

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

// --- API Calls ---

const fetchInterview = async () => {
    try {
        const res = await axios.get(`/api/interviews/${interviewId}`);
        interview.value = res.data;
        
        // Load existing answers
        const ansRes = await axios.get(`/api/interviews/${interviewId}/answers`);
        ansRes.data.forEach((ans: any) => {
            answers[ans.question.id] = ans.content;
        });

        // Initialize Feedback form
        if (interview.value?.score) feedbackForm.score = interview.value.score;
        if (interview.value?.feedback) feedbackForm.feedback = interview.value.feedback;

        // Load chat log
        if (interview.value?.chatLog) {
            try {
                const history = JSON.parse(interview.value.chatLog);
                if (Array.isArray(history)) {
                    messages.value = history;
                    nextTick(() => {
                        if (chatContainer.value) chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
                    });
                }
            } catch (e) {
                console.error('Failed to parse chat log', e);
            }
        }

    } catch (e: any) {
        message.error(e.response?.data?.message || '加载面试信息失败');
    }
};

const saveCurrentAnswer = async () => {
    if (!currentQuestion.value || !answers[currentQuestion.value.id]) return;
    
    saving.value = true;
    try {
        await axios.post(`/api/interviews/${interviewId}/answers`, {
            questionId: currentQuestion.value.id,
            content: answers[currentQuestion.value.id]
        });
        
        // Broadcast answer update via WebSocket
        if (stompClient.value?.connected) {
            stompClient.value.publish({
                destination: `/app/chat/${interviewId}`,
                body: JSON.stringify({
                    sender: user.username,
                    type: 'ANSWER',
                    content: JSON.stringify({
                        questionId: currentQuestion.value.id,
                        answer: answers[currentQuestion.value.id]
                    })
                })
            });
        }

        lastSaved.value = dayjs().format('HH:mm:ss');
    } catch (e: any) {
        message.error(e.response?.data?.message || '保存失败，请检查网络');
    } finally {
        saving.value = false;
    }
};

const handleQuestionSwitch = async (idx: number) => {
    // Attempt to save before switching
    await saveCurrentAnswer();
    // Proceed to switch even if save failed (error handled in saveCurrentAnswer)
    currentQuestionIndex.value = idx;
};

const handleInput = () => {
    // Debounce auto-save
    if (autoSaveTimer) clearTimeout(autoSaveTimer);
    autoSaveTimer = setTimeout(() => {
        saveCurrentAnswer();
    }, 2000);
};

const confirmSubmit = () => {
    Modal.confirm({
        title: '确认提交试卷?',
        content: '提交后将无法修改答案，面试状态将变为已完成。',
        onOk: submitInterview
    });
};

const submitInterview = async () => {
    try {
        await saveCurrentAnswer(); // Save last edit
        await axios.post(`/api/interviews/${interviewId}/submit`);
        message.success('试卷提交成功');
        fetchInterview();
        router.push('/dashboard');
    } catch (error: any) {
        console.error('Feedback submit error:', error);
        if (error.response && error.response.status === 403) {
            message.error('无权操作：非当前面试官或管理员');
        } else {
            message.error(typeof error.response?.data === 'string' ? error.response.data : '提交失败');
        }
    }
};

const endInterview = async () => {
    Modal.confirm({
        title: '确认结束面试?',
        content: '这将强制结束面试流程。',
        onOk: async () => {
            try {
                await axios.post(`/api/interviews/${interviewId}/end`);
                message.success('面试已结束');
                fetchInterview();
            } catch {
                message.error('操作失败');
            }
        }
    });
};

// --- WebSocket ---

const connectWebSocket = () => {
    const socketUrl = window.location.protocol + '//' + window.location.host + '/ws';
    stompClient.value = new Client({
        webSocketFactory: () => new SockJS(socketUrl),
        reconnectDelay: 5000,
        onConnect: () => {
            console.log('Connected to WebSocket');
            stompClient.value?.subscribe(`/topic/interview/${interviewId}`, (msg) => {
                if (msg.body) {
                    const received = JSON.parse(msg.body);
                    if (received.type === 'CHAT') {
                        messages.value.push(received);
                        nextTick(() => {
                            if (chatContainer.value) chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
                        });
                    } else if (received.type === 'ANSWER' && received.sender !== user.username) {
                         // Update answer from other user (candidate)
                         try {
                             const data = JSON.parse(received.content);
                             if (data.questionId && data.answer !== undefined) {
                                 answers[data.questionId] = data.answer;
                             }
                         } catch (e) {
                             console.error('Failed to parse answer update', e);
                         }
                    }
                }
            });
        },
        onStompError: (frame) => {
            console.error('Broker reported error: ' + frame.headers['message']);
            console.error('Additional details: ' + frame.body);
        }
    });
    stompClient.value.activate();
};

const sendMsg = () => {
    if (!inputMsg.value.trim() || !stompClient.value?.connected) return;
    const chatMessage = {
        sender: user.username,
        content: inputMsg.value,
        type: 'CHAT'
    };
    stompClient.value.publish({
        destination: `/app/chat/${interviewId}`,
        body: JSON.stringify(chatMessage)
    });
    inputMsg.value = '';
};

// --- Feedback ---

const showFeedbackModal = async () => {
    if (!isInterviewer.value) {
        await fetchInterview();
    }
    feedbackModalVisible.value = true;
};
const submitFeedback = async () => {
    if (!feedbackForm.feedback || !feedbackForm.feedback.trim()) {
        message.warning('请填写反馈意见');
        return;
    }
    try {
        await axios.put(`/api/interviews/${interviewId}/feedback`, feedbackForm);
        message.success('评价已提交');
        feedbackModalVisible.value = false;
        fetchInterview();
    } catch (error: any) {
        console.error('Feedback submit error:', error);
        if (error.response && error.response.status === 403) {
            message.error('无权操作：非当前面试官或管理员');
        } else {
            message.error(typeof error.response?.data === 'string' ? error.response.data : '提交失败');
        }
    }
};

onMounted(() => {
    fetchInterview();
    connectWebSocket();
});

onUnmounted(() => {
    if (stompClient.value) stompClient.value.deactivate();
    if (autoSaveTimer) clearTimeout(autoSaveTimer);
});
</script>

<style scoped>
/* Custom scrollbar for better look */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: transparent; 
}
::-webkit-scrollbar-thumb {
  background: #cbd5e1; 
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: #94a3b8; 
}
</style>
