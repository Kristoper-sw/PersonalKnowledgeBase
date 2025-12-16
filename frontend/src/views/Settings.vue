<template>
  <div class="settings-container">
    <el-row :gutter="20">
      <!-- 左侧设置菜单 -->
      <el-col :span="6">
        <el-card class="settings-menu">
          <el-menu
            :default-active="activeMenu"
            @select="handleMenuSelect"
            class="settings-menu-content"
          >
            <el-menu-item index="profile">
              <el-icon><User /></el-icon>
              <span>个人资料</span>
            </el-menu-item>
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </el-menu-item>
            <el-menu-item index="preferences">
              <el-icon><Setting /></el-icon>
              <span>偏好设置</span>
            </el-menu-item>
            <el-menu-item index="notifications">
              <el-icon><Bell /></el-icon>
              <span>通知设置</span>
            </el-menu-item>
            <el-menu-item index="ai-settings">
              <el-icon><Robot /></el-icon>
              <span>AI设置</span>
            </el-menu-item>
            <el-menu-item index="data-sync">
              <el-icon><Refresh /></el-icon>
              <span>数据同步</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <!-- 右侧设置内容 -->
      <el-col :span="18">
        <!-- 个人资料 -->
        <el-card v-if="activeMenu === 'profile'" class="settings-content">
          <template #header>
            <span>个人资料</span>
          </template>
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            class="settings-form"
          >
            <el-form-item label="头像">
              <el-upload
                class="avatar-uploader"
                :action="uploadUrl"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
              >
                <img v-if="profileForm.avatar" :src="profileForm.avatar" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            <el-form-item label="用户名" prop="username">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" />
            </el-form-item>
            <el-form-item label="个人简介" prop="bio">
              <el-input
                v-model="profileForm.bio"
                type="textarea"
                :rows="4"
                placeholder="请输入个人简介"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存</el-button>
              <el-button @click="resetProfile">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 安全设置 -->
        <el-card v-if="activeMenu === 'security'" class="settings-content">
          <template #header>
            <span>安全设置</span>
          </template>
          <div class="security-settings">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="120px"
              class="settings-form"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>

            <el-divider />

            <div class="security-options">
              <h4>安全选项</h4>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">两步验证</div>
                  <div class="option-desc">为您的账户添加额外的安全保护</div>
                </div>
                <el-switch v-model="securityOptions.twoFactorAuth" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">登录通知</div>
                  <div class="option-desc">当有新设备登录时发送通知</div>
                </div>
                <el-switch v-model="securityOptions.loginNotification" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">会话超时</div>
                  <div class="option-desc">自动登出长时间未活动的会话</div>
                </div>
                <el-switch v-model="securityOptions.sessionTimeout" />
              </div>
            </div>
          </div>
        </el-card>

        <!-- 偏好设置 -->
        <el-card v-if="activeMenu === 'preferences'" class="settings-content">
          <template #header>
            <span>偏好设置</span>
          </template>
          <div class="preferences-settings">
            <el-form label-width="120px" class="settings-form">
              <el-form-item label="主题模式">
                <el-radio-group v-model="preferences.theme">
                  <el-radio label="light">浅色模式</el-radio>
                  <el-radio label="dark">深色模式</el-radio>
                  <el-radio label="auto">跟随系统</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="语言">
                <el-select v-model="preferences.language" placeholder="请选择语言">
                  <el-option label="简体中文" value="zh-CN" />
                  <el-option label="English" value="en-US" />
                </el-select>
              </el-form-item>
              <el-form-item label="时区">
                <el-select v-model="preferences.timezone" placeholder="请选择时区">
                  <el-option label="北京时间 (UTC+8)" value="Asia/Shanghai" />
                  <el-option label="纽约时间 (UTC-5)" value="America/New_York" />
                  <el-option label="伦敦时间 (UTC+0)" value="Europe/London" />
                </el-select>
              </el-form-item>
              <el-form-item label="日期格式">
                <el-select v-model="preferences.dateFormat" placeholder="请选择日期格式">
                  <el-option label="YYYY-MM-DD" value="YYYY-MM-DD" />
                  <el-option label="MM/DD/YYYY" value="MM/DD/YYYY" />
                  <el-option label="DD/MM/YYYY" value="DD/MM/YYYY" />
                </el-select>
              </el-form-item>
              <el-form-item label="每页显示数量">
                <el-input-number
                  v-model="preferences.pageSize"
                  :min="10"
                  :max="100"
                  :step="10"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePreferences">保存设置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>

        <!-- 通知设置 -->
        <el-card v-if="activeMenu === 'notifications'" class="settings-content">
          <template #header>
            <span>通知设置</span>
          </template>
          <div class="notification-settings">
            <div class="notification-group">
              <h4>系统通知</h4>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">系统更新</div>
                  <div class="option-desc">系统功能更新和重要公告</div>
                </div>
                <el-switch v-model="notifications.systemUpdate" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">安全提醒</div>
                  <div class="option-desc">账户安全相关的提醒</div>
                </div>
                <el-switch v-model="notifications.securityAlert" />
              </div>
            </div>

            <el-divider />

            <div class="notification-group">
              <h4>知识管理</h4>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">知识处理完成</div>
                  <div class="option-desc">知识内容处理完成的通知</div>
                </div>
                <el-switch v-model="notifications.knowledgeProcessed" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">同步完成</div>
                  <div class="option-desc">数据同步完成的通知</div>
                </div>
                <el-switch v-model="notifications.syncCompleted" />
              </div>
            </div>

            <el-divider />

            <div class="notification-group">
              <h4>Agent通知</h4>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">Agent状态变化</div>
                  <div class="option-desc">Agent上线/离线状态变化</div>
                </div>
                <el-switch v-model="notifications.agentStatus" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">任务执行结果</div>
                  <div class="option-desc">Agent任务执行完成的通知</div>
                </div>
                <el-switch v-model="notifications.taskResult" />
              </div>
            </div>

            <el-form-item>
              <el-button type="primary" @click="saveNotifications">保存设置</el-button>
            </el-form-item>
          </div>
        </el-card>

        <!-- AI设置 -->
        <el-card v-if="activeMenu === 'ai-settings'" class="settings-content">
          <template #header>
            <span>AI设置</span>
          </template>
          <div class="ai-settings">
            <el-form label-width="120px" class="settings-form">
              <el-form-item label="AI模型">
                <el-select v-model="aiSettings.model" placeholder="请选择AI模型">
                  <el-option label="GPT-4" value="gpt-4" />
                  <el-option label="GPT-3.5 Turbo" value="gpt-3.5-turbo" />
                  <el-option label="Claude-3" value="claude-3" />
                  <el-option label="文心一言" value="wenxin" />
                </el-select>
              </el-form-item>
              <el-form-item label="回答长度">
                <el-radio-group v-model="aiSettings.responseLength">
                  <el-radio label="short">简短</el-radio>
                  <el-radio label="medium">中等</el-radio>
                  <el-radio label="long">详细</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="回答风格">
                <el-select v-model="aiSettings.responseStyle" placeholder="请选择回答风格">
                  <el-option label="专业" value="professional" />
                  <el-option label="友好" value="friendly" />
                  <el-option label="简洁" value="concise" />
                  <el-option label="详细" value="detailed" />
                </el-select>
              </el-form-item>
              <el-form-item label="温度参数">
                <el-slider
                  v-model="aiSettings.temperature"
                  :min="0"
                  :max="1"
                  :step="0.1"
                  show-input
                />
              </el-form-item>
              <el-form-item label="最大令牌数">
                <el-input-number
                  v-model="aiSettings.maxTokens"
                  :min="100"
                  :max="4000"
                  :step="100"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveAISettings">保存设置</el-button>
                <el-button @click="testAISettings">测试设置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>

        <!-- 数据同步 -->
        <el-card v-if="activeMenu === 'data-sync'" class="settings-content">
          <template #header>
            <span>数据同步</span>
          </template>
          <div class="data-sync-settings">
            <div class="sync-status">
              <h4>同步状态</h4>
              <div class="status-item">
                <span>最后同步时间：</span>
                <span class="status-value">2024-01-15 14:30:25</span>
              </div>
              <div class="status-item">
                <span>同步状态：</span>
                <el-tag type="success">已同步</el-tag>
              </div>
              <div class="status-item">
                <span>待同步数据：</span>
                <span class="status-value">0 条</span>
              </div>
            </div>

            <el-divider />

            <div class="sync-options">
              <h4>同步选项</h4>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">自动同步</div>
                  <div class="option-desc">定期自动同步数据</div>
                </div>
                <el-switch v-model="syncOptions.autoSync" />
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">同步间隔</div>
                  <div class="option-desc">自动同步的时间间隔</div>
                </div>
                <el-select v-model="syncOptions.syncInterval" :disabled="!syncOptions.autoSync">
                  <el-option label="5分钟" value="5" />
                  <el-option label="15分钟" value="15" />
                  <el-option label="30分钟" value="30" />
                  <el-option label="1小时" value="60" />
                </el-select>
              </div>
              <div class="option-item">
                <div class="option-info">
                  <div class="option-title">WiFi同步</div>
                  <div class="option-desc">仅在WiFi环境下同步</div>
                </div>
                <el-switch v-model="syncOptions.wifiOnly" />
              </div>
            </div>

            <el-divider />

            <div class="sync-actions">
              <h4>同步操作</h4>
              <el-button type="primary" @click="manualSync" :loading="syncing">
                <el-icon><Refresh /></el-icon>
                立即同步
              </el-button>
              <el-button @click="viewSyncHistory">查看同步历史</el-button>
              <el-button type="danger" @click="clearSyncData">清空同步数据</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const activeMenu = ref('profile')
