<template>
  <div>
    <el-card class="welcome-card">
      <h2>欢迎使用实验室预约审批系统</h2>
      <p>当前用户：{{ userStore.nickname || userStore.username }}（{{ userStore.username }}）</p>
      <div class="role-tags">
        <span class="label">我的角色：</span>
        <el-tag v-for="r in userStore.roles" :key="r" type="success" style="margin-right: 8px">{{ r }}</el-tag>
      </div>
      <div class="perm-tags">
        <span class="label">我的权限：</span>
        <el-tag v-for="p in userStore.permissions" :key="p" size="small" type="info" style="margin: 3px 6px 3px 0">{{ p }}</el-tag>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8" v-for="c in cards" :key="c.title">
        <el-card>
          <div class="stat">
            <div class="stat-icon" :style="{ background: c.color }">
              <el-icon :size="24" color="#fff"><component :is="c.icon" /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ c.value }}</div>
              <div class="stat-label">{{ c.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '../store/user'
import { getLabPage, getDevicePage, getReservationPage } from '../api'
import { School, Cpu, Calendar } from '@element-plus/icons-vue'

const userStore = useUserStore()

const labCount = ref(0)
const deviceCount = ref(0)
const reservationCount = ref(0)

const cards = computed(() => [
  { title: '实验室', value: labCount.value, color: '#409EFF', icon: School },
  { title: '设备', value: deviceCount.value, color: '#67C23A', icon: Cpu },
  { title: '我的预约', value: reservationCount.value, color: '#E6A23C', icon: Calendar }
])

onMounted(async () => {
  try {
    if (userStore.hasPermission('lab:list')) {
      const labs = await getLabPage({ page: 1, size: 100 })
      labCount.value = labs.data.total
    }
    if (userStore.hasPermission('device:list')) {
      const devices = await getDevicePage({ page: 1, size: 100 })
      deviceCount.value = devices.data.total
    }
    if (userStore.hasPermission('reservation:list')) {
      const res = await getReservationPage({ page: 1, size: 100 })
      reservationCount.value = res.data.total
    }
  } catch (e) {
    // 忽略统计加载失败
  }
})
</script>

<style scoped>
.welcome-card {
  margin-bottom: 16px;
}
.welcome-card h2 {
  margin: 0 0 12px;
  color: #333;
}
.role-tags, .perm-tags {
  margin-top: 12px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}
.label {
  color: #666;
  margin-right: 8px;
  font-size: 14px;
}
.stat {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #999;
}
</style>
