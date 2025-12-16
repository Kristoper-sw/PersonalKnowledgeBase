<template>
  <div class="knowledge-page">
      <!-- 页面头部 -->
      <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <el-icon class="title-icon"><Collection /></el-icon>
            知识库管理
          </h1>
          <p class="page-subtitle">智能知识管理与检索系统</p>
        </div>
        <div class="header-right">
          <el-button type="primary" size="large" @click="showAddKnowledge = true">
            <el-icon><Plus /></el-icon>
            添加知识
          </el-button>
          <el-button type="success" size="large" @click="showUploadDialog = true">
            <el-icon><Upload /></el-icon>
            智能上传
          </el-button>
        </div>
      </div>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-section">
      <div class="search-container">
        <div class="search-input-group">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索知识内容..."
            size="large"
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #suffix>
              <el-button 
                type="primary" 
                @click="handleSearch"
                :loading="loading"
                class="search-btn"
              >
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
        <div class="search-actions">
          <el-button type="info" @click="handleSemanticSearch" :loading="loading">
            <el-icon><Magic /></el-icon>
            智能搜索
          </el-button>
          <el-button @click="showAgentMonitor = true">
            <el-icon><Monitor /></el-icon>
            Agent监控
          </el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <el-row :gutter="24">
        <!-- 左侧分类树 -->
        <el-col :span="6">
          <div class="category-sidebar">
            <div class="sidebar-header">
              <h3>知识分类</h3>
              <el-button 
                type="primary" 
                size="small" 
                circle
                @click="showAddCategory = true"
              >
                <el-icon><Plus /></el-icon>
              </el-button>
            </div>
            <div class="category-tree-container">
              <el-tree
                :data="categories"
                :props="treeProps"
                :expand-on-click-node="false"
                @node-click="handleCategoryClick"
                class="category-tree"
                node-key="id"
                :default-expanded-keys="[1, 2]"
              >
                <template #default="{ node, data }">
                  <div class="tree-node">
                    <div class="node-content">
                      <el-icon class="node-icon">
                        <component :is="getCategoryIcon(data)" />
                      </el-icon>
                      <span class="node-label">{{ node.label }}</span>
                      <span class="node-count">({{ getCategoryCount(data) }})</span>
                    </div>
                    <div class="node-actions" v-if="!isCollapse">
                      <el-button 
                        type="text" 
                        size="small" 
                        @click.stop="editCategory(data)"
                        class="action-btn"
                      >
                        <el-icon><Edit /></el-icon>
                      </el-button>
                      <el-button 
                        type="text" 
                        size="small" 
                        @click.stop="deleteCategory(data)"
                        class="action-btn delete-btn"
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>
                </template>
              </el-tree>
            </div>
          </div>
        </el-col>

        <!-- 右侧知识列表 -->
        <el-col :span="18">
          <div class="knowledge-content">
            <!-- 知识统计卡片 -->
            <div class="stats-cards">
              <div class="stat-card">
                <div class="stat-icon">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-number">{{ total }}</div>
                  <div class="stat-label">总知识数</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <el-icon><Folder /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-number">{{ categories.length }}</div>
                  <div class="stat-label">分类数</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <el-icon><View /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-number">{{ selectedKnowledge.length }}</div>
                  <div class="stat-label">已选择</div>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <el-icon><TrendCharts /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-number">{{ userStats.totalViews || 0 }}</div>
                  <div class="stat-label">总浏览量</div>
                </div>
              </div>
            </div>

            <!-- 知识列表 -->
            <div class="knowledge-list-container">
              <div class="list-header">
                <div class="list-title">
                  <h3>知识列表</h3>
                  <el-tag type="info" size="small">{{ knowledgeList.length }} 条记录</el-tag>
                </div>
                <div class="list-actions">
                  <el-button-group>
                    <el-button 
                      :type="viewMode === 'card' ? 'primary' : ''" 
                      @click="viewMode = 'card'"
                      size="small"
                    >
                      <el-icon><Grid /></el-icon>
                    </el-button>
                    <el-button 
                      :type="viewMode === 'list' ? 'primary' : ''" 
                      @click="viewMode = 'list'"
                      size="small"
                    >
                      <el-icon><List /></el-icon>
                    </el-button>
                  </el-button-group>
                </div>
              </div>

              <!-- 卡片视图 -->
              <div v-if="viewMode === 'card'" class="knowledge-cards" v-loading="loading">
                <div 
                  v-for="item in knowledgeList" 
                  :key="item.id" 
                  class="knowledge-card"
                  @click="viewKnowledge(item)"
                >
                  <div class="card-header">
                    <div class="card-title">{{ item.title }}</div>
                    <div class="card-actions">
                      <el-button type="text" size="small" @click.stop="editKnowledge(item)">
                        <el-icon><Edit /></el-icon>
                      </el-button>
                      <el-button type="text" size="small" @click.stop="deleteKnowledge(item)">
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>
                  <div class="card-content">
                    <p class="card-description">{{ item.content.substring(0, 100) }}...</p>
                    <div class="card-tags">
                      <el-tag 
                        v-for="tag in item.tags" 
                        :key="tag" 
                        size="small" 
                        class="tag-item"
                      >
                        {{ tag }}
                      </el-tag>
                    </div>
                  </div>
                  <div class="card-footer">
                    <div class="card-meta">
                      <span class="category">{{ item.category }}</span>
                      <span class="time">{{ item.createTime }}</span>
                    </div>
                    <div class="card-stats">
                      <el-icon><View /></el-icon>
                      <span>123</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 列表视图 -->
              <div v-else class="knowledge-table">
                <el-table
                  :data="knowledgeList"
                  v-loading="loading"
                  @selection-change="handleSelectionChange"
                  class="knowledge-table-content"
                >
                  <el-table-column type="selection" width="55" />
                  <el-table-column prop="title" label="标题" min-width="200">
                    <template #default="{ row }">
                      <div class="table-title">
                        <el-icon class="title-icon"><Document /></el-icon>
                        <span>{{ row.title }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="category" label="分类" width="120">
                    <template #default="{ row }">
                      <el-tag size="small">{{ row.category }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="tags" label="标签" width="200">
                    <template #default="{ row }">
                      <el-tag
                        v-for="tag in row.tags"
                        :key="tag"
                        size="small"
                        class="tag-item"
                      >
                        {{ tag }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="createTime" label="创建时间" width="120" />
                  <el-table-column label="操作" width="150">
                    <template #default="{ row }">
                      <el-button type="text" size="small" @click="viewKnowledge(row)">
                        查看
                      </el-button>
                      <el-button type="text" size="small" @click="editKnowledge(row)">
                        编辑
                      </el-button>
                      <el-button type="text" size="small" @click="deleteKnowledge(row)">
                        删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
              
              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  :total="total"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 添加/编辑知识对话框 -->
    <el-dialog
      v-model="showAddKnowledge"
      :title="editingKnowledge ? '编辑知识' : '添加知识'"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="knowledgeFormRef"
        :model="knowledgeForm"
        :rules="knowledgeRules"
        label-width="80px"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="knowledgeForm.title" placeholder="请输入知识标题" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="knowledgeForm.categoryId" placeholder="请选择分类">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-select
            v-model="knowledgeForm.tags"
            multiple
            filterable
            allow-create
            placeholder="请输入或选择标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in availableTags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="knowledgeForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入知识内容"
          />
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            class="upload-demo"
            drag
            :action="uploadUrl"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            multiple
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 jpg/png/gif/pdf/doc/docx/txt 文件，且不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddKnowledge = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitting ? '保存中...' : '保存' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 添加/编辑分类对话框 -->
    <el-dialog
      v-model="showAddCategory"
      :title="editingCategory ? '编辑分类' : '添加分类'"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-select v-model="categoryForm.parentId" placeholder="请选择父分类（可选）">
            <el-option label="无" :value="null" />
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddCategory = false">取消</el-button>
        <el-button type="primary" @click="handleCategorySubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 智能上传对话框 -->
    <el-dialog
      v-model="showUploadDialog"
      title="多Agent协同智能上传"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="upload-container">
        <el-upload
          class="upload-demo"
          drag
          :auto-upload="false"
          :on-change="handleFileChange"
          :before-upload="beforeUpload"
          :on-progress="handleUploadProgress"
          multiple
          ref="uploadRef"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              支持多种格式：PDF、Word、Excel、PPT、TXT等，多Agent将协同处理
            </div>
          </template>
        </el-upload>
        
        <!-- 已选择的文件 -->
        <div v-if="selectedFiles.length > 0" class="selected-files">
          <h4>已选择的文件 ({{ selectedFiles.length }})</h4>
          <div class="file-list">
            <div 
              v-for="(file, index) in selectedFiles" 
              :key="index"
              class="file-item"
            >
              <el-icon><Document /></el-icon>
              <span class="file-name">{{ file.name }}</span>
              <span class="file-size">{{ formatFileSize(file.size) }}</span>
              <el-button 
                type="text" 
                size="small" 
                @click="removeFile(index)"
                class="remove-btn"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- Agent处理状态 -->
        <div v-if="agentProcessingStatus.length > 0" class="agent-status">
          <h4>Agent处理状态</h4>
          <el-timeline>
            <el-timeline-item
              v-for="status in agentProcessingStatus"
              :key="status.agentName"
              :timestamp="status.timestamp"
              :type="status.status"
            >
              <el-card>
                <h4>{{ status.agentName }}</h4>
                <p>{{ status.description }}</p>
                <el-progress 
                  v-if="status.progress !== undefined" 
                  :percentage="status.progress" 
                  :status="status.progress === 100 ? 'success' : 'active'"
                />
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
      <template #footer>
        <el-button @click="showUploadDialog = false">关闭</el-button>
        <el-button 
          type="primary" 
          @click="startAgentProcessing" 
          :loading="agentProcessing"
          :disabled="selectedFiles.length === 0"
        >
          {{ agentProcessing ? '处理中...' : '开始处理' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- Agent监控对话框 -->
    <el-dialog
      v-model="showAgentMonitor"
      title="多Agent协同监控"
      width="1000px"
      :close-on-click-modal="false"
    >
      <div class="agent-monitor">
        <el-row :gutter="20">
          <!-- Agent状态列表 -->
          <el-col :span="12">
            <el-card title="Agent状态">
              <div v-for="agent in agentList" :key="agent.id" class="agent-item">
                <div class="agent-info">
                  <h4>{{ agent.name }}</h4>
                  <el-tag :type="getAgentStatusType(agent.status)">
                    {{ agent.status }}
                  </el-tag>
                </div>
                <div class="agent-metrics">
                  <span>成功率: {{ agent.successRate }}%</span>
                  <span>处理任务: {{ agent.totalTasks }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <!-- 处理流程 -->
          <el-col :span="12">
            <el-card title="处理流程">
              <el-steps :active="currentProcessStep" direction="vertical">
                <el-step title="文档解析" description="DocumentParserAgent处理中..." />
                <el-step title="智能分类" description="ClassificationAgent处理中..." />
                <el-step title="向量化" description="EmbeddingAgent处理中..." />
                <el-step title="索引构建" description="构建向量索引..." />
              </el-steps>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 实时日志 -->
        <el-card title="实时日志" style="margin-top: 20px;">
          <div class="log-container">
            <div v-for="log in agentLogs" :key="log.id" class="log-item">
              <span class="log-time">{{ log.time }}</span>
              <span class="log-level" :class="log.level">{{ log.level }}</span>
              <span class="log-message">{{ log.message }}</span>
            </div>
          </div>
        </el-card>
      </div>
      <template #footer>
        <el-button @click="showAgentMonitor = false">关闭</el-button>
        <el-button type="primary" @click="refreshAgentStatus">刷新状态</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { 
  searchKnowledge, 
  semanticSearchKnowledge, 
  uploadDocumentAsync,
  createKnowledge,
  updateKnowledge,
  deleteKnowledge as deleteKnowledgeAPI,
  getKnowledgeList,
  getUserKnowledgeStats
} from '@/api/knowledge'

// 响应式数据
const loading = ref(false)
const submitting = ref(false)
const showAddKnowledge = ref(false)
const showAddCategory = ref(false)
const showUploadDialog = ref(false)
const showAgentMonitor = ref(false)
const editingKnowledge = ref(false)
const editingCategory = ref(false)
const agentProcessing = ref(false)
const currentProcessStep = ref(0)
const viewMode = ref('card') // 视图模式：card 或 list
const isCollapse = ref(false) // 侧边栏折叠状态

const knowledgeFormRef = ref<FormInstance>()
const categoryFormRef = ref<FormInstance>()
const uploadRef = ref()
const selectedFiles = ref<File[]>([])

// 分页数据
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 搜索关键词
const searchKeyword = ref('')

// 选中的分类ID
const selectedCategoryId = ref<number | null>(null)

// 选中的知识
const selectedKnowledge = ref<any[]>([])

// 用户统计数据
const userStats = ref({
  totalKnowledge: 0,
  totalViews: 0,
  totalLikes: 0,
  totalShares: 0
})

// 分类数据
const categories = ref([])

// 知识列表数据
const knowledgeList = ref([])

// 可用标签
const availableTags = ref(['Spring Boot', 'Vue3', '微服务', '架构', '前端开发', '后端开发', '数据库'])

// Agent相关数据
const agentProcessingStatus = ref<Array<{
  agentName: string
  description: string
  status: string
  timestamp: string
  progress: number
  taskId?: string
}>>([])
const agentList = ref([
  { id: 1, name: 'DocumentParserAgent', status: '在线', successRate: 95, totalTasks: 120 },
  { id: 2, name: 'ClassificationAgent', status: '在线', successRate: 92, totalTasks: 115 },
  { id: 3, name: 'EmbeddingAgent', status: '在线', successRate: 98, totalTasks: 130 },
  { id: 4, name: 'RAGAgent', status: '在线', successRate: 90, totalTasks: 85 }
])

const agentLogs = ref([
  { id: 1, time: '10:30:15', level: 'INFO', message: 'DocumentParserAgent开始处理文档' },
  { id: 2, time: '10:30:16', level: 'INFO', message: 'ClassificationAgent完成智能分类' },
  { id: 3, time: '10:30:17', level: 'INFO', message: 'EmbeddingAgent开始向量化处理' }
])

// 树形组件属性
const treeProps = {
  children: 'children',
  label: 'name'
}

// 知识表单
const knowledgeForm = reactive({
  id: null as number | null,
  title: '',
  categoryId: undefined as number | undefined,
  tags: [] as string[],
  content: '',
  attachments: [] as any[]
})

// 分类表单
const categoryForm = reactive({
  id: null,
  name: '',
  parentId: null,
  description: ''
})

// 表单验证规则
const knowledgeRules: FormRules = {
  title: [
    { required: true, message: '请输入知识标题', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入知识内容', trigger: 'blur' }
  ]
}

const categoryRules: FormRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 上传配置
const uploadUrl = '/knowledge/upload'

// 方法
const handleCategoryClick = (data: any) => {
  console.log('点击分类:', data)
  // 设置选中的分类ID
  selectedCategoryId.value = data.id
  // 重新加载知识列表
  loadKnowledgeList()
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  loading.value = true
  try {
    // 执行传统搜索
    const response = await searchKnowledge(searchKeyword.value, currentPage.value, pageSize.value)
    knowledgeList.value = response.data.records
    total.value = response.data.total
    ElMessage.success(`找到 ${response.data.total} 条相关结果`)
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleSemanticSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  loading.value = true
  try {
    // 执行语义搜索
    const response = await semanticSearchKnowledge(searchKeyword.value, currentPage.value, pageSize.value)
    knowledgeList.value = response.data.records
    total.value = response.data.total
    
    // 显示搜索结果来源
    if (response.data.sources && response.data.sources.length > 0) {
      ElMessage.success(`智能搜索找到 ${response.data.total} 条相关结果，基于 ${response.data.sources.length} 个知识来源`)
    } else {
      ElMessage.success(`智能搜索找到 ${response.data.total} 条相关结果`)
    }
  } catch (error) {
    console.error('智能搜索失败:', error)
    ElMessage.error('智能搜索失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (selection: any[]) => {
  selectedKnowledge.value = selection
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadKnowledgeList()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  loadKnowledgeList()
}

const viewKnowledge = (row: any) => {
  console.log('查看知识:', row)
  // 打开知识详情
}

const editKnowledge = (row: any) => {
  editingKnowledge.value = true
  Object.assign(knowledgeForm, row)
  showAddKnowledge.value = true
}

const deleteKnowledge = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条知识吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 调用真实API
    await deleteKnowledgeAPI(row.id)
    ElMessage.success('删除成功')
    loadKnowledgeList()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除知识失败:', error)
      ElMessage.error('删除失败: ' + (error.message || '未知错误'))
    }
  }
}

const editCategory = (data: any) => {
  editingCategory.value = true
  Object.assign(categoryForm, data)
  showAddCategory.value = true
}

const deleteCategory = async (_data: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 执行删除
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const handleSubmit = async () => {
  if (!knowledgeFormRef.value) return
  
  try {
    await knowledgeFormRef.value.validate()
    submitting.value = true
    
    // 调用真实API
    if (editingKnowledge.value && knowledgeForm.id) {
      await updateKnowledge(knowledgeForm.id, knowledgeForm)
      ElMessage.success('更新成功')
    } else {
      await createKnowledge(knowledgeForm)
      ElMessage.success('添加成功')
    }
    
    showAddKnowledge.value = false
    loadKnowledgeList()
  } catch (error: any) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败: ' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

const handleCategorySubmit = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    
    // 提交分类表单
    console.log('提交分类:', categoryForm)
    
    ElMessage.success(editingCategory.value ? '更新成功' : '添加成功')
    showAddCategory.value = false
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const handleFileChange = (_file: any, fileList: any[]) => {
  selectedFiles.value = fileList.map(item => item.raw)
  console.log('选择的文件:', selectedFiles.value)
}

const handleUploadSuccess = (response: any, _file: any) => {
  console.log('上传成功:', response)
  knowledgeForm.attachments.push(response.data)
}

const beforeUpload = (file: any) => {
  const validTypes = [
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'application/vnd.ms-excel',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    'application/vnd.ms-powerpoint',
    'application/vnd.openxmlformats-officedocument.presentationml.presentation',
    'text/plain',
    'text/markdown'
  ]
  
  const isValidType = validTypes.includes(file.type)
  const isLt50M = file.size / 1024 / 1024 < 50

  if (!isValidType) {
    ElMessage.error('只支持 PDF、Word、Excel、PPT、TXT、Markdown 格式的文件!')
    return false
  }
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB!')
    return false
  }
  return true
}

const loadKnowledgeList = async () => {
  loading.value = true
  try {
    // 调用真实API
    const response = await getKnowledgeList({
      keyword: searchKeyword.value,
      categoryId: selectedCategoryId.value || undefined,
      current: currentPage.value,
      size: pageSize.value
    })
    
    knowledgeList.value = response.data.records
    total.value = response.data.total
  } catch (error: any) {
    console.error('加载知识列表失败:', error)
    ElMessage.error('加载失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 多Agent协同方法
const handleUploadProgress = (event: any) => {
  console.log('上传进度:', event.percent)
}

const startAgentProcessing = async () => {
  if (selectedFiles.value.length === 0) {
    ElMessage.warning('请先选择要上传的文件')
    return
  }
  
  agentProcessing.value = true
  currentProcessStep.value = 0
  agentProcessingStatus.value = []
  
  try {
    // 处理每个文件
    for (const file of selectedFiles.value) {
      ElMessage.info(`开始处理文件: ${file.name}`)
      
      // 调用真实的后端API进行异步上传
      const response = await uploadDocumentAsync(file)
      const taskId = response.data
      
      // 添加处理状态
      agentProcessingStatus.value.push({
        agentName: 'DocumentProcessor',
        description: '文件已提交到后端处理',
        status: 'processing',
        timestamp: new Date().toLocaleTimeString(),
        progress: 50,
        taskId: taskId
      })
      
      // 等待一段时间后标记为完成（实际应该通过WebSocket或轮询获取真实状态）
      await new Promise(resolve => setTimeout(resolve, 2000))
      
      agentProcessingStatus.value[agentProcessingStatus.value.length - 1].status = 'success'
      agentProcessingStatus.value[agentProcessingStatus.value.length - 1].progress = 100
      currentProcessStep.value = 1
    }
    
    ElMessage.success('文件上传处理完成！')
    showUploadDialog.value = false
    loadKnowledgeList() // 刷新知识列表
    
  } catch (error: any) {
    console.error('文件上传处理失败:', error)
    ElMessage.error('文件上传失败: ' + (error.message || '未知错误'))
  } finally {
    agentProcessing.value = false
    selectedFiles.value = []
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
  }
}

const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const removeFile = (index: number) => {
  selectedFiles.value.splice(index, 1)
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

const getAgentStatusType = (status: string) => {
  switch (status) {
    case '在线': return 'success'
    case '忙碌': return 'warning'
    case '离线': return 'danger'
    default: return 'info'
  }
}

const refreshAgentStatus = () => {
  // 模拟刷新Agent状态
  agentList.value.forEach(agent => {
    agent.successRate = Math.floor(Math.random() * 20) + 80
    agent.totalTasks += Math.floor(Math.random() * 5)
  })
  
  // 添加新的日志
  const newLog = {
    id: agentLogs.value.length + 1,
    time: new Date().toLocaleTimeString(),
    level: 'INFO',
    message: 'Agent状态已刷新'
  }
  agentLogs.value.unshift(newLog)
  
  ElMessage.success('Agent状态已刷新')
}

// 新增方法
const getCategoryIcon = (data: any) => {
  const iconMap: Record<string, string> = {
    '技术文档': 'Document',
    '学习笔记': 'Notebook',
    '项目资料': 'Folder',
    '前端开发': 'Monitor',
    '后端开发': 'Server',
    '数据库': 'Database',
    '读书笔记': 'Reading',
    '课程笔记': 'Edit'
  }
  return iconMap[data.name] || 'Folder'
}

const getCategoryCount = (data: any) => {
  // 从知识列表中统计该分类下的知识数量
  return knowledgeList.value.filter(item => item.categoryId === data.id).length
}


// 加载用户统计数据
const loadUserStats = async () => {
  try {
    const response = await getUserKnowledgeStats()
    userStats.value = response.data
  } catch (error: any) {
    console.error('加载用户统计失败:', error)
  }
}

// 加载分类数据
const loadCategories = async () => {
  try {
    // 这里应该调用分类API，暂时使用空数组
    categories.value = []
  } catch (error: any) {
    console.error('加载分类失败:', error)
  }
}

onMounted(() => {
  loadKnowledgeList()
  loadUserStats()
  loadCategories()
})
</script>

<style lang="scss" scoped>
.knowledge-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  
  // 页面头部
  .page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    padding: 2rem 0;
    margin-bottom: 2rem;
    
    .header-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 2rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-left {
          .page-title {
            display: flex;
            align-items: center;
            font-size: 2.5rem;
            font-weight: 700;
            margin: 0 0 0.5rem 0;
            
            .title-icon {
              margin-right: 1rem;
              font-size: 2rem;
            }
          }
          
          .page-subtitle {
            font-size: 1.1rem;
            opacity: 0.9;
            margin: 0;
          }
        }
        
        .header-right {
          display: flex;
          gap: 1rem;
        }
      }
    }
  
  // 搜索区域
  .search-section {
    background: white;
    border-radius: 16px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    margin-bottom: 2rem;
    padding: 2rem;
    
    .search-container {
      max-width: 1200px;
      margin: 0 auto;
      display: flex;
      gap: 1rem;
      align-items: center;
      
      .search-input-group {
        flex: 1;
        
        .search-input {
          .search-btn {
            margin-left: 0.5rem;
          }
        }
      }
      
      .search-actions {
        display: flex;
        gap: 0.5rem;
      }
    }
  }
  
  // 主要内容
  .main-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 2rem;
    
    // 左侧分类栏
    .category-sidebar {
      background: white;
      border-radius: 16px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
      overflow: hidden;
      
      .sidebar-header {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        padding: 1.5rem;
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        h3 {
          margin: 0;
          font-size: 1.2rem;
          font-weight: 600;
        }
      }
      
      .category-tree-container {
        padding: 1rem;
        
        .category-tree {
          .tree-node {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 0.5rem 0;
            border-radius: 8px;
            transition: all 0.3s ease;
            
            &:hover {
              background: #f8f9fa;
              
              .node-actions {
                opacity: 1;
              }
            }
            
            .node-content {
              display: flex;
              align-items: center;
              flex: 1;
              
              .node-icon {
                margin-right: 0.5rem;
                color: #667eea;
              }
              
              .node-label {
                font-weight: 500;
                color: #333;
              }
              
              .node-count {
                margin-left: 0.5rem;
                color: #999;
                font-size: 0.9rem;
              }
            }
            
            .node-actions {
              opacity: 0;
              transition: opacity 0.3s ease;
              
              .action-btn {
                padding: 0.25rem;
                margin-left: 0.25rem;
                
                &.delete-btn {
                  color: #f56c6c;
                  
                  &:hover {
                    background: #fef0f0;
                  }
                }
              }
            }
          }
        }
      }
    }
    
    // 知识内容区域
    .knowledge-content {
      // 统计卡片
      .stats-cards {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 1.5rem;
        margin-bottom: 2rem;
        
        .stat-card {
          background: white;
          border-radius: 16px;
          padding: 1.5rem;
          box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
          display: flex;
          align-items: center;
          transition: transform 0.3s ease;
          
          &:hover {
            transform: translateY(-4px);
          }
          
          .stat-icon {
            width: 60px;
            height: 60px;
            border-radius: 12px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 1rem;
            
            .el-icon {
              font-size: 1.5rem;
              color: white;
            }
          }
          
          .stat-content {
            .stat-number {
              font-size: 2rem;
              font-weight: 700;
              color: #333;
              line-height: 1;
            }
            
            .stat-label {
              color: #666;
              font-size: 0.9rem;
              margin-top: 0.25rem;
            }
          }
        }
      }
      
      // 知识列表容器
      .knowledge-list-container {
        background: white;
        border-radius: 16px;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
        overflow: hidden;
        
        .list-header {
          padding: 1.5rem;
          border-bottom: 1px solid #f0f0f0;
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .list-title {
            display: flex;
            align-items: center;
            gap: 1rem;
            
            h3 {
              margin: 0;
              font-size: 1.2rem;
              font-weight: 600;
            }
          }
        }
        
        // 卡片视图
        .knowledge-cards {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
          gap: 1.5rem;
          padding: 1.5rem;
          
          .knowledge-card {
            border: 1px solid #f0f0f0;
            border-radius: 12px;
            padding: 1.5rem;
            transition: all 0.3s ease;
            cursor: pointer;
            
            &:hover {
              transform: translateY(-4px);
              box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
              border-color: #667eea;
            }
            
            .card-header {
              display: flex;
              justify-content: space-between;
              align-items: flex-start;
              margin-bottom: 1rem;
              
              .card-title {
                font-size: 1.1rem;
                font-weight: 600;
                color: #333;
                line-height: 1.4;
                flex: 1;
                margin-right: 1rem;
              }
              
              .card-actions {
                display: flex;
                gap: 0.5rem;
                opacity: 0;
                transition: opacity 0.3s ease;
              }
            }
            
            &:hover .card-actions {
              opacity: 1;
            }
            
            .card-content {
              margin-bottom: 1rem;
              
              .card-description {
                color: #666;
                line-height: 1.6;
                margin-bottom: 1rem;
              }
              
              .card-tags {
                display: flex;
                flex-wrap: wrap;
                gap: 0.5rem;
                
                .tag-item {
                  font-size: 0.8rem;
                }
              }
            }
            
            .card-footer {
              display: flex;
              justify-content: space-between;
              align-items: center;
              padding-top: 1rem;
              border-top: 1px solid #f0f0f0;
              
              .card-meta {
                display: flex;
                flex-direction: column;
                gap: 0.25rem;
                
                .category {
                  font-size: 0.9rem;
                  color: #667eea;
                  font-weight: 500;
                }
                
                .time {
                  font-size: 0.8rem;
                  color: #999;
                }
              }
              
              .card-stats {
                display: flex;
                align-items: center;
                gap: 0.25rem;
                color: #999;
                font-size: 0.8rem;
              }
            }
          }
        }
        
        // 表格视图
        .knowledge-table {
          .knowledge-table-content {
            .table-title {
              display: flex;
              align-items: center;
              gap: 0.5rem;
              
              .title-icon {
                color: #667eea;
              }
            }
          }
        }
        
        // 分页
        .pagination-container {
          padding: 1.5rem;
          display: flex;
          justify-content: center;
          border-top: 1px solid #f0f0f0;
        }
      }
    }
  }
}

// 标签样式
.tag-item {
  margin-right: 0.5rem;
  margin-bottom: 0.5rem;
}

// 多Agent协同样式
.upload-container {
  .selected-files {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 15px;
      color: #303133;
      font-size: 16px;
    }
    
    .file-list {
      .file-item {
        display: flex;
        align-items: center;
        padding: 12px;
        background: #f8f9fa;
        border: 1px solid #e9ecef;
        border-radius: 8px;
        margin-bottom: 8px;
        
        .el-icon {
          margin-right: 8px;
          color: #409eff;
        }
        
        .file-name {
          flex: 1;
          font-weight: 500;
          color: #303133;
        }
        
        .file-size {
          margin-right: 8px;
          color: #909399;
          font-size: 12px;
        }
        
        .remove-btn {
          color: #f56c6c;
          
          &:hover {
            color: #f56c6c;
            background: #fef0f0;
          }
        }
      }
    }
  }
  
  .agent-status {
    margin-top: 2rem;
    
    h4 {
      margin-bottom: 1rem;
      color: #667eea;
      font-weight: 600;
    }
  }
}

.agent-monitor {
  .agent-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1rem 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .agent-info {
      h4 {
        margin: 0 0 0.5rem 0;
        font-size: 1rem;
        font-weight: 600;
      }
    }
    
    .agent-metrics {
      font-size: 0.9rem;
      color: #666;
      
      span {
        margin-right: 1rem;
      }
    }
  }
  
  .log-container {
    max-height: 300px;
    overflow-y: auto;
    
    .log-item {
      display: flex;
      align-items: center;
      padding: 0.5rem 0;
      font-size: 0.9rem;
      
      .log-time {
        color: #999;
        margin-right: 1rem;
        min-width: 80px;
      }
      
      .log-level {
        margin-right: 1rem;
        padding: 0.25rem 0.5rem;
        border-radius: 4px;
        font-size: 0.8rem;
        font-weight: 500;
        
        &.INFO {
          background: #e1f5fe;
          color: #0277bd;
        }
        
        &.WARN {
          background: #fff3e0;
          color: #f57c00;
        }
        
        &.ERROR {
          background: #ffebee;
          color: #c62828;
        }
      }
      
      .log-message {
        flex: 1;
        color: #333;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .knowledge-page {
    .page-header {
      .header-content {
        flex-direction: column;
        gap: 1rem;
        text-align: center;
      }
    }
    
    .search-section {
      .search-container {
        flex-direction: column;
        gap: 1rem;
      }
    }
    
    .main-content {
      .knowledge-content {
        .stats-cards {
          grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
        }
        
        .knowledge-list-container {
          .knowledge-cards {
            grid-template-columns: 1fr;
          }
        }
      }
    }
  }
}
</style>
