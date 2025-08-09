import request from '@/utils/request'

// 前缀URI
const mapping = "/admin/bookType"

// 教材分类相关API
export const BookTypeApi = {
  // 添加教材分类
  addBookType: (data) => request.post(`${mapping}/add`, data),
  
  // 删除教材分类
  deleteBookType: (id) => request.delete(`${mapping}/delete`, { params: { id } }),
  
  // 更新教材分类
  updateBookType: (data) => request.put(`${mapping}/update`, data),
  
  // 获取教材详情
  getBookTypeById: (id) => request.get(`${mapping}/${id}`),
  
  // 查询单个年级及其下的所有科目
  getSubByGra: (grade) => request.get(`${mapping}/listOneGrade/${grade}`),
  
  // 查询所有年级及其下所有科目
  getAllGraSub: () => request.get(`${mapping}/listAll`)
}

// 年级相关API
export const GradeApi = {
  // 获取所有年级
  listAll: () => request.get('/admin/grade/listAllGra'),
  
  // 添加年级
  add: (name) => request.post('/admin/grade', { name } ),
  
  // 更新年级
  update: (id, name) => request.put('/admin/grade', { id, name }),
  
  // 删除年级
  delete: (id) => request.delete('/admin/grade', { params: { id } }),
  
  // 获取年级详情
  getById: (id) => request.get(`/admin/grade/${id}`)
}

// 科目相关API
export const SubjectApi = {
  // 获取所有科目
  listAll: () => request.get('/admin/subject/listAllSub'),
  
  // 添加科目
  add: (name) => request.post('/admin/subject', { name }),
  
  // 更新科目
  update: (id, name) => request.put('/admin/subject', { id, name }),
  
  // 删除科目
  delete: (id) => request.delete('/admin/subject', { params: { id } }),
  
  // 获取科目详情
  getById: (id) => request.get(`/admin/subject/${id}`)
}

// 默认导出教材分类API
export default BookTypeApi