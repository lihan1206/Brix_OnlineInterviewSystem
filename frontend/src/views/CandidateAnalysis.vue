<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">候选人分析报告</h2>
    
    <div v-if="loading" class="text-center py-10">
      <a-spin size="large" />
    </div>

    <div v-else>
      <!-- Summary Cards -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <a-card>
          <a-statistic title="候选人总数" :value="summary.totalCandidates" />
        </a-card>
        <a-card>
          <a-statistic title="平均通过率" :value="summary.avgPassRate" suffix="%" />
        </a-card>
        <a-card>
          <a-statistic title="平均分数" :value="summary.avgScore" />
        </a-card>
      </div>

      <!-- Charts -->
      <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
        <a-card title="分数分布">
          <div class="h-64">
             <v-chart :option="scoreOption" autoresize />
          </div>
        </a-card>
        <a-card title="通过率 vs 面试场次">
          <div class="h-64">
             <v-chart :option="scatterOption" autoresize />
          </div>
        </a-card>
      </div>

      <!-- Detail Table -->
      <div class="mb-8">
        <h3 class="text-lg font-bold mb-4">候选人详细数据</h3>
        <a-table :columns="columns" :data-source="candidates" rowKey="id">
            <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'passRate'">
                    <span>{{ record.passRate }}%</span>
                </template>
                <template v-if="column.key === 'avgScore'">
                    <span :class="{'text-green-600 font-bold': record.avgScore >= 60, 'text-red-500': record.avgScore < 60}">
                        {{ record.avgScore }}
                    </span>
                </template>
            </template>
        </a-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import axios from 'axios';

const loading = ref(true);
const candidates = ref<any[]>([]);

const summary = ref({
  totalCandidates: 0,
  avgPassRate: 0,
  avgScore: 0
});

const columns = [
    { title: '候选人', dataIndex: 'username', key: 'username' },
    { title: '邮箱', dataIndex: 'email', key: 'email' },
    { title: '面试场次', dataIndex: 'totalInterviews', key: 'totalInterviews', sorter: (a:any, b:any) => a.totalInterviews - b.totalInterviews },
    { title: '完成场次', dataIndex: 'completedInterviews', key: 'completedInterviews' },
    { title: '平均分', dataIndex: 'avgScore', key: 'avgScore', sorter: (a:any, b:any) => a.avgScoreNum - b.avgScoreNum },
    { title: '通过率', dataIndex: 'passRate', key: 'passRate', sorter: (a:any, b:any) => parseFloat(a.passRate) - parseFloat(b.passRate) },
    { title: '最新反馈', dataIndex: 'latestFeedback', key: 'latestFeedback', ellipsis: true }
];

// Chart Options
const scoreOption = ref({});
const scatterOption = ref({});

onMounted(async () => {
    try {
        const res = await axios.get('/api/stats/candidates');
        candidates.value = res.data;
        calculateStats(res.data);
    } catch (e) {
        console.error(e);
    } finally {
        loading.value = false;
    }
});

const calculateStats = (data: any[]) => {
    summary.value.totalCandidates = data.length;
    if (data.length > 0) {
        const totalPassRate = data.reduce((sum, c) => sum + parseFloat(c.passRate), 0);
        summary.value.avgPassRate = parseFloat((totalPassRate / data.length).toFixed(1));
        
        const totalScore = data.reduce((sum, c) => sum + (c.avgScoreNum || 0), 0);
        summary.value.avgScore = parseFloat((totalScore / data.length).toFixed(1));
    }

    // Score Distribution (0-60, 60-70, 70-80, 80-90, 90-100)
    const scoreRanges = ['0-60', '60-70', '70-80', '80-90', '90-100'];
    const scoreCounts = [0, 0, 0, 0, 0];
    
    data.forEach(c => {
        const score = c.avgScoreNum || 0;
        if (score < 60) scoreCounts[0]++;
        else if (score < 70) scoreCounts[1]++;
        else if (score < 80) scoreCounts[2]++;
        else if (score < 90) scoreCounts[3]++;
        else scoreCounts[4]++;
    });

    scoreOption.value = {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: scoreRanges, name: '分数段' },
        yAxis: { type: 'value', name: '人数' },
        series: [{ data: scoreCounts, type: 'bar', color: '#1890ff' }]
    };

    // Scatter: Interview Count vs Pass Rate
    // [ [count, passRate], ... ]
    const scatterData = data.map(c => [c.totalInterviews, parseFloat(c.passRate), c.username]);
    
    scatterOption.value = {
        tooltip: {
            formatter: (params: any) => {
                return `${params.data[2]}<br/>场次: ${params.data[0]}<br/>通过率: ${params.data[1]}%`;
            }
        },
        xAxis: { type: 'value', name: '面试场次', minInterval: 1 },
        yAxis: { type: 'value', name: '通过率(%)', max: 100 },
        series: [{
            symbolSize: 10,
            data: scatterData,
            type: 'scatter',
            color: '#52c41a'
        }]
    };
};
</script>
