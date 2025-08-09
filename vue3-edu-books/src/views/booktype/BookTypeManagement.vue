<template>
  <div class="book-type-management">
    <!-- 头部标题和操作按钮 -->
    <div class="header">
      <h2>教材分类管理</h2>
      <div class="action-buttons">
        <el-button type="primary" @click="openAddDialog" icon="Plus">添加</el-button>
        <el-button type="success" @click="openCreateCategoryDialog" icon="Notebook">创建分类</el-button>
        <el-button type="warning" @click="openEditDialog" icon="Edit"
          :disabled="(!currentSelection.id || currentSelection.type == 'type')">编辑</el-button>
        <el-button type="danger" @click="openDeleteDialog" icon="Delete" :disabled="!currentSelection.id">删除</el-button>
      </div>
    </div>

    <!-- 图表展示区域 -->
    <div class="chart-container">
      <div class="chart-title">{{ chartTitle }}</div>
      <div class="view-switch">
        <el-button-group>
          <el-button :type="viewType === 'grade' ? 'primary' : ''" @click="switchView('grade')">年级视图</el-button>
          <el-button :type="viewType === 'subject' ? 'primary' : ''" @click="switchView('subject')">科目视图</el-button>
        </el-button-group>
      </div>
      <div ref="chartRef" class="chart"></div>
    </div>

    <!-- 状态栏 -->
    <div class="status-bar">
      <div class="current-selection">
        <span v-if="currentSelection.id">当前选择：<strong>{{ currentSelection.name }}</strong> ({{ currentSelection.type ===
          'grade' ? '年级' : '科目' }})</span>
        <span v-else>未选择任何项目</span>
      </div>
      <div class="stats">
        <div class="stat-item">
          <div class="stat-value">{{ stats.gradeCount }}</div>
          <div class="stat-label">年级总数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.subjectCount }}</div>
          <div class="stat-label">科目总数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.bookTypeCount }}</div>
          <div class="stat-label">教材分类数目</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.books }}</div>
          <div class="stat-label">教材总数</div>
        </div>
      </div>
    </div>

    <!-- 添加年级/科目对话框（类似哔站投币的2233娘） -->
    <el-dialog v-model="addDialogVisible" title="添加分类" width="600px">
      <div class="dialog-content">
        <!-- 选择类型界面 -->
        <div v-if="activeAddType === 'isSelect'" class="type-selector">
          <div class="type-option" @click="activeAddType = 'grade'">
            <img src="@/assets/mm-2.gif" alt="添加年级">
            <h3>添加年级</h3>
          </div>
          <div class="type-option" @click="activeAddType = 'subject'">
            <img src="@/assets/mm-1.gif" alt="添加科目">
            <h3>添加科目</h3>
          </div>
        </div>

        <!-- 添加表单界面 -->
        <div v-else class="add-form">
          <el-form :model="graAndSubForm" label-width="80px">
            <el-form-item :label="activeAddType === 'grade' ? '年级名称' : '科目名称'">
              <el-input v-model="graAndSubForm.name"
                :placeholder="`请输入${activeAddType === 'grade' ? '年级' : '科目'}名称`"></el-input>
            </el-form-item>
          </el-form>
          <div class="form-actions">
            <el-button @click="activeAddType = 'isSelect'">返回</el-button>
            <el-button type="primary" @click="submitAddForm">提交</el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 创建分类对话框（简洁表单） -->
    <el-dialog v-model="createCategoryDialogVisible" title="创建分类" width="500px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="年级">
          <el-select v-model="categoryForm.gradeId" placeholder="请选择年级">
            <el-option v-for="grade in grades" :key="grade.id" :label="grade.graName" :value="grade.graId"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="科目">
          <el-select v-model="categoryForm.subjectId" placeholder="请选择科目" :disabled="!categoryForm.gradeId">
            <el-option v-for="subject in subjects" :key="subject.subId" :label="subject.subName"
              :value="subject.subId"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div class="footer-actions">
        <el-button @click="createCategoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createCategory">提交</el-button>
      </div>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" :title="`编辑${currentSelection.type === 'grade' ? '年级' : '科目'}`"
      width="500px">
      <div class="operation-title">编辑 {{ currentSelection.name }}</div>
      <div class="form-container">
        <el-form :model="editForm" label-width="100px">
          <el-form-item :label="currentSelection.type === 'grade' ? '年级名称' : '科目名称'">
            <el-input v-model="editForm.name"
              :placeholder="`请输入${currentSelection.type === 'grade' ? '年级' : '科目'}名称`"></el-input>
          </el-form-item>>
        </el-form>
        <div class="footer-actions">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="updateItem">保存</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 删除对话框 -->
    <el-dialog v-model="deleteDialogVisible" :title="`删除${viewName}`" width="500px">
      <div class="operation-title">确认删除</div>
      <div class="delete-confirm">
        <el-icon size="60px" color="#F56C6C">
          <WarningFilled />
        </el-icon>
        <p>
          确定要删除 <span class="delete-name">{{ currentSelection.name }}</span> 吗？
        </p>
        <p class="delete-warning">此操作不可恢复，请谨慎操作！</p>
      </div>
      <div class="footer-actions">
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteItem">确认删除</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Notebook, Plus, Edit, Delete, WarningFilled } from '@element-plus/icons-vue'
import { BookTypeApi, GradeApi, SubjectApi } from '@/api/booktype'
import { queryBookByPage } from '@/api/book'

