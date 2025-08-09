<template>
  <div class="book-management">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="教材名称">
          <el-input v-model="queryParams.bookName" placeholder="请输入教材名称" clearable />
        </el-form-item>

        <el-form-item label="ISBN" style="width: 200px">
          <el-input v-model="queryParams.isbn" placeholder="请输入ISBN" clearable />
        </el-form-item>

        <!-- 查询表单中的年级选择 -->
        <el-form-item label="年级" style="min-width: 150px">
          <el-select v-model="queryParams.grade" placeholder="请选择年级" clearable >
            <el-option v-for="grade in gradeOptions" :key="grade.graId" :label="grade.gradeName" :value="grade.graId" />
          </el-select>
        </el-form-item>

        <el-form-item label="科目" v-if="queryParams.grade" style="min-width: 115px">
          <el-select v-model="queryParams.subject" placeholder="请选择科目" clearable>
            <el-option v-for="subject in filteredSubjects" :key="subject.value" :label="subject.label"
              :value="subject.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="出版社" style="min-width: 200px">
          <el-select v-model="queryParams.pubId" placeholder="请选择出版社" clearable>
            <el-option v-for="publisher in publisherOptions" :key="publisher.id" :label="publisher.pubName"
              :value="publisher.id" />
          </el-select>
        </el-form-item>
        <!-- 按钮 -->
        <el-form-item>
          <el-button type="primary" size="large" @click="handleQuery" round circle>
            <el-icon>
              <Search />
            </el-icon>
          </el-button>
          <el-button @click="resetQuery" size="large" round circle plain>
            <el-icon>
              <Refresh />
            </el-icon>
          </el-button>
          <el-button type="primary" @click="handleAdd" size="large" round circle>
            <el-icon>
              <Plus />
            </el-icon>
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 教材列表 -->
    <div class="content-container">
      <el-card shadow="never" class="book-list-container">
        <!-- 空内容显示 -->
        <el-empty v-if="bookList.length === 0" description="暂无教材数据" :image-size="200" />
        <!-- 有内容显示 -->
        <el-row :gutter="20" v-else>
          <el-col v-for="book in bookList" :key="book.id" :xs="12" :sm="8" :md="6" :lg="4" :xl="3" class="book-col">
            <el-card :body-style="{ padding: '0px' }" shadow="hover" class="book-card">
              <el-image
                :src="book.picture || 'https://tse4-mm.cn.bing.net/th/id/OIP-C._m4b4blcTE53lOvx0TuLHgAAAA?w=158&h=180&c=7&r=0&o=7&dpr=2.1&pid=1.7&rm=3'"
                fit="cover" class="book-cover" @click="handleViewDetail(book.id)" />
              <div class="book-info">
                <div class="book-title" @click="handleViewDetail(book.id)">{{ book.bookName }}</div>
                <div class="book-meta">
                  <span>{{ book.publisherName }}</span>
                  <span>{{ book.price }}元</span>
                </div>
                <div class="book-meta">
                  <el-tag size="small">{{ book.gradeName }}</el-tag>
                  <el-tag size="small" type="success">{{ book.subjectName }}</el-tag>
                </div>
                <div class="book-actions">
                  <el-button size="default" type="primary" circle round @click="handleEdit(book)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                  </el-button>
                  <el-button size="default" type="danger" circle plain round @click="handleDelete(book.id)">
                    <el-icon>
                      <Delete />
                    </el-icon>
                  </el-button>
                  <el-popover placement="top" width="200" trigger="click">
                    <template #reference>
                      <el-button size="default" type="success" circle plain round :disabled="book.stock <= 0">
                        <el-icon>
                          <ShoppingCart />
                        </el-icon>
                      </el-button>
                    </template>
                    <div class="order-popover">
                      <el-input-number v-model="book.orderQuantity" :min="1"
                        :max="9999" />
                      <el-button type="primary" size="small" @click="handleOrder(book)" class="order-btn">
                        确认下单
                      </el-button>
                    </div>
                  </el-popover>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 分页（固定在底部） -->
        <el-pagination v-if="total > 0" v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize" :page-sizes="[12, 24, 36, 48]"
          layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
          @current-change="handleCurrentChange" class="pagination" />
      </el-card>

      <!-- 添加/编辑教材抽屉 -->
      <el-drawer v-model="drawerVisible" :title="drawerTitle" direction="rtl" size="40%">
        <el-form :model="formData" label-width="100px" :rules="rules" ref="formRef">
          <el-form-item label="教材名称" prop="bookName">
            <el-input v-model="formData.bookName" placeholder="请输入教材名称" />
          </el-form-item>

          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="formData.isbn" placeholder="请输入ISBN" />
          </el-form-item>

          <!-- 编辑/添加表单中的年级选择 -->
          <el-form-item label="年级" prop="grade">
            <el-select v-model="formData.grade" placeholder="请选择年级" @change="handleFormGradeChange">
              <el-option v-for="grade in gradeOptions" :key="grade.graId" :label="grade.gradeName"
                :value="grade.graId" />
            </el-select>
          </el-form-item>

          <el-form-item label="科目" prop="subjectId">
            <el-select v-model="formData.subject" placeholder="请选择科目">
              <el-option v-for="subject in filteredFormSubjects" :key="subject.subId" :label="subject.subName"
                :value="subject.subId" />
            </el-select>
          </el-form-item>

          <el-form-item label="出版社" prop="pubId">
            <el-select v-model="formData.pubId" placeholder="请选择出版社">
              <el-option v-for="publisher in publisherOptions" :key="publisher.id" :label="publisher.pubName"
                :value="publisher.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="价格" prop="price">
            <el-input-number v-model="formData.price" :min="0" :precision="2" />
          </el-form-item>

          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="formData.stock" :min="0" />
          </el-form-item>

          <el-form-item label="封面图片" prop="picture">
            <el-upload class="avatar-uploader" :http-request="customUpload" :show-file-list="false"
              :before-upload="beforeAvatarUpload">
              <img v-if="formData.picture" :src="formData.picture" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon">
                <Plus />
              </el-icon>
              <template #tip>
                <div class="el-upload__tip">
                  请上传JPG/PNG格式图片，大小不超过2MB
                </div>
              </template>
            </el-upload>
          </el-form-item>

          <el-form-item label="简介" prop="littleComment">
            <el-input v-model="formData.littleComment" type="textarea" :rows="3" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="submitForm">提交</el-button>
            <el-button @click="drawerVisible = false">取消</el-button>
          </el-form-item>
        </el-form>
      </el-drawer>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import instance from '@/utils/request' // 导入你配置的axios实例
