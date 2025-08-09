<template>
  <div class="user-management-container">
    <!-- 搜索表单 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable filterable>
            <el-option label="管理员" value="0" />
            <el-option label="教师" value="1" />
            <el-option label="学生" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable filterable>
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" size="default" @click="handleSearch" circle :icon="Search">
          </el-button>
          <el-button size="default" @click="resetSearch" :icon="Refresh" circle></el-button>
        </el-form-item>
        <div>
          <el-button type="primary" size="default" @click="handleCreate" circle :icon="Plus">
          </el-button>
        </div>
      </el-form>
    </el-card>

    <!-- 用户表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="userList" border stripe v-loading="loading" style="width: 100%" height="calc(100vh - 360px)">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="roleTagType[row.role]">
              {{ roleMap[row.role] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="school" label="学校" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="default" type="primary" @click="handleEdit(row)" :icon="Edit" circle />
            <el-button size="default" type="danger" @click="handleDelete(row.id)" :icon="Delete" circle />
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
          :total="pagination.total" :page-sizes="[5, 10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange" @current-change="handleCurrentChange" />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <user-dialog v-model="dialogVisible" :dialog-type="dialogType" :user-data="currentUser" @refresh="fetchUserList" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {
  Search,
  Refresh,
  Plus,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import UserDialog from './UserDialog.vue'
import {
  getUsersByPageApi,
  deleteUserApi,
  updateUserApi
} from '@/api/user'
// 角色映射
const roleMap = {
  0: '管理员',
  1: '教师',
  2: '学生'
}
// 角色标签类型
const roleTagType = {
  0: '',
  1: 'success',
  2: 'info'
}
// 搜索表单
const searchForm = ref({
  username: '',
  name: '',
  role: null,
  status: null
})

// 分页数据
const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// 用户列表
const userList = ref([])
const loading = ref(false)

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('create')
const currentUser = ref(null)

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.value.current,
      pageSize: pagination.value.size,
      ...searchForm.value
    }

    const res = await getUsersByPageApi(params)
    userList.value = res.records
    pagination.value.total = res.total
    console.log('获取用户列表成功:', res)
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.value.current = 1
  fetchUserList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    username: '',
    name: '',
    role: null,
    status: null
  }
  handleSearch()
}

// 切换状态
const handleStatusChange = async (row) => {
  try {
    await updateUserApi(row.id, { status: row.status })
    ElMessage.success('状态更新成功')
  } catch (error) {
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('状态更新失败')
  }
}

// 新增用户
const handleCreate = () => {
  dialogType.value = 'create'
  currentUser.value = null
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row) => {
  dialogType.value = 'edit'
  currentUser.value = { ...row }
  dialogVisible.value = true
}

// 删除用户
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该用户吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUserApi(id)
      ElMessage.success('删除成功')
      fetchUserList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.value.size = size
  fetchUserList()
}

// 当前页改变
const handleCurrentChange = (current) => {
  pagination.value.current = current
  fetchUserList()
}

// 初始化加载
onMounted(() => {
  fetchUserList()
})
</script>

<style lang="scss" scoped>
.user-management-container {
  padding: 10px;
  height: 100%;
  display: flex;
  overflow-x: hidden;
  flex-direction: column;
  box-sizing: border-box;

  .search-card {
    margin-bottom: 16px;

    .search-form {
      display: flex;
      flex-wrap: wrap;

      :deep(.el-form-item) {
        margin-right: 16px;
        margin-bottom: 0;
      }
    }
  }

  .table-card {
    flex: 1;
    display: flex;
    flex-direction: column;

    .pagination {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

// 动画效果
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>