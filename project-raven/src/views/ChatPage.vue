<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { marked } from 'marked'
import Sidebar from '../components/Sidebar.vue'

// --- Types ---
interface Message {
  id: number;
  senderType: 'user' | 'agent';
  content: string;
  avatar: string;
  isStreaming?: boolean;
  isTable?: boolean;
  fullContent?: string;
}

interface Conversation {
  id: number;
  title: string;
  date: string;
  active: boolean;
}

interface DataSource {
  value: number;
  label: string;
}

interface Report {
    value: number;
    label: string;
}

interface Agent {
  id: number;
  name: string;
  description: string;
  selected?: boolean;
}

// --- Refs ---
const currentMessage = ref('')
const selectedDataSource = ref<number | ''>('')
const selectedReport = ref<number | ''>('')
const conversations = ref<Conversation[]>([])
const messages = ref<Message[]>([])
const dataSourceOptions = ref<DataSource[]>([])
const reportOptions = ref<Report[]>([])
const agentOptions = ref<Agent[]>([])
const activeConversationId = ref<number | null>(null);
const chatContainer = ref<HTMLElement | null>(null);


// --- Marked.js Setup ---
marked.setOptions({
  breaks: true,
  gfm: true,
  silent: true
})

// --- Utility Functions ---
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
    }
  });
};

const formatMessage = (content: string) => {
    return marked.parse(content);
}

// --- API Fetching ---
const fetchConversations = async () => {
  try {
    const response = await fetch('/api/conversations');
    if (!response.ok) throw new Error('Failed to fetch conversations');
    const data = await response.json();
    conversations.value = data.map((c: any) => ({ ...c, active: false }));
    if (conversations.value.length > 0) {
      await switchConversation(conversations.value[0].id);
    } else {
      newConversation();
    }
  } catch (error) {
    console.error('Error fetching conversations:', error);
    newConversation();
  }
};

const fetchMessages = async (conversationId: number) => {
  try {
    const response = await fetch(`/api/conversations/${conversationId}/messages`);
    if (!response.ok) throw new Error('Failed to fetch messages');
    const data = await response.json();
    messages.value = data.map((m: any) => ({
        id: m.id,
        senderType: m.type,
        content: m.content,
        avatar: m.avatar,
        isStreaming: false
     }));
     scrollToBottom();
  } catch (error) {
    console.error(`Error fetching messages for conversation ${conversationId}:`, error);
    messages.value = [];
  }
};

const fetchDataSourceOptions = async () => {
  try {
    const response = await fetch('/api/datasources')
    dataSourceOptions.value = (await response.json()).map((item: { id: number; name: string }) => ({
        value: item.id,
        label: item.name
    }))
  } catch(e) { console.error(e) }
}

const fetchReportOptions = async () => {
    try {
        const response = await fetch('/api/reports')
        reportOptions.value = (await response.json()).map((item: { id: number; name: string; status: string }) => ({
            value: item.id,
            label: `${item.name} - ${item.status}`
        }))
    } catch(e) { console.error(e) }
}

const fetchAgentOptions = async () => {
  try {
    const response = await fetch('/api/agents')
    agentOptions.value = await response.json()
  } catch(e) { console.error(e) }
}


// --- Conversation Management ---
const newConversation = () => {
  activeConversationId.value = null;
  messages.value = [
    {
      id: 0,
      senderType: 'agent',
      content: '你好！有什么可以帮助你的吗？选择一个数据源或报表开始分析吧。',
      avatar: 'https://lh3.googleusercontent.com/aida-public/AB6AXuA4n3DwFF_4CNdc8KTvA2uXnmTH-I7iEupK77SfzgVWYK6v-FjOSOhvjwEkGvqMN9B8r86A1Q-LF4YtROUFNBbWTtvCpBGN2DK3zy14M-iXKd9ou5NrsnOhjL8Qb6vSU3xNnmEfM5aRUyanRT44g-zl-AZjh8JUr9SsXWIYmXzPWm4KKzmR6Y8bagxnBuOGpO5-P2ub-KovZJqiPTtEUwfZm2mrz1tbfHs3Tg_gOYKxa2G35mcmStmYpeQjsIUKyDo9LryrblyB1-07'
    }
  ];
  if (conversations.value.length > 0) {
      conversations.value.forEach(conv => conv.active = false);
  }
  scrollToBottom();
}

