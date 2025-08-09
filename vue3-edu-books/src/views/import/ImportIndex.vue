<template>
  <div class="textbook-statistics-container">
    <el-row :gutter="20">
      <!-- 左侧统计图表区域 -->
      <el-col :span="24" v-if="isShowChart">
        <el-card shadow="hover" class="chart-card">
          <div class="card-header">
            <span>教材统计图表&nbsp;&nbsp;&nbsp;</span>
            <div class="chart-controls">
              <el-radio-group v-model="activeTab">
                <el-radio-button value="order">订购统计</el-radio-button>
                <el-radio-button value="inbound">入库统计</el-radio-button>
                <el-radio-button value="issued">出库统计</el-radio-button>
              </el-radio-group>

              <!-- 添加时间选择器 -->
              <el-date-picker v-model="startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD"
                @change="handleDateChange" @clear="handleDateClear" style="margin-left: 10px;" clearable />
              <el-date-picker v-model="endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD"
                @change="handleDateChange" @clear="handleDateClear" style="margin-left: 10px;" clearable />
              <el-radio-group v-model="chartType" class="chart-type-toggle">
                <el-radio-button value="bar">柱状图</el-radio-button>
                <el-radio-button value="pie">饼图</el-radio-button>
                <span>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span>
                <el-radio-button @click="changeIsShowChart()">教材分发</el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <div class="chart-wrapper">
            <div ref="chartRef" style="width: 100%; height: 80%;"></div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧库存管理区域 -->
      <el-col :span="24" v-if="!isShowChart">
        <el-card shadow="hover" class="inventory-card">
          <div class="card-header">
            <span>当前库存列表</span>
            <span>
              <el-radio-button @click="showDistributionDialog">批量派发</el-radio-button>
              <el-radio-button @click="changeIsShowChart()">教材分发</el-radio-button>
            </span>

          </div>

          <el-table :data="statisticsData" style="width: 100%" height="100%" highlight-current-row
            @current-change="handleCurrentChange">
            <el-table-column prop="bookId" label="教材id" />
            <el-table-column prop="bookName" label="教材名称" />
            <el-table-column prop="currentStock" label="库存量" />
            <el-table-column label="操作" width="120" align="center">
              <template #default="scope">
                <el-button size="small" type="success" plain :disabled="scope.row.currentStock <= 0"
                  @click.stop="showSingleDistributionDialog(scope.row)">
                  派发
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 派发对话框 -->
    <el-dialog v-model="distributionDialogVisible" :title="distributionTitle" width="500px">
      <el-form :model="distributionForm" label-width="80px">
        <el-form-item label="教材名称">
          <el-input v-model="distributionForm.bookName" disabled />
        </el-form-item>
        <el-form-item label="派发数量">
          <el-input-number v-model="distributionForm.issueQuantity" :min="1" :max="currentBookStock"
            controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="派发给">
          <el-select v-model="distributionForm.receiverId" filterable placeholder="请选择接收人" style="width: 100%">
            <el-option v-for="user in allUsers" :key="user.id" :label="user.name" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="用途说明">
          <el-input v-model="distributionForm.purpose" type="textarea" :rows="2" placeholder="请输入教材用途说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="distributionDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="handleDistribution">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getTextbookStatistics } from '@/api/chart'
import { userGetAllService } from '@/api/user'  // 导入你的API服务
import { addIssue } from '@/api/issue.js'
//  切换显示
const isShowChart = ref(true)

// 数据状态
const activeTab = ref('order')
const chartType = ref('bar')
const statisticsData = ref([])
const chartRef = ref(null)
let chartInstance = null

// 派发相关状态
const distributionDialogVisible = ref(false)
const distributionTitle = ref('教材派发')
const allUsers = ref([])
const currentBook = ref(null)
const distributionForm = ref({
  bookId: null,
  bookName: '',
  issueQuantity: 1,
  receiverId: null,
  purpose: ''
})

// 添加日期状态
const startDate = ref('')
const endDate = ref('')

// 计算属性
const currentBookStock = computed(() => {
  return currentBook.value ? currentBook.value.currentStock : 0
})

// 生命周期
onMounted(() => {
  fetchData()
  fetchAllUsers() // 获取所有用户列表
  initChart()     // 初始化图表
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
  }
})
// 日期清除处理
const handleDateClear = () => {
  // 当清除日期时，重新获取数据（此时startDate或endDate已自动变为null）
  fetchData()
}

// 日期变化处理
const handleDateChange = () => {
  if (startDate.value || endDate.value) {
    fetchData()
  }
}

