<template>
  <a-layout class="min-h-screen">
    <a-layout-sider width="240" class="shadow-xl z-20" theme="dark">
      <div class="h-16 m-4 flex items-center justify-center gap-2 bg-white/10 rounded-lg backdrop-blur-sm overflow-hidden">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-blue-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
           <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
        <span class="text-white font-bold text-lg tracking-wider truncate">在线面试系统</span>
      </div>
      
      <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="inline" class="border-none">
        <a-menu-item key="dashboard" @click="router.push('/dashboard')">
          <template #icon><DashboardOutlined /></template>
          <span>工作台</span>
        </a-menu-item>

        <a-menu-item v-if="isAdmin" key="candidate-analysis" @click="router.push('/analysis/candidates')">
          <template #icon><PieChartOutlined /></template>
          <span>候选人分析</span>
        </a-menu-item>
        
        <a-sub-menu key="interview">
          <template #icon><VideoCameraOutlined /></template>
          <template #title>面试管理</template>
          <a-menu-item key="my-interviews" @click="router.push('/interviews')">
             <template #icon><UnorderedListOutlined /></template>
             <span>{{ isAdmin ? '所有面试' : '我的面试' }}</span>
          </a-menu-item>
          <a-menu-item v-if="isInterviewerOrAdmin" key="create-interview" @click="router.push('/interviews/create')">
             <template #icon><PlusCircleOutlined /></template>
             <span>创建面试</span>
          </a-menu-item>
        </a-sub-menu>

        <a-menu-item v-if="isAdmin" key="question-bank" @click="router.push('/questions')">
          <template #icon><ReadOutlined /></template>
          <span>题库管理</span>
        </a-menu-item>

        <a-menu-item v-if="isAdmin" key="users" @click="router.push('/users')">
          <template #icon><TeamOutlined /></template>
          <span>用户管理</span>
        </a-menu-item>

        <a-menu-item v-if="isAdmin" key="logs" @click="router.push('/logs')">
          <template #icon><FileTextOutlined /></template>
          <span>系统日志</span>
        </a-menu-item>

        <a-menu-item v-if="isAdmin" key="configs" @click="router.push('/configs')">
          <template #icon><SettingOutlined /></template>
          <span>系统配置</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    
    <a-layout class="bg-gray-50">
      <a-layout-header class="!bg-white px-6 flex justify-between items-center shadow-sm z-10 h-16 border-b border-gray-100">
        <div class="text-lg text-gray-800 flex items-center gap-2">
           <!-- Breadcrumb-like title or just welcome -->
           <span class="font-medium">欢迎回来,</span>
           <span class="font-bold text-black text-xl">{{ user?.username }}</span>
        </div>
        
        <div class="flex items-center gap-4">
           <!-- Role Badge -->
           <span class="px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-sm font-bold border border-blue-200">
             {{ roleName }}
           </span>

           <a-dropdown placement="bottomRight" arrow>
             <div class="flex items-center gap-3 cursor-pointer hover:bg-gray-50 px-3 py-2 rounded-lg transition-colors border border-transparent hover:border-gray-200">
               <a-avatar class="bg-blue-600 font-bold" :src="user?.avatar" size="large">{{ user?.username?.charAt(0)?.toUpperCase() }}</a-avatar>
               <div class="flex flex-col items-start leading-tight">
                   <span class="text-gray-900 font-bold text-base">{{ user?.username }}</span>
                   <span class="text-xs text-gray-500">查看个人中心</span>
               </div>
               <DownOutlined class="text-xs text-gray-400 ml-1" />
             </div>
             <template #overlay>
               <a-menu class="w-40">
                 <a-menu-item @click="router.push('/profile')">
                   <template #icon><UserOutlined /></template>
                   <span>个人中心</span>
                 </a-menu-item>
                 <a-menu-divider />
                 <a-menu-item @click="logout" danger>
                   <template #icon><LogoutOutlined /></template>
                   <span>退出登录</span>
                 </a-menu-item>
               </a-menu>
             </template>
           </a-dropdown>
        </div>
      </a-layout-header>
      
      <a-layout-content class="p-6 overflow-y-auto">
        <div class="min-h-full">
           <router-view v-slot="{ Component }">
             <transition name="fade" mode="out-in">
               <component :is="Component" />
             </transition>
           </router-view>
        </div>
      </a-layout-content>
      
      <a-layout-footer class="text-center text-gray-400 text-sm py-4">
        在线面试系统 &copy; 2026 
      </a-layout-footer>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { 
  DownOutlined, 
  DashboardOutlined, 
  PieChartOutlined, 
  VideoCameraOutlined, 
  UnorderedListOutlined, 
  PlusCircleOutlined, 
  ReadOutlined, 
  TeamOutlined, 
  FileTextOutlined, 
  SettingOutlined,
  UserOutlined,
  LogoutOutlined
} from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';

const router = useRouter();
const route = useRoute();
const user = ref<any>(null);
const selectedKeys = ref<string[]>(['dashboard']);

const handleUserUpdate = (event: Event) => {
    const customEvent = event as CustomEvent;
    if (customEvent.detail) {
        user.value = customEvent.detail;
    }
};

onMounted(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
        user.value = JSON.parse(storedUser);
    } else {
        router.push('/login');
    }
    
    // Set selected key based on current route
    updateSelectedKeys();

    window.addEventListener('user-updated', handleUserUpdate);
});

onUnmounted(() => {
    window.removeEventListener('user-updated', handleUserUpdate);
});

// Watch route changes to update menu
router.afterEach(() => {
   updateSelectedKeys();
});

const updateSelectedKeys = () => {
    if (route.path.includes('/questions')) selectedKeys.value = ['question-bank'];
    else if (route.path.includes('/users')) selectedKeys.value = ['users'];
    else if (route.path.includes('/logs')) selectedKeys.value = ['logs'];
    else if (route.path.includes('/configs')) selectedKeys.value = ['configs'];
    else if (route.path.includes('/interviews/create')) selectedKeys.value = ['create-interview'];
    else if (route.path.includes('/interviews')) selectedKeys.value = ['my-interviews'];
    else if (route.path.includes('/analysis/candidates')) selectedKeys.value = ['candidate-analysis'];
    else selectedKeys.value = ['dashboard'];
};

const isAdmin = computed(() => user.value?.roles?.includes('ROLE_ADMIN') || user.value?.role === 'ADMIN');
const isInterviewerOrAdmin = computed(() => 
  user.value?.roles?.includes('ROLE_INTERVIEWER') || 
  user.value?.roles?.includes('ROLE_ADMIN') || 
  user.value?.role === 'INTERVIEWER' || 
  user.value?.role === 'ADMIN'
);

const roleName = computed(() => {
    const primaryRole = user.value?.roles?.[0] || user.value?.role;
    switch(primaryRole) {
        case 'ROLE_ADMIN':
        case 'ADMIN':
            return '管理员';
        case 'ROLE_INTERVIEWER':
        case 'INTERVIEWER':
            return '面试官';
        case 'ROLE_CANDIDATE':
        case 'CANDIDATE':
            return '候选人';
        default:
            return primaryRole;
    }
});

const logout = () => {
    localStorage.removeItem('user');
    message.success('已退出登录');
    router.push('/login');
};
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
