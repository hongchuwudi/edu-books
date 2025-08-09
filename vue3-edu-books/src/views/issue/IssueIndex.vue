<template>
  <div class="optimized-issue-container">
    <!-- 头部区域简化 -->
    <div class="header">
      <h2>教材领取记录</h2>
      <el-button type="primary" plain @click="flussh()" :loading="loading" circle>
        <el-icon>
          <Refresh />
        </el-icon>

      </el-button>
    </div>

    <!-- 精简表格 -->
    <el-card shadow="never" class="compact-table-card">
      <el-table :data="issueList.records" v-loading="loading" height="calc(100vh - 200px)" style="width: 100%"
        @row-click="showDetailDrawer">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="bookName" label="教材名称" show-overflow-tooltip />
        <el-table-column prop="receiverName" label="领取人" />
        <el-table-column label="角色" align="center">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)" size="small">
              {{ formatRole(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small" effect="light">
              {{ formatStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="issueDate" label="领取日期" />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" circle @click.stop="handleAction(row.id, 'confirm')"
              :icon="Check" type="success" plain />
            <el-button v-if="row.status === 0" size="small" circle @click.stop="handleAction(row.id, 'cancel')"
              :icon="CloseBold" type="danger" plain />
          </template>
        </el-table-column>
      </el-table>

      <!-- 简化分页 -->
      <el-pagination class="compact-pagination" v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize" :total="issueList.total" :page-sizes="[10, 20, 50]"
        layout="total, prev, pager, next, sizes" @size-change="fetchIssues" @current-change="fetchIssues" />
    </el-card>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="领取详情" direction="rtl" size="40%">
      <div class="detail-content" v-if="currentDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="教材名称">{{ currentDetail.bookName }}</el-descriptions-item>
          <el-descriptions-item label="ISBN">{{ currentDetail.isbn }}</el-descriptions-item>
          <el-descriptions-item label="领取数量">{{ currentDetail.issueQuantity }}</el-descriptions-item>
          <el-descriptions-item label="领取人">{{ currentDetail.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="所在学校">{{ currentDetail.receiverSchool }}</el-descriptions-item>
          <el-descriptions-item label="领取用途">{{ currentDetail.purpose }}</el-descriptions-item>
          <el-descriptions-item label="领取日期">{{ currentDetail.issueDate }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>

    <!-- 统一确认对话框 -->
    <el-dialog v-model="confirmDialogVisible" :title="actionType === 'confirm' ? '确认领取' : '取消领取'" width="30%">
      <span>{{ actionType === 'confirm' ? '确认该教材已领取？' : '确认取消该领取记录？' }}</span>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :loading="confirmLoading">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Refresh, Check, CloseBold } from '@element-plus/icons-vue'
import { queryIssueByPage, changeIssueStatus } from '@/api/issue'

const queryParams = ref({
  pageNum: 1,
  pageSize: 10
})

const issueList = ref({ total: 0, records: [] })
const loading = ref(false)
const confirmDialogVisible = ref(false)
const confirmLoading = ref(false)
const drawerVisible = ref(false)
const currentDetail = ref(null)
const currentActionId = ref(null)
const actionType = ref('confirm') // 'confirm' or 'cancel'

// 刷新数据
const flussh = () => {
  queryParams.value.pageNum = 1
  fetchIssues()
  ElMessage.success('数据已刷新')
  loading.value = false
}

// 获取数据
const fetchIssues = async () => {
  try {
    loading.value = true
    const res = await queryIssueByPage(queryParams.value)
    issueList.value = res || { total: 0, records: [] }
    for(let i = 0; i < issueList.value.records.length; i++) {
      const record = issueList.value.records[i]
      console.log(`获取教材领取第${i}条记录:`, record)
    }

  } catch (error) {
    // ElMessage.error('获取数据失败: ' + (error.message || error))
    console.error('获取数据失败:', error.message || error)
  } finally {
    loading.value = false
  }
}

// 显示详情抽屉
const showDetailDrawer = (row) => {
  currentDetail.value = row
  drawerVisible.value = true
}

// 处理操作按钮
const handleAction = (id, type) => {
  currentActionId.value = id
  actionType.value = type
  confirmDialogVisible.value = true
}

// 确认操作
const handleConfirm = async () => {
  try {
    confirmLoading.value = true
    const status = actionType.value === 'confirm' ? 1 : 2
    await changeIssueStatus(currentActionId.value, status)
    ElMessage.success('操作成功',currentActionId.value, status)
    fetchIssues()
    confirmDialogVisible.value = false
  } catch (error) {
    // ElMessage.error('操作失败: ' + (error.message || error))
    console.error('操作失败:', error.message || error)
  } finally {
    confirmLoading.value = false
  }
}

// 格式化方法
const formatRole = (role) => {
  return ['管理员', '教师', '学生'][role] || '未知'
}
const formatStatus = (status) => {
  return ['待处理', '已领取', '已取消'][status] || '未知'
}
const roleTagType = (role) => {
  return ['danger', 'warning', 'success'][role] || ''
}
const statusTagType = (status) => {
  return ['info', 'success', 'danger'][status] || ''
}

// 初始化
fetchIssues()
</script>

<style lang="scss" scoped>
.optimized-issue-container {
  // 基础布局
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16px;
  display: flex;
  flex-direction: column;
  background-color: var(--el-bg-color-page);
  box-sizing: border-box;
  overflow: hidden; // 禁止外层滚动

  .header {
    flex-shrink: 0; // 固定高度
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding: 8px 0;

    h2 {
      margin: 0;
      font-size: 18px;
      color: var(--el-text-color-primary);
    }
  }

  .compact-table-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    border-radius: 8px;
    overflow: hidden;
    min-height: 0; // 关键修复：允许flex项内部滚动

    :deep(.el-card__body) {
      height: 100%;
      display: flex;
      flex-direction: column;
      padding: 0;
    }

    .el-table-wrapper {
      flex: 1;
      overflow: hidden;
      display: flex;
      flex-direction: column;

      .el-table {
        flex: 1;
        height: 100% !important; // 强制高度继承

        &__body-wrapper {
          overflow-y: auto !important;
        }
      }
    }

    .compact-pagination {
      flex-shrink: 0;
      padding: 12px;
      background: var(--el-bg-color);
      border-top: 1px solid var(--el-border-color-light);
    }
  }

  // 详情抽屉适配
  .detail-content {
    padding: 20px;
    height: 100%;
    overflow-y: auto;

    :deep(.el-descriptions) {
      margin-top: -20px;
    }
    :deep(.el-descriptions__label) {
      width: 100px;
      font-weight: bold;
    }
  }
}

// 移动端适配
@media (max-width: 768px) {
  .optimized-issue-container {
    padding: 8px;
    position: relative; // 移动端恢复常规布局

    .header {
      flex-wrap: wrap;
      gap: 8px;
    }

    .compact-table-card {
      :deep(.el-table) {
        font-size: 12px;

        td,
        th {
          padding: 4px 0;
        }
      }
    }
  }
}
</style>