const syncing = ref(false)

const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

// 上传配置
const uploadUrl = '/api/upload'

// 个人资料表单
const profileForm = reactive({
  avatar: '',
  username: '',
  nickname: '',
  email: '',
  phone: '',
  bio: ''
})

// 密码修改表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 安全选项
const securityOptions = reactive({
  twoFactorAuth: false,
  loginNotification: true,
  sessionTimeout: true
})

// 偏好设置
const preferences = reactive({
  theme: 'light',
  language: 'zh-CN',
  timezone: 'Asia/Shanghai',
  dateFormat: 'YYYY-MM-DD',
  pageSize: 20
})

// 通知设置
const notifications = reactive({
  systemUpdate: true,
  securityAlert: true,
  knowledgeProcessed: true,
  syncCompleted: true,
  agentStatus: false,
  taskResult: true
})

// AI设置
const aiSettings = reactive({
  model: 'gpt-4',
  responseLength: 'medium',
  responseStyle: 'professional',
  temperature: 0.7,
  maxTokens: 2000
})

// 同步选项
const syncOptions = reactive({
  autoSync: true,
  syncInterval: '15',
  wifiOnly: false
})

// 表单验证规则
const profileRules: FormRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 方法
const handleMenuSelect = (key: string) => {
  activeMenu.value = key
}