import {
  Search, Refresh, Plus, Edit, Delete, ShoppingCart
} from '@element-plus/icons-vue'
import {
  queryBookByPage,
  addBook,
  updateBook,
  deleteBook,
  getBookById,
} from '@/api/book.js'
import { BookTypeApi, GradeApi, SubjectApi } from '@/api/booktype.js'
import { getAllPub } from '@/api/pub.js'
import { orderBook } from '@/api/order.js'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 12,
  bookName: '',
  isbn: 'isbn',
  grade: null, 
  subject: null,
  pubId: null
})

// 教材列表数据
const bookList = ref([])
const total = ref(0)
const loading = ref(false)

// 年级和科目选项
const gradeOptions = ref([])

// 出版社选项
const publisherOptions = ref([])

// 过滤后的科目选项
const filteredSubjects = computed(() => {
  if (!queryParams.value.grade) return []
  const grade = gradeOptions.value.find(g => g.graId === queryParams.value.grade)
  return grade ? grade.subs.map(sub => ({
    value: sub.subId,
    label: sub.subName
  })) : []
})
const filteredFormSubjects = computed(() => {
  if (!formData.value.grade) return [];
  const selectedGrade = gradeOptions.value.find(
    grade => grade.graId === formData.value.grade
  );
  return selectedGrade?.subs || [];
});