const switchConversation = async (id: number) => {
  if (activeConversationId.value === id) return;
  activeConversationId.value = id;
  conversations.value.forEach(conv => {
    conv.active = conv.id === id
  })
  await fetchMessages(id);
}

// --- Message Handling ---
const sendMessage = async () => {
  if (!currentMessage.value.trim()) return

  let conversationId = activeConversationId.value;
  const isNewConversation = conversationId === null;

  const userMessage: Message = {
    id: Date.now(),
    senderType: 'user',
    content: currentMessage.value,
    avatar: 'https://lh3.googleusercontent.com/aida-public/AB6AXuDVUBlNg0ACI3inGKAOmj4WWYKHk5t7mFjgzcf0dHCWQqXjV8WGh4n8OUWp7k-qmDg_9hQYkAnPoBQNPlwY62pZ0-x0A9A_YxLKSOnVTVk4H03HrMDQ6S-Zo-i5tq7K3iMc8amMCGAn6XqOrZPHagqRVgmEQFswCtccKdsIVK6A0rQ137HDvnUo20YIbADYiXphdg0BBQoCV58Fnw5ZC_v9lJW5loaqlsWa61j2MNoulSsFivZPxKMQbU9c3sIKl5XpWRGiTqasBz8D'
  };
  
  // 如果是新会话，清除欢迎语
  if(isNewConversation) {
    messages.value = [];
  }
  messages.value.push(userMessage);
  scrollToBottom();

  const messageToSend = currentMessage.value;
  currentMessage.value = '';

  if (isNewConversation) {
    try {
      const response = await fetch('/api/conversations', { method: 'POST' });
      if (!response.ok) throw new Error('Failed to create conversation');
      const newConvData = await response.json();
      conversationId = newConvData.id;
      activeConversationId.value = newConvData.id;

      const newConvForList: Conversation = { ...newConvData, active: true };
      newConvForList.title = messageToSend.substring(0, 30) + (messageToSend.length > 30 ? '...' : '');
      
      conversations.value.forEach(c => c.active = false);
      conversations.value.unshift(newConvForList);

    } catch (error) {
      console.error('Error creating conversation:', error);
      messages.value.push({ id: Date.now(), senderType: 'agent', content: '创建新会话失败，请重试。', avatar: ''});
      scrollToBottom();
      return;
    }
  }


  const agentMessagePlaceholder: Message = {
    id: Date.now() + 1,
    senderType: 'agent',
    content: '思考中...',
    avatar: 'https://lh3.googleusercontent.com/aida-public/AB6AXuA4n3DwFF_4CNdc8KTvA2uXnmTH-I7iEupK77SfzgVWYK6v-FjOSOhvjwEkGvqMN9B8r86A1Q-LF4YtROUFNBbWTtvCpBGN2DK3zy14M-iXKd9ou5NrsnOhjL8Qb6vSU3xNnmEfM5aRUyanRT44g-zl-AZjh8JUr9SsXWIYmXzPWm4KKzmR6Y8bagxnBuOGpO5-P2ub-KovZJqiPTtEUwfZm2mrz1tbfHs3Tg_gOYKxa2G35mcmStmYpeQjsIUKyDo9LryrblyB1-07',
    isStreaming: true,
  };
  messages.value.push(agentMessagePlaceholder);
  scrollToBottom();
  const messageIndex = messages.value.length - 1;

  try {
    const response = await fetch(`/api/conversations/${conversationId}/messages`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ 
        content: messageToSend,
        dataSourceId: selectedDataSource.value || null,
        reportId: selectedReport.value || null
      })
    });

    if (!response.ok) throw new Error('Network response was not ok');

    const agentResponse = await response.json();
    messages.value[messageIndex] = {
        id: agentResponse.id,
        senderType: agentResponse.type,
        content: agentResponse.content,
        avatar: agentResponse.avatar,
        isStreaming: false,
    };
    scrollToBottom();
    
  } catch (error) {
    console.error('Error sending message:', error);
    messages.value[messageIndex].content = '抱歉，与AI通信时出现错误。';
    messages.value[messageIndex].isStreaming = false;
    scrollToBottom();
  }
}

