<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-100">
    <a-spin tip="正在加入面试..." />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';
import { message } from 'ant-design-vue';

const route = useRoute();
const router = useRouter();
const code = route.params.code;

onMounted(async () => {
    try {
        const res = await axios.get(`/api/interviews/invite/${code}`);
        const interview = res.data;
        message.success('邀请码有效，正在进入...');
        // In real app, might need to login/register first if not logged in
        // For now, redirect to room
        router.push(`/room/${interview.id}`);
    } catch (e: any) {
        message.error(e.response?.data?.message || '邀请码无效或已过期');
        router.push('/login');
    }
});
</script>
