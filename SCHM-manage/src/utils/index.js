import { useAuthStore } from '@/stores/auth.js'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'

export function useLogout() {
  const authStore = useAuthStore()
  const router = useRouter()
  const route = useRoute()

  const logout = () => {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      authStore.logout()
      router.push('/login')
    }).catch(() => {})
  }

  return { logout }
}

// 状态映射常量
export const APPOINTMENT_STATUS_MAP = {
  PENDING: { label: '待确认', type: 'warning' },
  CONFIRMED: { label: '已确认', type: 'success' },
  TREATED: { label: '已就诊', type: 'info' },
  CANCELLED: { label: '已取消', type: 'danger' }
}

export const TIME_SLOT_MAP = {
  MORNING: '上午',
  AFTERNOON: '下午',
  EVENING: '晚上'
}

export const NEWS_CATEGORY_MAP = {
  MENTAL_HEALTH: '心理健康',
  DIET: '饮食',
  COMMON_ILLNESS: '常见病',
  EXERCISE: '运动'
}

export const FEEDBACK_TYPE_MAP = {
  0: '功能建议',
  1: '体验问题',
  2: '其他'
}

export const GENDER_MAP = {
  0: '未知',
  1: '男',
  2: '女'
}
