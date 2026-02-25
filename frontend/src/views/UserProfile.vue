<template>
  <div class="max-w-3xl mx-auto space-y-4">
    <a-card class="shadow-sm rounded-lg" :bordered="false">
      <template #title>
        <span class="text-lg font-bold">个人信息</span>
      </template>
      
      <a-form :model="formState" layout="vertical" @finish="onFinish" class="max-w-lg mx-auto py-4">
          <div class="flex justify-center mb-6">
             <a-form-item name="avatar" class="mb-0">
                 <a-upload
                    name="file"
                    list-type="picture-card"
                    class="avatar-uploader"
                    :show-upload-list="false"
                    :customRequest="customUpload"
                    :before-upload="beforeUpload"
                >
                    <div v-if="formState.avatar" class="w-full h-full rounded overflow-hidden relative group">
                        <img :src="formState.avatar" alt="avatar" class="w-full h-full object-cover" />
                        <div class="absolute inset-0 bg-black/50 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                            <span class="text-white">更换头像</span>
                        </div>
                    </div>
                    <div v-else>
                        <plus-outlined v-if="!uploading" />
                        <loading-outlined v-else />
                        <div class="ant-upload-text">上传</div>
                    </div>
                </a-upload>
            </a-form-item>
          </div>

          <a-row :gutter="16">
              <a-col :span="12">
                <a-form-item label="用户名">
                    <a-input v-model:value="formState.username" disabled>
                        <template #prefix><UserOutlined class="text-gray-400" /></template>
                    </a-input>
                </a-form-item>
              </a-col>
              <a-col :span="12">
                <a-form-item label="角色">
                    <div class="ant-input ant-input-disabled flex items-center bg-gray-50">
                        <a-tag color="blue" class="m-0">{{ formState.role }}</a-tag>
                    </div>
                </a-form-item>
              </a-col>
          </a-row>

          <a-form-item label="邮箱" name="email" :rules="[{ required: true, type: 'email', message: '请输入有效的邮箱地址' }]">
              <a-input v-model:value="formState.email">
                  <template #prefix><MailOutlined class="text-gray-400" /></template>
              </a-input>
          </a-form-item>

          <a-form-item label="手机号" name="phone">
              <a-input v-model:value="formState.phone">
                  <template #prefix><PhoneOutlined class="text-gray-400" /></template>
              </a-input>
          </a-form-item>

          <a-form-item class="mt-8">
              <a-button type="primary" html-type="submit" :loading="loading" block size="large">保存修改</a-button>
          </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import axios from 'axios';
import { message } from 'ant-design-vue';
import { PlusOutlined, LoadingOutlined, UserOutlined, MailOutlined, PhoneOutlined } from '@ant-design/icons-vue';

const loading = ref(false);
const uploading = ref(false);
const userId = ref<number>(0);

const formState = reactive({
    username: '',
    email: '',
    phone: '',
    role: '',
    avatar: ''
});

const beforeUpload = (file: any) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  if (!isJpgOrPng) {
    message.error('只能上传 JPG/PNG 格式的图片!');
  }
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isLt2M) {
    message.error('图片大小不能超过 2MB!');
  }
  return isJpgOrPng && isLt2M;
};

const customUpload = async (options: any) => {
    const { file, onSuccess, onError } = options;
    const formData = new FormData();
    formData.append('file', file);
    uploading.value = true;
    
    try {
        const res = await axios.post('/api/files/upload', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
        formState.avatar = res.data; 
        onSuccess(res.data, file);
        message.success('头像上传成功');
    } catch (err) {
        onError(err);
        message.error('上传失败');
    } finally {
        uploading.value = false;
    }
};

onMounted(async () => {
    const userStr = localStorage.getItem('user');
    if (userStr) {
        const user = JSON.parse(userStr);
        userId.value = user.id;
        // Fetch fresh data
        try {
            const res = await axios.get(`/api/users/${user.id}`);
            Object.assign(formState, res.data);
        } catch (e) {
            message.error('加载个人信息失败');
        }
    }
});

const onFinish = async () => {
    loading.value = true;
    try {
        await axios.put(`/api/users/${userId.value}`, formState);
        message.success('个人信息更新成功');
        
        // Update local storage and notify other components
        const storedUserStr = localStorage.getItem('user');
        if (storedUserStr) {
            const storedUser = JSON.parse(storedUserStr);
            // Merge updates
            const updatedUser = { ...storedUser, ...formState };
            localStorage.setItem('user', JSON.stringify(updatedUser));
            
            // Dispatch event for Dashboard to pick up
            window.dispatchEvent(new CustomEvent('user-updated', { detail: updatedUser }));
        }
    } catch (e) {
        message.error('更新失败');
    } finally {
        loading.value = false;
    }
};
</script>
