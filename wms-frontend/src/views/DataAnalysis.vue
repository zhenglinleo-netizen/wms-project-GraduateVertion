<template>
  <div class="data-analysis">
    <div class="page-header">
      <h1>数据分析与报表</h1>
      <el-button type="primary" @click="exportReport">
        <el-icon><Download /></el-icon>
        导出报表
      </el-button>
    </div>

    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="分析维度">
          <el-select v-model="filterForm.dimension" placeholder="请选择">
            <el-option label="采购分析" value="purchase" />
            <el-option v-if="!isPurchaser" label="库存分析" value="inventory" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 错误信息 -->
    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="true"
      @close="error = ''"
      style="margin-bottom: 20px"
    />

    <!-- 图表区域 -->
    <div class="charts-container" v-loading="loading" element-loading-text="图表加载中..." element-loading-background="rgba(255, 255, 255, 0.8)">
      <!-- 采购分析图表 -->
      <div v-if="filterForm.dimension === 'purchase' || !filterForm.dimension" class="chart-section">
        <h2>采购分析</h2>
        <div class="chart-grid">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>采购金额趋势</span>
              </div>
            </template>
            <div ref="purchaseTrendChart" class="chart" style="height: 400px;"></div>
          </el-card>
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>采购类别占比</span>
              </div>
            </template>
            <div ref="purchaseCategoryChart" class="chart" style="height: 400px;"></div>
          </el-card>
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>采购数量分布</span>
              </div>
            </template>
            <div ref="purchaseQuantityChart" class="chart" style="height: 400px;"></div>
          </el-card>
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>辅料成交数量</span>
              </div>
            </template>
            <div ref="materialQuantityChart" class="chart" style="height: 400px;"></div>
          </el-card>
        </div>
      </div>

      <!-- 库存分析图表 -->
      <div v-if="!isPurchaser && (filterForm.dimension === 'inventory' || !filterForm.dimension)" class="chart-section">
        <h2>库存分析</h2>
        <div class="chart-grid">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>库存水平趋势</span>
                <el-form :inline="true" :model="inventoryFilter" class="inventory-filter-form">
                  <el-form-item label="选择辅料">
                    <el-select v-model="inventoryFilter.materialId" placeholder="请选择辅料" @change="handleMaterialChange">
                      <el-option label="所有辅料" value="" />
                      <el-option
                        v-for="material in materials"
                        :key="material.id"
                        :label="material.productName"
                        :value="material.id"
                      />
                    </el-select>
                  </el-form-item>
                </el-form>
              </div>
            </template>
            <div ref="inventoryLevelChart" class="chart" style="height: 400px;"></div>
          </el-card>
        </div>
      </div>


    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import * as echarts from 'echarts'
import { Download } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import { getMaterialPurchaseQuantity, getAllMaterialsPurchaseQuantity } from '@/api/purchaseOrder'
import { 
  getPurchaseTrendData, 
  getPurchaseCategoryData, 
  getPurchaseQuantityData, 
  getInventoryLevelData
} from '@/api/statistics'
import { getMaterials } from '@/api/supplier'
import { useUserStore } from '@/stores/user'

// 获取用户状态
const userStore = useUserStore()

// 计算当前用户角色
const currentRole = computed(() => {
  return userStore.user?.role === 'buyer' ? 'purchaser' : userStore.user?.role
})

// 判断是否为采购员
const isPurchaser = computed(() => {
  return currentRole.value === 'purchaser'
})

// 筛选表单
const filterForm = ref({
  dateRange: [],
  dimension: ''
})

// 库存筛选表单
const inventoryFilter = ref({
  materialId: ''
})

// 辅料列表
const materials = ref([])

// 图表引用
const purchaseTrendChart = ref(null)
const purchaseCategoryChart = ref(null)
const purchaseQuantityChart = ref(null)
const materialQuantityChart = ref(null)
const inventoryLevelChart = ref(null)

// 图表实例
const chartInstances = ref({})

// 加载状态
const loading = ref(false)

// 错误信息
const error = ref('')



