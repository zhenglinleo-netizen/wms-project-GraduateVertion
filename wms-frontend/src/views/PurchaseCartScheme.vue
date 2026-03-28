<template>
  <div class="purchase-cart-scheme">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>采购车与项目方案管理</span>
        </div>
      </template>

      <!-- 标签页切换 -->
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <!-- 采购车标签页 -->
        <el-tab-pane label="采购车" name="cart">
          <!-- 采购车搜索栏 -->
          <el-form :inline="true" :model="cartFilters" class="search-form">
            <el-form-item label="关键词">
              <el-input v-model="cartFilters.keyword" placeholder="辅料名称/编码" clearable />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="cartFilters.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="待处理" value="待处理" />
                <el-option label="已处理" value="已处理" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadCartData">查询</el-button>
              <el-button @click="resetCartFilters">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 采购车列表 -->
          <el-table 
            :data="cartList" 
            border 
            style="width: 100%" 
            v-loading="cartLoading"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column label="辅料图片" width="80">
              <template #default="{ row }">
                <div class="material-image-container">
                  <el-image 
                    :src="row.imageUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=material%20thumbnail%20placeholder&image_size=square'" 
                    fit="cover" 
                    class="material-image"
                    :preview-src-list="row.imageUrl ? [row.imageUrl] : []"
                    preview-teleported
                  />
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="materialName" label="辅料名称" min-width="180" />
            <el-table-column prop="materialCode" label="辅料编码" width="120" />
            <el-table-column prop="quantity" label="数量" width="150">
              <template #default="{ row }">
                <div class="quantity-control">
                  <el-input-number 
                    v-model="row.quantity" 
                    :min="50" 
                    :step="50" 
                    @change="updateQuantity(row)" 
                    style="width: 120px;"
                  />
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">
                ¥{{ row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="purpose" label="用途" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.purpose" placeholder="请输入用途" @blur="updatePurpose(row)" style="width: 100%" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleCartItemEdit(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="handleCartItemDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 采购车底部操作 -->
          <div class="cart-footer" v-if="cartList.length > 0">
            <div class="batch-operations">
              <span>已选择 {{ selectedItems.length }} 项</span>
              <el-button size="small" @click="batchDelete" :disabled="selectedItems.length === 0">批量删除</el-button>
            </div>
            <div class="cart-actions">
              <el-button type="primary" @click="handleGenerateScheme">生成项目方案</el-button>
              <el-button type="warning" @click="handleClearCart">清空采购车</el-button>
            </div>
          </div>
        </el-tab-pane>

        <!-- 项目方案管理标签页 -->
        <el-tab-pane label="项目方案管理" name="scheme">
          <!-- 搜索栏 -->
          <el-form :inline="true" :model="schemeFilters" class="search-form">
            <el-form-item label="关键词">
              <el-input v-model="schemeFilters.keyword" placeholder="项目名称/客户" clearable />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="schemeFilters.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="未开始" value="未开始" />
                <el-option label="进行中" value="进行中" />
                <el-option label="已完成" value="已完成" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadSchemeData">查询</el-button>
              <el-button @click="resetSchemeFilters">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 项目操作栏 -->
          <div class="scheme-header" style="margin-bottom: 15px; display: flex; justify-content: space-between; align-items: center;">
            <h3 style="margin: 0;">项目方案列表</h3>
            <el-button type="primary" @click="handleCreateProject">新建项目</el-button>
          </div>

          <!-- 项目列表 -->
          <el-table 
            :data="projectList" 
            border 
            style="width: 100%" 
            v-loading="schemeLoading"
          >
            <el-table-column prop="projectName" label="项目名称" min-width="180" />
            <el-table-column prop="description" label="描述" min-width="200">
              <template #default="{ row }">
                <span class="project-description">{{ row.description || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="关联辅料数" width="120">
              <template #default="{ row }">
                {{ row.materials?.length || 0 }}
              </template>
            </el-table-column>
            <el-table-column label="周期" width="220">
              <template #default="{ row }">
                {{ row.startDate }} ~ {{ row.endDate }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="250" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleProjectDetail(row)">查看详情</el-button>
                <el-button link type="primary" size="small" @click="handleEdit(row)" :disabled="row.fromCart">编辑</el-button>
                <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 项目编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" append-to-body>
      <el-form :model="form" label-width="80px" @submit.prevent="handleSubmit">
        <el-form-item label="项目名称" required>
          <el-input v-model="form.projectName" />
        </el-form-item>
        <el-form-item label="客户名称" :required="userStore.user?.role === 'admin'">
          <el-input v-model="form.clientName" :readonly="userStore.user?.role !== 'admin'" :placeholder="userStore.user?.role === 'admin' ? '请输入客户名称' : ''" />
        </el-form-item>
        <el-form-item label="起止日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="状态" v-if="form.id">
          <el-select v-model="form.status">
            <el-option label="未开始" value="未开始" />
            <el-option label="进行中" value="进行中" />
            <el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 项目详情弹窗 -->
    <el-dialog v-model="projectDetailDialogVisible" title="项目方案详情" width="800px" append-to-body>
      <div v-if="currentProject" class="scheme-detail">
        <h3 style="margin-bottom: 5px;">{{ currentProject.projectName }}</h3>
        <p class="scheme-status">状态：<el-tag :type="getStatusType(currentProject.status)">{{ currentProject.status }}</el-tag></p>
        <p class="scheme-note" v-if="currentProject.description">{{ currentProject.description }}</p>
        
        <el-divider content-position="left" style="margin: 10px 0;">辅料列表</el-divider>
        
        <!-- 卡片式辅料列表 -->
        <div v-if="currentProject.materials && currentProject.materials.length > 0" class="material-card-list">
          <el-card v-for="(material, index) in currentProject.materials" :key="index" class="material-card">
            <div class="card-content-wrapper">
              <!-- 辅料图片 -->
              <div class="material-image">
                <el-image 
                  :src="material.image || 'https://via.placeholder.com/120x120?text=No+Image'" 
                  fit="cover" 
                  style="width: 120px; height: 120px; border-radius: 8px;"
                  @error="(e) => { e.target.src = 'https://via.placeholder.com/120x120?text=No+Image' }"
                />
              </div>
              <div class="material-content">
                <div class="card-header-content">
                  <span class="material-name">{{ material.productName }}</span>
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="handleRemoveMaterialFromProject(index)"
                    :disabled="currentProject.status === '已提交' || currentProject.fromCart"
                  >删除</el-button>
                </div>
                <div class="material-info">
                    <div class="info-row">
                      <div class="info-item">
                        <span class="label">编码：</span>
                        <span class="value">{{ material.productCode }}</span>
                      </div>
                      <div class="info-item">
                        <span class="label">分类：</span>
                        <span class="value">{{ getCategoryName(material.category) }}</span>
                      </div>
                      <div class="info-item">
                        <span class="label">规格：</span>
                        <span class="value">{{ material.specification || '-' }}</span>
                      </div>
                      <div class="info-item">
                        <span class="label">单位：</span>
                        <span class="value">{{ material.unit }}</span>
                      </div>
                    </div>
                    <div class="info-row">
                      <div class="info-item">
                        <span class="label">单价：</span>
                        <span class="value price">¥{{ material.price }}</span>
                      </div>
                      <div class="info-item quantity-control">
                        <span class="label">数量：</span>
                        <el-input-number 
                          v-model="material.quantity" 
                          :min="1" 
                          :step="50" 
                          :integer="true"
                          @change="handleUpdateQuantity(material)"
                          :disabled="currentProject.status === '已提交' || currentProject.fromCart"
                          style="width: 120px"
                        />
                      </div>
                    </div>
                  </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <el-empty v-else description="暂无辅料" :image-size="100" />
      </div>
      <template #footer>
        <el-button @click="projectDetailDialogVisible = false">关闭</el-button>
        <el-button type="warning" @click="handleFinalizeProject" :disabled="!currentProject?.materials || currentProject.materials.length === 0 || currentProject.fromCart" v-if="currentProject?.status !== '已确定' && currentProject?.status !== '已提交'">定版方案</el-button>
        <el-button type="primary" @click="handleSubmitRequirement" v-if="currentProject?.status === '已确定' && !currentProject.fromCart">提交采购需求</el-button>
      </template>
    </el-dialog>

    <!-- 采购车编辑弹窗 -->
    <el-dialog v-model="cartEditDialogVisible" title="编辑采购车项" width="400px" append-to-body>
      <el-form :model="cartEditForm" label-width="80px" @submit.prevent="handleCartItemSubmit">
        <el-form-item label="辅料名称" required>
          <el-input v-model="cartEditForm.materialName" readonly />
        </el-form-item>
        <el-form-item label="数量" required>
          <el-input-number v-model="cartEditForm.quantity" :min="1" :step="1" :integer="true" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用途">
          <el-input v-model="cartEditForm.purpose" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="cartEditForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cartEditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCartItemSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 生成项目方案弹窗 -->
    <el-dialog v-model="generateSchemeDialogVisible" title="生成项目方案" width="400px" append-to-body>
      <el-form :model="schemeForm" label-width="80px" @submit.prevent="handleGenerateSchemeSubmit">
        <el-form-item label="项目名称" required>
          <el-input v-model="schemeForm.projectName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="schemeForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateSchemeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateSchemeSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getProjectList, createProject, updateProject, deleteProject, addScheme, updateScheme, getSchemeListByProjectId, deleteScheme, getSchemeItemListBySchemeId, updateSchemeItem, deleteSchemeItem } from '@/api/project'
import { getCategoryList } from '@/api/category'
import { createRequirementFromScheme } from '@/api/requirement'
import { getActiveCart, addItem, updateItem, removeItem, getItems, generateProjectScheme } from '@/api/purchaseCart'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 标签页状态
const activeTab = ref('cart')

// 采购车相关数据
const cartList = ref([])
const cartLoading = ref(false)
const cartFilters = reactive({
  keyword: '',
  status: ''
})
const selectedItems = ref([])
const currentCart = ref(null)

// 项目方案相关数据
const projectList = ref([])
const schemeLoading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const currentProject = ref(null)

// 项目详情弹窗
const projectDetailDialogVisible = ref(false)

// 生成项目方案弹窗
const generateSchemeDialogVisible = ref(false)
const schemeForm = reactive({
  projectName: '',
  remark: ''
})

// 分类列表，用于将分类ID转换为分类名称
const categoryList = ref([])
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

// 获取当前用户信息
const userStore = useUserStore()

const schemeFilters = reactive({
  keyword: '',
  status: '',
  userId: userStore.user?.id || 1 // 默认用户ID为1
})

// 监听用户变化，更新userId
const updateUserId = () => {
  schemeFilters.userId = userStore.user?.userId || 1
}

const form = reactive({
  id: null,
  projectName: '',
  clientName: '',
  description: '',
  status: '未开始',
  startDate: '',
  endDate: '',
  fromCart: false
})

const dateRange = computed({
  get: () => [form.startDate, form.endDate],
  set: (val) => {
    if (val) {
      form.startDate = val[0]
      form.endDate = val[1]
    } else {
      form.startDate = ''
      form.endDate = ''
    }
  }
})

const dialogTitle = computed(() => form.id ? '编辑项目' : '新建项目')

// 采购车编辑表单
const cartEditDialogVisible = ref(false)
const cartEditForm = reactive({
  id: null,
  materialName: '',
  quantity: 1,
  purpose: '',
  remark: ''
})

// 加载采购车数据
const loadCartData = async () => {
  cartLoading.value = true
  try {
    const userId = userStore.user?.id || 1
    // 获取当前用户的活跃采购车
    const cartRes = await getActiveCart(userId)
    if (cartRes.code === 200 && cartRes.data) {
      currentCart.value = cartRes.data
      // 获取采购车中的项目
      const itemsRes = await getItems(cartRes.data.id)
      if (itemsRes.code === 200) {
        cartList.value = itemsRes.data || []
      }
    }
  } catch (error) {
    console.error('加载采购车数据失败:', error)
    ElMessage.error('加载采购车数据失败')
  } finally {
    cartLoading.value = false
  }
}

// 重置采购车过滤器
const resetCartFilters = () => {
  cartFilters.keyword = ''
  cartFilters.status = ''
  loadCartData()
}

// 加载项目方案数据
const loadSchemeData = async () => {
  schemeLoading.value = true
  try {
    // 更新当前用户ID
    updateUserId()
    const res = await getProjectList(schemeFilters)
    if (res.code === 200) {
      projectList.value = res.data
      
      // 获取从购物车生成的项目ID列表
      const cartGeneratedProjects = JSON.parse(localStorage.getItem('cartGeneratedProjects') || '[]')
      
      // 为每个项目获取辅料列表并标记是否从购物车生成
      for (const project of projectList.value) {
        try {
          // 检查project.id是否为有效数值
          if (project.id && project.id !== 'null' && project.id !== 'undefined') {
            // 标记是否从购物车生成
            project.fromCart = cartGeneratedProjects.includes(project.id.toString())
            
            // 获取项目的方案列表
            const schemesRes = await getSchemeListByProjectId(project.id)
            if (schemesRes.code === 200 && schemesRes.data.length > 0) {
              // 获取第一个方案的辅料列表
              const firstScheme = schemesRes.data[0]
              const itemsRes = await getSchemeItemListBySchemeId(firstScheme.id)
              if (itemsRes.code === 200) {
                project.materials = itemsRes.data
              } else {
                project.materials = []
              }
            } else {
              project.materials = []
            }
          } else {
            project.materials = []
          }
        } catch (error) {
          console.error(`获取项目${project.id}的辅料列表失败:`, error)
          project.materials = []
        }
      }
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  } finally {
    schemeLoading.value = false
  }
}

// 重置项目方案过滤器
const resetSchemeFilters = () => {
  schemeFilters.keyword = ''
  schemeFilters.status = ''
  loadSchemeData()
}

// 处理标签页切换
const handleTabClick = (tab) => {
  if (tab.props.name === 'cart') {
    loadCartData()
  } else if (tab.props.name === 'scheme') {
    loadSchemeData()
  }
}

// 新建项目
const handleCreateProject = () => {
  handleAddProject()
}

// 采购车操作
const handleCartItemEdit = (row) => {
  Object.assign(cartEditForm, row)
  cartEditDialogVisible.value = true
}

const handleCartItemDelete = async (row) => {
  ElMessageBox.confirm('确定要从采购车中删除该辅料吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await removeItem(row.id)
      cartList.value = cartList.value.filter(item => item.id !== row.id)
      ElMessage.success('删除成功')
    } catch (error) {
      console.error('删除采购车项失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

const handleCartItemSubmit = async () => {
  if (cartEditForm.quantity < 1) {
    ElMessage.warning('数量必须大于0')
    return
  }
  
  submitting.value = true
  try {
    await updateItem(cartEditForm.id, cartEditForm.quantity)
    cartList.value = cartList.value.map(item => {
      if (item.id === cartEditForm.id) {
        return { ...item, ...cartEditForm }
      }
      return item
    })
    ElMessage.success('更新成功')
    cartEditDialogVisible.value = false
  } catch (error) {
    console.error('更新采购车项失败:', error)
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

// 增加数量
const increaseQuantity = async (row) => {
  try {
    const newQuantity = row.quantity + 50
    await updateItem(row.id, newQuantity)
    row.quantity = newQuantity
    ElMessage.success('数量更新成功')
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('数量更新失败')
  }
}

// 减少数量
const decreaseQuantity = async (row) => {
  if (row.quantity <= 50) {
    ElMessage.warning('数量不能小于50')
    return
  }
  try {
    const newQuantity = row.quantity - 50
    await updateItem(row.id, newQuantity)
    row.quantity = newQuantity
    ElMessage.success('数量更新成功')
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('数量更新失败')
  }
}

// 更新数量
const updateQuantity = async (row) => {
  if (row.quantity < 1) {
    ElMessage.warning('数量必须大于0')
    row.quantity = 1
    return
  }
  try {
    await updateItem(row.id, row.quantity)
    ElMessage.success('数量更新成功')
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('数量更新失败')
  }
}

// 更新用途
const updatePurpose = async (row) => {
  try {
    // 这里可以调用更新用途的API
    ElMessage.success('用途更新成功')
  } catch (error) {
    console.error('更新用途失败:', error)
    ElMessage.error('用途更新失败')
  }
}

// 处理选择变化
const handleSelectionChange = (val) => {
  selectedItems.value = val
}

// 批量删除
const batchDelete = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要删除的辅料')
    return
  }
  
  ElMessageBox.confirm(`确定要删除选中的 ${selectedItems.value.length} 个辅料吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      for (const item of selectedItems.value) {
        await removeItem(item.id)
      }
      cartList.value = cartList.value.filter(item => !selectedItems.value.some(selected => selected.id === item.id))
      selectedItems.value = []
      ElMessage.success('批量删除成功')
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  })
}

// 生成项目方案
const handleGenerateScheme = () => {
  if (cartList.length === 0) {
    ElMessage.warning('采购车为空，无法生成项目方案')
    return
  }
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要生成项目方案的辅料')
    return
  }
  generateSchemeDialogVisible.value = true
}

const handleGenerateSchemeSubmit = async () => {
  if (!schemeForm.projectName) {
    ElMessage.warning('请输入项目名称')
    return
  }
  
  submitting.value = true
  try {
    if (currentCart.value && selectedItems.value.length > 0) {
      // 提取选中的辅料ID
      const selectedItemIds = selectedItems.value.map(item => item.id)
      const res = await generateProjectScheme(currentCart.value.id, schemeForm.projectName, selectedItemIds)
      if (res.code === 200) {
        ElMessage.success('项目方案生成成功')
        generateSchemeDialogVisible.value = false
        // 切换到项目方案标签页
        activeTab.value = 'scheme'
        // 重新加载数据
        const reloadRes = await getProjectList(schemeFilters)
        if (reloadRes.code === 200) {
          // 找到新生成的项目
          const newProject = reloadRes.data.find(p => p.projectName === schemeForm.projectName)
          if (newProject) {
            // 存储到localStorage
            const cartGeneratedProjects = JSON.parse(localStorage.getItem('cartGeneratedProjects') || '[]')
            if (!cartGeneratedProjects.includes(newProject.id.toString())) {
              cartGeneratedProjects.push(newProject.id.toString())
              localStorage.setItem('cartGeneratedProjects', JSON.stringify(cartGeneratedProjects))
            }
          }
        }
        loadSchemeData()
      }
    }
  } catch (error) {
    console.error('生成项目方案失败:', error)
    ElMessage.error('生成项目方案失败')
  } finally {
    submitting.value = false
  }
}

const handleClearCart = async () => {
  ElMessageBox.confirm('确定要清空采购车吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      // 清空采购车中的所有项目
      for (const item of cartList.value) {
        await removeItem(item.id)
      }
      cartList.value = []
      ElMessage.success('采购车已清空')
    } catch (error) {
      console.error('清空采购车失败:', error)
      ElMessage.error('清空采购车失败')
    }
  })
}

// 项目操作
const handleAddProject = async () => {
  // 确保用户信息已加载
  if (!userStore.user) {
    await userStore.initUser()
  }
  
  // 立即填充客户名称，确保表单显示时就有值
  const clientNameValue = userStore.user?.role === 'admin' ? '' : (userStore.user?.company || '未设置')
  
  Object.assign(form, {
    id: null,
    projectName: '',
    clientName: clientNameValue,
    description: '',
    status: '未开始',
    startDate: '',
    endDate: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  // 非管理员用户的客户名称设置为当前用户所属公司，管理员可以编辑原有客户名称
  if (userStore.user?.role !== 'admin') {
    form.clientName = userStore.user?.company || '未设置'
  }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该项目吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    const res = await deleteProject(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadSchemeData()
    }
  })
}

const handleSubmit = async () => {
  if (!form.projectName) {
    ElMessage.warning('请填写项目名称')
    return
  }
  
  // 管理员需要填写客户名称
  if (userStore.user?.role === 'admin' && !form.clientName) {
    ElMessage.warning('请填写客户名称')
    return
  }
  
  submitting.value = true
  try {
    const api = form.id ? updateProject : createProject
    const projectData = form.id ? form : { ...form, userId: userStore.user?.id || 1 }
    const res = await api(projectData)
    if (res.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadSchemeData()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}



// 项目详情
const handleProjectDetail = async (project) => {
  // 创建project对象的深拷贝，避免直接修改projectList中的数据导致表格重新渲染
  currentProject.value = JSON.parse(JSON.stringify(project))
  // 获取项目辅料列表
  try {
    // 检查project.id是否为有效数值
    if (project.id && project.id !== 'null' && project.id !== 'undefined') {
      // 获取项目的方案列表
      const schemesRes = await getSchemeListByProjectId(project.id)
      if (schemesRes.code === 200 && schemesRes.data.length > 0) {
        // 获取第一个方案的辅料列表
        const firstScheme = schemesRes.data[0]
        const itemsRes = await getSchemeItemListBySchemeId(firstScheme.id)
        if (itemsRes.code === 200) {
          currentProject.value.materials = itemsRes.data
        } else {
          currentProject.value.materials = []
        }
      } else {
        currentProject.value.materials = []
      }
    } else {
      currentProject.value.materials = []
    }
  } catch (error) {
    currentProject.value.materials = []
    console.error('获取辅料列表失败:', error)
  }
  projectDetailDialogVisible.value = true
}

// 更新辅料数量
const handleUpdateQuantity = async (item) => {
  try {
    const res = await updateSchemeItem({
      id: item.id,
      schemeId: currentProject.value.id,
      materialId: item.materialId,
      quantity: item.quantity,
      unit: item.unit,
      purpose: item.purpose,
      remark: item.remark,
      sortOrder: item.sortOrder
    })
    if (res.code === 200) {
      ElMessage.success('数量更新成功')
      // 更新当前项目详情中的辅料列表
      currentProject.value.materials = currentProject.value.materials.map(material => {
        if (material.id === item.id) {
          return { ...material, quantity: item.quantity }
        }
        return material
      })
      
      // 更新项目列表中对应项目的辅料列表
      projectList.value.forEach(project => {
        if (project.id === currentProject.value.id) {
          project.materials = project.materials || []
          const materialIndex = project.materials.findIndex(m => m.id === item.id)
          if (materialIndex !== -1) {
            project.materials[materialIndex].quantity = item.quantity
          }
        }
      })
    } else {
      ElMessage.error('数量更新失败')
    }
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('数量更新失败')
  }
}

// 定版项目方案
const handleFinalizeProject = async () => {
  try {
    // 确保currentProject.value存在且包含必要的字段
    if (!currentProject.value) {
      ElMessage.error('项目数据不存在')
      return
    }
    
    // 检查项目是否已经定版或已提交
    if (currentProject.value.status === '已确定') {
      ElMessage.warning('该项目已成功定版，无法重复定版')
      return
    }
    
    // 检查项目是否已经提交采购需求
    if (currentProject.value.status === '已提交') {
      ElMessage.warning('该项目已提交采购需求，无法重复定版')
      return
    }
    
    // 检查项目中是否有辅料
    if (!currentProject.value.materials || currentProject.value.materials.length === 0) {
      ElMessage.warning('项目中没有辅料，无法定版')
      return
    }
    
    // 构建更新数据，只包含必要的字段
    const updateData = {
      id: currentProject.value.id,
      status: '已确定'
    }
    
    // 只在字段存在时添加到更新数据中
    if (currentProject.value.projectName) updateData.projectName = currentProject.value.projectName
    if (currentProject.value.clientName) updateData.clientName = currentProject.value.clientName
    if (currentProject.value.description) updateData.description = currentProject.value.description
    
    const res = await updateProject(updateData)
    if (res.code === 200) {
        ElMessage.success('项目方案已成功定版')
        // 更新当前项目状态
        currentProject.value.status = '已确定'
        
        // 更新项目列表中的状态，不需要重新加载整个数据
        projectList.value.forEach(project => {
          if (project.id === currentProject.value.id) {
            project.status = '已确定'
          }
        })
      } else {
        ElMessage.error('项目方案定版失败')
      }
  } catch (error) {
    console.error('定版项目方案失败:', error)
    ElMessage.error('项目方案定版失败')
  }
}

// 提交采购需求
const handleSubmitRequirement = async () => {
  try {
    // 首先检查是否有辅料
    if (!currentProject.value.materials || currentProject.value.materials.length === 0) {
      ElMessage.warning('项目中没有辅料，无法提交采购需求')
      return
    }
    
    // 调用从项目创建采购需求的API
    const res = await createRequirementFromScheme(currentProject.value.id)
    if (res.code === 200) {
      ElMessage.success('采购需求已成功创建，请在采购需求管理中提交审核')
      
      // 更新项目状态为'已提交'
      try {
        const updateData = {
          id: currentProject.value.id,
          status: '已提交'
        }
        
        // 只在字段存在时添加到更新数据中
        if (currentProject.value.projectName) updateData.projectName = currentProject.value.projectName
        if (currentProject.value.clientName) updateData.clientName = currentProject.value.clientName
        if (currentProject.value.description) updateData.description = currentProject.value.description
        
        const updateRes = await updateProject(updateData)
        if (updateRes.code === 200) {
          // 更新当前项目状态
          currentProject.value.status = '已提交'
          
          // 更新项目列表中的状态
          projectList.value.forEach(project => {
            if (project.id === currentProject.value.id) {
              project.status = '已提交'
            }
          })
        }
      } catch (error) {
        console.error('更新项目状态失败:', error)
        // 不影响主流程，继续执行
      }
      
      projectDetailDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '采购需求提交失败')
    }
  } catch (error) {
      // 显示更详细的错误信息
      if (error.response && error.response.data && error.response.data.message) {
        ElMessage.error('提交采购需求失败: ' + error.response.data.message)
      } else {
        ElMessage.error('提交采购需求失败: ' + (error.message || '未知错误'))
      }
    }
}

// 从项目中移除辅料
const handleRemoveMaterialFromProject = async (index) => {
  if (currentProject.value?.materials) {
    const item = currentProject.value.materials[index]
    
    // 检查项目状态，已确定状态需要二次确认
    if (currentProject.value.status === '已确定') {
      try {
        await ElMessageBox.confirm(
          '当前项目状态为已确定，确定要删除该辅料吗？',
          '删除确认',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        // 用户确认后执行删除
        const res = await deleteSchemeItem(item.id)
        if (res.code === 200) {
          // 更新当前项目详情中的辅料列表
          currentProject.value.materials.splice(index, 1)
          ElMessage.success('辅料已移除')
          
          // 更新项目列表中对应项目的辅料列表
          projectList.value.forEach(project => {
            if (project.id === currentProject.value.id) {
              project.materials = project.materials || []
              project.materials = project.materials.filter(m => m.id !== item.id)
            }
          })
        } else {
          ElMessage.error('辅料移除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除辅料失败:', error)
          ElMessage.error('辅料移除失败')
        }
      }
    } else {
      // 非已确定状态，直接删除
      try {
        const res = await deleteSchemeItem(item.id)
        if (res.code === 200) {
          // 更新当前项目详情中的辅料列表
          currentProject.value.materials.splice(index, 1)
          ElMessage.success('辅料已移除')
          
          // 更新项目列表中对应项目的辅料列表
          projectList.value.forEach(project => {
            if (project.id === currentProject.value.id) {
              project.materials = project.materials || []
              project.materials = project.materials.filter(m => m.id !== item.id)
            }
          })
        } else {
          ElMessage.error('辅料移除失败')
        }
      } catch (error) {
        console.error('删除辅料失败:', error)
        ElMessage.error('辅料移除失败')
      }
    }
  }
}

const getStatusType = (status) => {
  const map = {
    '未开始': 'info',
    '进行中': 'primary',
    '已完成': 'success',
    '已确定': 'success',
    '已提交': 'warning'
  }
  return map[status] || 'info'
}

const getCartStatusType = (status) => {
  const map = {
    '待处理': 'warning',
    '已处理': 'success'
  }
  return map[status] || 'info'
}

// 将分类ID转换为分类名称
const getCategoryName = (categoryId) => {
  if (!categoryId) return '未分类'
  // 将categoryId转换为数字，因为从后端返回的是字符串类型的category_id
  const id = Number(categoryId)
  const category = categoryList.value.find(cat => cat.id === id)
  return category?.categoryName || categoryId
}

onMounted(() => {
  loadCartData()
  loadCategories()
})
</script>

<style scoped>
.purchase-cart-scheme {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-form {
  margin-bottom: 20px;
}
.scheme-list {
  padding: 10px 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

/* 方案详情弹窗样式 */
.scheme-detail {
  padding: 5px;
}

.scheme-status {
  margin-bottom: 10px;
}

.scheme-note {
  margin-bottom: 15px;
  color: #606266;
}

/* 卡片式辅料列表样式 */
.material-card-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.material-card {
  margin-bottom: 0;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.material-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

/* 卡片内容布局 */
.card-content-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 0 15px;
}

/* 辅料图片样式 */
.material-image {
  flex-shrink: 0;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 辅料内容样式 */
.material-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 0;
}

.card-header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  padding-bottom: 4px;
  border-bottom: 1px solid #ebeef5;
}

.material-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 300px;
}

.material-info {
  padding: 0;
}

.info-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 0;
  align-items: center;
}

.info-item {
  display: flex;
  align-items: center;
  flex: 0 0 auto;
  min-width: 120px;
  flex-wrap: nowrap;
  gap: 5px;
}

.info-item .label {
  font-weight: 600;
  margin-right: 2px;
  color: #409eff;
  width: auto;
  flex-shrink: 0;
  text-align: right;
  font-size: 14px;
}

/* 数量控件在info-item中的样式调整 */
.info-item.quantity-control {
  min-width: 180px;
  flex-wrap: nowrap;
  gap: 8px;
}

/* 单价控件样式 */
.info-item:nth-child(5) {
  min-width: 120px;
}

.info-item .value {
  color: #303133;
  word-break: break-all;
  flex: 0 0 auto;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
  font-weight: 500;
}

.info-item .value.price {
  font-weight: bold;
  color: #f56c6c;
  font-size: 14px;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: transparent;
  padding: 0;
  border-radius: 0;
  border: none;
  justify-content: flex-start;
}

.quantity-control .label {
  font-weight: 600;
  color: #409eff;
  margin: 0;
  flex-shrink: 0;
  font-size: 14px;
  width: auto;
  text-align: right;
}

/* 辅料图片样式 */
.material-image-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 60px;
}

.material-image {
  width: 50px;
  height: 50px;
  border-radius: 4px;
}

/* 调整数量输入框大小 */
.quantity-control {
  display: flex;
  align-items: center;
}

.quantity-control :deep(.el-input-number) {
  width: 80px;
  font-size: 14px;
}

.quantity-control :deep(.el-input__wrapper) {
  padding: 4px 11px;
}

.quantity-control :deep(.el-input__inner) {
  font-size: 14px;
  padding: 0;
  text-align: center;
}

.quantity-control :deep(.el-input-number__decrease),
.quantity-control :deep(.el-input-number__increase) {
  padding: 0 8px;
  height: auto;
}

.quantity-control :deep(.el-input-number__decrease:hover),
.quantity-control :deep(.el-input-number__increase:hover) {
  color: #409eff;
}

/* 采购车底部操作 */
.cart-footer {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-content-wrapper {
    flex-direction: column;
    align-items: center;
  }
  
  .material-image {
    width: 100px;
    height: 100px;
  }
  
  .material-content {
    width: 100%;
  }
  
  .info-row {
    gap: 15px;
  }
  
  .info-item {
    min-width: 100px;
  }
}
</style>