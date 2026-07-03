<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>健康资讯管理</span>
          <el-button type="primary" size="small" @click="openDialog()">新增资讯</el-button>
        </div>
      </template>
      <div class="batch-bar" v-if="selectedIds.length > 0">
        <span>已选中 <b>{{ selectedIds.length }}</b> 项</span>
        <el-button size="small" type="danger" plain @click="handleBatchDelete">批量删除</el-button>
        <el-button size="small" @click="selectedIds = []">取消选择</el-button>
      </div>
      <el-table ref="tableRef" :data="list" stripe v-loading="loading" style="width: 100%" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">{{ NEWS_CATEGORY_MAP[row.category] || row.category }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '已发布' : '未发布' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.status === 1" size="small" type="warning" @click="handleTogglePublish(row, 0)">下架</el-button>
            <el-button v-else size="small" type="success" @click="handleTogglePublish(row, 1)">发布</el-button>
            <el-popconfirm title="确定删除此资讯吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资讯标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类" style="width: 100%">
            <el-option v-for="(label, value) in NEWS_CATEGORY_MAP" :key="value" :label="label" :value="value" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图" prop="cover">
          <div class="upload-wrapper">
            <el-upload
              class="cover-uploader"
              :action="uploadAction"
              :headers="uploadHeaders"
              :show-file-list="false"
              drag
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="form.cover" :src="form.cover" class="cover-preview" />
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon" :size="40"><Plus /></el-icon>
                <div class="upload-text">
                  <span>拖拽图片到此处</span>
                  <span>或 <em>点击上传</em></span>
                </div>
                <div class="upload-hint">支持 JPG/PNG/WebP，不超过 10MB</div>
              </div>
            </el-upload>
            <el-button v-if="form.cover" size="small" type="danger" plain @click="form.cover = ''">清除图片</el-button>
          </div>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入资讯内容" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="未发布" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getAllNews, createNews, updateNews, deleteNews, publishNews, unpublishNews, batchDeleteNews } from '@/api/news.js'
import { NEWS_CATEGORY_MAP } from '@/utils/index.js'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = ref({ title: '', category: '', cover: '', content: '', status: 0 })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const dialogTitle = ref('新增资讯')

const token = localStorage.getItem('admin_token') || ''
const uploadAction = `${window.location.protocol}//${window.location.host}/api/upload/image`
const uploadHeaders = { Authorization: `Bearer ${token}` }

function handleUploadSuccess(response) {
  if (response.code === 200) {
    form.value.cover = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function handleUploadError() {
  ElMessage.error('图片上传失败，请重试')
}

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getAllNews()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  isEdit.value = !!row
  dialogTitle.value = row ? '编辑资讯' : '新增资讯'
  if (row) {
    form.value = { ...row }
  }
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
  form.value = { title: '', category: '', cover: '', content: '', status: 0 }
  isEdit.value = false
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateNews(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createNews(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    saving.value = false
  }
}

async function handleTogglePublish(row, newStatus) {
  try {
    if (newStatus === 1) {
      await publishNews(row.id)
      ElMessage.success('已发布')
    } else {
      await unpublishNews(row.id)
      ElMessage.success('已下架')
    }
    fetchData()
  } catch (e) { /* ignore */ }
}

async function handleDelete(id) {
  await deleteNews(id)
  ElMessage.success('删除成功')
  fetchData()
}

const selectedIds = ref([])
const tableRef = ref(null)

function onSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  await batchDeleteNews(selectedIds.value)
  ElMessage.success(`成功删除 ${selectedIds.value.length} 条资讯`)
  selectedIds.value = []
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.upload-wrapper { width: 100%; }
.cover-uploader { width: 100%; }
.cover-uploader :deep(.el-upload-dragger) {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  background: #fafafa;
  transition: all 0.3s;
}
.cover-uploader :deep(.el-upload-dragger:hover) {
  border-color: #667eea;
  background: #f0f2ff;
}
.cover-uploader :deep(.el-upload-dragger.is-dragover) {
  border-color: #667eea;
  background: #e8ecff;
}
.cover-preview {
  max-width: 100%;
  max-height: 180px;
  object-fit: contain;
  border-radius: 6px;
}
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}
.upload-icon { color: #c0c4cc; }
.upload-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #606266;
}
.upload-text em {
  font-style: normal;
  color: #667eea;
  font-weight: 500;
}
.upload-hint {
  font-size: 12px;
  color: #bbb;
  margin-top: 4px;
}
.batch-bar { display: flex; align-items: center; gap: 12px; padding: 10px 16px; background: #f0f2ff; border-radius: 8px; margin-bottom: 12px; font-size: 14px; color: #333; }
.batch-bar b { color: #f56c6c; }
</style>