// 初始化图表
const initCharts = async () => {
  loading.value = true
  error.value = ''
  
  try {
    // 清理之前的图表实例
    Object.values(chartInstances.value).forEach(chart => {
      chart.dispose()
    })
    chartInstances.value = {}
    
    // 获取各种统计数据
    let purchaseTrendData = { dates: [], amounts: [] }
    let purchaseCategoryData = { categories: [], values: [] }
    let purchaseQuantityData = { ranges: [], counts: [] }
    let materialData = { materials: [], quantities: [] }
    let inventoryLevelData = { dates: [], levels: [] }

    // 并行获取所有数据
      try {
        const userId = userStore.user?.id
        const role = currentRole.value
        
        const [trendRes, categoryRes, quantityRes, materialRes, levelRes] = await Promise.all([
          getPurchaseTrendData(),
          getPurchaseCategoryData(),
          getPurchaseQuantityData(),
          getAllMaterialsPurchaseQuantity(),
          getInventoryLevelData(inventoryFilter.value.materialId)
        ])

      console.log('采购金额趋势数据:', trendRes)
      console.log('采购类别占比数据:', categoryRes)
      console.log('采购数量分布数据:', quantityRes)
      console.log('辅料成交数量数据:', materialRes)

      // 处理采购金额趋势数据
      if (trendRes.code === 200 && trendRes.data) {
        purchaseTrendData = trendRes.data
      }

      // 处理采购类别占比数据
      if (categoryRes.code === 200 && categoryRes.data) {
        purchaseCategoryData = categoryRes.data
      }

      // 处理采购数量分布数据
      if (quantityRes.code === 200 && quantityRes.data) {
        purchaseQuantityData = quantityRes.data
      }

      // 处理辅料成交数量数据
      if (materialRes.code === 200 && materialRes.data) {
        materialData = {
          materials: materialRes.data.map(item => item.materialName),
          quantities: materialRes.data.map(item => item.quantity)
        }
      }

      // 处理库存水平趋势数据
      if (levelRes.code === 200 && levelRes.data) {
        inventoryLevelData = levelRes.data
      }
    } catch (err) {
      console.error('获取统计数据失败:', err)
      error.value = '获取统计数据失败: ' + err.message
    }

    // 采购金额趋势图
    if (purchaseTrendChart.value) {
      chartInstances.value.purchaseTrend = echarts.init(purchaseTrendChart.value, null, {
        renderer: 'canvas',
        useDirtyRect: true
      })
      
      if (purchaseTrendData.dates && purchaseTrendData.dates.length > 0) {
        chartInstances.value.purchaseTrend.setOption({
          title: {
            text: '采购金额趋势',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: purchaseTrendData.dates
          },
          yAxis: {
            type: 'value',
            axisLabel: {
              formatter: '¥{value}'
            }
          },
          series: [{
            data: purchaseTrendData.amounts,
            type: 'line',
            smooth: true,
            lineStyle: {
              color: '#409EFF'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
              ])
            }
          }]
        })
      } else {
        chartInstances.value.purchaseTrend.setOption({
          title: {
            text: '采购金额趋势',
            left: 'center'
          },
          graphic: [{
            type: 'text',
            left: 'center',
            top: 'center',
            style: {
              text: '暂无数据',
              fontSize: 16,
              fontWeight: 'bold',
              fill: '#999'
            }
          }]
        })
      }
    }

    // 采购类别占比图
    if (purchaseCategoryChart.value) {
      chartInstances.value.purchaseCategory = echarts.init(purchaseCategoryChart.value, null, {
        renderer: 'canvas',
        useDirtyRect: true
      })
      
      if (purchaseCategoryData.categories && purchaseCategoryData.categories.length > 0) {
        chartInstances.value.purchaseCategory.setOption({
          title: {
            text: '采购类别占比',
            left: 'center'
          },
          tooltip: {
            trigger: 'item',
            formatter: '{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left'
          },
          series: [{
            type: 'pie',
            radius: '60%',
            data: purchaseCategoryData.categories.map((category, index) => ({
              name: category,
              value: purchaseCategoryData.values[index]
            })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }]
        })
      } else {
        chartInstances.value.purchaseCategory.setOption({
          title: {
            text: '采购类别占比',
            left: 'center'
          },
          graphic: [{
            type: 'text',
            left: 'center',
            top: 'center',
            style: {
              text: '暂无数据',
              fontSize: 16,
              fontWeight: 'bold',
              fill: '#999'
            }
          }]
        })
      }
    }

    // 采购数量分布图
    if (purchaseQuantityChart.value) {
      chartInstances.value.purchaseQuantity = echarts.init(purchaseQuantityChart.value, null, {
        renderer: 'canvas',
        useDirtyRect: true
      })
      
      if (purchaseQuantityData.ranges && purchaseQuantityData.ranges.length > 0) {
        chartInstances.value.purchaseQuantity.setOption({
          title: {
            text: '采购数量分布',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          xAxis: {
            type: 'category',
            data: purchaseQuantityData.ranges
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            data: purchaseQuantityData.counts,
            type: 'bar',
            itemStyle: {
              color: '#67C23A'
            }
          }]
        })
      } else {
        chartInstances.value.purchaseQuantity.setOption({
          title: {
            text: '采购数量分布',
            left: 'center'
          },
          graphic: [{
            type: 'text',
            left: 'center',
            top: 'center',
            style: {
              text: '暂无数据',
              fontSize: 16,
              fontWeight: 'bold',
              fill: '#999'
            }
          }]
        })
      }
    }

    // 库存水平趋势图
    if (inventoryLevelChart.value) {
      chartInstances.value.inventoryLevel = echarts.init(inventoryLevelChart.value, null, {
        renderer: 'canvas',
        useDirtyRect: true
      })
      
      if (inventoryLevelData.dates && inventoryLevelData.dates.length > 0) {
        chartInstances.value.inventoryLevel.setOption({
          title: {
            text: '库存水平趋势',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: inventoryLevelData.dates
          },
          yAxis: {
            type: 'value',
            axisLabel: {
              formatter: '¥{value}'
            }
          },
          series: [{
            data: inventoryLevelData.levels,
            type: 'line',
            smooth: true,
            lineStyle: {
              color: '#E6A23C'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
                { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }
              ])
            }
          }]
        })
      } else {
        chartInstances.value.inventoryLevel.setOption({
          title: {
            text: '库存水平趋势',
            left: 'center'
          },
          graphic: [{
            type: 'text',
            left: 'center',
            top: 'center',
            style: {
              text: '暂无数据',
              fontSize: 16,
              fontWeight: 'bold',
              fill: '#999'
            }
          }]
        })
      }
    }





    // 辅料成交数量图
    if (materialQuantityChart.value) {
      chartInstances.value.materialQuantity = echarts.init(materialQuantityChart.value, null, {
        renderer: 'canvas',
        useDirtyRect: true
      })
      
      if (materialData.materials && materialData.materials.length > 0) {
        chartInstances.value.materialQuantity.setOption({
          title: {
            text: '辅料成交数量',
            left: 'center'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          xAxis: {
            type: 'category',
            data: materialData.materials,
            axisLabel: {
              rotate: 45
            }
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            data: materialData.quantities,
            type: 'bar',
            itemStyle: {
              color: '#409EFF'
            }
          }]
        })
      } else {
        chartInstances.value.materialQuantity.setOption({
          title: {
            text: '辅料成交数量',
            left: 'center'
          },
          graphic: [{
            type: 'text',
            left: 'center',
            top: 'center',
            style: {
              text: '暂无数据',
              fontSize: 16,
              fontWeight: 'bold',
              fill: '#999'
            }
          }]
        })
      }
    }
  } catch (err) {
    error.value = '图表初始化失败: ' + err.message
    console.error('图表初始化失败:', err)
  } finally {
    loading.value = false
  }
}

