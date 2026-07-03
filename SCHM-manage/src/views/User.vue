<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <span>用户管理</span>
      </template>
      <el-table :data="list" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column label="性别" width="60">
          <template #default="{ row }">{{ GENDER_MAP[row.gender] || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.userType === 'ADMIN' ? 'danger' : row.userType === 'DOCTOR' ? 'warning' : 'primary'">
              {{ row.userType === 'ADMIN' ? '管理员' : row.userType === 'DOCTOR' ? '医生' : '学生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1 && row.userType !== 'ADMIN'" size="small" type="warning" @click="handleToggleStatus(row, 0)">禁用</el-button>
            <el-button v-else-if="row.status === 0" size="small" type="success" @click="handleToggleStatus(row, 1)">启用</el-button>
            <span v-else style="color:#ccc">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllUsers, updateUserStatus } from '@/api/user.js'
import { GENDER_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await getAllUsers()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleToggleStatus(row, newStatus) {
  try {
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    fetchData()
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>
