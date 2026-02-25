<template>
  <div class="min-h-screen flex bg-gray-50">
    <!-- Left Section: Hero -->
    <div class="hidden md:flex md:w-1/2 bg-gradient-to-br from-blue-600 to-indigo-900 text-white p-12 flex-col justify-between relative overflow-hidden">
      <!-- Background Pattern (Abstract Circles) -->
      <div class="absolute top-0 left-0 w-full h-full opacity-10">
        <div class="absolute top-10 left-10 w-64 h-64 rounded-full bg-white blur-3xl"></div>
        <div class="absolute bottom-10 right-10 w-96 h-96 rounded-full bg-blue-400 blur-3xl"></div>
      </div>

      <div class="relative z-10">
        <div class="flex items-center gap-3 mb-8">
          <div class="w-10 h-10 bg-white/20 rounded-lg flex items-center justify-center backdrop-blur-sm">
             <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
               <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
             </svg>
          </div>
          <h1 class="text-2xl font-bold tracking-wide">在线面试系统</h1>
        </div>
        
        <h2 class="text-4xl font-bold mb-6 leading-tight">
          加入我们<br>
          开启智能招聘之旅
        </h2>
        
        <p class="text-blue-100 text-lg mb-8">
          注册账号，体验全流程面试管理、在线编程考核与多维度数据分析功能。
        </p>

        <div class="grid grid-cols-2 gap-4 text-sm text-blue-100">
           <div class="bg-white/10 p-4 rounded-lg backdrop-blur-sm">
             <div class="font-bold text-white mb-1">高效协作</div>
             <div>面试官与候选人实时互动</div>
           </div>
           <div class="bg-white/10 p-4 rounded-lg backdrop-blur-sm">
             <div class="font-bold text-white mb-1">数据驱动</div>
             <div>基于数据的招聘决策</div>
           </div>
        </div>
      </div>

      <div class="relative z-10 text-sm text-blue-200">
        &copy; 2026 在线面试系统. All rights reserved.
      </div>
    </div>

    <!-- Right Section: Form -->
    <div class="w-full md:w-1/2 flex items-center justify-center p-8">
      <div class="w-full max-w-md">
        <div class="text-center mb-8">
          <h2 class="text-3xl font-bold text-gray-900 mb-2">注册账号</h2>
          <p class="text-gray-500">创建一个新账号以开始使用</p>
        </div>

        <a-form :model="formState" @finish="onFinish" layout="vertical" class="space-y-3">
          <a-form-item
            name="username"
            :rules="[{ required: true, message: '请输入用户名' }]"
          >
            <a-input v-model:value="formState.username" placeholder="用户名" size="large">
              <template #prefix>
                <UserOutlined class="text-gray-400" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="email"
            :rules="[{ required: true, type: 'email', message: '请输入有效的邮箱地址' }]"
          >
            <a-input v-model:value="formState.email" placeholder="电子邮箱" size="large">
              <template #prefix>
                <MailOutlined class="text-gray-400" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="phone"
          >
            <a-input v-model:value="formState.phone" placeholder="手机号码 (选填)" size="large">
              <template #prefix>
                <PhoneOutlined class="text-gray-400" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
            name="password"
            :rules="[{ required: true, message: '请输入密码' }]"
          >
            <a-input-password v-model:value="formState.password" placeholder="设置密码" size="large">
              <template #prefix>
                <LockOutlined class="text-gray-400" />
              </template>
            </a-input-password>
          </a-form-item>

          <a-form-item>
            <a-button type="primary" html-type="submit" class="w-full h-12 text-base font-medium rounded-lg shadow-md hover:shadow-lg transition-all" :loading="loading">
              注 册
            </a-button>
          </a-form-item>
        </a-form>

        <div class="text-center mt-6">
          <p class="text-gray-600">
            已有账号？ 
            <a @click="router.push('/login')" class="text-blue-600 font-semibold hover:underline cursor-pointer">直接登录</a>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { UserOutlined, LockOutlined, MailOutlined, PhoneOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const loading = ref(false);

const formState = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  role: 'CANDIDATE'
});

const onFinish = async (values: any) => {
  loading.value = true;
  try {
    const payload = { ...values };
    if (!payload.phone) delete payload.phone;
    
    await axios.post('/api/auth/signup', payload);
    message.success('注册成功！请登录');
    router.push('/login');
  } catch (error: any) {
    const msg = error?.response?.data?.message || '注册失败';
    message.error({ content: msg, key: 'register-error' });
  } finally {
    loading.value = false;
  }
};
</script>
