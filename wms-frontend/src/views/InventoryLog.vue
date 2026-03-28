<template>
  <div class="inventory-log-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库存操作记录</span>
          <el-space size="medium">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-space>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="辅料编码">
          <el-input v-model="searchForm.productCode" placeholder="请输入辅料编码" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="全部" clearable style="width: 120px;">
            <el-option label="全部" value="" />
            <el-option label="增加" value="increase" />
            <el-option label="减少" value="decrease" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="记录ID" width="100" />
        <el-table-column prop="productCode" label="辅料编码" width="150" />
        <el-table-column prop="productName" label="辅料名称" width="150" />
        <el-table-column prop="quantity" label="操作数量" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.operationType === 'increase' ? 'green' : 'red' }">
              {{ row.operationType === 'increase' ? '+' : '-' }}{{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.operationType === 'increase' ? 'success' : 'danger'">
              {{ row.operationType === 'increase' ? '增加' : '减少' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="beforeStock" label="操作前库存" width="120" />
        <el-table-column prop="afterStock" label="操作后库存" width="120" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="operationTime" label="操作时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.operationTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="操作原因" min-width="150" />
      </el-table>
      
      <!-- 分页组件 -->
      <div class="pagination-container" style="margin-top: 20px; text-align: right;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventoryLogList } from '@/api/inventoryLog'

// 表格数据
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 搜索表单
const searchForm = reactive({
  productCode: '',
  operationType: ''
})

const dateRange = ref([])

// 加载库存操作记录
const loadInventoryLogs = async () => {
  try {
    // 准备请求参数
    const params = {
      productCode: searchForm.productCode,
      operationType: searchForm.operationType,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    
    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0].toISOString().slice(0, 19).replace('T', ' ')
      params.endTime = dateRange.value[1].toISOString().slice(0, 19).replace('T', ' ')
    }
    
    // 调用后端API获取库存操作记录
    const res = await getInventoryLogList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error('加载数据失败')
    }
  } catch (error) {
    console.error('加载库存操作记录失败:', error)
    ElMessage.error('加载数据失败')
  }
}

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  loadInventoryLogs()
}

// 处理重置
const handleReset = () => {
  searchForm.productCode = ''
  searchForm.operationType = ''
  dateRange.value = []
  currentPage.value = 1
  loadInventoryLogs()
}

// 分页方法
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadInventoryLogs()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadInventoryLogs()
}

// 格式化日期时间为24小时制
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 页面加载时执行
onMounted(() => {
  loadInventoryLogs()
})
</script>

<style scoped>
.inventory-log-container {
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
</style>