// 响应式调整
const handleResize = () => {
  Object.values(chartInstances.value).forEach(chart => {
    chart.resize()
  })
}

// 加载辅料列表
const loadMaterials = async () => {
  try {
    const response = await getMaterials()
    if (response.code === 200) {
      materials.value = response.data || []
    }
  } catch (error) {
    console.error('加载辅料列表失败:', error)
    error.value = '加载辅料列表失败: ' + error.message
  }
}

// 处理辅料选择变化
const handleMaterialChange = () => {
  initCharts()
}

// 应用筛选
const applyFilter = () => {
  // 这里可以添加筛选逻辑
  console.log('应用筛选:', filterForm.value)
  // 重新加载数据
  initCharts()
}

// 重置筛选
const resetFilter = () => {
  filterForm.value = {
    dateRange: [],
    dimension: ''
  }
  initCharts()
}

// 导出报表
const exportReport = async () => {
  loading.value = true
  try {
    // 并行获取所有数据
    const userId = userStore.user?.id
    const role = currentRole.value
    
    const [trendRes, categoryRes, quantityRes, materialRes, levelRes] = await Promise.all([
      getPurchaseTrendData(),
      getPurchaseCategoryData(),
      getPurchaseQuantityData(),
      getAllMaterialsPurchaseQuantity(),
      getInventoryLevelData(inventoryFilter.value.materialId)
    ])

    // 处理数据
    const purchaseTrendData = trendRes.code === 200 && trendRes.data ? trendRes.data : { dates: [], amounts: [] }
    const purchaseCategoryData = categoryRes.code === 200 && categoryRes.data ? categoryRes.data : { categories: [], values: [] }
    const purchaseQuantityData = quantityRes.code === 200 && quantityRes.data ? quantityRes.data : { ranges: [], counts: [] }
    const materialData = materialRes.code === 200 && materialRes.data ? {
      materials: materialRes.data.map(item => item.materialName),
      quantities: materialRes.data.map(item => item.quantity)
    } : { materials: [], quantities: [] }
    const inventoryLevelData = levelRes.code === 200 && levelRes.data ? levelRes.data : { dates: [], levels: [] }

    // 准备导出数据
    const exportData = {
      '采购分析': {
        '采购金额趋势': purchaseTrendData.dates.map((date, index) => ({
          '月份': date,
          '金额': purchaseTrendData.amounts[index]
        })),
        '采购类别占比': purchaseCategoryData.categories.map((category, index) => ({
          '类别': category,
          '占比': purchaseCategoryData.values[index]
        })),
        '采购数量分布': purchaseQuantityData.ranges.map((range, index) => ({
          '数量范围': range,
          '采购次数': purchaseQuantityData.counts[index]
        })),
        '辅料成交数量': materialData.materials.map((material, index) => ({
          '辅料名称': material,
          '成交数量': materialData.quantities[index]
        }))
      },
      '库存分析': {
        '库存水平趋势': inventoryLevelData.dates.map((date, index) => ({
          '月份': date,
          '库存水平': inventoryLevelData.levels[index]
        }))
      }
    }

    // 创建工作簿
    const wb = XLSX.utils.book_new()

    // 为每个分析类别创建工作表
    Object.keys(exportData).forEach(analysisType => {
      Object.keys(exportData[analysisType]).forEach(dataType => {
        const ws = XLSX.utils.json_to_sheet(exportData[analysisType][dataType])
        XLSX.utils.book_append_sheet(wb, ws, `${analysisType}-${dataType}`)
      })
    })

    // 生成Excel文件并下载
    XLSX.writeFile(wb, `数据分析报表_${new Date().toISOString().split('T')[0]}.xlsx`)
    console.log('报表导出成功')
  } catch (err) {
    console.error('导出报表失败:', err)
    error.value = '导出报表失败: ' + err.message
  } finally {
    loading.value = false
  }
}

// 监听维度变化
watch(() => filterForm.value.dimension, () => {
  initCharts()
})

// 生命周期
onMounted(async () => {
  await loadMaterials()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  cleanup()
})

// 清理
const cleanup = () => {
  window.removeEventListener('resize', handleResize)
  Object.values(chartInstances.value).forEach(chart => {
    chart.dispose()
  })
}
</script>

<style scoped>
.data-analysis {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 10px;
}

.charts-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-section {
  margin-bottom: 30px;
}

.chart-section h2 {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #666;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-card {
  height: 450px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.inventory-filter-form {
  display: flex;
  align-items: center;
  gap: 10px;
}

.inventory-filter-form :deep(.el-select) {
  width: 200px;
}

.chart {
  width: 100%;
  height: 100%;
}

@media (max-width: 768px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
  
  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>
