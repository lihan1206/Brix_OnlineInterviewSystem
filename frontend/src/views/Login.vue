<template>
  <div class="min-h-screen flex bg-gray-50">
    <!-- Left Section: Hero -->
    <div class="hidden md:flex md:w-1/2 bg-gradient-to-br from-blue-600 to-indigo-900 text-white p-12 lg:p-16 flex-col justify-between relative overflow-hidden">
      <!-- Background Pattern (Abstract Circles) -->
      <div class="absolute top-0 left-0 w-full h-full opacity-10 pointer-events-none">
        <div class="absolute top-10 left-10 w-72 h-72 rounded-full bg-white blur-3xl mix-blend-overlay"></div>
        <div class="absolute bottom-10 right-10 w-96 h-96 rounded-full bg-blue-400 blur-3xl mix-blend-overlay"></div>
        <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] border border-white/5 rounded-full"></div>
        <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] border border-white/5 rounded-full"></div>
      </div>

      <!-- Header Logo Area -->
      <div class="relative z-10 flex items-center gap-3">
          <div class="w-10 h-10 bg-white/20 rounded-lg flex items-center justify-center backdrop-blur-sm border border-white/10">
             <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
               <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19.428 15.428a2 2 0 00-1.022-.547l-2.384-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z" />
             </svg>
          </div>
          <span class="text-xl font-bold tracking-wider uppercase opacity-90">在线面试系统</span>
      </div>

      <!-- Main Content (Centered) -->
      <div class="relative z-10 flex-1 flex flex-col justify-center max-w-lg">
        <h2 class="text-4xl lg:text-5xl font-bold mb-6 leading-tight tracking-tight">
          重新定义<br>
          <span class="text-transparent bg-clip-text bg-gradient-to-r from-blue-200 to-white">智能化招聘体验</span>
        </h2>
        
        <p class="text-lg text-blue-100 mb-10 leading-relaxed opacity-90">
          通过 AI 驱动的面试管理平台，连接顶尖人才与卓越企业。全流程自动化，数据可视化，让每一次招聘都精准高效。
        </p>
        
        <!-- Feature Highlights with Icons -->
        <div class="space-y-6">
          <div class="flex items-start gap-4 p-4 rounded-xl bg-white/5 border border-white/10 backdrop-blur-sm hover:bg-white/10 transition-colors duration-300">
            <div class="p-2 bg-blue-500/20 rounded-lg">
              <svg class="w-6 h-6 text-blue-200" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"></path></svg>
            </div>
            <div>
              <h3 class="font-semibold text-white mb-1">数据驱动决策</h3>
              <p class="text-sm text-blue-200">多维度候选人分析，实时掌握招聘漏斗数据。</p>
            </div>
          </div>

          <div class="flex items-start gap-4 p-4 rounded-xl bg-white/5 border border-white/10 backdrop-blur-sm hover:bg-white/10 transition-colors duration-300">
            <div class="p-2 bg-purple-500/20 rounded-lg">
              <svg class="w-6 h-6 text-purple-200" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
            </div>
            <div>
              <h3 class="font-semibold text-white mb-1">远程协作面试</h3>
              <p class="text-sm text-blue-200">高清视频通话，实时代码协作，无缝面试体验。</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Footer / Social Proof -->
      <div class="relative z-10 pt-8 border-t border-white/10 flex justify-between items-center text-sm text-blue-200/80">
        <div>
           &copy; 2026 Smart Inc.
        </div>
        <div class="flex gap-4">
           <span>Privacy Policy</span>
           <span>Terms of Service</span>
        </div>
      </div>
    </div>

    <!-- Right Section: Form -->
    <div class="w-full md:w-1/2 flex items-center justify-center p-8">
      <div class="w-full max-w-md">
        <div class="text-center mb-10">
          <h2 class="text-3xl font-bold text-gray-900 mb-2">欢迎登录</h2>
          <p class="text-gray-500">请输入您的账号密码访问系统</p>
        </div>

        <a-form :model="formState" @finish="onFinish" layout="vertical" class="space-y-4">
          <a-form-item
            name="username"
            :rules="[{ required: true, message: '请输入用户名/邮箱/手机号' }]"
          >
            <a-input v-model:value="formState.username" placeholder="用户名 / 邮箱 / 手机号" size="large">
              <template #prefix>
                <UserOutlined class="text-gray-400" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="password"
            :rules="[{ required: true, message: '请输入密码' }]"
          >
            <a-input-password v-model:value="formState.password" placeholder="密码" size="large">
              <template #prefix>
                <LockOutlined class="text-gray-400" />
              </template>
            </a-input-password>
          </a-form-item>

          <div class="flex justify-between items-center mb-4 text-sm">
             <a-checkbox>记住我</a-checkbox>
          </div>

          <a-form-item>
            <a-button type="primary" html-type="submit" class="w-full h-12 text-base font-medium rounded-lg shadow-md hover:shadow-lg transition-all" :loading="loading">
              登 录
            </a-button>
          </a-form-item>
        </a-form>

        <div class="text-center mt-6">
          <p class="text-gray-600">
            还没有账号？ 
            <a @click="router.push('/register')" class="text-blue-600 font-semibold hover:underline cursor-pointer">立即注册</a>
          </p>
        </div>

        <a-divider plain><span class="text-gray-400 text-xs">快速演示账号</span></a-divider>

        <div class="grid grid-cols-3 gap-3">
            <div class="p-2 border rounded hover:bg-blue-50 cursor-pointer transition-colors text-center" @click="fillCreds('admin')">
                <div class="font-bold text-blue-700 text-sm">管理员</div>
                <div class="text-xs text-gray-500">admin</div>
            </div>
            <div class="p-2 border rounded hover:bg-green-50 cursor-pointer transition-colors text-center" @click="fillCreds('interviewer')">
                <div class="font-bold text-green-700 text-sm">面试官</div>
                <div class="text-xs text-gray-500">interviewer</div>
            </div>
            <div class="p-2 border rounded hover:bg-orange-50 cursor-pointer transition-colors text-center" @click="fillCreds('candidate')">
                <div class="font-bold text-orange-700 text-sm">候选人</div>
                <div class="text-xs text-gray-500">candidate</div>
            </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { message } from 'ant-design-vue';
import axios from 'axios';
import { useRouter } from 'vue-router';
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const loading = ref(false);

const formState = reactive({
  username: '',
  password: ''
});

const fillCreds = (role: string) => {
    formState.username = role;
    formState.password = '123456';
    message.info(`已自动填充 ${role} 账号`);
};

const onFinish = async (values: any) => {
  loading.value = true;
  try {
    const response = await axios.post('/api/auth/signin', values);
    localStorage.setItem('user', JSON.stringify(response.data));
    message.success('登录成功');
    router.push('/dashboard');
  } catch (error: any) {
    message.error(error.response?.data?.message || '登录失败');
  } finally {
    loading.value = false;
  }
};
</script>