//  ---vue响应式变量---
// 图表引用
const chartRef = ref(null)
let chartInstance = null
// 视图类型和当前选择
const viewType = ref('grade') // 'grade' 或 'subject'
const currentSelection = reactive({ id: null, name: '', type: '', gradeName: '' })  // type 为 'grade' 或 'subject'
// 对话框控制
const addDialogVisible = ref(false)
const editDialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const createCategoryDialogVisible = ref(false)
const categoryForm = reactive({ gradeId: null, subjectId: null })
const gradeSubjects = ref([])
const graAndSubForm = reactive({ name: '' })
const activeAddType = ref('isSelect') // 'isSelect' | 'grade' | 'subject'

// 表单数据
const editForm = reactive({ name: '', gradeId: null })
const bookCountRes = ref({ data: { records: [] } }) // 用于存储教材数量数据
// 数据
const grades = ref([])
const subjects = ref([])
const bookTypes = ref([])
const stats = reactive({ gradeCount: 0, subjectCount: 0, bookTypeCount: 0, books: 0 })

// ---初始化---
// 计算属性
const chartTitle = computed(() => {
  return viewType.value === 'grade'
    ? '所有年级分布'
    : `科目分布 - ${currentSelection.gradeName || '全部'}`
})
// 生命周期钩子
onMounted(() => {
  initChart()
  fetchData()
})
// 获取数据
const fetchData = async () => {
  try {
    // 获取年级数据
    const gradeRes = await GradeApi.listAll()
    grades.value = Array.isArray(gradeRes.records) ? gradeRes.records : [] // 确保是数组
    stats.gradeCount = grades.value.length
    console.log('年级数据:', grades.value)

    // 获取科目数据
    const subjectRes = await SubjectApi.listAll()
    console.log('科目数据:', subjectRes)
    subjects.value = Array.isArray(subjectRes.records) ? subjectRes.records : [] // 确保是数组
    stats.subjectCount = subjects.value.length

    //  获取分类数据(年级下科目数组形式)
    const bookTypeRes = await BookTypeApi.getAllGraSub()
    console.log('教材分类数据:', bookTypeRes)
    bookTypes.value = Array.isArray(bookTypeRes) ? bookTypeRes : []   // 确保是数组
    stats.bookTypeCount = bookTypes.value.reduce((sum, grade) => sum + grade.subs.length, 0)

    // 获取当前年级教材数量
    const res = await queryBookByPage({ isAll: true })
    bookCountRes.value = res.records || { records: [] } // 确保有数据
    stats.books = bookCountRes.value.length || 0
    console.log('教材数量:', bookCountRes.value)

    // 渲染图表
    renderChart()
  } catch (error) {
    console.error(error)
  }
}