// 抽屉相关
const drawerVisible = ref(false)
const drawerTitle = ref('')
const formData = ref({
  id: null,
  bookName: '',
  isbn: '',
  grade: null,
  subject: null,
  pubId: null,
  price: 0,
  stock: 0,
  picture: '',
  littleComment: ''
})
// 订单相关
const userStore = useUserStore()

// 上传接口地址 - 替换为你的实际接口
const uploadUrl = ref('http://localhost:8081/upload')

// 表单验证规则
const rules = {
  bookName: [{ required: true, message: '请输入教材名称', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  subject: [{ required: true, message: '请选择科目', trigger: 'change' }],
  pubId: [{ required: true, message: '请选择出版社', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

// 初始化数据
onMounted(() => {
  fetchBookList()
  fetchGrades()
  fetchPublishers()
})

// 获取教材列表
const fetchBookList = async () => {
  try {
    loading.value = true
    const res = await queryBookByPage(queryParams.value)
    console.log('教材列表:', res)
    bookList.value = res.records.map(book => ({
      ...book,
      orderQuantity: 1, // 初始化每本书的购买数量
    }));
    total.value = res.total
  } catch (error) {
    console.error('获取教材列表失败:', error.msg)
  } finally {
    loading.value = false
  }
}

// fetchGrades方法获取所有年级和科目
const fetchGrades = async () => {
  try {
    const res = await BookTypeApi.getAllGraSub()
    console.log('年级列表:', res)
    if (res) gradeOptions.value = res // 直接使用后端返回的结构
  } catch (error) {
    console.error('获取年级列表失败:', error)
  }
}

// 获取出版社列表
const fetchPublishers = async () => {
  try {
    const res = await getAllPub()
    console.log('出版社列表:', res)
    publisherOptions.value = res.records
  } catch (error) {
    console.error('获取出版社列表失败:', error)
  }
}

// // 年级变化处理
// const handleGradeChange = (grade) => {
//   queryParams.value.subject = null
// }

// 查询
const handleQuery = () => {
  queryParams.value.pageNum = 1
  fetchBookList()
}

// 重置查询
const resetQuery = () => {
  queryParams.value = {
    pageNum: 1,
    pageSize: 12,
    bookName: '',
    isbn: 'isbn',
    grade: null,
    subject: null,
    pubId: null
  }
  fetchBookList()
}

// 分页大小变化
const handleSizeChange = (val) => {
  queryParams.value.pageSize = val
  fetchBookList()
}

// 当前页变化
const handleCurrentChange = (val) => {
  queryParams.value.pageNum = val
  fetchBookList()
}

// 添加教材
const handleAdd = () => {
  drawerTitle.value = '添加教材'
  formData.value = {
    id: null,
    bookName: '',
    isbn: '',
    grade: null,
    subject: null,
    pubId: null,
    typeId: null,
    price: 0,
    stock: 0,
    picture: '',
    littleComment: ''
  }
  drawerVisible.value = true
}

// 编辑教材
const handleEdit = async (book) => {
  drawerTitle.value = '编辑教材'
  try {
    const res = await getBookById(book.id)
    console.log('获取教材详情:', res)
    formData.value = res
    drawerVisible.value = true
  } catch (error) {
    console.error('获取教材详情失败:', error)
  }
}

// 删除教材
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该教材吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBook(id)
    ElMessage.success('删除成功')
    fetchBookList()
  } catch (error) {
      console.error('获取教材详情失败:', error.msg)
  }
}

// 查看详情
const handleViewDetail = (id) => {
  // 这里可以跳转到详情页或打开详情弹窗
  console.log('查看教材详情:', id)
}

// 提交表单
const submitForm = async () => {
  try {
    const params = { ...formData.value }
    if (formData.value.id) {
      await updateBook(params)

      ElMessage.success('更新成功')
    } else {
      await addBook(params)
      ElMessage.success('添加成功')
    }
    drawerVisible.value = false
    fetchBookList()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

// 下单功能
const handleOrder = async (book) => {
  try {
    // 确保已获取用户信息
    const userStore = useUserStore()
    await userStore.getUserInfo()

    // 检查用户是否登录
    if (!userStore.token) {
      ElMessage.error('请先登录')
      return
    }

    // 检查用户角色是否有效
    if (userStore.userInfo.role === undefined) {
      ElMessage.error('用户角色信息缺失')
      return
    }

    // 准备订单数据
    const orderData = {
      bookId: book.id,
      orderQuantity: book.orderQuantity,
      orderType: userStore.userInfo.role, // 0: 管理员, 1: 教师, 2: 学生
      orderUserId: userStore.userInfo.id, // 下单用户ID
    }

    // 执行下单
    await orderBook(orderData)

    ElMessage.success('下单成功')
  } catch (error) {
    console.error('下单失败:', error)
  } finally {
    book.orderQuantity = 1 // 重置当前书的数量
  }
}

// 上传前校验
const beforeAvatarUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png']
  const isImage = allowedTypes.includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传JPG/PNG格式图片!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }

  return true
}

// 自定义上传方法（适配你的拦截器）
const customUpload = async (options) => {
  const uploadFormData = new FormData()
  uploadFormData.append('file', options.file)

  try {
    const response = await instance.post('/upload', uploadFormData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    formData.value.picture = response

    ElMessage.success('上传成功')
    options.onSuccess(response)
  } catch (error) {
    console.error('上传失败:', error)
    // ElMessage.error('上传失败: ' + (error.message || '未知错误'))
    options.onError(error)
  }
}

</script>

<style lang="scss" scoped>
.book-management {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 5px;
  box-sizing: border-box; // 确保padding包含在高度内

  .search-card,
  .action-card {
    margin-bottom: 20px;
    flex-shrink: 0; // 防止搜索栏被压缩
  }

  // 主内容区域 - 可滚动部分
  .content-container {
    flex: 1;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
  }

  .book-list-container {
    flex: 1;
    min-height: 0; // 修复Flex容器滚动问题
  }

  .book-col {
    margin-bottom: 20px;
  }

  .book-card {
    transition: all 0.3s;
    height: 100%;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
    }
  }

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed var(--el-border-color);
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);

      &:hover {
        border-color: var(--el-color-primary);
      }
    }

    .avatar {
      width: 178px;
      height: 178px;
      display: block;
      object-fit: cover;
    }

    .avatar-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 178px;
      height: 178px;
      text-align: center;
      line-height: 178px;
    }

    .el-upload__tip {
      margin-top: 7px;
      color: var(--el-text-color-secondary);
      font-size: 12px;
    }
  }

  // // 如果图片还是太大，可以调整为更小的尺寸
  // .avatar-uploader {
  //   .avatar {
  //     width: 120px;
  //     height: 160px; // 适合书籍封面的比例
  //   }

  //   .avatar-uploader-icon {
  //     width: 120px;
  //     height: 160px;
  //     line-height: 160px;
  //   }
  // }

  // 如果需要更紧凑的布局，可以调整表单项间距
  .el-form-item {
    margin-bottom: 18px;
  }

  .book-cover {
    width: 100%;
    height: 180px;
    cursor: pointer;
    display: block;
  }

  .book-info {
    padding: 15px;

    .book-title {
      font-size: 16px;
      font-weight: bold;
      margin-bottom: 8px;
      cursor: pointer;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;

      &:hover {
        color: var(--el-color-primary);
      }
    }

    .book-meta {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      font-size: 14px;
      color: var(--el-text-color-secondary);
    }

    .book-actions {
      display: flex;
      justify-content: space-around;
      margin-top: 12px;
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
    flex-shrink: 0; // 防止分页被压缩
  }

  // 自定义滚动条样式（可选）
  ::-webkit-scrollbar {
    width: 6px;
    height: 6px;
  }

  ::-webkit-scrollbar-thumb {
    background-color: rgba(0, 0, 0, 0.2);
    border-radius: 3px;
  }

  ::-webkit-scrollbar-track {
    background-color: rgba(0, 0, 0, 0.05);
  }
}
</style>