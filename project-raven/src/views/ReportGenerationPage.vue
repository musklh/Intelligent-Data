<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

type ReportTask = {
  id: number;
  name: string;
  dataSource: string;
  status: string;
  content: string | null;
  duration: string;
  created: string;
};

const router = useRouter();
const reportTasks = ref<ReportTask[]>([]);
const isLoading = ref(true);

const fetchReports = async () => {
  isLoading.value = true;
  try {
    const response = await fetch('/api/reports');
    if (!response.ok) throw new Error('Failed to fetch reports.');
    reportTasks.value = await response.json();
  } catch (error) {
    console.error(error);
    // 可在此处添加用户友好的错误提示
  } finally {
    isLoading.value = false;
  }
};

onMounted(fetchReports);

const refreshReport = async (id: number) => {
  const task = reportTasks.value.find(t => t.id === id);
  if (task) {
    task.status = 'Processing';
  }

  try {
    const response = await fetch(`/api/reports/${id}/refresh`, { method: 'POST' });
    if (!response.ok) throw new Error('Failed to start refresh.');
    
    // 等待一段时间后刷新列表以获取最新状态
    setTimeout(() => {
      fetchReports();
    }, 4000); // 假设AI分析需要一些时间

  } catch (error) {
    console.error('Failed to refresh report:', error);
    if (task) {
      task.status = 'Failed'; // 更新UI以反映失败状态
    }
  }
};

const goBack = () => {
  router.back();
};

const getStatusClass = (status: string) => {
  switch (status) {
    case 'Completed': return 'bg-green-100 text-green-800';
    case 'Processing': return 'bg-blue-100 text-blue-800 animate-pulse';
    case 'Pending': return 'bg-yellow-100 text-yellow-800';
    case 'Failed': return 'bg-red-100 text-red-800';
    default: return 'bg-gray-100 text-gray-800';
  }
};
</script>

<template>
  <div class="report-page bg-[var(--secondary-color)] min-h-screen">
    <div class="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8">
      
      <header class="flex items-center justify-between mb-8">
        <div class="flex items-center gap-4">
          <button @click="goBack" class="text-[var(--text-secondary)] hover:text-[var(--text-primary)] transition-colors">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path></svg>
          </button>
          <h1 class="text-3xl font-bold text-[var(--text-primary)]">Report Tasks</h1>
        </div>
        <!-- 新建报告按钮将在此处添加 -->
      </header>

      <main>
        <div class="bg-white shadow-sm rounded-lg border border-[var(--border-color)] overflow-hidden">
          <div class="overflow-x-auto">
            <table class="min-w-full divide-y divide-[var(--border-color)]">
              <thead class="bg-slate-50">
                <tr>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-[var(--text-secondary)] uppercase tracking-wider">Report Name</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-[var(--text-secondary)] uppercase tracking-wider">Data Source</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-[var(--text-secondary)] uppercase tracking-wider">Status</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-[var(--text-secondary)] uppercase tracking-wider">Created</th>
                  <th scope="col" class="px-6 py-3 text-right text-xs font-medium text-[var(--text-secondary)] uppercase tracking-wider">Actions</th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-[var(--border-color)]">
                <tr v-if="isLoading">
                  <td colspan="5" class="text-center py-10 text-[var(--text-secondary)]">Loading reports...</td>
                </tr>
                <tr v-else-if="reportTasks.length === 0">
                    <td colspan="5" class="text-center py-10 text-[var(--text-secondary)]">No report tasks found.</td>
                </tr>
                <tr v-for="task in reportTasks" :key="task.id" class="hover:bg-gray-50">
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-[var(--text-primary)]">{{ task.name }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-[var(--text-secondary)]">{{ task.dataSource }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm">
                    <span :class="['px-2 inline-flex text-xs leading-5 font-semibold rounded-full', getStatusClass(task.status)]">
                      {{ task.status }}
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-[var(--text-secondary)]">{{ new Date(task.created).toLocaleString() }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                    <button @click="refreshReport(task.id)" :disabled="task.status === 'Processing'" class="text-indigo-600 hover:text-indigo-900 disabled:opacity-50 disabled:cursor-not-allowed">
                      Refresh
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </main>

    </div>
  </div>
</template>

<style>
.report-page {
  --primary-color: #dce8f3;
  --secondary-color: #f1f2f4;
  --text-primary: #121416;
  --text-secondary: #6a7681;
  --border-color: #dde1e3;
}
</style> 