//  ---渲染图表---
// 初始化图表
const initChart = () => {
  chartInstance = echarts.init(chartRef.value)

  // 窗口大小变化时重绘图表
  window.addEventListener('resize', () => {
    chartInstance.resize()
  })
}
// 渲染图表
const renderChart = () => {
  if (!chartInstance) return

  // 计算各年级/科目的教材数量
  const calculateBookCounts = () => {
    const counts = {
      grades: [],
      subjects: []
    }
    // 初始化所有年级和科目的计数为0
    grades.value.forEach(grade => {
      counts.grades[grade.graId] = 0
    })
    subjects.value.forEach(subject => {
      counts.subjects[subject.subId] = 0
    })
    // 统计实际教材数量
    bookCountRes.value.forEach(book => {
      if (counts.grades.hasOwnProperty(book.grade)) counts.grades[book.grade] += 1
      if (counts.subjects.hasOwnProperty(book.subject)) counts.subjects[book.subject] += 1
    })
    return counts
  }
  const bookCounts = calculateBookCounts()

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: params => {
        const count = params.value === 1 ? 0 : params.value // 处理显示为0的情况
        return `${params.name}: ${count}本`
      }
    },
    series: []
  }

  //  年级视图
  if (viewType.value === 'grade') {
    // 年级视图数据
    const gradeData = grades.value.map(grade => {
      const count = bookCounts.grades[grade.graId] || 0
      return {
        name: grade.graName,
        value: count === 0 ? 0.88 : count, // 0显示为1
        id: grade.graId,
        type: 'grade',
        itemStyle: count === 0 ? { color: '#f0f0f0' } : null
      }
    })
    // 年级视图配置
    option.series.push({
      name: '年级教材数量',
      type: 'pie',
      radius: ['40%', '80%'],
      center: ['50%', '55%'],
      roseType: 'radius',
      itemStyle: {
        borderRadius: 8
      },
      label: {
        show: true,
        formatter: params => {
          const count = params.value === 0.88 ? 0 : params.value
          return `${params.name}\n${count}本`
        }
      },
      data: gradeData,
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    })
    //  提示框
    option.tooltip = {
      trigger: 'item',
      formatter: params => {
        const data = grades.value.find(item => item.graId === params.data.id)
        let html = `<div style="font-weight:bold;margin-bottom:5px">年级表Id:${data.graId}</div>`
        html += `<div>名称: ${data.graName}</div>`
        html += `<div>创建时间: ${data.createTime}</div>`
        html += `<div>更新时间: ${data.updateTime}</div>`
        return html
      }
    },
      // 年级图例配置
      option.legend = {
        orient: 'vertical',
        right: 20,
        top: 'center',
        align: 'left',
        itemGap: 10,
        textStyle: { fontSize: 12 },
        formatter: name => {
          const item = gradeData.find(d => d.name === name)
          const count = item ? (item.value === 0.88 ? 0 : item.value) : 0
          return `${name} (${count}本)`
        }
      }

  } else {
    // 科目视图数据
    let gradeSubjects = []

    // 如果是从年级点击进入，显示该年级科目
    if (currentSelection.type === 'grade' && currentSelection.id) {
      const currentGrade = bookTypes.value.find(grade => grade.graId === currentSelection.id)
      if (currentGrade) {
        gradeSubjects = currentGrade.subs.map(subject => {
          const count = bookCountRes.value.filter(book =>
            book.subject === subject.subId &&
            book.grade === currentGrade.graId
          ).length
          console.log(subject)
          return {
            ...subject,
            value: count === 0 ? 0.88 : count // 0显示为0.88
          }
        })
        currentSelection.gradeName = currentGrade.gradeName
      }
      //  提示框
      option.tooltip = {
        trigger: 'item',
        formatter: params => {
          const initData = bookTypes.value.find(item => item.gradeName === params.data.graName)
          const data = initData.subs.find(item => item.bookTypeId === params.data.bookTypeId)
          let html = `<div style="font-weight:bold;margin-bottom:5px">分类表Id:${data.bookTypeId}</div>`
          html += `<div>名称: ${data.graName}${data.subName}</div>`
          html += `<div>创建时间: ${data.createTime}</div>`
          html += `<div>更新时间: ${data.updateTime}</div>`
          return html
        }
      }
      // 科目视图配置
      option.series.push({
        name: '科目教材分布',
        type: 'pie',
        radius: ['30%', '80%'],
        center: ['50%', '55%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          formatter: params => {
            const count = params.value === 0.88 ? 0 : params.value
            return `${params.name}\n${count}本`
          }
        },
        data: gradeSubjects.map(subject => ({
          name: subject.subName,
          value: subject.value,
          id: subject.subId,
          type: 'type',
          bookTypeId: subject.bookTypeId,
          graName: subject.graName,
          itemStyle: subject.value === 0.88 ? { color: '#f0f0f0' } : null
        }))
      })
    }
    // 否则显示所有科目
    else {
      gradeSubjects = subjects.value.map(subject => {
        const count = bookCounts.subjects[subject.subId] || 0
        return {
          subId: subject.subId,
          subName: subject.subName,
          gradeId: subject.gradeId,
          value: count === 0 ? 0.88 : count // 0显示为1
        }
      })
      currentSelection.gradeName = ''
      //  提示框
      option.tooltip = {
        trigger: 'item',
        formatter: params => {
          const data = subjects.value.find(item => item.subId === params.data.id)
          let html = `<div style="font-weight:bold;margin-bottom:5px">科目表Id:${data.subId}</div>`
          html += `<div>名称: ${data.subName}</div>`
          html += `<div>创建时间: ${data.createTime}</div>`
          html += `<div>更新时间: ${data.updateTime}</div>`
          return html
        }
      }
      // 科目视图配置
      option.series.push({
        name: '科目教材分布',
        type: 'pie',
        radius: ['30%', '80%'],
        center: ['50%', '55%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          formatter: params => {
            const count = params.value === 0.88 ? 0 : params.value
            return `${params.name}\n${count}本`
          }
        },
        data: gradeSubjects.map(subject => ({
          name: subject.subName,
          value: subject.value,
          id: subject.subId,
          type: 'subject',
          bookTypeId: subject.bookTypeId,
          graName: subject.graName,
          itemStyle: subject.value === 0.88 ? { color: '#f0f0f0' } : null
        }))
      })
    }

    // 科目图例配置
    option.legend = {
      orient: 'vertical',
      right: 20,
      top: 'center',
      align: 'left',
      itemGap: 10,
      textStyle: { fontSize: 12 },
      formatter: name => {
        const item = gradeSubjects.find(d => d.subName === name)
        const count = item ? (item.value === 0.88 ? 0 : item.value) : 0
        return `${name} (${count}本)`
      }
    }

    // 图表标题
    option.title = {
      left: 'center',
      top: 20,
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    }
  }

  chartInstance.setOption(option, true)
  chartInstance.off('click')
  chartInstance.on('click', handleChartClick)
}
// 图表点击事件处理
const handleChartClick = (params) => {
  if (params.data) {
    if (viewType.value === 'grade') {
      // 年级视图下点击年级，切换到该年级的科目视图
      if (params.data.type === 'grade') {
        currentSelection.id = params.data.id
        currentSelection.name = params.data.name
        currentSelection.type = 'grade'
        switchView('subject')
      }
    } else {
      // 科目视图下点击科目，选中该科目
      if (params.data.type === 'subject') {
        currentSelection.id = params.data.id
        currentSelection.name = params.data.name
        currentSelection.type = 'subject'
      }
      // 分类视图下点击科目，选中该分类
      if (params.data.type === 'type') {
        currentSelection.id = params.data.bookTypeId
        currentSelection.name = params.data.graName + params.data.name
        currentSelection.type = 'type'
      }
    }
    console.log('当前选择:', params.data.type, viewType.value,currentSelection.type)
  }
}
// 切换视图
const switchView = (type) => {
  viewType.value = type
  if (type === 'grade') {
    currentSelection.id = null
    currentSelection.name = ''
    currentSelection.type = ''
    currentSelection.gradeName = ''
  }
  renderChart()
}
//  当前选择要显示的名称
const viewName = computed(() => {
  if (currentSelection.type === 'grade') return '年级'
  else if (currentSelection.type === 'subject') return '科目'
  else return '教材分类'
})


