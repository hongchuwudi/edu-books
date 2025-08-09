import request from '@/utils/request'

//  领取VO
const issueVO = {
  id: null,                // 领取ID
  bookId: null,            // 教材ID
  bookName: '',            // 教材名称
  isbn: '',                // ISBN号
  issueQuantity: null,     // 领取数量
  issueDate: null,         // 领取日期
  receiverId: null,        // 接收人ID
  receiverName: '',        // 接收人姓名
  purpose: '',             // 用途
  receiverSchool: '',      // 接收人学校
  createTime: null         // 创建时间
}

//  分页查询DTO
const issueQueryDTO = {
  bookName: '',            // 教材名称(模糊查询)
  receiverName: '',        // 领取人姓名(模糊查询)
  startDate: null,         // 领取开始日期
  endDate: null,           // 领取结束日期
  purpose: '',             // 领取用途(模糊查询)
  pageNum: 1,              // 当前页码
  pageSize: 10             // 每页记录数
}


//  前缀URI
const mapping = "/admin/issue";
const usermapping = "/user/issue";
// 分页查询领取记录
export const queryIssueByPage = issueQueryDTO => request.post(mapping + '/page', issueQueryDTO)

//  改变状态
export const changeIssueStatus = (id, status) => request.put(`${mapping}/changeStatus`, { id, status })

//  添加领取记录
export const addIssue = data => request.post(mapping + '/add', data); // 直接发送 data，不要额外包裹