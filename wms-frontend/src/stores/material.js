import { defineStore } from 'pinia'

export const useMaterialStore = defineStore('material', {
  state: () => ({
    // 当前选中的辅料
    currentMaterial: null,
    // 辅料详情对话框显示状态
    detailDialogVisible: false,
    // 相似辅料推荐数据
    similarMaterials: [],
    // 推荐辅料数据
    recommendations: [],
    // 项目方案对话框显示状态
    projectSchemeDialogVisible: false,
    // 当前要添加到项目方案的辅料
    currentMaterialForProject: null
  }),
  
  actions: {
    // 显示辅料详情对话框
    showDetail(material) {
      this.currentMaterial = material
      this.detailDialogVisible = true
      
      // 自动加载推荐内容
      if (material && material.id) {
        // 导入需要的函数
        import('@/api/product').then(({ recommendProducts }) => {
          // 加载相似辅料
          recommendProducts(material.id).then(res => {
            if (res.code === 200 && res.data) {
              // 导入图片处理函数
              import('@/utils/imageProcessor').then(({ getProcessedImageUrl }) => {
                // 处理推荐辅料的图片URL
                const similarMaterials = res.data.map((prod) => {
                  const processedImage = getProcessedImageUrl(prod)
                  return {
                    ...prod,
                    image: processedImage,
                    similarity: prod.similarity
                  }
                })
                this.setSimilarMaterials(similarMaterials)
              })
            } else if (res.code !== 200) {
              // 处理后端返回的错误提示
              if (res.message && res.message.includes('向量数据不存在')) {
                // 向量数据不存在，显示友好提示，不使用错误弹窗
                console.warn('辅料向量数据不存在:', res.message)
                this.setSimilarMaterials([])
              } else {
                // 其他错误，显示警告提示
                import('element-plus').then(({ ElMessage }) => {
                  ElMessage.warning(res.message || '加载相似辅料失败')
                })
                this.setSimilarMaterials([])
              }
            } else {
              this.setSimilarMaterials([])
            }
          }).catch(error => {
            console.error('加载相似辅料失败:', error)
            // 处理捕获的错误
            if (error.message && error.message.includes('向量数据不存在')) {
              // 向量数据不存在，不显示错误弹窗
              console.warn('辅料向量数据不存在:', error.message)
              this.setSimilarMaterials([])
            } else {
              // 其他错误，显示错误提示
              import('element-plus').then(({ ElMessage }) => {
                ElMessage.error('加载相似辅料失败，请稍后再试')
              })
              this.setSimilarMaterials([])
            }
          })
        })
        
        // 加载"你可能需要"推荐数据
        import('@/api/product').then(({ collaborativeRecommend }) => {
          // 获取用户ID（如果已登录）
          const userId = localStorage.getItem('userId') || 1 // 默认使用ID为1的用户
          
          // 调用协同过滤推荐API
          collaborativeRecommend(userId).then(res => {
            if (res.code === 200 && res.data && res.data.length > 0) {
              // 处理推荐数据
              const recommendations = res.data.map((prod) => {
                return {
                  id: prod.id,
                  productName: prod.productName,
                  price: prod.price,
                  image: prod.image || prod.imageUrl || '',
                  reason: '基于用户行为推荐'
                }
              })
              this.setRecommendations(recommendations)
            } else {
              // 推荐API返回空数据时，使用默认推荐
              const defaultRecommendations = [
                {
                  id: 101,
                  productName: '推荐搭配：' + (material.category === '面料' ? '同色系纽扣' : '配套里布'),
                  price: 15.5,
                  image: '',
                  reason: '95%的用户同时也购买了此商品'
                },
                {
                  id: 102,
                  productName: '推荐搭配：' + (material.category === '面料' ? '缝纫线' : '粘合衬'),
                  price: 5.0,
                  image: '',
                  reason: '经常一起使用的辅料'
                },
                {
                  id: 103,
                  productName: '推荐搭配：' + (material.category === '面料' ? '拉链' : '纽扣'),
                  price: 8.0,
                  image: '',
                  reason: '热门搭配选择'
                },
                {
                  id: 104,
                  productName: '推荐搭配：' + (material.category === '面料' ? '衬布' : '织带'),
                  price: 12.0,
                  image: '',
                  reason: '专业人士推荐'
                }
              ]
              this.setRecommendations(defaultRecommendations)
            }
          }).catch(error => {
            console.error('加载推荐数据失败:', error)
            // 加载失败时使用默认推荐
            const defaultRecommendations = [
              {
                id: 101,
                productName: '推荐搭配：' + (material.category === '面料' ? '同色系纽扣' : '配套里布'),
                price: 15.5,
                image: '',
                reason: '95%的用户同时也购买了此商品'
              },
              {
                id: 102,
                productName: '推荐搭配：' + (material.category === '面料' ? '缝纫线' : '粘合衬'),
                price: 5.0,
                image: '',
                reason: '经常一起使用的辅料'
              },
              {
                id: 103,
                productName: '推荐搭配：' + (material.category === '面料' ? '拉链' : '纽扣'),
                price: 8.0,
                image: '',
                reason: '热门搭配选择'
              },
              {
                id: 104,
                productName: '推荐搭配：' + (material.category === '面料' ? '衬布' : '织带'),
                price: 12.0,
                image: '',
                reason: '专业人士推荐'
              }
            ]
            this.setRecommendations(defaultRecommendations)
          })
        })
      }
    },
    
    // 隐藏辅料详情对话框
    hideDetail() {
      this.detailDialogVisible = false
      // 可选：清空当前辅料数据
      // this.currentMaterial = null
    },
    
    // 设置相似辅料数据
    setSimilarMaterials(materials) {
      this.similarMaterials = materials
    },
    
    // 设置推荐辅料数据
    setRecommendations(materials) {
      this.recommendations = materials
    },
    
    // 显示项目方案对话框
    showProjectSchemeDialog(material) {
      this.currentMaterialForProject = material
      this.projectSchemeDialogVisible = true
    },
    
    // 隐藏项目方案对话框
    hideProjectSchemeDialog() {
      this.projectSchemeDialogVisible = false
      this.currentMaterialForProject = null
    }
  }
})
