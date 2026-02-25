<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-gray-800">工作台概览</h2>
      <span class="text-gray-500 text-sm">{{ new Date().toLocaleDateString() }}</span>
    </div>
    
    <!-- Admin Stats -->
    <div v-if="isAdmin">
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4 mb-6">
         <a-card hoverable class="shadow-sm border-0 bg-blue-50">
           <a-statistic title="总面试数" :value="stats.totalInterviews" value-class="text-blue-600">
             <template #prefix><ProjectOutlined /></template>
           </a-statistic>
         </a-card>
         <a-card hoverable class="shadow-sm border-0 bg-green-50">
           <a-statistic title="完成数" :value="stats.completedInterviews" value-class="text-green-600">
             <template #prefix><CheckCircleOutlined /></template>
           </a-statistic>
         </a-card>
         <a-card hoverable class="shadow-sm border-0 bg-indigo-50">
           <a-statistic title="通过率" :value="stats.passRate" :precision="1" suffix="%" value-class="text-indigo-600">
             <template #prefix><RiseOutlined /></template>
           </a-statistic>
         </a-card>
         <a-card hoverable class="shadow-sm border-0 bg-orange-50">
           <a-statistic title="平均时长" :value="stats.avgDuration" suffix="分" value-class="text-orange-600">
             <template #prefix><ClockCircleOutlined /></template>
           </a-statistic>
         </a-card>
         <a-card hoverable class="shadow-sm border-0 bg-purple-50">
           <a-statistic title="总用户" :value="stats.totalUsers" value-class="text-purple-600">
             <template #prefix><TeamOutlined /></template>
           </a-statistic>
         </a-card>
      </div>

      <!-- Charts -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
        <a-card title="近7天面试趋势" class="col-span-1 lg:col-span-2 shadow-sm rounded-lg" :headStyle="{ borderBottom: '1px solid #f0f0f0' }">
            <div class="h-80 w-full">
                <v-chart :option="trendOption" autoresize />
            </div>
        </a-card>
        
        <div class="col-span-1 flex flex-col gap-6">
           <a-card title="面试状态分布" class="shadow-sm rounded-lg flex-1">
               <div class="h-64 w-full">
                   <v-chart :option="statusOption" autoresize />
               </div>
           </a-card>
        </div>
      </div>
      
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <a-card title="面试形式分布" class="shadow-sm rounded-lg">
            <div class="h-64 w-full">
                <v-chart :option="typeOption" autoresize />
            </div>
        </a-card>
        
        <!-- Recent Activity -->
        <a-card title="系统动态" class="shadow-sm rounded-lg">
            <a-list :data-source="recentLogs" size="small" :loading="loadingLogs" item-layout="horizontal">
                <template #renderItem="{ item }">
                    <a-list-item>
                        <a-list-item-meta>
                            <template #title>
                                <span class="font-medium text-gray-800">{{ item.username }}</span> 
                                <span class="text-gray-500 text-xs ml-2">{{ item.operation }}</span>
                            </template>
                            <template #avatar>
                                <a-avatar size="small" class="bg-blue-100 text-blue-600">{{ item.username?.charAt(0).toUpperCase() }}</a-avatar>
                            </template>
                            <template #description>
                                <span class="text-xs text-gray-400">{{ item.createTime }}</span>
                            </template>
                        </a-list-item-meta>
                    </a-list-item>
                </template>
            </a-list>
        </a-card>

        <!-- Quick Actions (Admin) -->
        <a-card title="快捷操作" class="shadow-sm rounded-lg">
            <div class="grid grid-cols-2 gap-4">
                <a-button type="primary" class="h-auto py-3 flex flex-col items-center justify-center gap-1" @click="router.push('/interviews/create')">
                    <PlusCircleOutlined class="text-lg" />
                    <span>发起面试</span>
                </a-button>
                <a-button class="h-auto py-3 flex flex-col items-center justify-center gap-1" @click="router.push('/interviews')">
                    <CalendarOutlined class="text-lg" />
                    <span>查看日程</span>
                </a-button>
                <a-button class="h-auto py-3 flex flex-col items-center justify-center gap-1" @click="router.push('/questions')">
                    <ReadOutlined class="text-lg" />
                    <span>管理题库</span>
                </a-button>
                <a-button class="h-auto py-3 flex flex-col items-center justify-center gap-1" @click="router.push('/users')">
                    <TeamOutlined class="text-lg" />
                    <span>用户管理</span>
                </a-button>
            </div>
        </a-card>
      </div>
    </div>

    <!-- User Dashboard -->
    <div v-else class="space-y-8">
       <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <a-card hoverable class="shadow-sm border-0 bg-blue-50">
             <a-statistic title="今日面试" :value="stats.todayInterviews || 0" suffix="场" value-class="text-blue-600">
               <template #prefix><CalendarOutlined /></template>
             </a-statistic>
          </a-card>
          <a-card hoverable class="shadow-sm border-0 bg-orange-50">
             <a-statistic title="待办事项" :value="stats.pendingInterviews || 0" value-class="text-orange-600">
               <template #prefix><ScheduleOutlined /></template>
             </a-statistic>
          </a-card>
          <a-card hoverable class="shadow-sm border-0 bg-purple-50">
             <a-statistic title="系统消息" :value="stats.systemMessages || 0" value-class="text-purple-600">
               <template #prefix><BellOutlined /></template>
             </a-statistic>
          </a-card>
       </div>
       
       <a-card title="快捷操作" class="shadow-sm">
         <div class="flex gap-4">
           <a-button type="primary" size="large" @click="router.push('/interviews/create')" v-if="isInterviewer">
              <template #icon><PlusCircleOutlined /></template>
              发起面试
           </a-button>
           <a-button size="large" @click="router.push('/interviews')">
              <template #icon><CalendarOutlined /></template>
              查看我的面试日程
           </a-button>
         </div>
       </a-card>
       
       <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <a-card title="我的近期面试" class="shadow-sm">
             <a-empty description="暂无近期面试" />
          </a-card>
          <a-card title="消息通知" class="shadow-sm">
             <a-empty description="暂无新消息" />
          </a-card>
       </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { 
    ProjectOutlined, 
    CheckCircleOutlined, 
    RiseOutlined, 
    ClockCircleOutlined, 
    TeamOutlined,
    PlusCircleOutlined,
    CalendarOutlined,
    ReadOutlined,
    ScheduleOutlined,
    BellOutlined
} from '@ant-design/icons-vue';

