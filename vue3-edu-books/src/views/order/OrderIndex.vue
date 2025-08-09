<template>
  <div class="order-management-container">
    <el-card class="box-card">
      <!-- <template #header> 这个header继承父组件会导致百分比高度计算失误,多计算padding--> 
      <template #header>
        <div class="card-header">
          <h2>{{ viewMode === 'my' ? '我的订单' : '所有订单' }}</h2>
          <div>
            <el-button-group>
              <el-button :type="viewMode === 'my' ? 'primary' : ''" @click="switchViewMode('my')">
                我的订单
              </el-button>
              <el-button :type="viewMode === 'all' ? 'primary' : ''" @click="switchViewMode('all')">
                所有订单
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 查询条件 - 仅在所有订单模式下显示 -->
      <div v-if="viewMode === 'all'" class="query-form">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="教材名称">
            <el-input v-model="queryParams.bookName" placeholder="请输入教材名称" clearable />
          </el-form-item>
          <el-form-item label="订购人">
            <el-input v-model="queryParams.userName" placeholder="请输入订购人姓名" clearable />
          </el-form-item>
          <el-form-item label="订单类型">
            <el-select v-model="queryParams.orderType" placeholder="请选择订单类型" clearable filterable>
              <el-option label="教师订购" :value="1" />
              <el-option label="学生订购" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="订单状态">
            <el-select v-model="queryParams.status" placeholder="请选择订单状态" clearable filterable>
              <el-option label="待处理" :value="1"></el-option>
              <el-option label="已完成" :value="2"></el-option>
              <el-option label="已取消" :value="3"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="日期范围">
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
              end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="handleDateChange" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 订单表格 -->
      <div class="table-container">
        <el-table :inline = "true" v-loading="loading" :data="orderList" border style="width: 100%" height="100%"
          element-loading-text="拼命加载中..." element-loading-spinner="el-icon-loading">
          <!-- 表格列保持不变 -->
          <el-table-column prop="id" label="订单ID" width="100" align="center" />
          <el-table-column prop="bookName" label="教材名称" min-width="150" />
          <el-table-column prop="orderQuantity" label="订购数量" width="100" align="center" />
          <el-table-column prop="orderPersonName" label="订购人" width="120" />
          <el-table-column prop="orderType" label="订购类型" width="120" align="center">
            <template #default="{ row }">
              {{ formatOrderType(row.orderType) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="订单状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">
                {{ formatStatus(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="orderDate" label="下单时间" width="180" align="center">
            <template #default="{ row }">
              {{ new Date(row.orderDate).toLocaleString() }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button v-if="row.status === 1" type="danger" size="small" round plain :icon="Delete"
                @click="handleCancel(row.id)">
                取消
              </el-button>
              <el-button v-if="row.status === 1" type="success" size="small" round plain :icon="Check"
                @click="showCompleteDialog(row.id)">
                完成
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 - 仅在所有订单模式下显示 -->
      <div v-if="viewMode === 'all'" class="pagination">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper" :total="total"
          @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
  
    </el-card>

    <!-- 完成订单确认对话框 -->
    <el-dialog v-model="completeDialogVisible" title="确认完成订单" width="30%" center>
      <span>确认要完成该订单吗？</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="completeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleComplete">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Check, Delete } from '@element-plus/icons-vue'
import { getMyOrders, queryOrders, cancelOrder, completeOrder } from '@/api/order'

// 视图模式：my-我的订单，all-所有订单
const viewMode = ref('my')

// 订单数据
const orderList = ref([])
const loading = ref(false)
const completeDialogVisible = ref(false)
const currentOrderId = ref(null)
const total = ref(0)
const dateRange = ref([])

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  bookName: '',
  userName: '',
  orderType: undefined,
  status: undefined,
  beginDate: '',
  endDate: ''
})

// 切换视图模式
const switchViewMode = (mode) => {
  viewMode.value = mode
  if (mode === 'my') {
    fetchMyOrders()
  } else {
    fetchAllOrders()
  }
}

// 获取我的订单
const fetchMyOrders = async () => {
  try {
    loading.value = true
    const res = await getMyOrders()
    orderList.value = res || []
  } catch (error) {
    // ElMessage.error('获取订单列表失败: ' + (error.message || error))
    console.error('获取订单列表失败:', error.msg || error)
  } finally {
    loading.value = false
  }
}

// 获取所有订单
const fetchAllOrders = async () => {
  try {
    loading.value = true
    const res = await queryOrders(queryParams.value)
    orderList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    // ElMessage.error('获取订单列表失败: ' + (error.message || error))
    console.error('获取订单列表失败:', error.msg || error)
  } finally {
    loading.value = false
  }
}

// 处理日期范围选择
const handleDateChange = (dates) => {
  if (dates && dates.length === 2) {
    queryParams.value.beginDate = dates[0] + 'T00:00:00'
    queryParams.value.endDate = dates[1] + 'T23:59:59'
  } else {
    queryParams.value.beginDate = ''
    queryParams.value.endDate = ''
  }
}

// 查询
const handleQuery = () => {
  queryParams.value.pageNum = 1
  fetchAllOrders()
}

// 重置查询
const resetQuery = () => {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    bookName: '',
    userName: '',
    orderType: undefined,
    status: undefined,
    beginDate: '',
    endDate: ''
  }
  dateRange.value = []
  fetchAllOrders()
}

// 分页大小变化
const handleSizeChange = (val) => {
  queryParams.value.pageSize = val
  fetchAllOrders()
}

// 当前页变化
const handleCurrentChange = (val) => {
  queryParams.value.pageNum = val
  fetchAllOrders()
}

// 其他方法保持不变...
const formatOrderType = (type) => {
  const types = {
    0: '管理员订购',
    1: '教师订购',
    2: '学生订购'
  }
  return types[type] || '未知类型'
}

const formatStatus = (status) => {
  const statusMap = {
    1: '待处理',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || '未知状态'
}

const getStatusTagType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const handleCancel = (orderId) => {
  ElMessageBox.confirm('确定要取消该订单吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelOrder(orderId)
      ElMessage.success('订单取消成功')
      viewMode.value === 'my' ? fetchMyOrders() : fetchAllOrders()
    } catch (error) {
      // ElMessage.error('取消订单失败: ' + (error.message || error))
      console.error('取消订单失败:', error.msg || error)
    }
  }).catch(() => { })
}

const showCompleteDialog = (orderId) => {
  currentOrderId.value = orderId
  completeDialogVisible.value = true
}

const handleComplete = async () => {
  try {
    await completeOrder(currentOrderId.value)
    ElMessage.success('订单已完成')
    completeDialogVisible.value = false
    viewMode.value === 'my' ? fetchMyOrders() : fetchAllOrders()
  } catch (error) {
    // ElMessage.error('完成订单失败: ' + (error.message || error))
    console.error('完成订单失败:', error.msg || error)
  }
}

// 组件挂载时加载数据
onMounted(() => {
  fetchMyOrders()
})
</script>

<style scoped>
.order-management-container {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  
}

.box-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.query-form {
  margin-bottom: 20px;
}

.table-container {
  flex: 1;
  min-height: 0;
  /* 关键：允许表格区域滚动 */
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-button {
  margin: 0 5px;
}

</style>