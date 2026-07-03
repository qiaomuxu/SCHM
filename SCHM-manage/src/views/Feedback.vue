<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <span>意见反馈管理</span>
      </template>
      <el-table :data="list" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column label="反馈类型" width="120">
          <template #default="{ row }">{{ FEEDBACK_TYPE_MAP[row.type] || '其他' }}</template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="contact" label="联系方式" width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'info' : 'warning'">{{ row.status === 1 ? '已处理' : '待处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="handleProcess(row.id)">标记处理</el-button>
            <span v-else style="color:#999">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllFeedback, processFeedback } from '@/api/feedback.js'
import { FEEDBACK_TYPE_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await getAllFeedback()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleProcess(id) {
  try {
    await processFeedback(id)
    ElMessage.success('已标记为已处理')
    fetchData()
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>
