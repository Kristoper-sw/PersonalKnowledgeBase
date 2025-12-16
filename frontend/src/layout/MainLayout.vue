<template>
  <div class="main-layout">
    <!-- 左侧导航栏 -->
    <div class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <img src="/logo.svg" alt="Logo" v-if="!sidebarCollapsed" />
          <img src="/logo-mini.svg" alt="Logo" v-else />
        </div>
        <el-button
          type="text"
          @click="toggleSidebar"
          class="collapse-btn"
        >
          <el-icon><component :is="sidebarCollapsed ? 'Expand' : 'Fold'" /></el-icon>
        </el-button>
      </div>

      <div class="sidebar-content">
        <!-- 导航菜单 -->
        <div class="nav-menu">
          <div 
            class="nav-item" 
            :class="{ active: $route.path === '/' || $route.path === '/chat' }"
            @click="navigateTo('/')"
          >
            <el-icon><ChatDotRound /></el-icon>
            <span v-if="!sidebarCollapsed">智能问答</span>
            <el-icon v-if="!sidebarCollapsed" class="nav-arrow"><ArrowRight /></el-icon>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: $route.path === '/knowledge' }"
            @click="navigateTo('/knowledge')"
          >
            <el-icon><Document /></el-icon>
            <span v-if="!sidebarCollapsed">我的知识库</span>
            <el-icon v-if="!sidebarCollapsed" class="nav-arrow"><ArrowRight /></el-icon>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: $route.path === '/chat-history' }"
            @click="navigateTo('/chat-history')"
          >
            <el-icon><Clock /></el-icon>
            <span v-if="!sidebarCollapsed">问答历史</span>
            <el-icon v-if="!sidebarCollapsed" class="nav-arrow"><ArrowRight /></el-icon>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: $route.path === '/about' }"
            @click="navigateTo('/about')"
          >
            <el-icon><QuestionFilled /></el-icon>
            <span v-if="!sidebarCollapsed">关于pkb</span>
            <el-icon v-if="!sidebarCollapsed" class="nav-arrow"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 用户信息 -->
        <div class="user-section" v-if="!sidebarCollapsed">
          <div class="user-info">
            <el-avatar :src="userStore.user?.avatar" :size="32">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="user-details">
              <div class="username">{{ userStore.user?.nickname || '未登录' }}</div>
              <div class="user-status">{{ userStore.isLoggedIn ? '已登录' : '未登录' }}</div>
            </div>
          </div>
          <div class="user-actions" v-if="userStore.isLoggedIn">
            <el-button type="text" size="small" @click="handleUserCommand('profile')">
              个人资料
            </el-button>
            <el-button type="text" size="small" @click="handleUserCommand('logout')">
              退出登录
            </el-button>
          </div>
        </div>

        <!-- 登录提示 -->
        <div class="login-prompt" v-if="!sidebarCollapsed && !userStore.isLoggedIn">
          <p>登录后可同步历史会话</p>
          <el-button type="primary" size="small" @click="handleLogin">立即登录</el-button>
        </div>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 顶部操作栏 -->
      <div class="top-bar">
        <div class="top-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="item.path"
            >
              {{ item.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="top-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索知识..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>

      <!-- 页面内容 -->
      <div class="page-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const sidebarCollapsed = ref(false)
const searchKeyword = ref('')

// 面包屑导航
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched
})

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

// 导航方法
const navigateTo = (path: string) => {
  router.push(path)
}

// 处理搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/knowledge',
      query: { search: searchKeyword.value }
    })
  }
}

// 处理登录
const handleLogin = () => {
  router.push('/login')
}

// 处理用户下拉菜单命令
const handleUserCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人资料功能开发中')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        router.push('/')
        ElMessage.success('退出登录成功')
      } catch {
        // 用户取消
      }
      break
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  height: 100vh;
  display: flex;
  background: #f5f7fa;
}

.sidebar {
  width: 280px;
  background: white;
  border-right: 1px solid #e0e0e0;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  
  &.collapsed {
    width: 64px;
  }
  
  .sidebar-header {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    border-bottom: 1px solid #e0e0e0;
    
    .logo {
      img {
        height: 32px;
      }
    }
    
    .collapse-btn {
      font-size: 18px;
      color: #666;
    }
  }
  
  .sidebar-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    padding: 20px 0;
    
    .nav-menu {
      flex: 1;
      
      .nav-item {
        display: flex;
        align-items: center;
        padding: 12px 20px;
        cursor: pointer;
        transition: all 0.3s ease;
        border-left: 3px solid transparent;
        
        &:hover {
          background: #f8f9fa;
          border-left-color: #667eea;
        }
        
        &.active {
          background: #f0f4ff;
          border-left-color: #667eea;
          color: #667eea;
        }
        
        .el-icon {
          margin-right: 12px;
          font-size: 18px;
        }
        
        span {
          font-weight: 500;
          flex: 1;
        }
        
        .nav-arrow {
          margin-left: auto;
          font-size: 14px;
          opacity: 0.6;
        }
      }
    }
    
    .user-section {
      padding: 20px;
      border-top: 1px solid #e0e0e0;
      
      .user-info {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .user-details {
          .username {
            font-weight: 500;
            color: #333;
            font-size: 14px;
          }
          
          .user-status {
            font-size: 12px;
            color: #999;
            margin-top: 2px;
          }
        }
      }
      
      .user-actions {
        display: flex;
        gap: 8px;
      }
    }
    
    .login-prompt {
      padding: 20px;
      border-top: 1px solid #e0e0e0;
      text-align: center;
      
      p {
        margin: 0 0 12px 0;
        color: #666;
        font-size: 14px;
      }
    }
  }
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  .top-bar {
    background: white;
    border-bottom: 1px solid #e0e0e0;
    padding: 0 20px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    .top-left {
      .el-breadcrumb {
        font-size: 14px;
      }
    }
    
    .top-right {
      .search-input {
        width: 300px;
      }
    }
  }
  
  .page-content {
    flex: 1;
    overflow-y: auto;
    background: #f5f7fa;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .main-layout {
    .sidebar {
      position: fixed;
      left: -280px;
      z-index: 1000;
      height: 100vh;
      
      &.collapsed {
        left: 0;
        width: 64px;
      }
    }
    
    .main-content {
      margin-left: 0;
    }
  }
}
</style>
