<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">实验室预约系统</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>主页</span>
        </el-menu-item>

        <el-menu-item v-if="userStore.hasPermission('reservation:list')" index="/reservations">
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </el-menu-item>

        <el-menu-item v-if="userStore.hasPermission('lab:list')" index="/labs">
          <el-icon><School /></el-icon>
          <span>实验室管理</span>
        </el-menu-item>

        <el-menu-item v-if="userStore.hasPermission('device:list')" index="/devices">
          <el-icon><Cpu /></el-icon>
          <span>设备管理</span>
        </el-menu-item>

        <el-sub-menu v-if="userStore.hasPermission('user:list') || userStore.hasPermission('role:list')" index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item v-if="userStore.hasPermission('user:list')" index="/users">用户管理</el-menu-item>
          <el-menu-item v-if="userStore.hasPermission('role:list')" index="/roles">角色管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title || '' }}</div>
        <div class="header-right">
          <el-tag v-for="r in userStore.roles" :key="r" size="small" style="margin-right: 6px">{{ r }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              {{ userStore.nickname || userStore.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  // 刷新当前用户权限（保证权限实时生效）
  try {
    await userStore.fetchMe()
  } catch (e) {
    // 忽略
  }
})

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: #304156;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background: #2b3648;
}
.aside :deep(.el-menu) {
  border-right: none;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
}
.header-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-name {
  cursor: pointer;
  color: #333;
  display: flex;
  align-items: center;
  gap: 4px;
}
.main {
  background: #f0f2f5;
}
</style>