// 获取数据
const fetchData = async () => {
  try {
    const res = await getTextbookStatistics(
      startDate.value,
      endDate.value,
      null)
    statisticsData.value = res
  } catch (error) {
    console.error("获取数据",error.msg)
  }
}

//获取所有用户列表
const fetchAllUsers = async () => {
  try {
    // 如果已有数据且不为空，直接返回
    if (allUsers.value.length) return allUsers.value

    const res = await userGetAllService()

    // 处理可能的空响应
    if (!res || !Array.isArray(res)) {
      console.error('获取用户列表失败：返回数据格式不正确')
      return []
    }

    // 正确更新响应式数据
    allUsers.value = res.map(user => ({
      id: user.id,
      name: user.name
    }))

    return allUsers.value
  } catch (error) {
    console.error('获取用户列表出错:', error)
    return []
  }
}

// 切换显示时处理图表
const changeIsShowChart = async () => {
  isShowChart.value = !isShowChart.value

  if (isShowChart.value) {
    await nextTick() // 等待DOM更新
    if (!statisticsData.value.length) {
      // 可能需要重新获取数据
      await fetchData() // 假设有获取数据的方法
    }
    initChart()     // 重新初始化
    window.addEventListener('resize', handleResize)
  } else {
    // 切换走时清理
    if (chartInstance) {
      chartInstance.dispose()
      chartInstance = null
    }
    window.removeEventListener('resize', handleResize)
  }
}

//  初始化图表
const initChart = () => {
  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

//  更新图表
const updateChart = () => {
  if (!chartInstance || !statisticsData.value.length) return

  const option = chartType.value === 'bar'
    ? getBarChartOption()
    : getPieChartOption()

  chartInstance.setOption(option, true)
}

//  获取图表颜色
const getBarChartOption = () => {
  const xData = statisticsData.value.map(item => item.bookName)
  let seriesName = ''
  let seriesData = []

  switch (activeTab.value) {
    case 'order':
      seriesName = '订购数量'
      seriesData = statisticsData.value.map(item => item.totalOrdered)
      break
    case 'inbound':
      seriesName = '入库数量'
      seriesData = statisticsData.value.map(item => item.totalInbound)
      break
    case 'issued':
      seriesName = '出库数量'
      seriesData = statisticsData.value.map(item => item.totalIssued)
      break
  }

  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: params => {
        const data = statisticsData.value[params[0].dataIndex]
        let html = `<div style="font-weight:bold;margin-bottom:5px">${data.bookName}</div>`
        html += `<div>ISBN: ${data.isbn}</div>`
        html += `<div>订购数量: ${data.totalOrdered}</div>`
        html += `<div>入库数量: ${data.totalInbound}</div>`
        html += `<div>出库数量: ${data.totalIssued}</div>`
        html += `<div>当前库存: ${data.currentStock}</div>`
        return html
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: xData,
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '数量'
    },
    series: [{
      name: seriesName,
      type: 'bar',
      data: seriesData,
      itemStyle: {
        color: getChartColor()
      },
      label: {
        show: true,
        position: 'top'
      }
    }]
  }
}