const handleAvatarSuccess = (response: any) => {
  profileForm.avatar = response.data.url
  ElMessage.success('头像上传成功')
}

const beforeAvatarUpload = (file: any) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

const saveProfile = async () => {
  if (!profileFormRef.value) return
  
  try {
    await profileFormRef.value.validate()
    // 保存个人资料
    ElMessage.success('个人资料保存成功')
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const resetProfile = () => {
  // 重置表单
  Object.assign(profileForm, {
    avatar: userStore.user?.avatar || '',
    username: userStore.user?.username || '',
    nickname: userStore.user?.nickname || '',
    email: userStore.user?.email || '',
    phone: '',
    bio: ''
  })
}

const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    // 修改密码
    ElMessage.success('密码修改成功')
    // 清空表单
    Object.assign(passwordForm, {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const savePreferences = () => {
  ElMessage.success('偏好设置保存成功')
}

const saveNotifications = () => {
  ElMessage.success('通知设置保存成功')
}

const saveAISettings = () => {
  ElMessage.success('AI设置保存成功')
}

const testAISettings = () => {
  ElMessage.info('正在测试AI设置...')
}

const manualSync = () => {
  syncing.value = true
  // 模拟同步过程
  setTimeout(() => {
    syncing.value = false
    ElMessage.success('同步完成')
  }, 2000)
}

const viewSyncHistory = () => {
  ElMessage.info('查看同步历史')
}

const clearSyncData = async () => {
  try {
    await ElMessageBox.confirm('确定要清空同步数据吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('同步数据已清空')
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  // 初始化用户数据
  if (userStore.user) {
    Object.assign(profileForm, {
      avatar: userStore.user.avatar || '',
      username: userStore.user.username || '',
      nickname: userStore.user.nickname || '',
      email: userStore.user.email || '',
      phone: '',
      bio: ''
    })
  }
})
</script>

<style lang="scss" scoped>
.settings-container {
  .settings-menu {
    .settings-menu-content {
      border-right: none;
    }
  }
  
  .settings-content {
    .settings-form {
      max-width: 600px;
    }
    
    .avatar-uploader {
      .avatar {
        width: 100px;
        height: 100px;
        border-radius: 50%;
        object-fit: cover;
      }
      
      .avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 100px;
        height: 100px;
        line-height: 100px;
        text-align: center;
        border: 1px dashed #d9d9d9;
        border-radius: 50%;
      }
    }
    
    .security-settings {
      .security-options {
        .option-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid var(--el-border-color-lighter);
          
          &:last-child {
            border-bottom: none;
          }
          
          .option-info {
            .option-title {
              font-weight: 500;
              margin-bottom: 4px;
            }
            
            .option-desc {
              font-size: 12px;
              color: var(--el-text-color-secondary);
            }
          }
        }
      }
    }
    
    .notification-settings {
      .notification-group {
        margin-bottom: 24px;
        
        h4 {
          margin-bottom: 16px;
          color: var(--el-text-color-primary);
        }
        
        .option-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid var(--el-border-color-lighter);
          
          &:last-child {
            border-bottom: none;
          }
          
          .option-info {
            .option-title {
              font-weight: 500;
              margin-bottom: 4px;
            }
            
            .option-desc {
              font-size: 12px;
              color: var(--el-text-color-secondary);
            }
          }
        }
      }
    }
    
    .data-sync-settings {
      .sync-status {
        margin-bottom: 24px;
        
        h4 {
          margin-bottom: 16px;
          color: var(--el-text-color-primary);
        }
        
        .status-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 8px 0;
          
          .status-value {
            font-weight: 500;
          }
        }
      }
      
      .sync-options {
        margin-bottom: 24px;
        
        h4 {
          margin-bottom: 16px;
          color: var(--el-text-color-primary);
        }
        
        .option-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid var(--el-border-color-lighter);
          
          &:last-child {
            border-bottom: none;
          }
          
          .option-info {
            .option-title {
              font-weight: 500;
              margin-bottom: 4px;
            }
            
            .option-desc {
              font-size: 12px;
              color: var(--el-text-color-secondary);
            }
          }
        }
      }
      
      .sync-actions {
        h4 {
          margin-bottom: 16px;
          color: var(--el-text-color-primary);
        }
        
        .el-button {
          margin-right: 12px;
          margin-bottom: 12px;
        }
      }
    }
  }
}
</style>