//  ---添加部分---
// 打开添加对话框
const openAddDialog = () => {
  addDialogVisible.value = true
  activeAddType.value = 'isSelect'
  graAndSubForm.name = ''
}
// 提交表单
const submitAddForm = async () => {
  if (!graAndSubForm.name) {
    ElMessage.warning(`请输入${activeAddType.value === 'grade' ? '年级' : '科目'}名称`)
    return
  }

  try {
    const api = activeAddType.value === 'grade' ? GradeApi.add : SubjectApi.add
    await api(graAndSubForm.name)
    ElMessage.success(`${activeAddType.value === 'grade' ? '年级' : '科目'}添加成功`)
    addDialogVisible.value = false
    fetchData() // 刷新数据
  } catch (error) {
    console.error(error)
  }
}
//  打开创建分类对话框
const openCreateCategoryDialog = () => {
  createCategoryDialogVisible.value = true
  categoryForm.gradeId = null
  categoryForm.subjectId = null
  gradeSubjects.value = []
}

//  ---编辑/更新---
//  添加教材分类
const createCategory = async () => {
  if (!categoryForm.gradeId || !categoryForm.subjectId) {
    ElMessage.warning('请选择年级和科目')
    return
  }

  try {
    // 调用创建分类的API
    await BookTypeApi.addBookType({
      grade: categoryForm.gradeId,
      subject: categoryForm.subjectId
    })
    ElMessage.success('分类创建成功')
    createCategoryDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}
// 打开编辑对话框
const openEditDialog = () => {
  if (!currentSelection.id) return

  editForm.name = currentSelection.name

  if (currentSelection.type === 'subject') {
    const subject = subjects.value.find(s => s.id === currentSelection.id)
    if (subject) editForm.gradeId = subject.gradeId
  }

  editDialogVisible.value = true
}
// 更新项目
const updateItem = async () => {
  if (!editForm.name) {
    ElMessage.warning('请输入名称')
    return
  }

  try {
    let res
    if (currentSelection.type === 'grade') res = await GradeApi.update(currentSelection.id, editForm.name)
    else if (currentSelection.type === 'subject') res = await SubjectApi.update(currentSelection.id, editForm.name)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    currentSelection.name = editForm.name
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

//  ---删除---
// 打开删除对话框
const openDeleteDialog = () => {
  if (!currentSelection.id) return
  deleteDialogVisible.value = true
}
// 删除项目
const deleteItem = async () => {
  try {
    console.log("curent", currentSelection)
    if (currentSelection.type === 'grade') await GradeApi.delete(currentSelection.id)
    else if (currentSelection.type === 'subject') await SubjectApi.delete(currentSelection.id)
    else await BookTypeApi.deleteBookType(currentSelection.id)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    currentSelection.id = null
    currentSelection.name = ''
    currentSelection.type = ''
    fetchData()
  } catch (error) {
    console.error(error)
  }
}
</script>

<style lang="scss" scoped>
.book-type-management {
  padding: 10px;
  background-color: var(--bg-color);
  height: calc(100% - 20px); // 减去上下padding
  box-sizing: border-box; // 关键！包含padding在高度内
  overflow: auto; // 内部滚动而非页面滚动

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--border-color);
    height: calc(100% - 40px); // 减去上下padding

    h1 {
      font-size: 24px;
      font-weight: 600;
      color: var(--primary-color);
      display: flex;
      align-items: center;

      .el-icon {
        margin-right: 10px;
        font-size: 28px;
      }
    }
  }

  .action-buttons {
    display: flex;
    gap: 12px;

    // 新增以下样式
    .el-button {
      display: inline-flex;
      justify-content: center;
      align-items: center;

      // 如果需要更精确的居中，可以调整 padding
      padding-left: 15px;
      padding-right: 15px;

      // 调整图标和文字间距
      .el-icon {
        margin-right: 6px; // 默认是8px，调整为6px
      }
    }
  }

  .chart-container {
    background-color: var(--card-bg);
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    padding: 20px;
    height: 600px;
    margin-bottom: 20px;
    position: relative;

    .chart-title {
      position: absolute;
      top: 20px;
      left: 0;
      right: 0;
      text-align: center;
      font-size: 24px;
      font-weight: bold;
      color: var(--primary-color);
      z-index: 10;
    }

    .view-switch {
      position: absolute;
      top: 20px;
      right: 20px;
      z-index: 10;
    }

    .chart {
      width: 100%;
      height: 100%;
    }
  }

  .status-bar {
    margin-top: 20px;
    padding: 15px;
    background-color: var(--card-bg);
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    display: flex;
    justify-content: space-between;
    align-items: center;

    .current-selection {
      font-size: 16px;

      strong {
        color: var(--primary-color);
      }
    }

    .stats {
      display: flex;
      gap: 30px;

      .stat-item {
        text-align: center;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: var(--primary-color);
        }

        .stat-label {
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
    }
  }

  .dialog-content {
    padding: 20px;
    min-height: 300px;
    display: flex;
    flex-direction: column;
    justify-content: center;

    .type-selector {
      display: flex;
      justify-content: space-around;
      gap: 20px;

      .type-option {
        display: flex;
        flex-direction: column;
        align-items: center;
        cursor: pointer;
        transition: all 0.3s;
        padding: 15px;
        border-radius: 8px;
        width: 100%;

        &:hover {
          background-color: var(--el-color-primary-light-9);
          transform: translateY(-5px);
        }

        img {
          width: 200px;
          height: 200px;
          object-fit: cover;
          border-radius: 8px;
          margin-bottom: 10px;
          border: 2px solid transparent;
        }

        &:hover img {
          border-color: var(--el-color-primary);
          box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
        }

        h3 {
          color: var(--el-color-primary);
          margin: 0;
        }
      }
    }

    .add-form {
      .form-actions {
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        margin-top: 20px;
      }
    }
  }

  .operation-title {
    text-align: center;
    margin-bottom: 20px;
    font-size: 20px;
    color: var(--primary-color);
  }

  .delete-confirm {
    text-align: center;
    padding: 20px 0;

    p {
      margin: 20px 0;
      font-size: 16px;

      .delete-name {
        color: var(--danger-color);
        font-weight: bold;
      }
    }

    .delete-warning {
      color: var(--text-secondary);
    }
  }

  .footer-actions {
    display: flex;
    justify-content: center;
    margin-top: 20px;
    gap: 15px;

  }
}

// 定义CSS变量
:root {
  --primary-color: #409EFF;
  --success-color: #67C23A;
  --warning-color: #E6A23C;
  --danger-color: #F56C6C;
  --info-color: #909399;
  --bg-color: #f5f7fa;
  --card-bg: #ffffff;
  --border-color: #ebeef5;
  --text-primary: #303133;
  --text-regular: #606266;
  --text-secondary: #909399;
}
</style>