//   获取饼图配置
const getPieChartOption = () => {
  let seriesName = ''
  let seriesData = []

  switch (activeTab.value) {
    case 'order':
      seriesName = '教材订购数量占比'
      seriesData = statisticsData.value.map(item => ({
        name: item.bookName,
        value: item.totalOrdered
      }))
      break
    case 'inbound':
      seriesName = '教材入库数量占比'
      seriesData = statisticsData.value.map(item => ({
        name: item.bookName,
        value: item.totalInbound
      }))
      break
    case 'issued':
      seriesName = '教材出库数量占比'
      seriesData = statisticsData.value.map(item => ({
        name: item.bookName,
        value: item.totalIssued
      }))
      break
  }

  return {
    title: {
      text: seriesName,
      left: 'center'
    },
    legend: {
      orient: 'vertical',
      right: 10,       // 距离右侧的距离
      top: 'middle',   // 垂直居中
      itemGap: 1,     // 图例项之间的间隔
      itemWidth: 1,   // 图例标记的宽度
      itemHeight: 1,  // 图例标记的高度
      textStyle: {
        fontSize: 12,
        color: '#666'  // 图例文字颜色
      },
      formatter: function (name) {
        // 缩短长名称显示
        return name.length > 6 ? name.substring(0, 6) + '...' : name;
      },
      // 可选：添加背景和边框
      backgroundColor: '#f8f8f8',
      borderColor: '#e8e8e8',
      borderWidth: 1,
      borderRadius: 4,
      padding: [10, 10] // 内边距
    },
    tooltip: {
      trigger: 'item',
      formatter: params => {
        const data = statisticsData.value.find(item => item.bookName === params.name)
        let html = `<div style="font-weight:bold;margin-bottom:5px">${data.bookName}</div>`
        html += `<div>${params.marker} ${params.seriesName}: ${params.value}</div>`
        html += `<div>占比: ${params.percent}%</div>`
        html += `<div>ISBN: ${data.isbn}</div>`
        html += `<div>当前库存: ${data.currentStock}</div>`
        return html
      }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      data: statisticsData.value.map(item => item.bookName)
    },
    series: [
      {
        name: seriesName,
        type: 'pie',
        radius: ['30%', '60%'],
        center: ['34%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c} ({d}%)',
          position: 'outside', // 标签显示在饼图外侧

        },
        emphasis: {
          label: {
            show: true,
            fontSize: '18',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: seriesData
      }
    ]
  }
}

// 获取图表颜色
const getChartColor = () => {
  switch (activeTab.value) {
    case 'order': return '#409EFF'
    case 'inbound': return '#67C23A'
    case 'issued': return '#E6A23C'
    default: return '#409EFF'
  }
}

//  处理窗口大小变化
const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

// 处理当前行变化
const handleCurrentChange = (val) => {
  currentBook.value = val
}

//   显示批量派发对话框
const showDistributionDialog = () => {
  if (!currentBook.value) {
    ElMessage.warning('请先选择要派发的教材')
    return
  }
  distributionTitle.value = `派发教材 - ${currentBook.value.bookName}`
  distributionForm.value = {
    bookId: currentBook.value.bookId,
    bookName: currentBook.value.bookName,
    quantissueQuantityity: 1,
    receiverId: null,
    purpose: ''
  }
  distributionDialogVisible.value = true
}

// 显示单个教材派发对话框
const showSingleDistributionDialog = (row) => {
  currentBook.value = row
  distributionTitle.value = `派发教材 - ${row.bookName}`
  distributionForm.value = {
    bookId: row.bookId,
    bookName: row.bookName,
    issueQuantity: 1,
    receiverId: null,
    purpose: ''
  }
  distributionDialogVisible.value = true
}

// 派发处理
const handleDistribution = async () => {
  distributionForm.value.bookId = currentBook.value.bookId
  console.log('派发表单数据:', distributionForm.value)

  // 验证必填字段
  if (!distributionForm.value.receiverId) {
    ElMessage.warning('请选择接收人')
    return
  }

  if (!distributionForm.value.issueQuantity || distributionForm.value.issueQuantity <= 0) {
    ElMessage.warning('请输入有效的派发数量')
    return
  }

  try {
    // 显示加载中状态
    const loading = ElLoading.service({
      lock: true,
      text: '正在提交派发请求...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    // 调用派发API
    const success = await addIssue({
      bookId: distributionForm.value.bookId,       // 确保不为 null
      issueQuantity: distributionForm.value.issueQuantity, // 确保 > 0
      receiverId: distributionForm.value.receiverId,  // 确保不为 null
      purpose: distributionForm.value.purpose
    });

    // 关闭加载状态
    loading.close()

    if (success) {
      ElMessage.success('派发成功')
      distributionDialogVisible.value = false

      // 重置表单
      distributionForm.value = {
        bookId: null,
        bookName: '',
        issueQuantity: 1,
        receiverId: null,
        purpose: ''
      }

      // 刷新数据
      await fetchData() // 假设有这个加载数据的函数
      if (isShowChart.value) {
        updateChart() // 更新图表显示
      }
    } 
  } catch (error) {
    console.error('派发过程中出错:', error)
  }
}

// 监听器
watch(activeTab, updateChart)
watch(chartType, updateChart)
watch(statisticsData, () => {
  if (statisticsData.value.length) {
    initChart()
  }
})
</script>

<style lang="scss" scoped>
.textbook-statistics-container {
  padding: 20px;
  height: 100%;
  box-sizing: border-box; // 关键！确保padding不影响总高度
  overflow: hidden;

  .chart-card,
  .inventory-card {
    height: 100%;

    :deep(.el-card__body) {
      height: 652px; // 57px是el-card头部的大约高度
      padding: 8px;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%; // 确保宽度占满父容器
    padding: 10px 20px; // 添加适当的内边距
    box-sizing: border-box; // 确保padding包含在宽度内
    // margin: -20px -20px 0 -20px; // 抵消父容器的padding（如果需要）
  }

  .chart-controls {
    display: flex;
    gap: 20px;
    align-items: center;

    .chart-type-toggle {
      margin-left: 10px;
    }
  }

  .chart-wrapper {
    height: 100%;
  }

  .el-table {
    margin-top: 0;
  }
}
</style>