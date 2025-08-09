import request from '@/utils/request'

//  入库VO 方便查看后端返回的数据格式
const inboundVO = {
  id: null,                // 入库ID
  inQuantity: null,        // 入库数量
  inDate: null,            // 入库日期
  bookId: null,            // 教材ID
  bookName: '',            // 教材名称
  isbn: '',                // ISBN号
  operatorId: null,        // 操作员ID
  operatorName: '',        // 操作员姓名
  orderId: null,           // 订单ID
  batchNo: '',             // 批次号
  qualityCheck: null,      // 质检状态（0：未质检，1：合格，2：不合格）
  qualityCheckDesc: '',    // 质检状态描述
  createTime: null         // 创建时间
}

//  分页查询DTO
const inboundQueryDTO = {
  bookName: '',            // 教材名称(模糊查询)
  operatorName: '',        // 操作人姓名(模糊查询)
  startDate: null,         // 入库开始日期
  endDate: null,           // 入库结束日期
  qualityCheck: null,      // 质检状态
  batchNo: '',             // 批次号(模糊查询)
  orderId: null,           // 关联订单ID
  pageNum: 1,              // 当前页码
  pageSize: 10             // 每页记录数
}

//  前缀URI
const mapping = "/admin/inbound";

// 分页查询入库记录
export const queryInboundByPage = inboundQueryDTO => request.post(mapping + '/page', inboundQueryDTO)