<template>
  <div class="pub-management-container">
    <!-- 搜索卡片 -->
    <el-card class="search-card" shadow="never">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchFormUI" class="search-form">
        <el-form-item label="出版社名称">
          <el-input v-model="queryParams.pubName" placeholder="请输入出版社名称" clearable />
        </el-form-item>
        <el-form-item label="出版社所在地">
          <el-select v-model="queryParams.address" placeholder="请选择地区" clearable filterable>
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="西安" value="西安" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search" circle />
          <el-button @click="handleReset" :icon="Refresh" circle />
          <el-button type="primary" @click="handleAddPublisher" :icon="Plus" circle></el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格卡片 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="pubList" border stripe v-loading="loading" style="width: 100%" height="calc(100vh - 360px)">
        <el-table-column prop="pubName" label="出版社名称" width="180">
          <template #default="{ row }">
            <el-tooltip content="查看详细信息" placement="top" effect="light" :open-delay="1000" :hide-after="0">
              <el-tag type="primary" class="hover-tag" @click="findAllInfo(row)">
                {{ row.pubName }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column prop="updateTime" label="更新时间" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="default" type="primary" @click="handleEdit(row)" :icon="Edit" circle />
            <el-button size="default" type="danger" @click="handleDelete(row)" :icon="Delete" circle plain />
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
          :page-sizes="[5, 10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
          @current-change="handleCurrentChange" />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="50%" append-to-body>
      <el-form :model="publisherForm" label-width="100px">
        <el-form-item label="出版社名称" required>
          <el-input v-model="publisherForm.pubName" placeholder="请输入出版社名称" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="publisherForm.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="publisherForm.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="publisherForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="publisherForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 百度地图位置搜索抽屉 -->
    <el-drawer v-model="drawerVisible" title="当前出版社位置" size="50%" destroy-on-close>
      <div class="map-search-container">
        <!-- 搜索框 -->
        <el-input v-model="searchAddress" placeholder="输入地址（如：北京市海淀区）" clearable @keyup.enter="handleSearchBaidu">
          <template #append>
            <el-button @click="handleSearchBaidu">
              <el-icon>
                <Search />
              </el-icon>
            </el-button>
          </template>
        </el-input>

        <!-- 百度地图容器 -->
        <baidu-map class="map-container" :center="mapCenter" :zoom="zoom" @ready="handleMapReady">
          <bm-marker :position="markerPosition" :dragging="true" />
          <bm-control>
            <div class="map-coord">
              当前坐标：{{ markerPosition.lng.toFixed(6) }}, {{ markerPosition.lat.toFixed(6) }}
            </div>
          </bm-control>
        </baidu-map>
      </div>
    </el-drawer>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { addPub, getPubById, deletePub, updatePub, querypubByPage, getPubCount } from '@/api/pub.js'
import { Search, Refresh, Plus, Edit, Delete, ShoppingCart } from '@element-plus/icons-vue'
// 出版社列表数据
const pubList = ref([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
// 查询参数（整合搜索和分页）
const queryParams = ref({
  pageNum: 1,       // 当前页码
  pageSize: 10,     // 每页数量
  pubName: '',      // 出版社名称（模糊查询）
  contactName: '',  // 联系人（模糊查询）
  phone: '',        // 电话（精确查询）
  address: ''       // 地址
});
// 加载出版社列表
const loadPubList = async () => {
  try {
    // 发起请求
    const res = await querypubByPage(queryParams.value);
    pubList.value = res.records;
    console.log("出版社列表数据:", pubList.value);
    total.value = await getPubCount(queryParams.value); // 获取总数
  } catch (error) {
    console.error('加载出版社列表失败:', error);
  }
};
// 分页变化
const handleSizeChange = (newSize) => {
  pageSize.value = newSize;
  queryParams.value.pageSize = newSize;
  loadPubList();
};
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage;
  queryParams.value.pageNum = newPage;
  loadPubList();
};
// 搜索
const handleSearch = () => {
  queryParams.value.pageNum = 1; // 搜索时重置到第一页
  currentPage.value = 1;
  console.log("搜索查询参数:", queryParams.value);
  loadPubList();
};
// 重置搜索
const handleReset = () => {
  queryParams.value = {
    ...queryParams.value,
    pubName: '',
    address: '',
  };
  console.log("重置查询参数:", queryParams.value);
  loadPubList();
};
// 初始化加载
onMounted(() => {
  loadPubList();
});

// 对话框控制
const dialogVisible = ref(false)
const dialogTitle = ref('新增出版社')
const publisherForm = ref({
  id: null,          // 仅编辑时使用
  pubName: '',       // 必须与接口字段一致
  address: '',
  contactName: '',   // 注意不是contact
  phone: '',
  description: '(数据库没加这个字段,懒得加了)'    // 确保与接口文档一致
})
// 新增出版社
const handleAddPublisher = () => {
  dialogTitle.value = '新增出版社'
  publisherForm.value = {
    id: null,
    pubName: '',
    address: '',
    contactName: '',
    phone: '',
    description: ''
  }
  dialogVisible.value = true
}
// 编辑出版社
const handleEdit = async (row) => {
  try {
    dialogTitle.value = '编辑出版社';

    // 获取最新数据（防止数据过期）
    const data = await getPubById(row.id);
    publisherForm.value = {
      id: data.id,
      pubName: data.pubName,
      address: data.address,
      contactName: data.contactName || '',
      phone: data.phone,
      // description: data.description || ''
    };

    dialogTitle.value = `编辑出版社 - ${data.pubName}`
    dialogVisible.value = true
  } catch (error) {
    console.error('获取出版社数据失败:', error.msg);
    // ElMessage.error('获取数据失败: ' + (error.response?.data?.message || error.message))
  }
}
// 删除出版社
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除出版社 "${row.pubName}" 吗? 该操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
      lockScroll: false,
      beforeClose: async (action, instance, done) => {
        if (action === 'confirm') {
          instance.confirmButtonLoading = true;
          try {
            await deletePub(row.id);
            ElMessage.success('删除成功');
            loadPubList(); // 刷新列表
            done();
          } catch (error) {
            console.error('删除出版社失败:', error);
            // ElMessage.error('删除失败: ' + error.message);
          } finally {
            instance.confirmButtonLoading = false;
          }
        } else {
          done();
        }
      }
    }
  ).catch(() => {
    ElMessage.info('已取消删除');
  });
}
// 提交表单（新增/编辑）
const handleSubmit = async () => {
  try {

    // 创建浅拷贝避免响应式问题
    const formData = { ...publisherForm.value }
    // 移除空字段（根据接口需求）
    Object.keys(formData).forEach(key => {
      if (formData[key] === '' || formData[key] === null) {
        delete formData[key]
      }
    })

    // 根据有无id判断是新增还是编辑
    if (formData.id) {
      await updatePub(formData)
      ElMessage.success('更新成功')
    } else {
      await addPub(formData)
      ElMessage.success('新增成功')
    }

    dialogVisible.value = false;
    loadPubList(); // 刷新列表数据
  } catch (error) {
    console.error('刷新列表数据操作失败:', error)
    // ElMessage.error(`操作失败: ${error.response?.data?.message || error.message}`)
  }
}


