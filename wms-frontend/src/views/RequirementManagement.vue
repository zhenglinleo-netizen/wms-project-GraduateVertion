<template>
  <div class="requirement-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>采购需求管理</span>
          <el-button type="primary" :icon="Plus" @click="handleCreateRequirement" v-show="activeTab === 'requirement' && userStore.user?.role !== 'salesman'">创建需求</el-button>
        </div>
      </template>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" class="demo-tabs" @tab-click="handleTabClick">
        <!-- 需求管理标签页 -->
        <el-tab-pane label="需求管理" name="requirement" v-if="userStore.user?.role !== 'salesman'">
          <!-- 搜索栏 -->
          <el-form :inline="true" :model="filters" class="search-form">
            <el-form-item label="关键词">
              <el-input v-model="filters.keyword" placeholder="需求单号/项目名称" clearable />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="待锁单" value="pending" />
                <el-option label="已锁单" value="locked" />
              </el-select>
            </el-form-item>
            <el-form-item label="优先级">
              <el-select v-model="filters.priority" placeholder="全部优先级" clearable style="width: 120px">
                <el-option label="低" value="low" />
                <el-option label="普通" value="normal" />
                <el-option label="高" value="high" />
                <el-option label="紧急" value="urgent" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadRequirementList">查询</el-button>
              <el-button @click="resetFilters">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 需求列表 -->
          <el-table :data="requirementList" border style="width: 100%" v-loading="loading">
            <el-table-column prop="requirementCode" label="需求单号" min-width="180" />
            <el-table-column prop="projectName" label="所属项目" min-width="180" />
            <el-table-column label="所属方案" min-width="180">
              <template #default="{ row }">
                {{ row.purpose && row.purpose.includes('采购方案：快速采购') ? '快速采购' : (row.purpose && row.purpose.includes('采购方案：项目采购') ? '项目采购' : (row.schemeName || '无')) }}
              </template>
            </el-table-column>
            <el-table-column prop="purpose" label="用途说明" />
            <el-table-column prop="expectedDeliveryDays" label="预期货期" width="150">
              <template #default="{ row }">
                {{ row.expectedDeliveryDays === null || row.expectedDeliveryDays === undefined ? '-' : row.expectedDeliveryDays + '天' }}
              </template>
            </el-table-column>
            <el-table-column prop="deadline" label="截止日期" width="150">
              <template #default="{ row }">
                {{ formatDate(row.deadline) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPayment" label="货款总额" width="120">
              <template #default="{ row }">
                {{ row.totalPayment ? '¥' + row.totalPayment.toFixed(2) : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityType(row.priority)">{{ getPriorityLabel(row.priority) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button 
              type="primary" 
              plain 
              size="small" 
              @click="handleOrderDetail(row)"
            >需求详情</el-button>


                <el-button type="danger" plain size="small" @click="handleDeleteRequirement(row)" :disabled="userStore.user?.role !== 'admin' && row.status !== 'pending'">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination" style="margin-top: 20px; text-align: right;">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pagination.total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-tab-pane>

        <!-- 采购管理标签页 -->
        <el-tab-pane label="采购管理" name="purchase">
          <!-- 搜索栏 -->
          <el-form :inline="true" :model="purchaseFilters" class="search-form">
            <el-form-item label="关键词">
              <el-input v-model="purchaseFilters.keyword" placeholder="订单号/需求单号" clearable />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="purchaseFilters.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="待处理" value="pending" />
                <el-option label="已发货" value="shipped" />
                <el-option label="已送达" value="delivered" />
                <el-option label="已取消" value="cancelled" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadPurchaseList">查询</el-button>
              <el-button @click="resetPurchaseFilters">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 采购订单列表 -->
          <el-table :data="purchaseList" border style="width: 100%" v-loading="purchaseLoading">
            <el-table-column prop="orderCode" label="订单号" min-width="180" />
            <el-table-column prop="requirementCode" label="需求单号" min-width="180" />
            <el-table-column prop="totalAmount" label="订单金额" width="120">
              <template #default="{ row }">
                {{ row.totalAmount ? '¥' + row.totalAmount.toFixed(2) : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="paymentStatus" label="支付状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPaymentStatusType(row.paymentStatus)">{{ getPaymentStatusLabel(row.paymentStatus) }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="status" label="订单状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getPurchaseStatusType(row.status)">{{ getPurchaseStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="450" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" plain size="small" @click="handleViewPurchaseDetail(row)">查看详情</el-button>
                <el-button v-if="userStore.user?.role === 'salesman' && row.paymentStatus === 'paid'" type="success" plain size="small" @click="handleUpdatePurchaseStatus(row)">更新进度</el-button>
                <el-button v-if="userStore.user?.role === 'buyer' && row.paymentStatus !== 'paid'" type="info" plain size="small" @click="handlePayment(row)">支付</el-button>
                <el-button v-if="userStore.user?.role === 'buyer' && row.status === 'delivered'" type="primary" plain size="small" @click="handleConfirmReceipt(row)">确认收货</el-button>
                <el-button v-if="userStore.user?.role === 'admin'" type="danger" plain size="small" @click="handleDeletePurchaseOrder(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination" style="margin-top: 20px; text-align: right;">
            <el-pagination
              v-model:current-page="purchasePagination.page"
              v-model:page-size="purchasePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="purchasePagination.total"
              @size-change="handlePurchaseSizeChange"
              @current-change="handlePurchaseCurrentChange"
            />
          </div>
        </el-tab-pane>

        <!-- 订单回收站标签页 -->
        <el-tab-pane label="订单回收站" name="recycle" v-if="showRecycleTab">
          <!-- 搜索栏 -->
          <el-form :inline="true" :model="recycleFilters" class="search-form">
            <el-form-item label="关键词">
              <el-input v-model="recycleFilters.keyword" placeholder="订单号/需求单号" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadRecycleList">查询</el-button>
              <el-button @click="resetRecycleFilters">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 回收站订单列表 -->
          <el-table :data="recycleList" border style="width: 100%" v-loading="recycleLoading">
            <el-table-column prop="orderCode" label="订单号" min-width="180" />
            <el-table-column prop="requirementCode" label="需求单号" min-width="180" />
            <el-table-column prop="totalAmount" label="订单金额" width="120">
              <template #default="{ row }">
                {{ row.totalAmount ? '¥' + row.totalAmount.toFixed(2) : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="deletedTime" label="删除时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.deletedTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="permanentDeleteTime" label="预计永久删除时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.permanentDeleteTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="350" fixed="right">
              <template #default="{ row }">
                <el-button type="info" plain size="small" @click="handleViewPurchaseDetail(row)">查看详情</el-button>
                <el-button type="primary" plain size="small" @click="handleRestoreOrder(row)">恢复</el-button>
                <el-button type="warning" plain size="small" @click="handleExtendDeleteTime(row)">延长删除时间</el-button>
                <el-button type="danger" plain size="small" @click="handlePermanentDeleteOrder(row)">永久删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination" style="margin-top: 20px; text-align: right;">
            <el-pagination
              v-model:current-page="recyclePagination.page"
              v-model:page-size="recyclePagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="recyclePagination.total"
              @size-change="handleRecycleSizeChange"
              @current-change="handleRecycleCurrentChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 需求详情弹窗 -->
    <el-dialog v-model="detailVisible" title="需求详情" width="1000px" append-to-body>
      <div v-if="currentRequirement" class="requirement-detail">
        <el-row :gutter="20">
          <el-col :span="24">
            <div class="detail-header">
              <h3>{{ currentRequirement.requirementCode }}</h3>
              <div class="status-tag">
                <el-tag :type="getStatusType(currentRequirement.status)">{{ getStatusLabel(currentRequirement.status) }}</el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="所属项目">{{ currentRequirement.projectName || '无' }}</el-descriptions-item>
              <el-descriptions-item label="所属方案">{{ currentRequirement.purpose && currentRequirement.purpose.includes('采购方案：快速采购') ? '快速采购' : (currentRequirement.purpose && currentRequirement.purpose.includes('采购方案：项目采购') ? '项目采购' : (currentRequirement.schemeName || '无')) }}</el-descriptions-item>
              <el-descriptions-item label="用途说明">{{ currentRequirement.purpose }}</el-descriptions-item>
              <el-descriptions-item label="优先级">{{ getPriorityLabel(currentRequirement.priority) }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
          <el-col :span="12">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="创建人">{{ currentRequirement.creatorName }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDateTime(currentRequirement.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="预计货期">{{ currentRequirement.expectedDeliveryDays === null || currentRequirement.expectedDeliveryDays === undefined ? '-' : currentRequirement.expectedDeliveryDays + '天' }}</el-descriptions-item>
              <el-descriptions-item label="货款总额">¥{{ currentRequirement.totalPayment ? currentRequirement.totalPayment.toFixed(2) : '0.00' }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
          <el-col :span="24">
            <div style="margin-top: 20px;">
              <h4>收货地址</h4>
              <el-form :model="{ addressId: selectedAddressId }" label-width="100px">
                <el-form-item label="选择收货地址">
                  <el-select v-model="selectedAddressId" placeholder="请选择收货地址" style="width: 100%">
                    <el-option
                      v-for="address in shippingAddresses"
                      :key="address.id"
                      :label="address.consignee + ' ' + address.phone + ' ' + address.province + address.city + address.district + address.detailAddress"
                      :value="address.id"
                    />
                  </el-select>
                </el-form-item>
              </el-form>
            </div>
          </el-col>
          <el-col :span="24">
            <div style="margin-top: 20px;">
              <h4>需求明细</h4>
              <el-table :data="currentRequirement.items" border style="width: 100%">
                <el-table-column prop="materialName" label="辅料名称" width="200" />
                <el-table-column prop="materialCode" label="辅料编码" width="150" />
                <el-table-column prop="specification" label="规格" width="150" />
                <el-table-column prop="price" label="单价" width="100" />
                <el-table-column prop="quantity" label="数量" width="100" />
                <el-table-column prop="unit" label="单位" width="80" />
                <el-table-column label="当前库存" width="120">
                  <template #default="{ row }">
                    {{ row.stockQuantity || 0 }}
                  </template>
                </el-table-column>
                <el-table-column prop="purpose" label="用途" />
              </el-table>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button 

          type="primary" 
          @click="handleLockOrder" 
          :loading="submitting"
        >确认锁单</el-button>
      </template>
    </el-dialog>

    <!-- 创建需求弹窗 -->
    <el-dialog v-model="createVisible" title="创建采购需求" width="600px" append-to-body>
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="项目" prop="projectId">
          <el-select v-model="createForm.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option
              v-for="project in projectList"
              :key="project.id"
              :label="project.projectName"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="方案" prop="schemeId">
          <el-select v-model="createForm.schemeId" placeholder="请选择方案" style="width: 100%">
            <el-option
              v-for="scheme in schemeList"
              :key="scheme.id"
              :label="scheme.schemeName"
              :value="scheme.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用途说明" prop="purpose">
          <el-input v-model="createForm.purpose" type="textarea" placeholder="请输入用途说明" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="createForm.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="低" value="low" />
            <el-option label="普通" value="normal" />
            <el-option label="高" value="high" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitCreate" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
    

    

    


    <!-- 采购订单详情弹窗 -->
    <el-dialog v-model="detailPurchaseVisible" title="采购订单详情" width="1000px" append-to-body>
      <div v-if="currentPurchase" class="purchase-detail">
        <el-row :gutter="20">
          <el-col :span="24">
            <div class="detail-header">
              <h3>{{ currentPurchase.orderCode }}</h3>
              <div class="status-tag">
                <el-tag :type="getPurchaseStatusType(currentPurchase.status)" size="large">{{ getPurchaseStatusLabel(currentPurchase.status) }}</el-tag>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="需求单号">{{ currentPurchase.requirementCode || '-' }}</el-descriptions-item>
              <el-descriptions-item label="所属公司">{{ currentPurchase.buyerCompany || currentPurchase.supplierName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单金额">¥{{ currentPurchase.totalAmount ? currentPurchase.totalAmount.toFixed(2) : '0.00' }}</el-descriptions-item>
              <el-descriptions-item label="创建人">{{ currentPurchase.creatorName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="支付状态">
                <el-tag :type="getPaymentStatusType(currentPurchase.paymentStatus)">{{ getPaymentStatusLabel(currentPurchase.paymentStatus) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="支付方式">{{ currentPurchase.paymentMethod || '-' }}</el-descriptions-item>
              <el-descriptions-item label="支付时间">{{ currentPurchase.paymentTime ? formatDateTime(currentPurchase.paymentTime) : '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
          <el-col :span="12">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="创建时间">{{ formatDateTime(currentPurchase.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="订单日期">{{ formatDate(currentPurchase.orderDate) }}</el-descriptions-item>
              <el-descriptions-item label="交货日期">{{ formatDate(currentPurchase.deliveryDate) }}</el-descriptions-item>

              <el-descriptions-item label="收货人">{{ currentPurchase.consignee || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentPurchase.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="收货地址">{{ currentPurchase.shippingAddress || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注">{{ currentPurchase.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
          
          <el-col :span="24">
            <div style="margin-top: 20px;">
              <h4>采购明细</h4>
              <el-table :data="currentPurchase.items" border style="width: 100%">
                <el-table-column prop="materialName" label="辅料名称" width="150" />
                <el-table-column prop="materialCode" label="辅料编码" width="120" />
                <el-table-column prop="specification" label="规格" width="120" />
                <el-table-column prop="quantity" label="数量" width="100" />
                <el-table-column prop="unit" label="单位" width="80" />
                <el-table-column prop="unitPrice" label="单价" width="100">
                  <template #default="{ row }">
                    ¥{{ row.unitPrice ? row.unitPrice.toFixed(2) : '0.00' }}
                  </template>
                </el-table-column>
                <el-table-column prop="totalPrice" label="总价" width="120">
                  <template #default="{ row }">
                    ¥{{ row.totalPrice ? row.totalPrice.toFixed(2) : '0.00' }}
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="采购状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getPurchaseItemStatusType(row.status)" size="small">{{ getPurchaseItemStatusLabel(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column v-if="userStore.user?.role === 'admin'" label="操作" width="200">
                  <template #default="{ row }">
                    <el-button type="primary" size="small" @click="handleUpdatePurchaseItemStatus(row)" :disabled="!row.supplierId">更新状态</el-button>
                    <el-button type="success" size="small" @click="handleAssignSupplier(row)">分配供应商</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-col>

          <el-col :span="24">
            <div style="margin-top: 20px;">
              <h4>支付记录</h4>
              <el-table :data="paymentRecords" border style="width: 100%" v-if="paymentRecords.length > 0">
                <el-table-column prop="paymentMethod" label="支付方式" width="120" />
                <el-table-column prop="amount" label="支付金额" width="120">
                  <template #default="{ row }">
                    ¥{{ row.amount ? row.amount.toFixed(2) : '0.00' }}
                  </template>
                </el-table-column>
                <el-table-column prop="paymentStatus" label="支付状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.paymentStatus === 'success' ? 'success' : 'danger'" size="small">
                      {{ row.paymentStatus === 'success' ? '成功' : '失败' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="transactionId" label="交易号" min-width="180" />
                <el-table-column prop="paymentTime" label="支付时间" width="180">
                  <template #default="{ row }">
                    {{ formatDateTime(row.paymentTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="remark" label="备注" />
              </el-table>
              <el-empty v-else description="暂无支付记录" :image-size="60" />
            </div>
          </el-col>
          

          

        </el-row>
      </div>
      <template #footer>
        <el-button @click="detailPurchaseVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 采购订单状态更新弹窗 -->
    <el-dialog v-model="purchaseStatusVisible" title="更新采购状态" width="500px" append-to-body>
      <el-form :model="purchaseStatusForm" :rules="purchaseStatusRules" ref="purchaseStatusFormRef" label-width="100px">
        <el-form-item label="采购状态" prop="status">
          <el-select v-model="purchaseStatusForm.status" placeholder="请选择采购状态" style="width: 100%">
            <el-option label="待处理" value="pending" />
            <el-option label="已发货" value="shipped" />
            <el-option label="已送达" value="delivered" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="purchaseStatusVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPurchaseStatus" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 采购项目状态更新弹窗 -->
    <el-dialog v-model="purchaseItemStatusVisible" title="更新物料采购状态" width="500px" append-to-body>
      <el-form :model="purchaseItemStatusForm" label-width="120px">
        <el-form-item label="物料名称">
          <span>{{ purchaseItemStatusForm.materialName }}</span>
        </el-form-item>
        <el-form-item label="采购状态" prop="status">
          <el-select v-model="purchaseItemStatusForm.status" placeholder="请选择采购状态" style="width: 100%">
            <el-option label="待采购" value="pending" />
            <el-option label="采购中" value="purchasing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="purchaseItemStatusVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPurchaseItemStatus" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>



    <!-- 供应商分配弹窗 -->
    <el-dialog v-model="supplierVisible" title="分配供应商" width="600px" append-to-body>
      <el-form :model="supplierForm" :rules="supplierRules" ref="supplierFormRef" label-width="100px">
        <el-form-item label="辅料名称">
          <span>{{ supplierForm.materialName }}</span>
        </el-form-item>
        <el-form-item label="当前供应商">
          <span>{{ supplierForm.currentSupplier || '-' }}</span>
        </el-form-item>
        <el-form-item label="分配供应商" prop="supplierId">
          <el-select v-model="supplierForm.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option 
              v-for="supplier in supplierList" 
              :key="supplier.id" 
              :label="supplier.supplierName" 
              :value="supplier.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="supplierVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitSupplier" :loading="submitting">确定分配</el-button>
      </template>
    </el-dialog>

    <!-- 库存操作弹窗 -->
    <el-dialog v-model="inventoryOperationVisible" :title="inventoryOperationForm.type === 'add' ? '增加库存' : '减少库存'" width="500px" append-to-body>
      <el-form :model="inventoryOperationForm" :rules="inventoryOperationRules" ref="inventoryOperationFormRef" label-width="100px">
        <el-form-item label="辅料名称">
          <span>{{ inventoryOperationForm.materialName }}</span>
        </el-form-item>
        <el-form-item label="当前库存">
          <span>{{ inventoryOperationForm.currentStock }} {{ inventoryOperationForm.unit }}</span>
        </el-form-item>
        <el-form-item label="操作数量" prop="quantity">
          <el-input
            v-model.number="inventoryOperationForm.quantity"
            type="number"
            placeholder="请输入操作数量"
            min="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inventoryOperationVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitInventoryOperation" :loading="submitting">确定操作</el-button>
      </template>
    </el-dialog>
    
    <!-- 支付弹窗 -->
    <el-dialog 
      v-model="paymentVisible" 
      title="支付订单" 
      width="500px" 
      append-to-body
      :before-close="handleClosePayment"
      custom-class="payment-dialog"
    >
      <div class="payment-content">
        <div class="payment-amount-section">
          <h3>订单金额</h3>
          <div class="amount-display">
            <span class="currency">¥</span>
            <span class="amount" v-if="currentPurchase">{{ currentPurchase.totalAmount ? currentPurchase.totalAmount.toFixed(2) : '0.00' }}</span>
          </div>
        </div>
        
        <el-form :model="paymentForm" :rules="paymentRules" ref="paymentFormRef" label-width="100px">
          <el-form-item label="支付方式" prop="paymentMethod">
            <el-select 
              v-model="paymentForm.paymentMethod" 
              placeholder="请选择支付方式" 
              style="width: 100%"
              class="payment-select"
            >
              <el-option 
                v-for="method in paymentMethods" 
                :key="method.value" 
                :label="method.label" 
                :value="method.value"
                class="payment-option"
              >
                <div class="payment-option-content">
                  <span class="payment-icon" :class="method.value"></span>
                  <span>{{ method.label }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              v-model="paymentForm.remark"
              type="textarea"
              placeholder="请输入备注"
              rows="3"
              style="width: 100%"
              class="remark-input"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button 
          @click="paymentVisible = false"
          class="cancel-button"
        >
          取消
        </el-button>
        <el-button 
          type="primary" 
          @click="handleSubmitPayment" 
          :loading="submitting"
          class="submit-button"
        >
          确认支付
        </el-button>
      </template>
    </el-dialog>
    

    

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus, Picture } from '@element-plus/icons-vue'
import { getRequirementList, getRequirementDetail, deleteRequirement, createRequirement, createRequirementFromScheme, lockRequirement } from '@/api/requirement'
import { getProjectList, getSchemeListByProjectId } from '@/api/project'
import { getPurchaseOrderList, getPurchaseOrderDetail, updatePurchaseOrderStatus, updateOrderItemStatus, updateOrderItemSupplier, processPayment, getPaymentRecords, getRecycledPurchaseOrders, restorePurchaseOrder, extendDeleteTime, permanentDeletePurchaseOrder, deletePurchaseOrder, confirmReceipt } from '@/api/purchaseOrder'
import { getSupplierList, getSuppliersByMaterialId } from '@/api/supplier'
import { shippingAddressApi } from '@/api/shippingAddress'

import { sendNotice, sendNoticeToAdminsAndSalesmen } from '@/api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

// 获取当前用户信息
const userStore = useUserStore()

// 需求列表
const requirementList = ref([])
const loading = ref(false)
const submitting = ref(false)

// 筛选条件
const filters = reactive({
  keyword: '',
  status: '',
  priority: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 项目列表
const projectList = ref([])
// 方案列表
const schemeList = ref([])

// 详情弹窗
const detailVisible = ref(false)
const currentRequirement = ref(null)

// 收货地址相关
const shippingAddresses = ref([])
const selectedAddressId = ref(null)

// 创建需求弹窗
const createVisible = ref(false)
const createFormRef = ref()
const createForm = reactive({
  projectId: null,
  schemeId: null,
  purpose: '',
  priority: 'normal'
})

const createRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'blur' }],
  schemeId: [{ required: true, message: '请选择方案', trigger: 'blur' }],
  purpose: [{ required: true, message: '请输入用途说明', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'blur' }]
}







// 标签页状态
const activeTab = ref(userStore.user?.role === 'salesman' ? 'purchase' : 'requirement')
// 回收站标签
const showRecycleTab = ref(userStore.user?.role === 'admin')

// 采购订单相关
const purchaseList = ref([])
const purchaseLoading = ref(false)

const purchaseFilters = reactive({
  keyword: '',
  status: ''
})

const purchasePagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 回收站相关
const recycleList = ref([])
const recycleLoading = ref(false)

const recycleFilters = reactive({
  keyword: ''
})

const recyclePagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const detailPurchaseVisible = ref(false)
const currentPurchase = ref(null)
const paymentRecords = ref([])


const purchaseStatusVisible = ref(false)
const purchaseStatusFormRef = ref()
const purchaseStatusForm = reactive({
  id: null,
  status: ''
})
const purchaseStatusRules = {
  status: [{ required: true, message: '请选择采购状态', trigger: 'change' }]
}

const purchaseItemStatusVisible = ref(false)
const purchaseItemStatusForm = reactive({
  id: null,
  materialName: '',
  status: ''
})



const supplierVisible = ref(false)
const supplierFormRef = ref()
const supplierList = ref([])
const supplierForm = reactive({
  id: null,
  materialName: '',
  currentSupplier: '',
  supplierId: null
})
const supplierRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }]
}

// 支付相关
const paymentVisible = ref(false)
const paymentFormRef = ref()
const paymentForm = reactive({
  orderId: null,
  paymentMethod: '',
  remark: ''
})
const paymentRules = {
  paymentMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
}

// 支付方式数据
const paymentMethods = [
  { label: '支付宝', value: 'alipay' },
  { label: '微信支付', value: 'wechat' },
  { label: '银行转账', value: 'bank' }
]

// 处理支付弹窗关闭
const handleClosePayment = (done) => {
  // 可以在这里添加关闭动画效果
  setTimeout(() => {
    done()
  }, 300)
}





// 库存操作相关
const inventoryOperationVisible = ref(false)
const inventoryOperationFormRef = ref()
const inventoryOperationForm = reactive({
  id: null,
  materialCode: '',
  materialName: '',
  currentStock: 0,
  stockThreshold: 500,
  alertRange: 50,
  quantity: 1,
  unit: '',
  type: 'add' // add 或 reduce
})
const inventoryOperationRules = {
  quantity: [{ required: true, message: '请输入操作数量', trigger: ['blur', 'change'] },
            { validator: (rule, value, callback) => {
                if (value === null || value === undefined || value === '') {
                  callback(new Error('请输入操作数量'))
                } else if (isNaN(value) || value <= 0) {
                  callback(new Error('操作数量必须大于0'))
                } else if (inventoryOperationForm.type === 'reduce' && value > inventoryOperationForm.currentStock) {
                  callback(new Error('减少数量不能大于当前库存数量'))
                } else {
                  callback()
                }
              }, trigger: ['blur', 'change'] }]
}

// 库存预警相关
const checkInventoryAlert = async (materialCode, quantity) => {
  const stockThreshold = inventoryOperationForm.stockThreshold || 500
  const alertRange = inventoryOperationForm.alertRange || 50
  const lowerThreshold = stockThreshold - alertRange
  
  if (quantity < lowerThreshold) {
    // 触发库存预警
    console.log(`库存预警：辅料 ${materialCode} 库存不足，当前库存: ${quantity}，阈值: ${lowerThreshold}`)
    
    // 发送预警消息给管理员和业务员
      try {
        const noticeContent = `辅料 ${materialCode} 库存不足，当前库存: ${quantity}，阈值: ${lowerThreshold}`
        
        const res = await sendNoticeToAdminsAndSalesmen('库存预警', noticeContent, 'system', null)
        if (res.code === 200) {
          console.log('库存预警消息发送成功')
        }
      } catch (error) {
        console.error('发送库存预警消息失败:', error)
      }
    
    ElMessage.warning(`库存预警：辅料 ${materialCode} 库存不足，当前库存: ${quantity}，阈值: ${lowerThreshold}`)
  }
}





// 加载需求列表
const loadRequirementList = async () => {
  loading.value = true
  try {
    const params = {
      ...filters,
      // 过滤掉已锁单的需求
      status: filters.status || 'pending',
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    
    // 只有非管理员才添加creatorId，管理员查看所有需求单
      if (userStore.user?.role !== 'admin') {
        params.creatorId = userStore.user?.id || 1
      }
    
    const res = await getRequirementList(params)
    if (res.code === 200) {
      requirementList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      requirementList.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('获取需求列表失败:', error)
    ElMessage.error('获取需求列表失败')
  } finally {
    loading.value = false
  }
}

// 加载项目列表
const loadProjectList = async () => {
  try {
    const res = await getProjectList({ userId: userStore.user?.id || 1 })
    if (res.code === 200) {
      projectList.value = res.data || []
    }
  } catch (error) {
    console.error('获取项目列表失败:', error)
    ElMessage.error('获取项目列表失败')
  }
}

// 加载方案列表
const loadSchemeList = async (projectId) => {
  if (!projectId) {
    schemeList.value = []
    return
  }
  try {
    const res = await getSchemeListByProjectId(projectId)
    if (res.code === 200) {
      schemeList.value = res.data || []
    }
  } catch (error) {
    console.error('获取方案列表失败:', error)
    ElMessage.error('获取方案列表失败')
  }
}

// 加载收货地址列表
const loadShippingAddresses = async () => {
  try {
    const response = await shippingAddressApi.getByUserId(userStore.user?.id)
    if (response.code === 200) {
      shippingAddresses.value = response.data
      // 如果有默认地址，自动选择
      const defaultAddress = shippingAddresses.value.find(addr => addr.isDefault === 1)
      if (defaultAddress) {
        selectedAddressId.value = defaultAddress.id
      }
    }
  } catch (error) {
    console.error('获取收货地址失败:', error)
    ElMessage.error('获取收货地址失败')
  }
}

// 查看需求详情
const handleViewDetail = async (row) => {
  try {
    const res = await getRequirementDetail(row.id)
    if (res.code === 200) {
      currentRequirement.value = res.data
      
      // 使用产品自身的库存数据
      if (currentRequirement.value.items) {
        currentRequirement.value.items.forEach(item => {
          item.stockQuantity = item.stock || 0
        })
      }
      
      // 直接使用后端计算的值，不再前端计算
      // 后端已经在创建需求单时计算了预期货期和货款总额
      
      // 加载收货地址列表
      await loadShippingAddresses()
      
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取需求详情失败:', error)
    ElMessage.error('获取需求详情失败')
  }
}

// 打开订单详情对话框
const handleOrderDetail = async (row) => {
  await handleViewDetail(row)
}

// 处理确认锁单
const handleLockOrder = async () => {
  if (!currentRequirement.value) return
  
  try {
    // 检查是否选择了收货地址
    if (!selectedAddressId.value) {
      ElMessage.error('请选择收货地址')
      return
    }
    
    await ElMessageBox.confirm('确认锁单后将生成采购订单，不可回退。请确认订单内容是否正确？', '确认锁单', {
      confirmButtonText: '确认锁单',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 检查库存数量
    const insufficientItems = []
    
    if (currentRequirement.value.items) {
      for (const item of currentRequirement.value.items) {
        const currentStock = item.stockQuantity || 0
        const requiredQuantity = item.quantity || 0
        
        if (currentStock < requiredQuantity) {
          insufficientItems.push({
            materialName: item.materialName,
            currentStock: currentStock,
            requiredQuantity: requiredQuantity
          })
        }
      }
    }
    
    // 如果有库存不足的辅料，阻止锁单并发送通知
    if (insufficientItems.length > 0) {
      // 构建错误提示信息
      let errorMessage = '以下辅料库存不足，无法锁单：\n'
      insufficientItems.forEach(item => {
        errorMessage += `${item.materialName}：当前库存 ${item.currentStock}，需要 ${item.requiredQuantity}\n`
      })
      
      // 显示错误提示
      ElMessage.error(errorMessage)
      
      // 发送通知给管理员和业务员
      try {
        const noticeContent = `需求单 ${currentRequirement.value.requirementCode} 中存在库存不足的辅料，需要及时补充：\n${errorMessage}`
        
        const res = await sendNoticeToAdminsAndSalesmen('库存不足通知', noticeContent, 'business', currentRequirement.value.id)
        if (res.code === 200) {
          console.log('库存不足通知发送成功')
        }
      } catch (error) {
        console.error('发送库存不足通知失败:', error)
      }
      
      return
    }
    
    submitting.value = true
    
    // 调用锁单API，传递收货地址ID
    const res = await lockRequirement(currentRequirement.value.id, selectedAddressId.value)
    if (res.code === 200) {
      ElMessage.success('锁单成功，采购订单已生成')
      detailVisible.value = false
      loadRequirementList()
    } else {
      ElMessage.error(res.msg || '锁单失败')
    }
    submitting.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error('锁单失败:', error)
      ElMessage.error('锁单失败')
    }
    submitting.value = false
  }
}



// 创建需求
const handleCreateRequirement = () => {
  // 重置表单
  Object.assign(createForm, {
    projectId: null,
    schemeId: null,
    purpose: '',
    priority: 'normal'
  })
  // 加载项目列表
  loadProjectList()
  // 清空方案列表
  schemeList.value = []
  createVisible.value = true
}

// 提交创建需求
const handleSubmitCreate = async () => {
  if (!createFormRef.value) return
  await createFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 从方案创建需求
        const res = await createRequirementFromScheme(createForm.schemeId)
        if (res.code === 200) {
          ElMessage.success('需求创建成功')
          createVisible.value = false
          loadRequirementList()
        }
      } catch (error) {
        console.error('创建需求失败:', error)
        ElMessage.error('创建需求失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 删除需求
const handleDeleteRequirement = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该采购需求吗？', '提示', {
      type: 'warning'
    })
    const res = await deleteRequirement(row.id)
    if (res.code === 200) {
      ElMessage.success('需求删除成功')
      loadRequirementList()
    }
  } catch (error) {
    console.error('删除需求失败:', error)
    ElMessage.error('删除需求失败')
  }
}

// 优先级类型映射
const getPriorityType = (priority) => {
  const map = {
    'low': 'info',
    'normal': 'primary',
    'high': 'warning',
    'urgent': 'danger'
  }
  return map[priority] || 'info'
}

// 优先级名称映射
const getPriorityLabel = (priority) => {
  const map = {
    'low': '低',
    'normal': '普通',
    'high': '高',
    'urgent': '紧急'
  }
  return map[priority] || '普通'
}

// 状态类型映射
const getStatusType = (status) => {
  const map = {
    'pending': 'warning',
    'locked': 'success'
  }
  return map[status] || 'info'
}

// 状态名称映射
const getStatusLabel = (status) => {
  const map = {
    'pending': '待锁单',
    'locked': '已锁单'
  }
  return map[status] || status
}

// 格式化日期时间为24小时制
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  // 转换为Date对象
  const date = new Date(dateTime)
  // 格式化日期时间为24小时制：yyyy-MM-dd HH:mm:ss
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 格式化日期为yyyy-MM-dd
const formatDate = (date) => {
  if (!date) return ''
  const dateObj = new Date(date)
  const year = dateObj.getFullYear()
  const month = String(dateObj.getMonth() + 1).padStart(2, '0')
  const day = String(dateObj.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 支付状态类型映射
const getPaymentStatusType = (status) => {
  const map = {
    'paid': 'success',
    'unpaid': 'warning',
    'failed': 'danger'
  }
  return map[status] || 'info'
}

// 支付状态名称映射
const getPaymentStatusLabel = (status) => {
  const map = {
    'paid': '已支付',
    'unpaid': '待支付',
    'failed': '支付失败'
  }
  return map[status] || '未支付'
}

// 物流状态类型映射


// 处理支付
const handlePayment = (row) => {
  paymentForm.orderId = row.id
  paymentForm.paymentMethod = ''
  paymentForm.remark = ''
  paymentVisible.value = true
}

// 处理确认收货
const handleConfirmReceipt = async (row) => {
  try {
    await ElMessageBox.confirm('确认收货后，订单状态将更新为已完成。确定要继续吗？', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    submitting.value = true
    const res = await confirmReceipt(row.id)
    if (res.code === 200) {
      ElMessage.success('确认收货成功')
      loadPurchaseList()
    } else {
      ElMessage.error(res.msg || '确认收货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
      ElMessage.error('确认收货失败')
    }
  } finally {
    submitting.value = false
  }
}

// 提交支付
const handleSubmitPayment = async () => {
  if (!paymentFormRef.value) return
  await paymentFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await processPayment(paymentForm.orderId, paymentForm.paymentMethod, paymentForm.remark)
        if (res.code === 200) {
          ElMessage.success('支付成功')
          paymentVisible.value = false
          // 重新加载采购订单列表
          loadPurchaseList()
          // 如果当前在详情页，重新加载详情
          if (currentPurchase.value && currentPurchase.value.id === paymentForm.orderId) {
            handleViewPurchaseDetail({ id: paymentForm.orderId })
          }
        } else {
          ElMessage.error(res.message || '支付失败')
        }
      } catch (error) {
        console.error('支付失败:', error)
        ElMessage.error('支付失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 处理更新物流状态






// 分页事件处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadRequirementList()
}

const handleCurrentChange = (current) => {
  pagination.page = current
  loadRequirementList()
}

// 重置筛选条件
const resetFilters = () => {
  Object.assign(filters, {
    keyword: '',
    status: '',
    priority: ''
  })
  loadRequirementList()
}

// 监听项目变化，加载对应方案
const handleProjectChange = async (value) => {
  createForm.schemeId = null
  await loadSchemeList(value)
}

// 标签页切换处理
const handleTabClick = (tab) => {
  if (tab.props.name === 'purchase') {
    loadPurchaseList()
  }
}

// 加载采购订单列表
const loadPurchaseList = async () => {
  purchaseLoading.value = true
  try {
    const params = {
      ...purchaseFilters,
      page: purchasePagination.page,
      pageSize: purchasePagination.pageSize
    }
    
    if (userStore.user?.role !== 'admin' && userStore.user?.role !== 'salesman' && userStore.user?.id) {
      params.creatorId = userStore.user.id
    }
    
    const res = await getPurchaseOrderList(params)
    
    if (res.code === 200) {
      purchaseList.value = res.data.records || []
      purchasePagination.total = res.data.total || 0
    } else {
      purchaseList.value = []
      purchasePagination.total = 0
    }
  } catch (error) {
    console.error('获取采购订单列表失败:', error)
    ElMessage.error('获取采购订单列表失败')
  } finally {
    purchaseLoading.value = false
  }
}

// 查看采购订单详情
const handleViewPurchaseDetail = async (row) => {
  try {
    const res = await getPurchaseOrderDetail(row.id)
    if (res.code === 200) {
      currentPurchase.value = res.data
      console.log('采购订单详情:', currentPurchase.value)
      
      // 获取支付记录
      const paymentRes = await getPaymentRecords(row.id)
      if (paymentRes.code === 200) {
        paymentRecords.value = paymentRes.data || []
      }
      
      detailPurchaseVisible.value = true
    }
  } catch (error) {
    console.error('获取采购详情失败:', error)
    ElMessage.error('获取采购详情失败')
  }
}

// 更新采购订单状态
const handleUpdatePurchaseStatus = (row) => {
  Object.assign(purchaseStatusForm, {
    id: row.id,
    status: row.status
  })
  purchaseStatusVisible.value = true
}

const handleSubmitPurchaseStatus = async () => {
  if (!purchaseStatusFormRef.value) return
  await purchaseStatusFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await updatePurchaseOrderStatus(purchaseStatusForm.id, purchaseStatusForm.status)
        if (res.code === 200) {
          ElMessage.success('采购状态更新成功')
          purchaseStatusVisible.value = false
          loadPurchaseList()
        }
      } catch (error) {
        console.error('更新采购状态失败:', error)
        ElMessage.error('更新采购状态失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 更新采购项目状态
const handleUpdatePurchaseItemStatus = (row) => {
  if (!row.supplierId) {
    ElMessage.warning('请先分配供应商，再更新采购状态')
    return
  }
  Object.assign(purchaseItemStatusForm, {
    id: row.id,
    materialName: row.materialName,
    status: row.status
  })
  purchaseItemStatusVisible.value = true
}

const handleSubmitPurchaseItemStatus = async () => {
  submitting.value = true
  try {
    const res = await updateOrderItemStatus(purchaseItemStatusForm.id, purchaseItemStatusForm.status)
    if (res.code === 200) {
      ElMessage.success('物料采购状态更新成功')
      purchaseItemStatusVisible.value = false
      handleViewPurchaseDetail(currentPurchase.value)
    }
  } catch (error) {
    console.error('更新物料采购状态失败:', error)
    ElMessage.error('更新物料采购状态失败')
  } finally {
    submitting.value = false
  }
}



// 加载供应商列表
const loadSuppliers = async (materialId = null) => {
  try {
    if (materialId) {
      // 加载可以提供该辅料的供应商
      const res = await getSuppliersByMaterialId(materialId)
      if (res.code === 200) {
        supplierList.value = res.data || []
      }
    } else {
      // 加载所有供应商
      const res = await getSupplierList()
      if (res.code === 200) {
        supplierList.value = res.data || []
      }
    }
  } catch (error) {
    console.error('获取供应商列表失败:', error)
    ElMessage.error('获取供应商列表失败')
  }
}

// 分配供应商
const handleAssignSupplier = async (row) => {
  await loadSuppliers(row.materialId)
  Object.assign(supplierForm, {
    id: row.id,
    materialId: row.materialId,
    materialName: row.materialName,
    currentSupplier: row.supplierName || '-',
    supplierId: null
  })
  supplierVisible.value = true
}

const handleSubmitSupplier = async () => {
  if (!supplierFormRef.value) return
  await supplierFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // Find the selected supplier to get the supplier name
        const selectedSupplier = supplierList.value.find(supplier => supplier.id === supplierForm.supplierId)
        if (!selectedSupplier) {
          ElMessage.error('请选择有效的供应商')
          return
        }
        
        const res = await updateOrderItemSupplier(supplierForm.id, supplierForm.supplierId, selectedSupplier.supplierName)
        if (res.code === 200) {
          ElMessage.success('供应商分配成功')
          supplierVisible.value = false
          handleViewPurchaseDetail(currentPurchase.value)
        }
      } catch (error) {
        console.error('分配供应商失败:', error)
        ElMessage.error('分配供应商失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 处理库存操作
const handleInventoryOperation = (row, type) => {
  Object.assign(inventoryOperationForm, {
    id: row.id,
    materialCode: row.materialCode,
    materialName: row.materialName,
    currentStock: row.stockQuantity || 0,
    stockThreshold: row.stockThreshold || row.stock_threshold || 500,
    alertRange: row.alertRange || row.alert_range || 50,
    quantity: 1,
    unit: row.unit,
    type: type
  })
  inventoryOperationVisible.value = true
}

// 提交库存操作
const handleSubmitInventoryOperation = async () => {
  if (!inventoryOperationFormRef.value) return
  await inventoryOperationFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 计算新的库存数量
        let newQuantity
        if (inventoryOperationForm.type === 'add') {
          newQuantity = inventoryOperationForm.currentStock + Number(inventoryOperationForm.quantity)
        } else {
          newQuantity = inventoryOperationForm.currentStock - Number(inventoryOperationForm.quantity)
        }
        
        // 直接更新本地数据，实际库存更新通过辅料管理库进行
        ElMessage.success(inventoryOperationForm.type === 'add' ? '库存增加成功' : '库存减少成功')
        inventoryOperationVisible.value = false
        
        // 更新当前需求详情中的库存数量
        if (currentRequirement.value && currentRequirement.value.items) {
          const item = currentRequirement.value.items.find(i => i.materialCode === inventoryOperationForm.materialCode)
          if (item) {
            item.stockQuantity = newQuantity
          }
        }
        
        // 检查库存预警
        await checkInventoryAlert(inventoryOperationForm.materialCode, newQuantity)
      } catch (error) {
        console.error('库存操作失败:', error)
        ElMessage.error('库存操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 采购订单分页事件处理
const handlePurchaseSizeChange = (size) => {
  purchasePagination.pageSize = size
  loadPurchaseList()
}

const handlePurchaseCurrentChange = (current) => {
  purchasePagination.page = current
  loadPurchaseList()
}

// 重置采购订单筛选条件
const resetPurchaseFilters = () => {
  Object.assign(purchaseFilters, {
    keyword: '',
    status: ''
  })
  loadPurchaseList()
}

// 加载回收站订单列表
const loadRecycleList = async () => {
  recycleLoading.value = true
  try {
    const params = {
      ...recycleFilters,
      page: recyclePagination.page,
      pageSize: recyclePagination.pageSize
    }
    
    const res = await getRecycledPurchaseOrders(params)
    
    if (res.code === 200) {
      recycleList.value = res.data.records || []
      recyclePagination.total = res.data.total || 0
    } else {
      recycleList.value = []
      recyclePagination.total = 0
    }
  } catch (error) {
    console.error('获取回收站订单列表失败:', error)
    ElMessage.error('获取回收站订单列表失败')
  } finally {
    recycleLoading.value = false
  }
}

// 恢复订单
const handleRestoreOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确定要恢复该订单吗？', '恢复订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await restorePurchaseOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('订单恢复成功')
      loadRecycleList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复订单失败:', error)
      ElMessage.error('恢复订单失败')
    }
  }
}

// 延长删除时间
const handleExtendDeleteTime = async (row) => {
  try {
    await ElMessageBox.confirm('确定要延长该订单的删除时间吗？', '延长删除时间', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await extendDeleteTime(row.id)
    if (res.code === 200) {
      ElMessage.success('删除时间延长成功')
      loadRecycleList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('延长删除时间失败:', error)
      ElMessage.error('延长删除时间失败')
    }
  }
}

// 永久删除订单
const handlePermanentDeleteOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确定要永久删除该订单吗？此操作不可恢复！', '永久删除订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'danger'
    })
    
    const res = await permanentDeletePurchaseOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('订单永久删除成功')
      loadRecycleList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除订单失败:', error)
      ElMessage.error('永久删除订单失败')
    }
  }
}

// 删除采购订单（软删除）
const handleDeletePurchaseOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该订单删除到回收站吗？', '删除订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deletePurchaseOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('订单删除成功，已进入回收站')
      loadPurchaseList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订单失败:', error)
      ElMessage.error('删除订单失败')
    }
  }
}

// 重置回收站筛选条件
const resetRecycleFilters = () => {
  Object.assign(recycleFilters, {
    keyword: ''
  })
  loadRecycleList()
}

// 回收站分页事件处理
const handleRecycleSizeChange = (size) => {
  recyclePagination.pageSize = size
  loadRecycleList()
}

const handleRecycleCurrentChange = (current) => {
  recyclePagination.page = current
  loadRecycleList()
}

// 采购订单状态类型映射
const getPurchaseStatusType = (status) => {
  const map = {
    pending: 'info',
    shipped: 'warning',
    delivered: 'success',
    cancelled: 'danger',
    completed: 'success'
  }
  return map[status] || 'info'
}

// 采购订单状态名称映射
const getPurchaseStatusLabel = (status) => {
  const map = {
    pending: '待处理',
    shipped: '已发货',
    delivered: '已送达',
    cancelled: '已取消',
    completed: '已完成'
  }
  return map[status] || status
}

// 采购项目状态类型映射
const getPurchaseItemStatusType = (status) => {
  const map = {
    pending: 'info',
    purchasing: 'warning',
    completed: 'success',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

// 采购项目状态名称映射
const getPurchaseItemStatusLabel = (status) => {
  const map = {
    pending: '待采购',
    purchasing: '采购中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[status] || status
}

onMounted(() => {
  loadRequirementList()
})
</script>

<style scoped>
.requirement-management {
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

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.status-tag {
  margin-right: 20px;
}

.requirement-detail {
  padding: 10px;
}


.material-image-section {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
}

.material-image-thumbnail {
  width: 100%;
  height: 100%;
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  transition: all 0.3s;
}

.material-image-thumbnail:hover {
  transform: scale(1.05);
  border-color: #409eff;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  color: #909399;
}

.image-error-text {
  margin-top: 8px;
  font-size: 12px;
}

/* 右侧文字信息区域 */
.material-info-section {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-gap: 12px;
  align-items: center;
}

.info-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  min-width: 0;
}

.info-item .label {
  font-weight: bold;
  margin-right: 8px;
  color: #606266;
  white-space: nowrap;
  min-width: 70px;
}

.info-item .value {
  color: #303133;
  flex: 1;
  word-break: break-word;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 支付弹窗样式 */
.payment-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.payment-content {
  animation: fadeIn 0.3s ease-in-out;
}

.payment-amount-section {
  margin-bottom: 30px;
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.payment-amount-section h3 {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 16px;
  font-weight: normal;
}

.amount-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
}

.currency {
  font-size: 24px;
  color: #409eff;
  margin-right: 5px;
}

.amount {
  font-size: 36px;
  font-weight: bold;
  color: #303133;
  transition: all 0.3s ease;
}

.payment-select {
  transition: all 0.3s ease;
}

.payment-select:hover {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.payment-option-content {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

/* 收货地址对话框样式 */
.address-dialog {
  border-radius: 12px;
  overflow: hidden;
  animation: fadeIn 0.3s ease-in-out;
}

.address-form {
  padding: 10px 0;
}

.form-input {
  transition: all 0.3s ease;
}

.form-input:hover {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.form-select {
  transition: all 0.3s ease;
}

.form-select:hover {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.form-textarea {
  resize: vertical;
  transition: all 0.3s ease;
}

.form-textarea:hover {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.address-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 15px;
}

.address-select-item {
  flex: 1;
  min-width: 150px;
  margin-bottom: 0 !important;
}

.default-address-checkbox {
  margin-top: 10px;
  margin-bottom: 15px;
}

.cancel-button {
  margin-right: 10px;
  transition: all 0.3s ease;
}

.save-button {
  transition: all 0.3s ease;
}

.save-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.5);
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.payment-icon {
  width: 24px;
  height: 24px;
  margin-right: 10px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  color: white;
}

.payment-icon.alipay {
  background-color: #1677ff;
}

.payment-icon.wechat {
  background-color: #07C160;
}

.payment-icon.bank {
  background-color: #FF6B35;
}

.remark-input {
  transition: all 0.3s ease;
}

.remark-input:focus {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.submit-button {
  transition: all 0.3s ease;
  animation: pulse 2s infinite;
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.cancel-button {
  transition: all 0.3s ease;
}

.cancel-button:hover {
  transform: translateY(-1px);
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(64, 158, 255, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(64, 158, 255, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(64, 158, 255, 0);
  }
}

/* 支付状态变化动画 */
.payment-status-transition {
  transition: all 0.5s ease;
}

.payment-success {
  animation: successBounce 0.6s ease-in-out;
}

@keyframes successBounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10px);
  }
  60% {
    transform: translateY(-5px);
  }
}
</style>
