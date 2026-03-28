<template>
  <el-dialog v-model="dialogVisible" title="选择项目" width="500px" center>
    <el-form :model="{}" label-width="80px">
      <el-form-item label="选择项目" required>
        <el-select v-model="selectedProject" placeholder="请选择项目" style="width: 100%" @change="handleProjectChange">
          <el-option v-for="project in projectList" :key="project.id" :label="project.projectName" :value="project.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="addToProject">确定添加</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { getProjectList, addMaterialToScheme, getSchemeListByProjectId, addScheme } from '@/api/project'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  material: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'add-success'])

const dialogVisible = ref(props.visible)
const selectedProject = ref(null)
const projectList = ref([])
let selectedSchemeId = null

// 监听 visible 属性变化
watch(() => props.visible, (newValue) => {
  dialogVisible.value = newValue
})

// 监听 dialogVisible 变化，通知父组件
watch(dialogVisible, (newValue) => {
  emit('update:visible', newValue)
})

// 加载项目列表
const loadProjects = async () => {
  try {
    // 获取当前登录用户ID
    const userId = userStore.user?.id || 1
    const res = await getProjectList({ userId })
    if (res.code === 200) {
      projectList.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

// 处理项目选择变化
const handleProjectChange = async (projectId) => {
  if (projectId) {
    await loadOrCreateDefaultScheme(projectId)
  } else {
    selectedSchemeId = null
  }
}

// 加载或创建项目的默认方案
const loadOrCreateDefaultScheme = async (projectId) => {
  try {
    // 尝试加载项目的方案列表
    const res = await getSchemeListByProjectId(projectId)
    if (res.code === 200) {
      const schemes = res.data
      if (schemes.length > 0) {
        // 如果有方案，使用第一个方案
        selectedSchemeId = schemes[0].id
      } else {
        // 如果没有方案，创建一个默认方案
            const createRes = await addScheme(projectId, {
              schemeName: '默认方案',
              projectId: projectId,
              status: '待确定'
            })
        if (createRes.code === 200) {
          // 重新加载方案列表获取新创建的方案ID
          const reloadRes = await getSchemeListByProjectId(projectId)
          if (reloadRes.code === 200 && reloadRes.data.length > 0) {
            selectedSchemeId = reloadRes.data[0].id
          } else {
            ElMessage.error('创建默认方案后获取方案ID失败')
            selectedSchemeId = null
          }
        } else {
          ElMessage.error('创建默认方案失败')
          selectedSchemeId = null
        }
      }
    }
  } catch (error) {
    ElMessage.error('处理方案失败')
    selectedSchemeId = null
  }
}

// 添加辅料到项目方案
const addToProject = async () => {
  if (!selectedProject.value || !props.material) {
    ElMessage.warning('请选择项目')
    return
  }
  
  if (!selectedSchemeId) {
    ElMessage.warning('获取项目方案失败')
    return
  }
  
  try {
    const result = await addMaterialToScheme(selectedSchemeId, {
      materialId: props.material.id,
      productCode: props.material.productCode,
      productName: props.material.productName,
      category: props.material.category,
      specification: props.material.specification,
      unit: props.material.unit,
      price: props.material.price,
      image: props.material.image || '',
      quantity: 1 // 默认添加1个
    })
    
    if (result.code === 200) {
      ElMessage.success(`已将 ${props.material.productName} 加入项目`)
      dialogVisible.value = false
      selectedProject.value = null
      selectedSchemeId = null
      emit('add-success')
    } else {
      ElMessage.error(result.message || '添加失败')
    }
  } catch (error) {
    console.error('添加辅料到项目失败:', error)
    ElMessage.error('添加失败: ' + (error.message || '未知错误'))
  }
}

// 当对话框显示时加载项目列表
watch(dialogVisible, async (newValue) => {
  if (newValue) {
    await loadProjects()
  }
})
</script>

<style scoped>
/* 组件样式 */
</style>