// 百度地图相关
let drawerVisible = ref(false)
const searchAddress = ref('')
const mapCenter = ref({ lng: 116.404, lat: 39.915 }) // 默认北京中心
const markerPosition = ref({ lng: 116.404, lat: 39.915 })
const zoom = ref(15)
let BMap = null

// 地图初始化完成回调
const handleMapReady = ({ BMap: mapInstance }) => {
  BMap = mapInstance
}

// 地址搜索
const handleSearchBaidu = () => {
  if (!searchAddress.value.trim()) {
    ElMessage.warning('请输入搜索地址')
    return
  }
  console.log("搜索地址:", searchAddress.value)

  const geocoder = new BMap.Geocoder()
  geocoder.getPoint(searchAddress.value, (point) => {
    if (point) {
      mapCenter.value = point
      markerPosition.value = point
      zoom.value = 18 // 定位后放大级别
    } else {
      ElMessage.error('地址解析失败，请检查输入')
    }
  }, '全国') // 限定搜索范围（可选）
}
//  点击出版社查看更多信息,后续接入百度地图sdk功能展示出版社地图位置
const findAllInfo = (row) => {
  drawerVisible.value = true
  searchAddress.value = row.address || ''
  handleSearchBaidu()
}

defineExpose({
  loadPubList
})
</script>

<style lang="scss" scoped>
.pub-management-container {
  padding: 10px;
  height: calc(100% - 40px);
  // overflow: hidden;
  overflow-y: auto;
  /* 添加垂直滚动条 */
  flex-direction: column;
  box-sizing: border-box;
  display: flex;

  .search-card {
    margin-bottom: 16px;
  }

  .table-card {
    flex: 1;
    display: flex;
    flex-direction: column;

    .el-table {
      flex: 1;
    }

    .pagination {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

.hover-tag {
  cursor: pointer;

  &:hover {
    background-color: #fdf6ec !important;
    border-color: #e6a23c !important;
    color: #e6a23c !important;
  }
}

// 动画效果
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.map-search-container {
  padding: 20px;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.map-container {
  width: 100%;
  flex: 1;
  margin-top: 20px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}

.map-coord {
  padding: 5px 10px;
  background: white;
  border-radius: 3px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  margin: 10px;
}
</style>