const router = useRouter();
const user = ref<any>({});
const isInterviewer = computed(() => user.value.roles?.includes('ROLE_INTERVIEWER') || user.value.role === 'INTERVIEWER');
const isAdmin = computed(() => user.value.roles?.includes('ROLE_ADMIN') || user.value.role === 'ADMIN');
const stats = ref<any>({ totalInterviews: 0, completedInterviews: 0, passRate: 0, totalUsers: 0, avgDuration: 0 });

const trendOption = ref({});
const statusOption = ref({});
const typeOption = ref({});

const recentLogs = ref([]);
const loadingLogs = ref(false);

onMounted(async () => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
        try {
            user.value = JSON.parse(storedUser);
            console.log('Dashboard loaded user:', user.value);
        } catch (e) {
            console.error('Failed to parse user data:', e);
        }
    }

    if (isAdmin.value) {
        try {
            const res = await axios.get('/api/stats/dashboard');
            stats.value = res.data;
            
            // Fetch recent logs
            loadingLogs.value = true;
            axios.get('/api/logs/recent').then(res => {
                recentLogs.value = res.data;
            }).finally(() => {
                loadingLogs.value = false;
            });
            
            // Process Trend
            const trendData = res.data.interviewTrend || {};
            trendOption.value = {
                tooltip: { trigger: 'axis' },
                grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
                xAxis: { type: 'category', data: Object.keys(trendData) },
                yAxis: { type: 'value' },
                series: [{ 
                    data: Object.values(trendData), 
                    type: 'line', 
                    smooth: true, 
                    color: '#1890ff',
                    areaStyle: {
                        color: {
                            type: 'linear',
                            x: 0, y: 0, x2: 0, y2: 1,
                            colorStops: [{ offset: 0, color: 'rgba(24,144,255,0.3)' }, { offset: 1, color: 'rgba(24,144,255,0)' }]
                        }
                    }
                }]
            };

            const statusData = res.data.statusDistribution || {};
            const statusMap: Record<string, string> = {
                'SCHEDULED': '未开始',
                'ONGOING': '进行中',
                'COMPLETED': '已结束',
                'CANCELED': '已取消'
            };
            const statusKeys = Object.keys(statusData);
            const translatedStatus = statusKeys.map(k => statusMap[k] || k);
            statusOption.value = {
                tooltip: { trigger: 'item' },
                legend: { bottom: '0%', data: translatedStatus },
                series: [{
                    type: 'pie',
                    radius: ['40%', '70%'],
                    center: ['50%', '45%'],
                    itemStyle: {
                        borderRadius: 10,
                        borderColor: '#fff',
                        borderWidth: 2
                    },
                    data: statusKeys.map(k => ({ name: statusMap[k] || k, value: statusData[k] }))
                }]
            };

            // Process Type
            const typeData = res.data.typeDistribution || {};
            const typeMap: Record<string, string> = {
                'QA': '问答面试',
                'CODING': '编程面试',
                'VIDEO': '视频面试', // Legacy support
                'VOICE': '语音面试'
            };
            
            const typeKeys = Object.keys(typeData);
            const translatedKeys = typeKeys.map(k => typeMap[k] || k);
            
            typeOption.value = {
                tooltip: { trigger: 'axis' },
                grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
                xAxis: { type: 'category', data: translatedKeys },
                yAxis: { type: 'value' },
                series: [{ 
                    data: Object.values(typeData), 
                    type: 'bar', 
                    color: '#52c41a',
                    barWidth: '40%',
                    itemStyle: { borderRadius: [4, 4, 0, 0] }
                }]
            };

        } catch (e) {
            console.error(e);
        }
    } else {
        // Fetch user specific stats
        try {
            const res = await axios.get('/api/stats/mine');
            stats.value = res.data;
        } catch (e) {
            console.error("Failed to fetch user stats", e);
        }
    }
});
</script>
