<template>
  <el-container class="main-layout">
    <!-- Sidebar -->
    <el-aside width="220px" class="sidebar">
      <div class="logo-container">
        <el-icon :size="28" color="#fff"><TrophyBase /></el-icon>
        <span class="logo-title">运动俱乐部</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
        :collapse="false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-menu-item index="/members">
          <el-icon><UserFilled /></el-icon>
          <span>会员管理</span>
        </el-menu-item>

        <el-menu-item index="/activities">
          <el-icon><Tickets /></el-icon>
          <span>活动管理</span>
        </el-menu-item>

        <el-menu-item index="/venues">
          <el-icon><OfficeBuilding /></el-icon>
          <span>场馆管理</span>
        </el-menu-item>

        <el-menu-item index="/recommend">
          <el-icon><MagicStick /></el-icon>
          <span>智能推荐</span>
        </el-menu-item>

        <el-menu-item index="/checkin">
          <el-icon><Camera /></el-icon>
          <span>人脸签到</span>
        </el-menu-item>

        <el-menu-item index="/face-register">
          <el-icon><PictureFilled /></el-icon>
          <span>人脸注册</span>
        </el-menu-item>

        <!-- 管理员专属菜单 -->
        <template v-if="userStore.isAdmin">
          <el-sub-menu index="admin">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/logs">
              <el-icon><Document /></el-icon>
              <span>操作日志</span>
            </el-menu-item>
            <el-menu-item index="/admin/stats">
              <el-icon><DataAnalysis /></el-icon>
              <span>数据统计</span>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>

    <!-- Main Content Area -->
    <el-container>
      <!-- Header -->
      <el-header class="top-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="user-name">{{ userStore.userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- Content -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessageBox } from 'element-plus'
import {
  TrophyBase, HomeFilled, UserFilled, Tickets, OfficeBuilding,
  Camera, PictureFilled, Setting, ArrowDown, User, Document, DataAnalysis, MagicStick
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/dashboard')
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: #1d1e2c;
  overflow-y: auto;
  overflow-x: hidden;
}

.logo-container {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: linear-gradient(135deg, #1a1b28 0%, #222338 100%);
}

.logo-title {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.sidebar .el-menu {
  border-right: none;
  background-color: #1d1e2c !important;
}

.sidebar .el-menu .el-menu-item,
.sidebar .el-menu .el-sub-menu__title {
  transition: all 0.2s ease;
  margin: 2px 8px;
  border-radius: 8px;
}

.sidebar .el-menu .el-menu-item:hover,
.sidebar .el-menu .el-sub-menu__title:hover {
  background-color: #2a2b3d !important;
}

.sidebar .el-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #409eff, #337ecc) !important;
  color: #fff !important;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.sidebar .el-sub-menu .el-menu {
  background-color: #181924 !important;
}

.top-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  height: 60px;
}

.header-left { display: flex; align-items: center; }
.header-right { display: flex; align-items: center; }

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-info:hover { background: #f5f7fa; }

.user-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.main-content {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
  min-height: calc(100vh - 60px);
}

/* 页面淡入 (无白闪) */
.page-fade-enter-active { transition: opacity 0.18s ease; }
.page-fade-leave-active { transition: opacity 0.12s ease; }
.page-fade-enter-from { opacity: 0; }
.page-fade-leave-to   { opacity: 0; }
</style>