// --- Lifecycle Hooks ---
onMounted(() => {
  fetchConversations();
  fetchDataSourceOptions();
  fetchReportOptions();
  fetchAgentOptions();
});

</script>

<template>
  <div class="flex h-screen bg-gray-100 dark:bg-gray-900 font-sans">
    <Sidebar />

    <!-- 左侧会话列表 -->
    <div class="w-80 bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700 flex flex-col">
      <div class="p-4 border-b border-gray-200 dark:border-gray-700">
        <button @click="newConversation" class="w-full bg-blue-500 hover:bg-blue-600 text-white font-bold py-2 px-4 rounded-lg flex items-center justify-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
          新建聊天
        </button>
      </div>
      <div class="flex-1 overflow-y-auto">
        <div v-for="conversation in conversations" :key="conversation.id"
             @click="switchConversation(conversation.id)"
             :class="['p-4 m-2 rounded-lg cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-700', { 'bg-blue-100 dark:bg-blue-900/50': conversation.active }]">
          <h3 class="font-semibold text-gray-800 dark:text-gray-200 truncate text-sm">{{ conversation.title }}</h3>
          <p class="text-xs text-gray-500 dark:text-gray-400 mt-1">{{ new Date(conversation.date).toLocaleString() }}</p>
        </div>
      </div>
    </div>

    <!-- 主聊天窗口 -->
    <div class="flex-1 flex flex-col bg-gray-50 dark:bg-gray-900">
      <main ref="chatContainer" class="flex-1 p-6 space-y-6 overflow-y-auto">
        <div v-for="message in messages" :key="message.id" class="flex items-start gap-4">
          <img :src="message.avatar" alt="avatar" class="w-8 h-8 rounded-full">
          <div class="flex-1">
            <p class="font-semibold text-sm dark:text-white" :class="message.senderType === 'user' ? 'text-blue-600' : 'text-green-600'">
              {{ message.senderType === 'user' ? '你' : '智能助手' }}
            </p>
            <div class="prose prose-sm max-w-none dark:prose-invert" v-html="formatMessage(message.content)"></div>
             <div v-if="message.isStreaming" class="text-gray-400 text-sm">思考中...</div>
          </div>
        </div>
      </main>
      
      <!-- 输入区域 -->
       <div class="border-t border-gray-200 dark:border-gray-700 p-4 bg-white dark:bg-gray-800">
        <div class="flex items-center gap-4">
            <textarea
              v-model="currentMessage"
              @keydown.enter.exact.prevent="sendMessage"
              class="w-full p-2 border border-gray-300 rounded-lg resize-none dark:bg-gray-700 dark:border-gray-600 dark:text-white"
              placeholder="输入消息..."
              rows="1"
            ></textarea>
            <button @click="sendMessage" class="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600">发送</button>
        </div>
        <div class="flex gap-4 mt-2">
             <select
               v-model="selectedDataSource"
               class="flex-1 p-2 border border-gray-300 rounded-lg text-sm dark:bg-gray-700 dark:border-gray-600 dark:text-white"
             >
               <option value="">选择数据源 (可选)</option>
               <option v-for="option in dataSourceOptions" :key="option.value" :value="option.value">{{ option.label }}</option>
             </select>
             <select
               v-model="selectedReport"
               class="flex-1 p-2 border border-gray-300 rounded-lg text-sm dark:bg-gray-700 dark:border-gray-600 dark:text-white"
             >
               <option value="">选择报表 (可选)</option>
               <option v-for="option in reportOptions" :key="option.value" :value="option.value">{{ option.label }}</option>
             </select>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.prose table {
    width: 100%;
}
.prose th {
    background-color: #f3f4f6;
}
.prose th, .prose td {
    border: 1px solid #e5e7eb;
    padding: 0.5rem 1rem;
}
</style>
