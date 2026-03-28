<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <!-- 库存预警卡片 - 仅对业务员显示 -->
      <el-col :span="6" v-if="userStore.user?.role === 'salesman'">
        <el-card class="stat-card" @click="goToInventoryManagement">
          <div class="stat-item" style="cursor: pointer;">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="30"><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingTasks }}</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 设计项目数量卡片 - 对设计师和采购员显示 -->
      <el-col :span="6" v-else-if="userStore.user?.role === 'buyer'">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon size="30"><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.designProjects }}</div>
              <div class="stat-label">设计项目数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 管理员卡片 - 保持不变 -->
      <el-col :span="6" v-else>
        <el-card class="stat-card" @click="goToInventoryManagement">
          <div class="stat-item" style="cursor: pointer;">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="30"><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingTasks }}</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6" v-if="userStore.user?.role === 'admin'">
        <el-card class="stat-card" @click="goToNotificationCenter">
          <div class="stat-item" style="cursor: pointer;">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="30"><Bell /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ unreadCount || 0 }}</div>
              <div class="stat-label">未读消息</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6" v-else>
        <el-card class="stat-card" @click="goToNotificationCenter">
          <div class="stat-item" style="cursor: pointer;">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="30"><Bell /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ unreadCount || 0 }}</div>
              <div class="stat-label">未读消息</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon size="30"><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.activeProjects }}</div>
              <div class="stat-label">进行中项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <!-- 管理员显示系统用户数，其他角色显示本月采购额 -->
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" :style="userStore.user?.role === 'admin' ? 'background: #67c23a;' : 'background: #f56c6c;'">
              <el-icon size="30" v-if="userStore.user?.role === 'admin'"><User /></el-icon>
              <el-icon size="30" v-else><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value" v-if="userStore.user?.role === 'admin'">{{ overviewStats.userCount }}</div>
              <div class="stat-value" v-else>{{ stats.monthlyPurchase }}</div>
              <div class="stat-label" v-if="userStore.user?.role === 'admin'">系统用户数</div>
              <div class="stat-label" v-else>本月采购额 (万元)</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 近期需求单状态 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>近期需求单状态</span>
              <el-button text @click="goToRequirementManagement">查看全部</el-button>
            </div>
          </template>
          <div v-if="recentRequirements.length === 0" class="no-requirements">
            <el-empty description="您还没有创建任何需求单" />
            <el-button type="primary" size="small" @click="goToRequirementManagement" style="margin-top: 16px;">创建需求单</el-button>
          </div>
          <el-table v-else :data="recentRequirements" style="width: 100%" size="small">
            <el-table-column prop="code" label="单号" min-width="150" :show-overflow-tooltip="true" />
            <el-table-column prop="project" label="所属项目" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="date" label="提交时间" width="140">
              <template #default="scope">
                {{ formatDateTime(scope.row.date) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 热门辅料推荐 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>热门辅料推荐</span>
              <el-button text @click="goToMaterialLibrary">去辅料库</el-button>
            </div>
          </template>
          <div class="hot-materials">
            <div v-for="item in hotMaterials" :key="item.id" class="material-item">
              <el-image 
                :src="getProcessedImageUrl(item)" 
                fit="cover" 
                class="material-img"
                :alt="item.name"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon class="image-icon"><Picture /></el-icon>
                    <div class="image-text">无图片</div>
                  </div>
                </template>
              </el-image>
              <div class="material-info">
                <div class="material-name">{{ item.name }}</div>
                <div class="material-price">¥{{ item.price }}</div>
                <div class="material-stock" :style="{ color: item.stock > 0 ? '#67c23a' : '#f56c6c' }">
                  {{ item.stock > 0 ? '有库存' : '缺货' }}
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 进行中项目 / 低库存产品列表 / 角色相关内容 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span v-if="userStore.user?.role === 'buyer'">设计项目进度</span>
              <span v-else-if="userStore.user?.role === 'salesman'">进行中项目</span>
              <span v-else>低库存产品</span>
              <el-button v-if="userStore.user?.role !== 'admin'" text @click="goToProjectManagement">查看全部</el-button>
              <el-button v-else text @click="goToMaterialLibrary">查看全部</el-button>
            </div>
          </template>
          <!-- 设计师和采购员显示设计项目进度 -->
          <div v-if="userStore.user?.role === 'buyer'" class="project-list">
            <div v-for="project in activeProjects" :key="project.id" class="project-item card">
              <div class="project-header">
                <div class="project-name">{{ project.projectName }}</div>
                <el-tag type="primary" class="project-status">{{ project.status }}</el-tag>
              </div>
              <div class="project-info">
                <div class="project-client">客户: {{ project.clientName }}</div>
                <div class="project-progress">
                  <div class="progress-label">设计进度: {{ project.progress }}%</div>
                  <el-progress :percentage="project.progress" :stroke-width="8" :show-text="false" />
                </div>
                <div class="project-deadline">
                  <el-icon class="deadline-icon"><Clock /></el-icon>
                  <span>截止日期: {{ project.endDate }}</span>
                </div>
              </div>
            </div>
            <div v-if="activeProjects.length === 0" class="no-projects">
              <el-empty description="暂无设计项目" />
            </div>
          </div>
          <!-- 业务员显示进行中项目 -->
          <div v-else-if="userStore.user?.role === 'salesman'" class="project-list">
            <div v-for="project in activeProjects" :key="project.id" class="project-item card">
              <div class="project-header">
                <div class="project-name">{{ project.projectName }}</div>
                <el-tag type="primary" class="project-status">{{ project.status }}</el-tag>
              </div>
              <div class="project-info">
                <div class="project-client">客户: {{ project.clientName }}</div>
                <div class="project-progress">
                  <div class="progress-label">项目进度: {{ project.progress }}%</div>
                  <el-progress :percentage="project.progress" :stroke-width="8" :show-text="false" />
                </div>
                <div class="project-deadline">
                  <el-icon class="deadline-icon"><Clock /></el-icon>
                  <span>截止日期: {{ project.endDate }}</span>
                </div>
              </div>
            </div>
            <div v-if="activeProjects.length === 0" class="no-projects">
              <el-empty description="暂无进行中项目" />
            </div>
          </div>
          <!-- 管理员显示低库存产品列表 -->
          <div v-else class="inventory-alerts">
            <div v-for="product in lowStockProducts" :key="product.id" class="alert-item card">
              <div class="alert-icon">
                <el-icon size="20" style="color: #f56c6c;"><Warning /></el-icon>
              </div>
              <div class="alert-content">
                <div class="alert-name">{{ product.productName }}</div>
                <div class="alert-stock-info">
                  <div class="stock-item">
                    <span class="stock-label">当前库存:</span>
                    <span class="stock-value warning">{{ product.stock || 0 }}</span>
                  </div>
                  <div class="stock-item">
                    <span class="stock-label">预警阈值:</span>
                    <span class="stock-value normal">{{ (product.stockThreshold || product.stock_threshold || 500) - (product.alertRange || product.alert_range || 50) }}</span>
                  </div>
                </div>
                <div class="stock-progress">
                  <el-progress 
                    :percentage="Math.min(100, ((product.stock || 0) / ((product.stockThreshold || product.stock_threshold || 500) - (product.alertRange || product.alert_range || 50))) * 100)" 
                    :stroke-width="8" 
                    :color="(product.stock || 0) < ((product.stockThreshold || product.stock_threshold || 500) - (product.alertRange || product.alert_range || 50)) ? '#f56c6c' : '#67c23a'" 
                  />
                </div>
              </div>
            </div>
            <div v-if="lowStockProducts.length === 0" class="no-alerts">
              <el-empty description="暂无库存预警" />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 角色相关卡片 -->
      <el-col :span="12">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span v-if="userStore.user?.role === 'buyer'">设计方案概览</span>
              <span v-else-if="userStore.user?.role === 'salesman'">销售业绩概览</span>
              <span v-else>系统概览</span>
              <el-button v-if="userStore.user?.role === 'buyer'" text @click="goToProjectManagement">查看全部</el-button>
              <el-button v-else-if="userStore.user?.role === 'salesman'" text @click="goToDataAnalysis">查看全部</el-button>
            </div>
          </template>

          <!-- 采购员显示设计方案概览 -->
          <div v-if="userStore.user?.role === 'buyer'" class="personal-projects">
            <div v-for="project in activeProjects" :key="project.id" class="project-item card">
              <div class="project-header">
                <div class="project-name">{{ project.projectName }}</div>
                <el-tag type="success" class="project-status">设计方案</el-tag>
              </div>
              <div class="project-info">
                <div class="project-client">客户: {{ project.clientName }}</div>
                <div class="project-progress">
                  <div class="progress-label">方案完成度: {{ project.progress }}%</div>
                  <el-progress :percentage="project.progress" :stroke-width="8" :show-text="false" />
                </div>
                <div class="project-deadline">
                  <el-icon class="deadline-icon"><Clock /></el-icon>
                  <span>截止日期: {{ project.endDate }}</span>
                </div>
              </div>
            </div>
            <div v-if="activeProjects.length === 0" class="no-projects">
              <el-empty description="暂无设计方案" />
            </div>
          </div>
          <!-- 业务员显示销售业绩概览 -->
          <div v-else-if="userStore.user?.role === 'salesman'" class="personal-projects">
            <div class="sales-overview">
              <div class="sales-item">
                <div class="sales-label">本月销售额</div>
                <div class="sales-value">¥{{ salesPerformance.monthlySales.toFixed(2) }}万</div>
              </div>
              <div class="sales-item">
                <div class="sales-label">本月订单数</div>
                <div class="sales-value">{{ salesPerformance.orderCount }}单</div>
              </div>
              <div class="sales-item">
                <div class="sales-label">客户数量</div>
                <div class="sales-value">{{ salesPerformance.customerCount }}个</div>
              </div>
            </div>
          </div>
          <!-- 管理员显示系统概览 -->
          <div v-else class="personal-projects">
            <div class="system-overview">
              <div class="system-item">
                <div class="system-label">用户数量</div>
                <div class="system-value">{{ overviewStats.userCount }}人</div>
              </div>
              <div class="system-item">
                <div class="system-label">项目数量</div>
                <div class="system-value">{{ overviewStats.projectCount }}个</div>
              </div>
              <div class="system-item">
                <div class="system-label">辅料种类</div>
                <div class="system-value">{{ overviewStats.productCount }}种</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 常用辅料 -->
    <el-row v-if="userStore.user?.role !== 'admin'" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>常用辅料</span>
              <el-button text @click="goToMaterialLibrary">去辅料库</el-button>
            </div>
          </template>
          <div class="hot-materials">
            <div v-for="item in hotMaterials" :key="item.id" class="material-item">
              <el-image 
                :src="getProcessedImageUrl(item)" 
                fit="cover" 
                class="material-img"
                :alt="item.name"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon class="image-icon"><Picture /></el-icon>
                    <div class="image-text">无图片</div>
                  </div>
                </template>
              </el-image>
              <div class="material-info">
                <div class="material-name">{{ item.name }}</div>
                <div class="material-price">¥{{ item.price }}</div>
                <div class="material-stock" :style="{ color: item.stock > 0 ? '#67c23a' : '#f56c6c' }">
                  {{ item.stock > 0 ? '有库存' : '缺货' }}
                </div>
              </div>
            </div>
            <div v-if="hotMaterials.length === 0" class="no-materials">
              <el-empty description="暂无常用辅料" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>


  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getProductList } from '@/api/product'
import { getProjectList } from '@/api/project'
import { getRequirementList } from '@/api/requirement'
import { getNoticeList } from '@/api/notice'
import { getOverviewStatistics, getMonthlyPurchaseAmount, getSalesPerformance } from '@/api/statistics'
import { getProcessedImageUrl } from '@/utils/imageProcessor'
import { List, Warning, Document, Money, Clock, Picture, Bell, User } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const unreadCount = ref(0)

const stats = ref({
  pendingTasks: 5,

  activeProjects: 8,
  monthlyPurchase: 12.5,
  personalTasks: 3,
  designProjects: 6, // 设计师的设计项目数
  pendingRequirements: 4 // 采购员的待处理需求数
})

const goToNotificationCenter = () => {
  router.push('/notification-center')
}

const loadNotifications = async () => {
  try {
    const response = await getNoticeList(userStore.user?.id || 0, 10)
    if (response.code === 200) {
      unreadCount.value = response.data?.filter(notice => notice.isRead === 0).length || 0
    }
  } catch (error) {
    console.error('加载通知失败:', error)
  }
}

const recentRequirements = ref([
  { code: 'REQ20231201', project: '2024春季新品研发', status: '待审核', date: '2023-12-01' },
  { code: 'REQ20231202', project: '经典款补货', status: '已通过', date: '2023-12-02' },
  { code: 'REQ20231203', project: '高端定制系列', status: '审核中', date: '2023-12-03' },
  { code: 'REQ20231204', project: '童装系列', status: '待审核', date: '2023-12-04' }
])

const hotMaterials = ref([
  { id: 1, name: '纯棉面料 40S', price: '25.00', image: 'https://via.placeholder.com/80' },
  { id: 2, name: 'YKK 拉链 5号', price: '2.50', image: 'https://via.placeholder.com/80' },
  { id: 3, name: '天然牛角扣', price: '5.00', image: 'https://via.placeholder.com/80' },
  { id: 4, name: '蕾丝花边 5cm', price: '8.00', image: 'https://via.placeholder.com/80' }
])



const activeProjects = ref([
  { id: 1, projectName: '2024春季新款夹克研发', clientName: 'XYZ服饰有限公司', status: '进行中', progress: 65, endDate: '2024-03-30' },
  { id: 2, projectName: '高端定制西装订单', clientName: '个人客户-李先生', status: '进行中', progress: 85, endDate: '2024-01-15' },
  { id: 3, projectName: '2024夏季连衣裙系列', clientName: 'ABC时尚', status: '进行中', progress: 30, endDate: '2024-06-15' }
])

const lowStockProducts = ref([])

// 辅料使用统计数据
const materialUsageStats = ref([
  { type: '面料', quantity: 1200, unit: '米', percentage: 80, color: '#409eff' },
  { type: '拉链', quantity: 500, unit: '条', percentage: 60, color: '#67c23a' },
  { type: '纽扣', quantity: 3000, unit: '颗', percentage: 90, color: '#e6a23c' },
  { type: '蕾丝', quantity: 800, unit: '米', percentage: 50, color: '#f56c6c' }
])

// 常用辅料数据
const topMaterials = ref([
  { id: 1, name: '纯棉面料 40S', usage: 15 },
  { id: 2, name: 'YKK 拉链 5号', usage: 23 },
  { id: 3, name: '天然牛角扣', usage: 18 },
  { id: 4, name: '蕾丝花边 5cm', usage: 12 }
])

const getStatusType = (status) => {
  const map = {
    '待审核': 'warning',
    '已通过': 'success',
    '审核中': 'primary',
    '已驳回': 'danger',
    '待审核': 'info'
  }
  return map[status] || 'info'
}

// 格式化日期时间为24小时制
const formatDateTime = (dateString) => {
  if (!dateString) return ''
  
  const date = new Date(dateString)
  if (isNaN(date.getTime())) return dateString
  
  // 格式化日期时间为 yyyy-MM-dd HH:mm:ss 格式
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 导航函数
const goToRequirementManagement = () => {
  router.push('/requirement-management')
}

const goToMaterialLibrary = () => {
  router.push('/material-library')
}

const goToProjectManagement = () => {
  router.push('/project-scheme')
}

const goToInventoryManagement = () => {
  router.push('/material-library')
}



// 系统概览数据
const overviewStats = ref({
  userCount: 0,
  projectCount: 0,
  productCount: 0
})

// 销售业绩数据
const salesPerformance = ref({
  monthlySales: 0,
  orderCount: 0,
  customerCount: 0
})

onMounted(async () => {
  // 清空初始Mock数据，准备显示真实数据或空状态
  recentRequirements.value = []
  activeProjects.value = []
  
  // 加载未读消息数量
  await loadNotifications()
  
  // 加载系统概览统计数据
  try {
    console.log('加载系统概览数据')
    const statsResponse = await getOverviewStatistics()
    console.log('系统概览数据响应:', statsResponse)
    if (statsResponse.code === 200 && statsResponse.data) {
      overviewStats.value = {
        userCount: statsResponse.data.userCount || 0,
        projectCount: statsResponse.data.projectCount || 0,
        productCount: statsResponse.data.productCount || 0
      }
    }
  } catch (error) {
    console.error('加载系统概览数据失败:', error)
  }
  
  // 加载本月采购额数据
  if (userStore.user?.role !== 'admin') {
    try {
      console.log('加载本月采购额数据')
      const purchaseResponse = await getMonthlyPurchaseAmount()
      console.log('本月采购额数据响应:', purchaseResponse)
      if (purchaseResponse.code === 200 && purchaseResponse.data) {
        console.log('本月采购额:', purchaseResponse.data.monthlyAmount)
        stats.value.monthlyPurchase = purchaseResponse.data.monthlyAmount || 0
      }
    } catch (error) {
      console.error('加载本月采购额失败:', error)
    }
    
    // 加载销售业绩数据（仅对业务员）
    if (userStore.user?.role === 'salesman') {
      try {
        const salesResponse = await getSalesPerformance(userStore.user?.id)
        console.log('销售业绩数据响应:', salesResponse)
        if (salesResponse.code === 200 && salesResponse.data) {
          salesPerformance.value = {
            monthlySales: salesResponse.data.monthlySales || 0,
            orderCount: salesResponse.data.orderCount || 0,
            customerCount: salesResponse.data.customerCount || 0
          }
        }
      } catch (error) {
        console.error('加载销售业绩数据失败:', error)
      }
    }
  }
  
  // 尝试获取真实数据
  try {
    const products = await getProductList()
    
    // 获取进行中项目 - 管理员查看所有，非管理员只查看自己相关的
    const projectsParams = {
      status: '进行中',
      page: 1,
      pageSize: 10
    }
    // 非管理员用户可以添加筛选条件，这里假设项目有创建者字段
    if (userStore.user?.role !== 'admin') {
      // 实际项目中可能需要根据用户角色和权限来过滤项目
      // 这里暂时不添加筛选条件，保持所有用户都能看到所有进行中项目
    }
    const projects = await getProjectList(projectsParams)
    
    // 管理员查看所有需求单，非管理员只查看自己创建的
    const requirementsParams = {
      page: 1,
      pageSize: 5
    }
    // 非管理员用户才添加creatorId参数，管理员查看所有需求单
    if (userStore.user?.role !== 'admin') {
      requirementsParams.creatorId = userStore.user?.userId || 1
    }
    const requirements = await getRequirementList(requirementsParams)
    
    // 更新近期需求单状态
    if (requirements.data && requirements.data.records && requirements.data.records.length > 0) {
      recentRequirements.value = requirements.data.records.map(req => ({
        code: req.requirementCode,
        project: req.projectName,
        status: req.status === 'pending' ? '待审核' : 
               req.status === 'approved' ? '已通过' : 
               req.status === 'rejected' ? '已驳回' : 
               req.status === 'negotiating' ? '议价中' : 
               req.status === 'negotiating_pending' ? '议价待审核' : 
               req.status === 'confirmed' ? '已确认' : 
               req.status === 'cancelled' ? '已取消' : req.status,
        date: req.createTime
      }))
    }
    
    // 简单的库存预警逻辑

    
    // 热门辅料可以用真实商品替换部分
    if (products.data && products.data.length > 0) {
      hotMaterials.value = products.data.slice(0, 4).map(p => ({
        id: p.id,
        name: p.productName,
        price: p.price,
        image: p.image || p.imageUrl || p.images, // 使用真实的图片字段
        stock: p.stock || 0
      }))
      
      // 计算库存预警数量
      const lowStockItems = products.data.filter(p => {
        const stock = p.stock || 0
        const stockThreshold = p.stockThreshold || p.stock_threshold || 500
        const alertRange = p.alertRange || p.alert_range || 50
        const lowerThreshold = stockThreshold - alertRange
        return stock < lowerThreshold
      })
      stats.value.pendingTasks = lowStockItems.length
      lowStockProducts.value = lowStockItems
    } else {
      // 没有产品数据时，库存预警数量为0
      stats.value.pendingTasks = 0
    }
    
    // 更新进行中项目数据
    if (projects.data && projects.data.length > 0) {
      stats.value.activeProjects = projects.data.length
      activeProjects.value = projects.data.slice(0, 3).map(p => ({
        id: p.id,
        projectName: p.projectName,
        clientName: p.clientName,
        status: p.status,
        progress: Math.floor(Math.random() * 100), // 模拟进度
        endDate: p.endDate
      }))
    } else {
      // 没有进行中项目时，更新统计数据
      stats.value.activeProjects = 0
    }
    
    // 更新个人待办任务统计
    // 这里使用模拟数据，实际项目中应该从API获取
    if (userStore.user?.role !== 'admin') {
      // 模拟个人待办任务数量
      stats.value.personalTasks = Math.floor(Math.random() * 5) + 1
      
      // 为设计师和采购员添加设计项目数
      if (userStore.user?.role === 'designer' || userStore.user?.role === 'buyer') {
        // 模拟设计项目数量
        stats.value.designProjects = Math.floor(Math.random() * 8) + 1
      }
      
      // 为采购员添加待处理需求数
      if (userStore.user?.role === 'buyer') {
        // 模拟待处理需求数量
        stats.value.pendingRequirements = Math.floor(Math.random() * 6) + 1
      }
      
      // 为设计师添加辅料使用统计数据
      if (userStore.user?.role === 'designer') {
        // 模拟辅料使用统计数据
        // 实际项目中应该从API获取
        materialUsageStats.value = [
          { type: '面料', quantity: Math.floor(Math.random() * 1000) + 500, unit: '米', percentage: Math.floor(Math.random() * 100), color: '#409eff' },
          { type: '拉链', quantity: Math.floor(Math.random() * 300) + 200, unit: '条', percentage: Math.floor(Math.random() * 100), color: '#67c23a' },
          { type: '纽扣', quantity: Math.floor(Math.random() * 2000) + 1000, unit: '颗', percentage: Math.floor(Math.random() * 100), color: '#e6a23c' },
          { type: '蕾丝', quantity: Math.floor(Math.random() * 500) + 300, unit: '米', percentage: Math.floor(Math.random() * 100), color: '#f56c6c' }
        ]
        
        // 模拟常用辅料数据
        topMaterials.value = [
          { id: 1, name: '纯棉面料 40S', usage: Math.floor(Math.random() * 20) + 10 },
          { id: 2, name: 'YKK 拉链 5号', usage: Math.floor(Math.random() * 20) + 10 },
          { id: 3, name: '天然牛角扣', usage: Math.floor(Math.random() * 20) + 10 },
          { id: 4, name: '蕾丝花边 5cm', usage: Math.floor(Math.random() * 20) + 10 }
        ]
      }
    }
    
    // 更新待办任务统计 - 暂时使用Mock数据
    // stats.value.pendingTasks = 计算真实待办任务数量
  } catch (e) {
    // 静默处理错误，避免控制台输出干扰
    // 错误时保持空状态，不显示Mock数据
    recentRequirements.value = []
    activeProjects.value = []
    stats.value.activeProjects = 0
    if (userStore.user?.role !== 'admin') {
      stats.value.personalTasks = 0
      if (userStore.user?.role === 'buyer') {
        stats.value.pendingRequirements = 0
      }
    }
  }
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}
.stat-card {
  height: 100px;
}
.stat-item {
  display: flex;
  align-items: center;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 20px;
}
.stat-content .stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
.dashboard-card {
  height: 280px;
  overflow: auto;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

/* 确保空状态下容器保持固定高度且不显示滚动条 */
.no-projects,
.no-requirements,
.no-alerts {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden !important;
}

/* 当容器中只有空状态元素时，不显示滚动条 */
.dashboard-card:has(.no-projects),
.dashboard-card:has(.no-requirements),
.dashboard-card:has(.no-alerts) {
  overflow: hidden !important;
}

/* 确保热门辅料推荐区域也保持固定高度 */
.hot-materials {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 10px 0;
  overflow: hidden;
}

/* 确保表格区域也保持固定高度 */
.el-table {
  flex: 1;
  overflow: hidden;
}

/* 确保项目列表区域保持固定高度 */
.project-list,
.inventory-alerts {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 6px 0;
  overflow: auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.hot-materials {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}
.material-item {
  width: calc(50% - 10px);
  display: flex;
  align-items: center;
  border: 1px solid #ebeef5;
  padding: 10px;
  border-radius: 4px;
}
.material-img {
  width: 60px;
  height: 60px;
  margin-right: 10px;
  border-radius: 4px;
}

.image-error {
  width: 60px;
  height: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.image-icon {
  font-size: 20px;
  color: #909399;
  margin-bottom: 4px;
}

.image-text {
  font-size: 10px;
  color: #909399;
  text-align: center;
  padding: 0 4px;
}
.material-name {
  font-weight: bold;
  font-size: 14px;
}
.material-price {
  color: #f56c6c;
  margin-top: 5px;
}
.chart-placeholder {
  height: 200px;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding-bottom: 20px;
}
.bar-chart {
  display: flex;
  width: 100%;
  height: 100%;
  align-items: flex-end;
  justify-content: space-around;
}
.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.bar {
  width: 40px;
  border-radius: 4px 4px 0 0;
  transition: height 0.5s;
}
.label {
  margin-top: 10px;
  font-size: 12px;
  color: #606266;
}

/* 美化进行中项目 */
.project-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 6px 0;
}

.project-item.card {
  background-color: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.project-item.card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
  border-color: #d9e8f4;
}

.project-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.project-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 70%;
}

.project-status {
  font-size: 11px;
}

.project-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.project-client {
  font-size: 13px;
  color: #606266;
}

.project-progress {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.progress-label {
  font-size: 13px;
  color: #606266;
}

.project-deadline {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
}

.deadline-icon {
  color: #e6a23c;
  font-size: 14px;
}

.no-projects {
  text-align: center;
  padding: 30px 0;
}

/* 近期需求单空状态 */
.no-requirements {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}

/* 库存预警美化 */
.inventory-alerts {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 6px 0;
}

.alert-item.card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  background-color: #fdf6ec;
  border: 1px solid #fdebd0;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.alert-item.card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #fcd594;
}

.alert-icon {
  margin-top: 2px;
}

.alert-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.alert-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.alert-stock-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stock-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.stock-label {
  color: #606266;
}

.stock-value.warning {
  color: #f56c6c;
  font-weight: 500;
}

.stock-value.normal {
  color: #67c23a;
  font-weight: 500;
}

.stock-progress {
  margin-top: 4px;
}

.no-alerts {
  text-align: center;
  padding: 40px 0;
}

/* 个人项目进度概览 */
.personal-projects {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 6px 0;
  overflow: auto;
}

/* 销售业绩概览 */
.sales-overview {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.sales-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.sales-label {
  font-size: 14px;
  color: #606266;
}

.sales-value {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

/* 系统概览 */
.system-overview {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.system-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.system-label {
  font-size: 14px;
  color: #606266;
}

.system-value {
  font-size: 20px;
  font-weight: bold;
  color: #67c23a;
}

/* 辅料使用统计 */
.material-usage-stats {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
  overflow: auto;
}

.stats-header h4 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.stats-subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.usage-chart {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.usage-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.usage-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.usage-type {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.usage-value {
  font-size: 14px;
  color: #606266;
}

.usage-bar {
  height: 10px;
  background-color: #e4e7ed;
  border-radius: 5px;
  overflow: hidden;
}

.usage-bar .bar {
  height: 100%;
  border-radius: 5px;
  transition: width 0.5s ease;
}

.top-materials h5 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}

.top-materials-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.top-material-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background-color: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.top-material-item .material-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.top-material-item .material-usage {
  font-size: 14px;
  color: #606266;
}

/* 常用辅料 */
.no-materials {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden !important;
  padding: 40px 0;
}
</style>
